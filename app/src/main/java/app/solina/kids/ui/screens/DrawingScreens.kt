package app.solina.kids.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.ColoringDesign
import app.solina.kids.data.DrawStroke
import app.solina.kids.data.DrawingStore
import app.solina.kids.data.LogKind
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.SavedDrawing
import app.solina.kids.data.coloringDesignName
import app.solina.kids.data.coloringDesigns
import app.solina.kids.data.contains
import app.solina.kids.data.renderColoringToBitmap
import app.solina.kids.data.renderStrokesToBitmap
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.theme.SolinaGreen
import app.solina.kids.ui.theme.SolinaPurple
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val DRAW_COLORS: List<Color> = listOf(
    Color(0xFFE53935), Color(0xFFFF8A3C), Color(0xFFFFC93C), Color(0xFF2E9E5B),
    Color(0xFF1E88E5), Color(0xFF7C4DFF), Color(0xFFE91E63), Color(0xFF8D6E63),
    Color.Black, Color(0xFF00ACC1),
)

/** Drawing home: free drawing, colouring, gallery. Free — no payment lock. */
@Composable
fun DrawingHomeScreen(s: AppStrings, onBack: () -> Unit, onFreeDraw: () -> Unit, onColoring: () -> Unit, onGallery: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(s.drawing, onBack, worldEmoji = "🎨")
        Spacer(Modifier.height(16.dp))
        DrawingModeCard("🎨", s.freeDraw, SolinaPurple, onFreeDraw)
        Spacer(Modifier.height(12.dp))
        DrawingModeCard("🖍️", s.coloring, SolinaGreen, onColoring)
        Spacer(Modifier.height(12.dp))
        DrawingModeCard("🖼️", s.myGallery, Color(0xFFEF6C00), onGallery)
    }
}

@Composable
private fun DrawingModeCard(emoji: String, title: String, color: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emoji, fontSize = 48.sp)
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
}

@Composable
private fun ColorPalette(selected: Color, onPick: (Color) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(DRAW_COLORS) { color ->
            Button(
                onClick = { onPick(color) },
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = color),
            ) {
                if (color == selected) Text("✓", color = Color.White, fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun BrushSizes(selectedWidth: Float, onPick: (Float) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(10f, 22f, 38f).forEach { w ->
            Button(
                onClick = { onPick(w) },
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (w == selectedWidth) SolinaPurple else Color(0xFFE0E0E0),
                    contentColor = if (w == selectedWidth) Color.White else Color.Black,
                ),
            ) {
                Text("●", fontSize = (10 + w / 2).sp)
            }
        }
    }
}

/** Free drawing: white canvas, brush sizes, eraser, undo, clear, save to gallery. */
@Composable
fun FreeDrawScreen(
    s: AppStrings,
    drawingStore: DrawingStore,
    progressStore: ProgressStore,
    logStore: ActivityLogStore,
    background: Bitmap?,
    existingId: String?,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var color by remember { mutableStateOf(DRAW_COLORS[0]) }
    var width by remember { mutableFloatStateOf(22f) }
    var eraser by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val bgImage = remember(background) { background?.asImageBitmap() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(s.freeDraw, onBack, worldEmoji = "🎨")
        ColorPalette(color) { color = it; eraser = false }
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BrushSizes(width) { width = it }
            Row {
                Button(
                    onClick = { eraser = !eraser },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (eraser) SolinaPurple else Color(0xFFE0E0E0),
                        contentColor = if (eraser) Color.White else Color.Black,
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) { Text(s.eraser) }
                Spacer(Modifier.padding(horizontal = 4.dp))
                Button(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0), contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                ) { Text(s.undo) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .onSizeChanged { canvasSize = it }
                .pointerInput(color, width, eraser) {
                    detectDragGestures(
                        onDragStart = { offset -> currentStroke = listOf(offset) },
                        onDragEnd = {
                            if (currentStroke.isNotEmpty()) {
                                strokes.add(DrawStroke(currentStroke, color, width, eraser))
                            }
                            currentStroke = emptyList()
                        },
                        onDragCancel = {
                            if (currentStroke.isNotEmpty()) {
                                strokes.add(DrawStroke(currentStroke, color, width, eraser))
                            }
                            currentStroke = emptyList()
                        },
                        onDrag = { change, _ -> currentStroke = currentStroke + change.position },
                    )
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                bgImage?.let { drawImage(it) }
                fun drawStroke(points: List<Offset>, strokeColor: Color, strokeWidth: Float, isEraser: Boolean) {
                    if (points.size < 2) return
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path,
                        color = strokeColor,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        blendMode = if (isEraser) BlendMode.Clear else BlendMode.SrcOver,
                    )
                }
                strokes.forEach { drawStroke(it.points, it.color, it.width, it.eraser) }
                drawStroke(currentStroke, color, width, eraser)
            }
        }
        message?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.titleMedium, color = SolinaGreen)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KidButton(
                text = s.clearAll,
                onClick = { strokes.clear(); currentStroke = emptyList() },
                modifier = Modifier.weight(1f),
                containerColor = Color(0xFF9E9E9E),
            )
            KidButton(
                text = s.saveDrawing,
                onClick = {
                    if (canvasSize.width <= 0) return@KidButton
                    scope.launch {
                        val bitmap = withContext(Dispatchers.Default) {
                            renderStrokesToBitmap(canvasSize.width, canvasSize.height, strokes.toList(), background)
                        }
                        val saved = withContext(Dispatchers.IO) {
                            drawingStore.saveBitmap(bitmap, existingId)
                        }
                        drawingStore.register(saved)
                        progressStore.addDrawingStar()
                        logStore.log(LogKind.STARS, "drawing", s.drawingSaved, stars = 1)
                        message = s.drawingSaved
                    }
                },
                modifier = Modifier.weight(1f),
                containerColor = SolinaGreen,
            )
        }
    }
}

