package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.model.Shape3DType
import com.example.ui.theme.LocalLowGraphics
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Vec3(val x: Float, val y: Float, val z: Float)

private fun Vec3.rotate(rx: Float, ry: Float): Vec3 {
    val cosY = cos(ry)
    val sinY = sin(ry)
    val x1 = x * cosY + z * sinY
    val z1 = -x * sinY + z * cosY
    val cosX = cos(rx)
    val sinX = sin(rx)
    val y2 = y * cosX - z1 * sinX
    val z2 = y * sinX + z1 * cosX
    return Vec3(x1, y2, z2)
}

private fun shadeColor(color: Color, brightness: Float): Color {
    val b = brightness.coerceIn(0.45f, 1.25f)
    return Color(
        red = (color.red * b).coerceIn(0f, 1f),
        green = (color.green * b).coerceIn(0f, 1f),
        blue = (color.blue * b).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}

/**
 * Interactive 3D perspective mesh renderer — drag to spin 360°!
 * Renders real depth-sorted 3D faces with Lambertian lighting.
 */
@Composable
fun InteractiveShape3D(
    shapeType: Shape3DType,
    baseColor: Color,
    modifier: Modifier = Modifier
) {
    val lowGraphics = LocalLowGraphics.current
    var userYaw by remember { mutableFloatStateOf(0.45f) }
    var userPitch by remember { mutableFloatStateOf(0.32f) }

    val transition = rememberInfiniteTransition(label = "shape3d")
    val autoSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (lowGraphics) 14000 else 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                userYaw += dragAmount.x * 0.015f
                userPitch = (userPitch + dragAmount.y * 0.012f).coerceIn(-1.2f, 1.2f)
            }
        }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val scale = minOf(size.width, size.height) * 0.34f
        val ry = userYaw + autoSpin
        val rx = userPitch

        // Ground shadow
        drawOval(
            color = Color(0x220F172A),
            topLeft = Offset(cx - scale * 0.72f, cy + scale * 0.92f),
            size = Size(scale * 1.44f, scale * 0.28f)
        )

        when (shapeType) {
            Shape3DType.CUBE -> draw3DCube(cx, cy, scale, rx, ry, baseColor)
            Shape3DType.PYRAMID -> draw3DPyramid(cx, cy, scale, rx, ry, baseColor)
            Shape3DType.DIAMOND -> draw3DOctahedron(cx, cy, scale, rx, ry, baseColor)
            Shape3DType.SPHERE -> draw3DSphere(cx, cy, scale, baseColor)
            Shape3DType.OVAL -> draw3DOval(cx, cy, scale, baseColor)
            Shape3DType.CYLINDER -> draw3DBox(cx, cy, scale, rx, ry, baseColor)
            Shape3DType.STAR -> draw3DExtrudedStar(cx, cy, scale, rx, ry, baseColor)
            Shape3DType.PENTAGON -> draw3DPrism(cx, cy, scale, rx, ry, 5, baseColor)
            Shape3DType.HEART -> draw3DHeart(cx, cy, scale, baseColor)
        }
    }
}

private fun DrawScope.project(v: Vec3, cx: Float, cy: Float, scale: Float): Offset {
    val fov = 3.8f
    val factor = fov / (fov + v.z)
    return Offset(cx + v.x * scale * factor, cy + v.y * scale * factor)
}

