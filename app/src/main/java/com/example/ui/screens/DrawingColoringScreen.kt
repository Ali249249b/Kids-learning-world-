package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxHeight
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.EducationalContentMore
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RosePink
import com.example.ui.theme.RosePinkSoft
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyCream
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
    val isRainbow: Boolean
)

// SCREEN 15: Drawing & Coloring Studio — Zero-Scroll Single-Screen Portrait Layout
@Composable
fun DrawingColoringScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val palette = listOf(
        Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFFFDD835), Color(0xFF43A047),
        Color(0xFFFB8C00), Color(0xFF8E24AA), Color(0xFFEC407A), Color(0xFF00ACC1),
        Color(0xFF8D6E63), Color(0xFF263238)
    )
    var selectedColor by remember { mutableStateOf(palette[1]) }
    var brushWidth by remember { mutableFloatStateOf(16f) }
    var eraserMode by remember { mutableStateOf(false) }
    var rainbowMode by remember { mutableStateOf(false) }
    var template by remember { mutableStateOf(EducationalContentMore.coloringTemplates.first()) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 600)) }
    var showGallery by remember { mutableStateOf(false) }

    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    fun exportBitmap(): Bitmap {
        val w = canvasSize.width.coerceAtLeast(400)
        val h = canvasSize.height.coerceAtLeast(400)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(bmp)
        c.drawColor(android.graphics.Color.WHITE)
        val paint = AndroidPaint().apply {
            isAntiAlias = true
            style = AndroidPaint.Style.STROKE
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }
        strokes.forEach { st ->
            if (st.points.size < 2) return@forEach
            val path = AndroidPath().apply {
                moveTo(st.points.first().x, st.points.first().y)
                st.points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            paint.color = st.color.toArgb()
            paint.strokeWidth = st.width
            c.drawPath(path, paint)
        }
        return bmp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RosePinkSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Drawing & Coloring",
            titleUr = "ڈرائنگ اور رنگ",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = RosePink
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tools on the left
            Column(
                modifier = Modifier.width(280.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
            // Compact Brush Controls Card
            Surface(shape = RoundedCornerShape(18.dp), color = CardWhite, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    palette.chunked(5).forEach { line ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            line.forEach { color ->
                                val active = !eraserMode && !rainbowMode && selectedColor == color
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("paint_${palette.indexOf(color)}")
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(if (active) 3.dp else 1.dp, if (active) InkDark else Color(0x33000000), CircleShape)
                                        .clickable {
                                            selectedColor = color
                                            eraserMode = false
                                            rainbowMode = false
                                            viewModel.soundEngine.playTap()
                                        }
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = { eraserMode = false; rainbowMode = false }) {
                            Icon(Icons.Rounded.Brush, contentDescription = "Brush", tint = if (!eraserMode && !rainbowMode) RosePink else InkSoft)
                        }
                        IconButton(onClick = { rainbowMode = true; eraserMode = false }) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Rainbow brush", tint = if (rainbowMode) Color(0xFFFF8F00) else InkSoft)
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (eraserMode) RosePinkSoft else Color(0xFFF1F5F9),
                            modifier = Modifier.clickable { eraserMode = !eraserMode }
                        ) {
                            Text("Eraser", fontFamily = FredokaFontFamily, fontSize = 12.sp, maxLines = 1, color = if (eraserMode) RosePink else InkDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp))
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = stringResource(R.string.cd_undo), tint = InkDark)
                        }
                        IconButton(onClick = { strokes.clear() }) {
                            Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_clear), tint = RosePink)
                        }
                    }
                    Slider(
                        value = brushWidth,
                        onValueChange = { brushWidth = it },
                        valueRange = 6f..42f,
                        modifier = Modifier.height(28.dp),
                        colors = SliderDefaults.colors(thumbColor = RosePink, activeTrackColor = RosePink)
                    )
                }
            }

            // Always-visible Save & Gallery buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToyButton(
                    text = "Save Art ★",
                    icon = Icons.Rounded.Save,
                    color = MeadowGreen,
                    compact = true,
                    enabled = strokes.isNotEmpty(),
                    onClick = {
                        viewModel.saveDrawing(exportBitmap(), template.titleEn) { ok ->
                            if (ok) strokes.clear()
                        }
                    },
                    modifier = Modifier.weight(1.3f),
                    testTag = "save_drawing_button"
                )
                ToyButton(
                    text = "Gallery (${state.drawings.size})",
                    icon = Icons.Rounded.Collections,
                    color = SkyBlue,
                    compact = true,
                    enabled = state.drawings.isNotEmpty(),
                    onClick = { showGallery = true },
                    modifier = Modifier.weight(1f),
                    testTag = "open_gallery_button"
                )
            }
            }
            // Picture choices above a large canvas
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
            // Template picker
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(EducationalContentMore.coloringTemplates) { t ->
                    val sel = t.id == template.id
                    Surface(
                        modifier = Modifier.clickable {
                            template = t
                            viewModel.soundEngine.playTap()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) RosePink else CardWhite,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(t.emoji, fontSize = 16.sp)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                t.titleEn,
                                fontFamily = FredokaFontFamily,
                                fontSize = 12.sp,
                                color = if (sel) CardWhite else InkDark
                            )
                        }
                    }
                }
            }

            // Flexible Drawing Canvas — fills the height beside the tools
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("draw_canvas")
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardWhite)
                    .border(2.5.dp, RosePink.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .onSizeChanged { canvasSize = it },
                contentAlignment = Alignment.Center
            ) {
                if (template.id != "free") {
                    Text(
                        text = template.emoji,
                        fontSize = 148.sp,
                        color = Color(0x33000000)
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedColor, brushWidth, eraserMode, rainbowMode) {
                            detectDragGestures(
                                onDragStart = { p -> activePoints = listOf(p) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activePoints = activePoints + change.position
                                },
                                onDragEnd = {
                                    if (activePoints.size > 1) {
                                        val c = when {
                                            eraserMode -> Color.White
                                            rainbowMode -> palette[strokes.size % palette.size]
                                            else -> selectedColor
                                        }
                                        strokes.add(DrawStroke(activePoints, c, brushWidth, rainbowMode))
                                    }
                                    activePoints = emptyList()
                                }
                            )
                        }
                ) {
                    strokes.forEach { st ->
                        if (st.points.size > 1) {
                            val path = Path().apply {
                                moveTo(st.points.first().x, st.points.first().y)
                                st.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path,
                                color = st.color,
                                style = Stroke(width = st.width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                    if (activePoints.size > 1) {
                        val path = Path().apply {
                            moveTo(activePoints.first().x, activePoints.first().y)
                            activePoints.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        val c = when {
                            eraserMode -> Color.White
                            rainbowMode -> palette[strokes.size % palette.size]
                            else -> selectedColor
                        }
                        drawPath(path, color = c, style = Stroke(width = brushWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
            }
        }
    }

    if (showGallery) {
        AlertDialog(
            onDismissRequest = { showGallery = false },
            title = { Text("My Saved Drawings (${state.drawings.size})", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.heightIn(max = 360.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.drawings) { d ->
                        val bmp = remember(d.filePath) { runCatching { BitmapFactory.decodeFile(d.filePath) }.getOrNull() }
                        Surface(shape = RoundedCornerShape(16.dp), color = CardWhite, shadowElevation = 2.dp) {
                            Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = d.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(92.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(d.title, fontFamily = FredokaFontFamily, fontSize = 11.sp, color = InkSoft, maxLines = 1, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { viewModel.deleteDrawing(d) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete drawing", tint = RosePink, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGallery = false }) { Text("Close") }
            }
        )
    }
}
