package app.solina.kids.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * Drawing — completely FREE (no payment lock), unless Nasser says otherwise.
 * Two modes: free drawing + colouring (tap-to-fill / brush).
 *
 * Colouring pages are vector regions (circles, rects, triangles) built from
 * the canvas size, so they scale to any screen. Tap a region to fill it
 * with the selected colour (hit-test via android.graphics.Region).
 * To add a new page: one entry in [coloringDesigns] with its regions.
 */

data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
    val eraser: Boolean = false,
)

data class ColoringRegion(
    val id: String,
    val buildPath: (Size) -> Path,
)

data class ColoringDesign(
    val id: String,
    val emoji: String,
    val nameFa: String,
    val nameAr: String,
    val nameEn: String,
    val regions: List<ColoringRegion>,
)

fun coloringDesignName(design: ColoringDesign, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> design.nameFa
    AppLanguage.AR -> design.nameAr
    AppLanguage.EN -> design.nameEn
}

private fun oval(size: Size, l: Float, t: Float, r: Float, b: Float): Path =
    Path().apply { addOval(Rect(size.width * l, size.height * t, size.width * r, size.height * b)) }

private fun rect(size: Size, l: Float, t: Float, r: Float, b: Float): Path =
    Path().apply { addRect(Rect(size.width * l, size.height * t, size.width * r, size.height * b)) }

private fun triangle(size: Size, p1: Offset, p2: Offset, p3: Offset): Path =
    Path().apply {
        moveTo(size.width * p1.x, size.height * p1.y)
        lineTo(size.width * p2.x, size.height * p2.y)
        lineTo(size.width * p3.x, size.height * p3.y)
        close()
    }

val coloringDesigns: List<ColoringDesign> = listOf(
    ColoringDesign(
        id = "fish", emoji = "🐟", nameFa = "ماهی", nameAr = "سمكة", nameEn = "Fish",
        regions = listOf(
            ColoringRegion("body") { s -> oval(s, 0.15f, 0.35f, 0.75f, 0.65f) },
            ColoringRegion("tail") { s -> triangle(s, Offset(0.72f, 0.5f), Offset(0.92f, 0.3f), Offset(0.92f, 0.7f)) },
            ColoringRegion("eye") { s -> oval(s, 0.25f, 0.42f, 0.33f, 0.5f) },
            ColoringRegion("fin") { s -> triangle(s, Offset(0.42f, 0.38f), Offset(0.55f, 0.22f), Offset(0.58f, 0.38f)) },
        ),
    ),
    ColoringDesign(
        id = "flower", emoji = "🌸", nameFa = "گل", nameAr = "زهرة", nameEn = "Flower",
        regions = listOf(
            ColoringRegion("petal_top") { s -> oval(s, 0.42f, 0.08f, 0.58f, 0.3f) },
            ColoringRegion("petal_left") { s -> oval(s, 0.28f, 0.24f, 0.44f, 0.46f) },
            ColoringRegion("petal_right") { s -> oval(s, 0.56f, 0.24f, 0.72f, 0.46f) },
            ColoringRegion("petal_bottom") { s -> oval(s, 0.42f, 0.4f, 0.58f, 0.62f) },
            ColoringRegion("center") { s -> oval(s, 0.43f, 0.25f, 0.57f, 0.39f) },
            ColoringRegion("stem") { s -> rect(s, 0.48f, 0.6f, 0.52f, 0.92f) },
            ColoringRegion("leaf") { s -> oval(s, 0.52f, 0.72f, 0.72f, 0.84f) },
        ),
    ),
    ColoringDesign(
        id = "car", emoji = "🚗", nameFa = "ماشین", nameAr = "سيارة", nameEn = "Car",
        regions = listOf(
            ColoringRegion("body") { s -> rect(s, 0.1f, 0.5f, 0.9f, 0.72f) },
            ColoringRegion("roof") { s -> rect(s, 0.28f, 0.32f, 0.72f, 0.52f) },
            ColoringRegion("window1") { s -> rect(s, 0.33f, 0.36f, 0.47f, 0.48f) },
            ColoringRegion("window2") { s -> rect(s, 0.53f, 0.36f, 0.67f, 0.48f) },
            ColoringRegion("wheel1") { s -> oval(s, 0.18f, 0.68f, 0.32f, 0.82f) },
            ColoringRegion("wheel2") { s -> oval(s, 0.68f, 0.68f, 0.82f, 0.82f) },
        ),
    ),
    ColoringDesign(
        id = "sun", emoji = "☀️", nameFa = "خورشید", nameAr = "شمس", nameEn = "Sun",
        regions = listOf(
            ColoringRegion("center") { s -> oval(s, 0.35f, 0.35f, 0.65f, 0.65f) },
            ColoringRegion("ray_top") { s -> triangle(s, Offset(0.46f, 0.32f), Offset(0.54f, 0.32f), Offset(0.5f, 0.1f)) },
            ColoringRegion("ray_bottom") { s -> triangle(s, Offset(0.46f, 0.68f), Offset(0.54f, 0.68f), Offset(0.5f, 0.9f)) },
            ColoringRegion("ray_left") { s -> triangle(s, Offset(0.32f, 0.46f), Offset(0.32f, 0.54f), Offset(0.1f, 0.5f)) },
            ColoringRegion("ray_right") { s -> triangle(s, Offset(0.68f, 0.46f), Offset(0.68f, 0.54f), Offset(0.9f, 0.5f)) },
        ),
    ),
    ColoringDesign(
        id = "butterfly", emoji = "🦋", nameFa = "پروانه", nameAr = "فراشة", nameEn = "Butterfly",
        regions = listOf(
            ColoringRegion("wing_tl") { s -> oval(s, 0.16f, 0.14f, 0.46f, 0.46f) },
            ColoringRegion("wing_tr") { s -> oval(s, 0.54f, 0.14f, 0.84f, 0.46f) },
            ColoringRegion("wing_bl") { s -> oval(s, 0.2f, 0.52f, 0.44f, 0.8f) },
            ColoringRegion("wing_br") { s -> oval(s, 0.56f, 0.52f, 0.8f, 0.8f) },
            ColoringRegion("body") { s -> oval(s, 0.46f, 0.3f, 0.54f, 0.75f) },
        ),
    ),
    ColoringDesign(
        id = "house", emoji = "🏠", nameFa = "خانه", nameAr = "بيت", nameEn = "House",
        regions = listOf(
            ColoringRegion("wall") { s -> rect(s, 0.2f, 0.45f, 0.8f, 0.85f) },
            ColoringRegion("roof") { s -> triangle(s, Offset(0.5f, 0.15f), Offset(0.12f, 0.48f), Offset(0.88f, 0.48f)) },
            ColoringRegion("door") { s -> rect(s, 0.44f, 0.6f, 0.58f, 0.85f) },
            ColoringRegion("window") { s -> rect(s, 0.26f, 0.55f, 0.38f, 0.67f) },
        ),
    ),
)

