package app.solina.kids.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.stringsFor
import app.solina.kids.ui.theme.SolinaBlue
import app.solina.kids.ui.theme.SolinaGreen
import app.solina.kids.ui.theme.SolinaPurple

/** First-launch screen: pick one of the three languages. */
@Composable
fun LanguageScreen(onPick: (AppLanguage) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("⭐", style = MaterialTheme.typography.displayLarge)
        Text(
            text = "Solina Kids",
            style = MaterialTheme.typography.displayMedium,
            color = SolinaPurple,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "سولینا کودک  •  سولينا للأطفال  •  Solina Kids",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        Text(
            text = "زبان خودت را انتخاب کن / اختر لغتك / Choose your language",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        LanguageCard("فارسی", "سلام! من فارسی حرف می‌زنم", SolinaPurple) { onPick(AppLanguage.FA) }
        Spacer(Modifier.height(16.dp))
        LanguageCard("العربية", "مرحباً! أنا أتحدث العربية", SolinaGreen) { onPick(AppLanguage.AR) }
        Spacer(Modifier.height(16.dp))
        LanguageCard("English", "Hello! I speak English", SolinaBlue) { onPick(AppLanguage.EN) }
    }
}

@Composable
private fun LanguageCard(title: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        }
    }
}