private fun DrawScope.drawFaces(
    verts: List<Vec3>,
    faces: List<IntArray>,
    cx: Float,
    cy: Float,
    scale: Float,
    rx: Float,
    ry: Float,
    color: Color
) {
    val transformed = verts.map { it.rotate(rx, ry) }
    val light = Vec3(-0.35f, -0.55f, -0.75f)
    val sorted = faces.map { f ->
        val avgZ = f.map { transformed[it].z }.average().toFloat()
        val p0 = transformed[f[0]]
        val p1 = transformed[f[1]]
        val p2 = transformed[f[2]]
        val ux = p1.x - p0.x; val uy = p1.y - p0.y; val uz = p1.z - p0.z
        val vx = p2.x - p0.x; val vy = p2.y - p0.y; val vz = p2.z - p0.z
        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx
        val len = kotlin.math.sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.001f)
        val dot = kotlin.math.abs((nx * light.x + ny * light.y + nz * light.z) / len)
        Triple(f, avgZ, 0.58f + dot * 0.58f)
    }.sortedByDescending { it.second }

    sorted.forEach { (face, _, shade) ->
        val path = Path().apply {
            val first = project(transformed[face[0]], cx, cy, scale)
            moveTo(first.x, first.y)
            for (i in 1 until face.size) {
                val p = project(transformed[face[i]], cx, cy, scale)
                lineTo(p.x, p.y)
            }
            close()
        }
        drawPath(path, shadeColor(color, shade))
        drawPath(path, Color.White.copy(alpha = 0.25f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
    }
}

private fun DrawScope.draw3DCube(cx: Float, cy: Float, scale: Float, rx: Float, ry: Float, color: Color) {
    val d = 0.72f
    val verts = listOf(
        Vec3(-d, -d, -d), Vec3(d, -d, -d), Vec3(d, d, -d), Vec3(-d, d, -d),
        Vec3(-d, -d, d), Vec3(d, -d, d), Vec3(d, d, d), Vec3(-d, d, d)
    )
    val faces = listOf(
        intArrayOf(0, 1, 2, 3), intArrayOf(4, 5, 6, 7),
        intArrayOf(0, 1, 5, 4), intArrayOf(2, 3, 7, 6),
        intArrayOf(0, 3, 7, 4), intArrayOf(1, 2, 6, 5)
    )
    drawFaces(verts, faces, cx, cy, scale, rx, ry, color)
}

private fun DrawScope.draw3DBox(cx: Float, cy: Float, scale: Float, rx: Float, ry: Float, color: Color) {
    val w = 0.96f; val h = 0.56f; val d = 0.56f
    val verts = listOf(
        Vec3(-w, -h, -d), Vec3(w, -h, -d), Vec3(w, h, -d), Vec3(-w, h, -d),
        Vec3(-w, -h, d), Vec3(w, -h, d), Vec3(w, h, d), Vec3(-w, h, d)
    )
    val faces = listOf(
        intArrayOf(0, 1, 2, 3), intArrayOf(4, 5, 6, 7),
        intArrayOf(0, 1, 5, 4), intArrayOf(2, 3, 7, 6),
        intArrayOf(0, 3, 7, 4), intArrayOf(1, 2, 6, 5)
    )
    drawFaces(verts, faces, cx, cy, scale, rx, ry, color)
}

private fun DrawScope.draw3DPyramid(cx: Float, cy: Float, scale: Float, rx: Float, ry: Float, color: Color) {
    val verts = listOf(
        Vec3(0f, -0.95f, 0f),
        Vec3(-0.78f, 0.65f, -0.78f),
        Vec3(0.78f, 0.65f, -0.78f),
        Vec3(0.78f, 0.65f, 0.78f),
        Vec3(-0.78f, 0.65f, 0.78f)
    )
    val faces = listOf(
        intArrayOf(0, 1, 2), intArrayOf(0, 2, 3),
        intArrayOf(0, 3, 4), intArrayOf(0, 4, 1),
        intArrayOf(1, 2, 3, 4)
    )
    drawFaces(verts, faces, cx, cy, scale, rx, ry, color)
}

private fun DrawScope.draw3DOctahedron(cx: Float, cy: Float, scale: Float, rx: Float, ry: Float, color: Color) {
    val verts = listOf(
        Vec3(0f, -1.0f, 0f), Vec3(0f, 1.0f, 0f),
        Vec3(-0.78f, 0f, 0f), Vec3(0.78f, 0f, 0f),
        Vec3(0f, 0f, -0.78f), Vec3(0f, 0f, 0.78f)
    )
    val faces = listOf(
        intArrayOf(0, 2, 4), intArrayOf(0, 4, 3), intArrayOf(0, 3, 5), intArrayOf(0, 5, 2),
        intArrayOf(1, 4, 2), intArrayOf(1, 3, 4), intArrayOf(1, 5, 3), intArrayOf(1, 2, 5)
    )
    drawFaces(verts, faces, cx, cy, scale, rx, ry, color)
}

private fun DrawScope.draw3DPrism(cx: Float, cy: Float, scale: Float, rx: Float, ry: Float, sides: Int, color: Color) {
    val verts = mutableListOf<Vec3>()
    val faces = mutableListOf<IntArray>()
    for (z in listOf(-0.36f, 0.36f)) {
        for (i in 0 until sides) {
            val a = (i * 2.0 * PI / sides - PI / 2.0).toFloat()
            verts.add(Vec3(cos(a) * 0.85f, sin(a) * 0.85f, z))
        }
    }
    faces.add((0 until sides).toList().toIntArray())
    faces.add((sides until sides * 2).toList().toIntArray())
    for (i in 0 until sides) {
        val next = (i + 1) % sides
        faces.add(intArrayOf(i, next, next + sides, i + sides))
    }
    drawFaces(verts, faces, cx, cy, scale, rx, ry, color)
}

private fun DrawScope.draw3DExtrudedStar(cx: Float, cy: Float, scale: Float, rx: Float, ry: Float, color: Color) {
    val verts = mutableListOf<Vec3>()
    val points = 10
    for (z in listOf(-0.22f, 0.22f)) {
        for (i in 0 until points) {
            val r = if (i % 2 == 0) 0.96f else 0.42f
            val a = (i * PI / 5.0 - PI / 2.0).toFloat()
            verts.add(Vec3(cos(a) * r, sin(a) * r, z))
        }
    }
    val faces = mutableListOf<IntArray>()
    faces.add((0 until points).toList().toIntArray())
    faces.add((points until points * 2).toList().toIntArray())
    for (i in 0 until points) {
        val next = (i + 1) % points
        faces.add(intArrayOf(i, next, next + points, i + points))
    }
    drawFaces(verts, faces, cx, cy, scale, rx, ry, color)
}

private fun DrawScope.draw3DSphere(cx: Float, cy: Float, scale: Float, color: Color) {
    val r = scale * 0.88f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f), color, shadeColor(color, 0.55f)),
            center = Offset(cx - r * 0.35f, cy - r * 0.35f),
            radius = r * 1.45f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.draw3DOval(cx: Float, cy: Float, scale: Float, color: Color) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.8f), color, shadeColor(color, 0.55f)),
            center = Offset(cx - scale * 0.28f, cy - scale * 0.36f),
            radius = scale * 1.6f
        ),
        topLeft = Offset(cx - scale * 0.65f, cy - scale * 0.88f),
        size = Size(scale * 1.3f, scale * 1.76f)
    )
}