/** Hit-test: is a tap point inside this region's path? */
fun ColoringRegion.contains(point: Offset, size: Size): Boolean {
    val androidPath = buildPath(size).asAndroidPath()
    val clip = android.graphics.Region(0, 0, size.width.toInt(), size.height.toInt())
    val region = android.graphics.Region()
    region.setPath(androidPath, clip)
    return region.contains(point.x.toInt(), point.y.toInt())
}

// ---------- Saved drawings (on-device gallery) ----------

private val Context.drawingDataStore: DataStore<Preferences> by preferencesDataStore(name = "solina_kids_drawings")

data class SavedDrawing(
    val id: String,
    val fileName: String,
    val createdAt: Long,
)

class DrawingStore(private val context: Context) {

    private val listKey = stringPreferencesKey("drawings_json")
    private val drawingsDir: File
        get() = File(context.filesDir, "drawings").apply { mkdirs() }

    val drawingsFlow: Flow<List<SavedDrawing>> = context.drawingDataStore.data.map { prefs ->
        parse(prefs[listKey] ?: "[]")
    }

    /** Render strokes (+ optional background / coloured regions) to a PNG and save it. */
    fun saveBitmap(bitmap: Bitmap, existingId: String? = null): SavedDrawing {
        val id = existingId ?: System.currentTimeMillis().toString()
        val file = File(drawingsDir, "$id.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val drawing = SavedDrawing(id, file.name, System.currentTimeMillis())
        return drawing
    }

    suspend fun register(drawing: SavedDrawing) {
        context.drawingDataStore.edit { prefs ->
            val current = parse(prefs[listKey] ?: "[]").toMutableList()
            current.removeAll { it.id == drawing.id }
            current.add(0, drawing)
            prefs[listKey] = serialize(current.take(100))
        }
    }

    suspend fun delete(id: String) {
        File(drawingsDir, "$id.png").delete()
        context.drawingDataStore.edit { prefs ->
            val current = parse(prefs[listKey] ?: "[]").filter { it.id != id }
            prefs[listKey] = serialize(current)
        }
    }

    fun loadBitmap(drawing: SavedDrawing): Bitmap? {
        val file = File(drawingsDir, drawing.fileName)
        return if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }

    private fun parse(json: String): List<SavedDrawing> {
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                SavedDrawing(o.optString("id"), o.optString("f"), o.optLong("t"))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serialize(list: List<SavedDrawing>): String {
        val arr = JSONArray()
        for (d in list) {
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("f", d.fileName)
                put("t", d.createdAt)
            })
        }
        return arr.toString()
    }
}

/** Render free-draw strokes to a bitmap (for saving / sharing). */
fun renderStrokesToBitmap(
    width: Int,
    height: Int,
    strokes: List<DrawStroke>,
    background: Bitmap? = null,
): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    background?.let { canvas.drawBitmap(it, 0f, 0f, null) }
    for (stroke in strokes) {
        if (stroke.points.size < 2) continue
        val paint = android.graphics.Paint().apply {
            color = stroke.color.toArgb()
            strokeWidth = stroke.width
            style = android.graphics.Paint.Style.STROKE
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
            isAntiAlias = true
            if (stroke.eraser) {
                xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
            }
        }
        val path = android.graphics.Path().apply {
            moveTo(stroke.points.first().x, stroke.points.first().y)
            stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        canvas.drawPath(path, paint)
    }
    return bitmap
}

/** Render a coloured page (regions + brush strokes) to a bitmap. */
fun renderColoringToBitmap(
    width: Int,
    height: Int,
    design: ColoringDesign,
    fills: Map<String, Color>,
    strokes: List<DrawStroke>,
): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    val size = Size(width.toFloat(), height.toFloat())
    for (region in design.regions) {
        val fill = fills[region.id]
        if (fill != null) {
            val paint = android.graphics.Paint().apply {
                color = fill.toArgb()
                style = android.graphics.Paint.Style.FILL
                isAntiAlias = true
            }
            canvas.drawPath(region.buildPath(size).asAndroidPath(), paint)
        }
    }
    // Outlines on top.
    for (region in design.regions) {
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            strokeWidth = 4f
            style = android.graphics.Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawPath(region.buildPath(size).asAndroidPath(), paint)
    }
    // Brush strokes on top (reuse the stroke renderer by drawing onto the bitmap).
    val overlay = renderStrokesToBitmap(width, height, strokes)
    canvas.drawBitmap(overlay, 0f, 0f, null)
    return bitmap
}
