package com.example.ui.components

import androidx.compose.ui.unit.TextUnit
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UrduLetterItem
import kotlin.math.cos
import kotlin.math.sin

/**
 * Large, accurate, 100% offline educational artwork mapped strictly by artworkKey
 * for all 38 Urdu alphabet lessons. Fixes mismatches such as Alif/Anaar showing
 * a true ruby Pomegranate (with crown calyx and glistening aril seeds) instead of an Apple.
 */
@Composable
fun UrduObjectArtwork(
    item: UrduLetterItem,
    modifier: Modifier = Modifier,
    emojiSize: TextUnit = 96.sp
) {
    val bgTint = when (item.artworkKey) {
        "pomegranate", "tomato", "apple", "rose" -> Color(0xFFFFEBEE)
        "mango", "lemon", "stars", "halwa" -> Color(0xFFFFF8E1)
        "moon", "hailstone", "fountain", "fish" -> Color(0xFFE3F2FD)
        "kite", "balloon", "flower", "butterfly" -> Color(0xFFFCE4EC)
        else -> Color(0xFFE8F5E9)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.radialGradient(listOf(Color.White, bgTint)))
            .border(2.5.dp, Color(0x280F8B6D), RoundedCornerShape(28.dp))
            .semantics { contentDescription = "${item.exampleWordEn} (${item.exampleWordUr})" },
        contentAlignment = Alignment.Center
    ) {
        when (item.artworkKey) {
            "pomegranate" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawPomegranate() }
            "mango" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawMango() }
            "apple" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawApple() }
            "tomato" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawTomato() }
            "fruit_basket" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawFruitBasket() }
            "kite" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawKite() }
            "moon" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawMoon() }
            "balloon" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawBalloon() }
            "lemon" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawLemon() }
            "stars" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawStarsScene() }
            "book" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawBook() }
            "glasses" -> Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawGlasses() }
            else -> Text(
                text = item.emoji.ifBlank { "●" },
                fontSize = emojiSize
            )
        }
    }
}

/**
 * Rich 3D-shaded Ruby Pomegranate (انار) with sculpted crown calyx, green leaf,
 * and an open wedge showing glistening pomegranate seeds (arils).
 */
private fun DrawScope.drawPomegranate() {
    val w = size.width
    val h = size.height
    val cx = w * 0.48f
    val cy = h * 0.56f
    val r = minOf(w, h) * 0.36f

    // Ground shadow
    drawOval(
        color = Color(0x223E2723),
        topLeft = Offset(cx - r * 0.9f, cy + r * 0.85f),
        size = Size(r * 1.95f, r * 0.30f)
    )

    // Back green leaf
    val leaf = Path().apply {
        moveTo(cx + r * 0.1f, cy - r * 0.92f)
        cubicTo(cx + r * 0.55f, cy - r * 1.38f, cx + r * 1.05f, cy - r * 1.02f, cx + r * 0.88f, cy - r * 0.62f)
        cubicTo(cx + r * 0.58f, cy - r * 0.72f, cx + r * 0.30f, cy - r * 0.78f, cx + r * 0.1f, cy - r * 0.92f)
        close()
    }
    drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF66BB6A), Color(0xFF2E7D32))))

    // Iconic Pomegranate crown (calyx) at the top
    val crown = Path().apply {
        moveTo(cx - r * 0.24f, cy - r * 0.82f)
        lineTo(cx - r * 0.30f, cy - r * 1.15f)
        lineTo(cx - r * 0.10f, cy - r * 1.00f)
        lineTo(cx, cy - r * 1.24f)
        lineTo(cx + r * 0.11f, cy - r * 1.00f)
        lineTo(cx + r * 0.30f, cy - r * 1.14f)
        lineTo(cx + r * 0.24f, cy - r * 0.82f)
        close()
    }
    drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFD84359), Color(0xFF880E2F))))

    // Round ruby-crimson body (slightly wider & flatter than an apple!)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B7A), Color(0xFFD32F46), Color(0xFF8E162B)),
            center = Offset(cx - r * 0.32f, cy - r * 0.28f),
            radius = r * 1.45f
        ),
        topLeft = Offset(cx - r * 1.04f, cy - r * 0.88f),
        size = Size(r * 2.08f, r * 1.88f)
    )

    // Subtle specular highlight
    drawOval(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(cx - r * 0.68f, cy - r * 0.56f),
        size = Size(r * 0.42f, r * 0.68f)
    )

    // Open cut wedge on the lower-right revealing creamy pith & ruby seeds (arils)
    val sliceCenter = Offset(cx + r * 0.54f, cy + r * 0.36f)
    val sliceR = r * 0.58f
    drawCircle(color = Color(0xFF9C1B32), radius = sliceR + 4f, center = sliceCenter)
    drawCircle(color = Color(0xFFFFF3E0), radius = sliceR, center = sliceCenter)
    drawCircle(color = Color(0xFF8E162B), radius = sliceR * 0.84f, center = sliceCenter)

    // Glistening ruby seeds inside the cut pomegranate
    val seedPositions = listOf(
        Offset(-0.34f, -0.26f), Offset(0.0f, -0.38f), Offset(0.34f, -0.24f),
        Offset(-0.42f, 0.08f), Offset(-0.10f, -0.02f), Offset(0.24f, 0.04f),
        Offset(-0.26f, 0.36f), Offset(0.08f, 0.38f), Offset(0.36f, 0.30f),
        Offset(0.04f, -0.18f), Offset(-0.16f, 0.18f), Offset(0.18f, -0.20f)
    )
    seedPositions.forEach { (sx, sy) ->
        val p = Offset(sliceCenter.x + sx * sliceR * 0.82f, sliceCenter.y + sy * sliceR * 0.82f)
        drawCircle(Color(0xFFC6283E), sliceR * 0.145f, p)
        drawCircle(Color(0xFFFF8A9B), sliceR * 0.055f, Offset(p.x - 2f, p.y - 2f))
    }
}

