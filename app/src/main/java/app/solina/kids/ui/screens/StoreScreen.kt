package app.solina.kids.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.BillingProvider
import app.solina.kids.data.LogKind
import app.solina.kids.data.PRODUCT_UNLOCK_ALL
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.PurchaseResult
import app.solina.kids.data.StoreProduct
import app.solina.kids.data.productDescription
import app.solina.kids.data.productTitle
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.theme.SolinaGreen
import app.solina.kids.ui.theme.SolinaPurple
import kotlinx.coroutines.launch

/**
 * In-app store: 7 grade packs + Unlock All (the 8 confirmed plans).
 * Prices come from the store itself (Play / Bazaar) — no price is written
 * in the app code. In test mode the fake provider shows a "test price"
 * label and simulates the payment. Purchases are made by the PARENT:
 * this screen is reached from locked lessons, and the paywall never
 * interrupts a lesson.
 */
@Composable
fun StoreScreen(
    s: AppStrings,
    language: AppLanguage,
    billing: BillingProvider,
    store: ProgressStore,
    logStore: ActivityLogStore,
    onBack: () -> Unit,
    /** True when the device looks risky (root / unofficial installer):
     *  purchases are blocked for safety, never silently allowed. */
    purchasesDisabled: Boolean = false,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val purchased by store.purchasedFlow.collectAsState(initial = emptySet())
    var products by remember { mutableStateOf<List<StoreProduct>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }
    var buying by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(language) {
        products = billing.products(language)
        if (products.isEmpty()) {
            // Fallback if the store is unreachable: show the catalogue from IDs.
            products = app.solina.kids.data.ALL_PRODUCT_IDS.map { id ->
                StoreProduct(id, productTitle(language, id), productDescription(language, id), s.testPrice)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(s.store, onBack)
        if (purchasesDisabled) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "⚠️ ${s.purchasesDisabledRisk}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        if (billing.testMode) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "🧪 ${s.testModeNote}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        message?.let {
            Text(it, style = MaterialTheme.typography.titleMedium, color = SolinaGreen)
            Spacer(Modifier.height(8.dp))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(products) { product ->
                val owned = product.id in purchased
                val isUnlockAll = product.id == PRODUCT_UNLOCK_ALL
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlockAll) SolinaPurple else Color.White,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (isUnlockAll) "⭐ ${product.title}" else product.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isUnlockAll) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isUnlockAll) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = product.price,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isUnlockAll) Color.White else SolinaPurple,
                            )
                            Button(
                                onClick = {
                                    if (owned || buying != null) return@Button
                                    val activity = context as? Activity ?: return@Button
                                    buying = product.id
                                    scope.launch {
                                        val result = billing.purchase(activity, product.id)
                                        buying = null
                                        when (result) {
                                            PurchaseResult.Success -> {
                                                message = s.purchaseSuccess
                                                scope.launch {
                                                    logStore.log(
                                                        LogKind.PURCHASE, "store",
                                                        "${product.title} — ${s.purchaseSuccess}",
                                                    )
                                                }
                                            }
                                            PurchaseResult.Cancelled -> message = null
                                            is PurchaseResult.Failed -> {
                                                message = s.purchaseFailed
                                                scope.launch {
                                                    logStore.logError("store", "Purchase failed: ${product.id}")
                                                }
                                            }
                                        }
                                    }
                                },
                                enabled = !owned && buying == null && !purchasesDisabled,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isUnlockAll) Color.White else SolinaGreen,
                                    contentColor = if (isUnlockAll) SolinaPurple else Color.White,
                                ),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Text(
                                    if (owned) s.owned
                                    else if (buying == product.id) "…"
                                    else s.buy,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                scope.launch {
                    billing.restore()
                    message = s.purchaseSuccess
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E9E9E)),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(s.restorePurchases, style = MaterialTheme.typography.titleMedium)
        }
    }
}