/** Colouring: pick a design, tap regions to fill, or paint with the brush. */
@Composable
fun ColoringScreen(
    s: AppStrings,
    language: AppLanguage,
    drawingStore: DrawingStore,
    progressStore: ProgressStore,
    logStore: ActivityLogStore,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var design by remember { mutableStateOf<ColoringDesign?>(null) }
    val fills = remember { mutableStateMapOf<String, Color>() }
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var color by remember { mutableStateOf(DRAW_COLORS[0]) }
    var width by remember { mutableFloatStateOf(22f) }
    var fillMode by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(s.coloring, onBack, worldEmoji = "🖍️")
        if (design == null) {
            Text(s.chooseDesign, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(coloringDesigns) { d ->
                    Card(
                        onClick = { design = d; fills.clear(); strokes.clear() },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        ) {
                            Text(d.emoji, fontSize = 56.sp)
                            Text(coloringDesignName(d, language), style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
            return
        }
        val current = design!!
        Text("${current.emoji} ${coloringDesignName(current, language)}", style = MaterialTheme.typography.titleLarge)
        Text(s.tapToFill, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))
        ColorPalette(color) { color = it }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { fillMode = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (fillMode) SolinaPurple else Color(0xFFE0E0E0),
                    contentColor = if (fillMode) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(12.dp),
            ) { Text("🪣 ${s.coloring}") }
            Button(
                onClick = { fillMode = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!fillMode) SolinaPurple else Color(0xFFE0E0E0),
                    contentColor = if (!fillMode) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(12.dp),
            ) { Text("🖌️ ${s.brush}") }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .onSizeChanged { canvasSize = it }
                .pointerInput(current, fillMode, color, width) {
                    if (fillMode) {
                        detectTapGestures { offset ->
                            val size = androidx.compose.ui.geometry.Size(canvasSize.width.toFloat(), canvasSize.height.toFloat())
                            val hit = current.regions.firstOrNull { it.contains(offset, size) }
                            if (hit != null) fills[hit.id] = color
                        }
                    } else {
                        detectDragGestures(
                            onDragStart = { offset -> currentStroke = listOf(offset) },
                            onDragEnd = {
                                if (currentStroke.isNotEmpty()) strokes.add(DrawStroke(currentStroke, color, width))
                                currentStroke = emptyList()
                            },
                            onDragCancel = {
                                if (currentStroke.isNotEmpty()) strokes.add(DrawStroke(currentStroke, color, width))
                                currentStroke = emptyList()
                            },
                            onDrag = { change, _ -> currentStroke = currentStroke + change.position },
                        )
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (region in current.regions) {
                    val path = region.buildPath(size)
                    fills[region.id]?.let { fill ->
                        drawPath(path, color = fill)
                    }
                    drawPath(path, color = Color.Black, style = Stroke(width = 4f))
                }
                fun drawStroke(points: List<Offset>) {
                    if (points.size < 2) return
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(path, color = color, style = Stroke(width = width, cap = StrokeCap.Round))
                }
                strokes.forEach { st ->
                    if (st.points.size < 2) return@forEach
                    val path = Path().apply {
                        moveTo(st.points.first().x, st.points.first().y)
                        st.points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(path, color = st.color, style = Stroke(width = st.width, cap = StrokeCap.Round))
                }
                drawStroke(currentStroke)
            }
        }
        message?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.titleMedium, color = SolinaGreen)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KidButton(
                text = s.clearAll,
                onClick = { fills.clear(); strokes.clear(); currentStroke = emptyList() },
                modifier = Modifier.weight(1f),
                containerColor = Color(0xFF9E9E9E),
            )
            KidButton(
                text = s.saveDrawing,
                onClick = {
                    if (canvasSize.width <= 0) return@KidButton
                    scope.launch {
                        val bitmap = withContext(Dispatchers.Default) {
                            renderColoringToBitmap(canvasSize.width, canvasSize.height, current, fills.toMap(), strokes.toList())
                        }
                        val saved = withContext(Dispatchers.IO) { drawingStore.saveBitmap(bitmap) }
                        drawingStore.register(saved)
                        progressStore.addDrawingStar()
                        logStore.log(LogKind.STARS, "drawing", s.drawingSaved, stars = 1)
                        message = s.drawingSaved
                    }
                },
                modifier = Modifier.weight(1f),
                containerColor = SolinaGreen,
            )
        }
    }
}

/** Gallery: view, delete, continue a saved drawing. */
@Composable
fun GalleryScreen(
    s: AppStrings,
    drawingStore: DrawingStore,
    onBack: () -> Unit,
    onContinue: (SavedDrawing, Bitmap) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val drawings by drawingStore.drawingsFlow.collectAsState(initial = emptyList())
    val bitmaps = remember { mutableStateMapOf<String, Bitmap>() }
    LaunchedEffect(drawings) {
        for (d in drawings) {
            if (d.id !in bitmaps) {
                drawingStore.loadBitmap(d)?.let { bitmaps[d.id] = it }
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(s.myGallery, onBack, worldEmoji = "🖼️")
        if (drawings.isEmpty()) {
            Text(s.noLogsYet, style = MaterialTheme.typography.titleMedium)
            return
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(drawings) { drawing ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        bitmaps[drawing.id]?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                onClick = {
                                    bitmaps[drawing.id]?.let { onContinue(drawing, it) }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SolinaGreen),
                            ) { Text(s.continueDrawing) }
                            IconButton(onClick = { scope.launch { drawingStore.delete(drawing.id) } }) {
                                Icon(Icons.Filled.Delete, contentDescription = s.deleteDrawing, tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}