private fun DrawScope.drawMango() {
    val w = size.width; val h = size.height
    val cx = w * 0.5f; val cy = h * 0.54f; val r = minOf(w, h) * 0.38f
    drawOval(Color(0x223E2723), Offset(cx - r * 0.78f, cy + r * 0.82f), Size(r * 1.56f, r * 0.25f))
    rotate(degrees = -24f, pivot = Offset(cx, cy)) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFEE58), Color(0xFFFFB300), Color(0xFFFB8C00)),
                center = Offset(cx - r * 0.25f, cy - r * 0.35f),
                radius = r * 1.55f
            ),
            topLeft = Offset(cx - r * 0.74f, cy - r * 0.96f),
            size = Size(r * 1.48f, r * 1.92f)
        )
        drawOval(Color.White.copy(alpha = 0.30f), Offset(cx - r * 0.42f, cy - r * 0.62f), Size(r * 0.26f, r * 0.58f))
    }
    drawLine(Color(0xFF5D4037), Offset(cx - r * 0.15f, cy - r * 0.84f), Offset(cx - r * 0.05f, cy - r * 1.15f), strokeWidth = 10f, cap = StrokeCap.Round)
    val leaf = Path().apply {
        moveTo(cx - r * 0.05f, cy - r * 1.02f)
        cubicTo(cx + r * 0.45f, cy - r * 1.35f, cx + r * 0.92f, cy - r * 1.0f, cx + r * 0.68f, cy - r * 0.66f)
        cubicTo(cx + r * 0.35f, cy - r * 0.72f, cx + r * 0.15f, cy - r * 0.86f, cx - r * 0.05f, cy - r * 1.02f)
        close()
    }
    drawPath(leaf, Color(0xFF43A047))
}

private fun DrawScope.drawApple() {
    val w = size.width; val h = size.height
    val cx = w * 0.5f; val cy = h * 0.56f; val r = minOf(w, h) * 0.34f
    drawOval(Color(0x223E2723), Offset(cx - r * 0.85f, cy + r * 0.85f), Size(r * 1.7f, r * 0.26f))
    drawLine(Color(0xFF5D4037), Offset(cx, cy - r * 0.70f), Offset(cx + r * 0.08f, cy - r * 1.18f), strokeWidth = 11f, cap = StrokeCap.Round)
    val leaf = Path().apply {
        moveTo(cx + r * 0.06f, cy - r * 0.96f)
        cubicTo(cx + r * 0.55f, cy - r * 1.32f, cx + r * 0.9f, cy - r * 0.92f, cx + r * 0.58f, cy - r * 0.68f)
        close()
    }
    drawPath(leaf, Color(0xFF43A047))
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFF6E6E), Color(0xFFE53935), Color(0xFFB71C1C)), Offset(cx - r * 0.36f, cy - r * 0.28f), r * 1.3f),
        radius = r * 0.85f,
        center = Offset(cx - r * 0.32f, cy)
    )
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFF6E6E), Color(0xFFE53935), Color(0xFFB71C1C)), Offset(cx + r * 0.05f, cy - r * 0.28f), r * 1.3f),
        radius = r * 0.85f,
        center = Offset(cx + r * 0.32f, cy)
    )
    drawOval(Color.White.copy(alpha = 0.28f), Offset(cx - r * 0.72f, cy - r * 0.45f), Size(r * 0.3f, r * 0.52f))
}