private fun DrawScope.draw3DHeart(cx: Float, cy: Float, scale: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy + scale * 0.78f)
        cubicTo(cx - scale * 1.15f, cy + scale * 0.05f, cx - scale * 0.95f, cy - scale * 0.92f, cx, cy - scale * 0.32f)
        cubicTo(cx + scale * 0.95f, cy - scale * 0.92f, cx + scale * 1.15f, cy + scale * 0.05f, cx, cy + scale * 0.78f)
        close()
    }
    drawPath(
        path,
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.75f), color, shadeColor(color, 0.55f)),
            center = Offset(cx - scale * 0.25f, cy - scale * 0.3f),
            radius = scale * 1.45f
        )
    )
}

/**
 * Joyful animated confetti / starburst overlay for celebrations!
 */
@Composable
fun ConfettiBurst(modifier: Modifier = Modifier) {
    if (LocalLowGraphics.current) return
    val transition = rememberInfiniteTransition(label = "confetti")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_t"
    )
    val palette = listOf(
        Color(0xFFFFB300), Color(0xFF1E88E5), Color(0xFF26A65B),
        Color(0xFFFF6B6B), Color(0xFF7E57C2), Color(0xFFEC407A)
    )
    Canvas(modifier = modifier) {
        for (i in 0 until 24) {
            val seed = (i * 47 + 13) % 100
            val x = (seed / 100f) * size.width + sin(t * 6.28f + i) * 24f
            val y = ((t + (i * 0.13f)) % 1f) * size.height
            drawCircle(
                color = palette[i % palette.size].copy(alpha = 0.85f),
                radius = 7f + (i % 4) * 3f,
                center = Offset(x, y)
            )
        }
    }
}