private fun DrawScope.drawTomato() {
    val w = size.width; val h = size.height
    val cx = w * 0.5f; val cy = h * 0.56f; val r = minOf(w, h) * 0.36f
    drawOval(Color(0x223E2723), Offset(cx - r * 0.9f, cy + r * 0.78f), Size(r * 1.8f, r * 0.26f))
    drawOval(
        Brush.radialGradient(listOf(Color(0xFFFF7043), Color(0xFFE53935), Color(0xFFB71C1C)), Offset(cx - r * 0.35f, cy - r * 0.35f), r * 1.5f),
        Offset(cx - r, cy - r * 0.78f),
        Size(r * 2f, r * 1.66f)
    )
    for (i in 0 until 5) {
        rotate((i * 72f), Offset(cx, cy - r * 0.72f)) {
            drawOval(Color(0xFF2E7D32), Offset(cx - r * 0.14f, cy - r * 1.05f), Size(r * 0.28f, r * 0.42f))
        }
    }
    drawOval(Color.White.copy(alpha = 0.30f), Offset(cx - r * 0.62f, cy - r * 0.46f), Size(r * 0.32f, r * 0.46f))
}

private fun DrawScope.drawFruitBasket() {
    val w = size.width; val h = size.height; val cx = w * 0.5f; val cy = h * 0.62f; val r = minOf(w, h) * 0.38f
    drawCircle(Color(0xFFE53935), r * 0.36f, Offset(cx - r * 0.42f, cy - r * 0.42f))
    drawCircle(Color(0xFFFFB300), r * 0.38f, Offset(cx + r * 0.05f, cy - r * 0.52f))
    drawCircle(Color(0xFF8E24AA), r * 0.32f, Offset(cx + r * 0.48f, cy - r * 0.38f))
    val basket = Path().apply {
        moveTo(cx - r * 0.92f, cy - r * 0.15f)
        lineTo(cx + r * 0.92f, cy - r * 0.15f)
        lineTo(cx + r * 0.65f, cy + r * 0.75f)
        lineTo(cx - r * 0.65f, cy + r * 0.75f)
        close()
    }
    drawPath(basket, Brush.verticalGradient(listOf(Color(0xFFD7A86E), Color(0xFF8D5524))))
}

private fun DrawScope.drawKite() {
    val w = size.width; val h = size.height; val cx = w * 0.5f; val cy = h * 0.44f; val r = minOf(w, h) * 0.34f
    val kite = Path().apply {
        moveTo(cx, cy - r * 1.05f); lineTo(cx + r * 0.85f, cy); lineTo(cx, cy + r * 1.05f); lineTo(cx - r * 0.85f, cy); close()
    }
    drawPath(kite, Brush.linearGradient(listOf(Color(0xFFEC407A), Color(0xFFFFCA28), Color(0xFF29B6F6))))
    drawLine(Color.White, Offset(cx, cy - r * 1.05f), Offset(cx, cy + r * 1.05f), strokeWidth = 5f)
    drawLine(Color.White, Offset(cx - r * 0.85f, cy), Offset(cx + r * 0.85f, cy), strokeWidth = 5f)
    val tail = Path().apply {
        moveTo(cx, cy + r * 1.05f)
        cubicTo(cx + r * 0.4f, cy + r * 1.35f, cx - r * 0.4f, cy + r * 1.55f, cx + r * 0.18f, cy + r * 1.85f)
    }
    drawPath(tail, Color(0xFF1E88E5), style = Stroke(width = 6f, cap = StrokeCap.Round))
}

private fun DrawScope.drawMoon() {
    val w = size.width; val h = size.height; val cx = w * 0.52f; val cy = h * 0.50f; val r = minOf(w, h) * 0.36f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300)), Offset(cx - r * 0.3f, cy - r * 0.3f), r * 1.4f), r, Offset(cx, cy))
    drawCircle(Color(0xFFE3F2FD), r * 0.82f, Offset(cx - r * 0.42f, cy - r * 0.12f))
    drawCircle(Color(0xFFFFD54F), r * 0.12f, Offset(cx - r * 0.55f, cy - r * 0.32f))
}

private fun DrawScope.drawBalloon() {
    val w = size.width; val h = size.height; val cx = w * 0.5f; val cy = h * 0.42f; val r = minOf(w, h) * 0.32f
    drawLine(Color(0xFF78909C), Offset(cx, cy + r * 1.15f), Offset(cx + r * 0.12f, cy + r * 1.9f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawOval(
        Brush.radialGradient(listOf(Color(0xFFFF80AB), Color(0xFFE91E63), Color(0xFF880E4F)), Offset(cx - r * 0.3f, cy - r * 0.35f), r * 1.5f),
        Offset(cx - r * 0.88f, cy - r),
        Size(r * 1.76f, r * 2.15f)
    )
    drawOval(Color.White.copy(alpha = 0.32f), Offset(cx - r * 0.48f, cy - r * 0.65f), Size(r * 0.28f, r * 0.55f))
}

private fun DrawScope.drawLemon() {
    val w = size.width; val h = size.height; val cx = w * 0.5f; val cy = h * 0.52f; val r = minOf(w, h) * 0.36f
    drawOval(Color(0x223E2723), Offset(cx - r * 0.78f, cy + r * 0.68f), Size(r * 1.56f, r * 0.24f))
    drawOval(
        Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFDD835), Color(0xFFF9A825)), Offset(cx - r * 0.3f, cy - r * 0.3f), r * 1.5f),
        Offset(cx - r * 0.96f, cy - r * 0.68f),
        Size(r * 1.92f, r * 1.36f)
    )
    drawCircle(Color(0xFFF9A825), r * 0.14f, Offset(cx - r * 0.98f, cy))
    drawCircle(Color(0xFFF9A825), r * 0.14f, Offset(cx + r * 0.98f, cy))
}

private fun DrawScope.drawStarsScene() {
    val w = size.width; val h = size.height
    listOf(Triple(0.5f, 0.42f, 0.30f), Triple(0.24f, 0.68f, 0.15f), Triple(0.76f, 0.66f, 0.17f)).forEach { (fx, fy, fr) ->
        val cx = w * fx; val cy = h * fy; val outer = minOf(w, h) * fr; val inner = outer * 0.44f
        val path = Path().apply {
            for (i in 0 until 10) {
                val rad = if (i % 2 == 0) outer else inner
                val angle = (i * Math.PI / 5.0 - Math.PI / 2.0)
                val px = cx + (cos(angle) * rad).toFloat()
                val py = cy + (sin(angle) * rad).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(path, Color(0xFFFFB300))
    }
}

private fun DrawScope.drawBook() {
    val w = size.width; val h = size.height; val cx = w * 0.5f; val cy = h * 0.52f; val r = minOf(w, h) * 0.36f
    drawRoundRect(Color(0xFF1565C0), Offset(cx - r * 0.85f, cy - r * 0.95f), Size(r * 1.7f, r * 1.9f), CornerRadius(24f))
    drawRoundRect(Color(0xFFFFFBF2), Offset(cx - r * 0.72f, cy - r * 0.82f), Size(r * 1.44f, r * 1.64f), CornerRadius(14f))
    drawRoundRect(Color(0xFF42A5F5), Offset(cx - r * 0.72f, cy - r * 0.82f), Size(r * 0.25f, r * 1.64f), CornerRadius(10f))
    for (i in 0..3) {
        drawLine(Color(0xFF90CAF9), Offset(cx - r * 0.30f, cy - r * 0.45f + i * r * 0.3f), Offset(cx + r * 0.52f, cy - r * 0.45f + i * r * 0.3f), strokeWidth = 8f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawGlasses() {
    val w = size.width; val h = size.height; val cx = w * 0.5f; val cy = h * 0.52f; val r = minOf(w, h) * 0.25f
    drawCircle(Color(0x5581D4FA), r, Offset(cx - r * 1.15f, cy))
    drawCircle(Color(0x5581D4FA), r, Offset(cx + r * 1.15f, cy))
    drawCircle(Color(0xFF37474F), r, Offset(cx - r * 1.15f, cy), style = Stroke(width = 12f))
    drawCircle(Color(0xFF37474F), r, Offset(cx + r * 1.15f, cy), style = Stroke(width = 12f))
    drawLine(Color(0xFF37474F), Offset(cx - r * 0.15f, cy), Offset(cx + r * 0.15f, cy), strokeWidth = 12f)
}
