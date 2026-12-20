package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.model.CharacterId
import com.example.data.model.CharacterMood
import com.example.ui.theme.LocalLowGraphics
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive 3D-shaded articulated cartoon character stage for:
 * Ali, Ayesha, Bobo (Panda), Leo (Baby Lion), and Professor Hoot (Owl).
 * Supports idle breathing, blinking, talking lip-sync, waving, jumping, dancing,
 * happy sparkles, surprised/thinking poses, and low-graphics mode optimization.
 */
@Composable
fun CartoonCharacter3D(
    character: CharacterId,
    mood: CharacterMood = CharacterMood.IDLE,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    val lowGraphics = LocalLowGraphics.current
    val effectiveMood = if (isSpeaking && mood == CharacterMood.IDLE) CharacterMood.TALKING else mood

    val transition = rememberInfiniteTransition(label = "char_${character.id}")
    val breath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (effectiveMood == CharacterMood.DANCING) 500 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val wave by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (effectiveMood == CharacterMood.HAPPY || effectiveMood == CharacterMood.DANCING) 360 else 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )
    val mouthPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 220, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouth"
    )
    val sparklePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle"
    )

    var isBlinking by remember { mutableStateOf(false) }
    var tapBounce by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(character) {
        while (true) {
            delay((2400L..4200L).random())
            isBlinking = true
            delay(140L)
            isBlinking = false
        }
    }

    LaunchedEffect(tapBounce) {
        if (tapBounce > 0f) {
            delay(320L)
            tapBounce = 0f
        }
    }

    val clickModifier = if (onTap != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            tapBounce = 1f
            onTap()
        }
    } else Modifier

    Canvas(
        modifier = modifier
            .then(clickModifier)
            .semantics { contentDescription = "${character.nameEn} cartoon teacher" }
    ) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val baseY = h * 0.88f

        val jumpOffset = when (effectiveMood) {
            CharacterMood.JUMPING -> -s * 0.10f * breath
            CharacterMood.DANCING -> -s * 0.06f * kotlin.math.abs(wave)
            CharacterMood.HAPPY -> -s * 0.045f * breath
            else -> if (tapBounce > 0f) -s * 0.08f else 0f
        }
        val bodyBob = -s * 0.015f * breath + jumpOffset
        val swayDeg = when (effectiveMood) {
            CharacterMood.DANCING -> wave * 7f
            CharacterMood.WALKING -> wave * 4f
            CharacterMood.THINKING -> -4f
            else -> wave * 1.4f
        }
        val mouthOpen = if (isSpeaking || effectiveMood == CharacterMood.TALKING) {
            0.35f + 0.65f * mouthPhase
        } else if (effectiveMood == CharacterMood.SURPRISED) {
            0.9f
        } else 0f

        // Ground contact shadow (shrinks when jumping)
        val shadowScale = (1f + jumpOffset / (s * 0.35f)).coerceIn(0.6f, 1.05f)
        drawOval(
            color = Color(0x2A0F172A),
            topLeft = Offset(cx - s * 0.24f * shadowScale, baseY - s * 0.04f),
            size = Size(s * 0.48f * shadowScale, s * 0.085f * shadowScale)
        )

        // Happy sparkles / thinking question mark
        if (!lowGraphics && (effectiveMood == CharacterMood.HAPPY || effectiveMood == CharacterMood.JUMPING || effectiveMood == CharacterMood.DANCING)) {
            drawSparkles(cx, h * 0.38f, s * 0.40f, sparklePhase)
        }

        withTransform({
            translate(top = bodyBob)
            rotate(degrees = swayDeg, pivot = Offset(cx, baseY))
        }) {
            when (character) {
                CharacterId.ALI -> drawAli(cx, baseY, s, isBlinking, mouthOpen, wave, effectiveMood, lowGraphics)
                CharacterId.AYESHA -> drawAyesha(cx, baseY, s, isBlinking, mouthOpen, wave, effectiveMood, lowGraphics)
                CharacterId.BOBO -> drawBobo(cx, baseY, s, isBlinking, mouthOpen, wave, effectiveMood, lowGraphics)
                CharacterId.LEO -> drawLeo(cx, baseY, s, isBlinking, mouthOpen, wave, effectiveMood, lowGraphics)
                CharacterId.HOOT -> drawHoot(cx, baseY, s, isBlinking, mouthOpen, wave, effectiveMood, lowGraphics)
            }
        }
    }
}

private fun DrawScope.drawSparkles(cx: Float, cy: Float, radius: Float, phase: Float) {
    val colors = listOf(Color(0xFFFFD54F), Color(0xFF4FC3F7), Color(0xFFFF8A65), Color(0xFF81C784))
    for (i in 0 until 6) {
        val angle = phase + i * (PI / 3.0).toFloat()
        val px = cx + cos(angle) * radius * (0.85f + 0.15f * sin(phase * 2f + i))
        val py = cy + sin(angle) * radius * 0.65f
        drawCircle(color = colors[i % colors.size], radius = radius * 0.045f, center = Offset(px, py))
    }
}

private fun DrawScope.drawShadedSphere(
    center: Offset,
    radius: Float,
    base: Color,
    highlight: Color,
    shadow: Color,
    lowGraphics: Boolean
) {
    if (lowGraphics) {
        drawCircle(color = base, radius = radius, center = center)
    } else {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(highlight, base, shadow),
                center = Offset(center.x - radius * 0.30f, center.y - radius * 0.32f),
                radius = radius * 1.4f
            ),
            radius = radius,
            center = center
        )
    }
}

private fun DrawScope.drawCartoonEyes(
    cx: Float,
    eyeY: Float,
    spacing: Float,
    eyeRadius: Float,
    isBlinking: Boolean,
    mood: CharacterMood,
    irisColor: Color = Color(0xFF3E2723)
) {
    for (dir in listOf(-1f, 1f)) {
        val ex = cx + dir * spacing
        if (isBlinking || mood == CharacterMood.HAPPY) {
            drawArc(
                color = Color(0xFF263238),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(ex - eyeRadius, eyeY - eyeRadius * 0.4f),
                size = Size(eyeRadius * 2f, eyeRadius * 1.3f),
                style = Stroke(width = eyeRadius * 0.32f, cap = StrokeCap.Round)
            )
        } else {
            drawCircle(color = Color.White, radius = eyeRadius, center = Offset(ex, eyeY))
            val pupilShift = if (mood == CharacterMood.THINKING) -eyeRadius * 0.25f else 0f
            drawCircle(
                color = irisColor,
                radius = eyeRadius * 0.58f,
                center = Offset(ex + pupilShift, eyeY + eyeRadius * 0.05f)
            )
            drawCircle(
                color = Color.White,
                radius = eyeRadius * 0.22f,
                center = Offset(ex - eyeRadius * 0.22f + pupilShift, eyeY - eyeRadius * 0.22f)
            )
        }
    }
}

private fun DrawScope.drawMouth(
    cx: Float,
    my: Float,
    width: Float,
    mouthOpen: Float,
    mood: CharacterMood
) {
    if (mouthOpen > 0.1f) {
        drawOval(
            color = Color(0xFFAD1457),
            topLeft = Offset(cx - width * 0.45f, my - width * 0.12f),
            size = Size(width * 0.9f, width * (0.25f + mouthOpen * 0.52f))
        )
        drawArc(
            color = Color(0xFFFF8A80),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - width * 0.28f, my + width * (0.1f + mouthOpen * 0.18f)),
            size = Size(width * 0.56f, width * 0.24f)
        )
    } else if (mood == CharacterMood.THINKING) {
        drawArc(
            color = Color(0xFF5D4037),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - width * 0.35f, my),
            size = Size(width * 0.7f, width * 0.3f),
            style = Stroke(width = width * 0.14f, cap = StrokeCap.Round)
        )
    } else {
        drawArc(
            color = Color(0xFF5D4037),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - width * 0.5f, my - width * 0.25f),
            size = Size(width, width * 0.55f),
            style = Stroke(width = width * 0.15f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawAli(
    cx: Float, baseY: Float, s: Float, blinking: Boolean, mouthOpen: Float,
    wave: Float, mood: CharacterMood, lowG: Boolean
) {
    val skin = Color(0xFFF3BA8C)
    val skinHi = Color(0xFFFFDAB9)
    val skinSh = Color(0xFFD59366)
    val vest = Color(0xFF1E88E5)
    val pants = Color(0xFF6D4C41)

    // Legs & shoes
    drawRoundRect(pants, Offset(cx - s * 0.12f, baseY - s * 0.22f), Size(s * 0.09f, s * 0.17f), CornerRadius(s * 0.04f))
    drawRoundRect(pants, Offset(cx + s * 0.03f, baseY - s * 0.22f), Size(s * 0.09f, s * 0.17f), CornerRadius(s * 0.04f))
    drawOval(Color(0xFF4E342E), Offset(cx - s * 0.14f, baseY - s * 0.07f), Size(s * 0.13f, s * 0.07f))
    drawOval(Color(0xFF4E342E), Offset(cx + s * 0.02f, baseY - s * 0.07f), Size(s * 0.13f, s * 0.07f))

    // Waving arms
    val armAngle = if (mood == CharacterMood.HAPPY || mood == CharacterMood.JUMPING) -45f + wave * 18f else 22f + wave * 16f
    rotate(armAngle, Offset(cx + s * 0.14f, baseY - s * 0.36f)) {
        drawRoundRect(Color(0xFFE3F2FD), Offset(cx + s * 0.12f, baseY - s * 0.38f), Size(s * 0.16f, s * 0.075f), CornerRadius(s * 0.04f))
        drawShadedSphere(Offset(cx + s * 0.28f, baseY - s * 0.34f), s * 0.042f, skin, skinHi, skinSh, lowG)
    }
    rotate(-20f - wave * 8f, Offset(cx - s * 0.14f, baseY - s * 0.36f)) {
        drawRoundRect(Color(0xFFE3F2FD), Offset(cx - s * 0.28f, baseY - s * 0.38f), Size(s * 0.16f, s * 0.075f), CornerRadius(s * 0.04f))
        drawShadedSphere(Offset(cx - s * 0.28f, baseY - s * 0.34f), s * 0.042f, skin, skinHi, skinSh, lowG)
    }

    // Torso (blue vest)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF42A5F5), vest, Color(0xFF1565C0))),
        topLeft = Offset(cx - s * 0.16f, baseY - s * 0.42f),
        size = Size(s * 0.32f, s * 0.24f),
        cornerRadius = CornerRadius(s * 0.08f)
    )
    // Collar V
    val vPath = Path().apply {
        moveTo(cx - s * 0.07f, baseY - s * 0.42f)
        lineTo(cx, baseY - s * 0.33f)
        lineTo(cx + s * 0.07f, baseY - s * 0.42f)
        close()
    }
    drawPath(vPath, Color.White)

    // Ears
    drawShadedSphere(Offset(cx - s * 0.19f, baseY - s * 0.59f), s * 0.045f, skin, skinHi, skinSh, lowG)
    drawShadedSphere(Offset(cx + s * 0.19f, baseY - s * 0.59f), s * 0.045f, skin, skinHi, skinSh, lowG)

    // Head
    drawShadedSphere(Offset(cx, baseY - s * 0.60f), s * 0.195f, skin, skinHi, skinSh, lowG)

    // Hair tuft
    drawArc(
        color = Color(0xFF3E2723),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - s * 0.205f, baseY - s * 0.81f),
        size = Size(s * 0.41f, s * 0.24f)
    )
    drawOval(Color(0xFF3E2723), Offset(cx - s * 0.06f, baseY - s * 0.84f), Size(s * 0.14f, s * 0.07f))

    // Cheeks, eyes, smile
    drawCircle(Color(0x4DFF8A80), s * 0.036f, Offset(cx - s * 0.105f, baseY - s * 0.55f))
    drawCircle(Color(0x4DFF8A80), s * 0.036f, Offset(cx + s * 0.105f, baseY - s * 0.55f))
    drawCartoonEyes(cx, baseY - s * 0.60f, s * 0.075f, s * 0.036f, blinking, mood)
    drawMouth(cx, baseY - s * 0.525f, s * 0.09f, mouthOpen, mood)
}

private fun DrawScope.drawAyesha(
    cx: Float, baseY: Float, s: Float, blinking: Boolean, mouthOpen: Float,
    wave: Float, mood: CharacterMood, lowG: Boolean
) {
    val skin = Color(0xFFF5C196)
    val skinHi = Color(0xFFFFDFC4)
    val skinSh = Color(0xFFD89A6E)
    val hijab = Color(0xFF0097A7)
    val hijabHi = Color(0xFF4DD0E1)
    val dress = Color(0xFFFFCA28)

    // Feet
    drawOval(Color(0xFFEC407A), Offset(cx - s * 0.12f, baseY - s * 0.065f), Size(s * 0.11f, s * 0.065f))
    drawOval(Color(0xFFEC407A), Offset(cx + s * 0.02f, baseY - s * 0.065f), Size(s * 0.11f, s * 0.065f))

    // Waving arms
    val armAngle = if (mood == CharacterMood.HAPPY || mood == CharacterMood.DANCING) -42f + wave * 18f else 18f + wave * 15f
    rotate(armAngle, Offset(cx + s * 0.14f, baseY - s * 0.35f)) {
        drawRoundRect(dress, Offset(cx + s * 0.12f, baseY - s * 0.37f), Size(s * 0.15f, s * 0.07f), CornerRadius(s * 0.035f))
        drawShadedSphere(Offset(cx + s * 0.27f, baseY - s * 0.335f), s * 0.04f, skin, skinHi, skinSh, lowG)
    }
    rotate(-18f - wave * 10f, Offset(cx - s * 0.14f, baseY - s * 0.35f)) {
        drawRoundRect(dress, Offset(cx - s * 0.27f, baseY - s * 0.37f), Size(s * 0.15f, s * 0.07f), CornerRadius(s * 0.035f))
        drawShadedSphere(Offset(cx - s * 0.27f, baseY - s * 0.335f), s * 0.04f, skin, skinHi, skinSh, lowG)
    }

    // Yellow flared dress
    val dressPath = Path().apply {
        moveTo(cx - s * 0.13f, baseY - s * 0.42f)
        lineTo(cx + s * 0.13f, baseY - s * 0.42f)
        lineTo(cx + s * 0.21f, baseY - s * 0.08f)
        lineTo(cx - s * 0.21f, baseY - s * 0.08f)
        close()
    }
    drawPath(dressPath, Brush.verticalGradient(listOf(Color(0xFFFFE082), dress, Color(0xFFFFA000))))

    // Hijab outer dome
    drawShadedSphere(Offset(cx, baseY - s * 0.60f), s * 0.235f, hijab, hijabHi, Color(0xFF006978), lowG)
    drawOval(hijab, Offset(cx - s * 0.22f, baseY - s * 0.48f), Size(s * 0.44f, s * 0.14f))

    // Cute flower pin
    drawCircle(Color(0xFFFF80AB), s * 0.035f, Offset(cx + s * 0.16f, baseY - s * 0.72f))
    drawCircle(Color(0xFFFFD54F), s * 0.015f, Offset(cx + s * 0.16f, baseY - s * 0.72f))

    // Face
    drawShadedSphere(Offset(cx, baseY - s * 0.59f), s * 0.165f, skin, skinHi, skinSh, lowG)
    drawCircle(Color(0x55FF8A80), s * 0.032f, Offset(cx - s * 0.09f, baseY - s * 0.54f))
    drawCircle(Color(0x55FF8A80), s * 0.032f, Offset(cx + s * 0.09f, baseY - s * 0.54f))
    drawCartoonEyes(cx, baseY - s * 0.595f, s * 0.065f, s * 0.033f, blinking, mood)
    drawMouth(cx, baseY - s * 0.525f, s * 0.082f, mouthOpen, mood)
}

private fun DrawScope.drawBobo(
    cx: Float, baseY: Float, s: Float, blinking: Boolean, mouthOpen: Float,
    wave: Float, mood: CharacterMood, lowG: Boolean
) {
    val furDark = Color(0xFF263238)
    val furHi = Color(0xFFFDFDFD)
    val furSh = Color(0xFFCFD8DC)

    // Feet
    drawOval(furDark, Offset(cx - s * 0.18f, baseY - s * 0.10f), Size(s * 0.14f, s * 0.10f))
    drawOval(furDark, Offset(cx + s * 0.04f, baseY - s * 0.10f), Size(s * 0.14f, s * 0.10f))

    // Arms
    rotate(-35f + wave * 20f, Offset(cx + s * 0.18f, baseY - s * 0.34f)) {
        drawRoundRect(furDark, Offset(cx + s * 0.14f, baseY - s * 0.38f), Size(s * 0.17f, s * 0.095f), CornerRadius(s * 0.05f))
    }
    rotate(22f - wave * 12f, Offset(cx - s * 0.18f, baseY - s * 0.34f)) {
        drawRoundRect(furDark, Offset(cx - s * 0.31f, baseY - s * 0.38f), Size(s * 0.17f, s * 0.095f), CornerRadius(s * 0.05f))
    }

    // Chubby body
    drawShadedSphere(Offset(cx, baseY - s * 0.28f), s * 0.22f, Color.White, furHi, furSh, lowG)
    // Green collar band
    drawOval(Color(0xFF26A65B), Offset(cx - s * 0.16f, baseY - s * 0.44f), Size(s * 0.32f, s * 0.08f))

    // Ears
    drawCircle(furDark, s * 0.08f, Offset(cx - s * 0.16f, baseY - s * 0.75f))
    drawCircle(furDark, s * 0.08f, Offset(cx + s * 0.16f, baseY - s * 0.75f))

    // Head
    drawShadedSphere(Offset(cx, baseY - s * 0.60f), s * 0.21f, Color.White, furHi, furSh, lowG)
    // Eye patches
    drawOval(furDark, Offset(cx - s * 0.135f, baseY - s * 0.66f), Size(s * 0.10f, s * 0.115f))
    drawOval(furDark, Offset(cx + s * 0.035f, baseY - s * 0.66f), Size(s * 0.10f, s * 0.115f))

    drawCartoonEyes(cx, baseY - s * 0.605f, s * 0.082f, s * 0.032f, blinking, mood, Color(0xFF1A1A1A))
    drawOval(furDark, Offset(cx - s * 0.032f, baseY - s * 0.56f), Size(s * 0.064f, s * 0.042f))
    drawCircle(Color(0x55FF8A80), s * 0.032f, Offset(cx - s * 0.12f, baseY - s * 0.54f))
    drawCircle(Color(0x55FF8A80), s * 0.032f, Offset(cx + s * 0.12f, baseY - s * 0.54f))
    drawMouth(cx, baseY - s * 0.515f, s * 0.085f, mouthOpen, mood)
}

private fun DrawScope.drawLeo(
    cx: Float, baseY: Float, s: Float, blinking: Boolean, mouthOpen: Float,
    wave: Float, mood: CharacterMood, lowG: Boolean
) {
    val gold = Color(0xFFFFB74D)
    val goldHi = Color(0xFFFFE0B2)
    val goldSh = Color(0xFFEF6C00)
    val mane = Color(0xFFC75B12)

    // Paws
    drawOval(gold, Offset(cx - s * 0.15f, baseY - s * 0.08f), Size(s * 0.12f, s * 0.08f))
    drawOval(gold, Offset(cx + s * 0.03f, baseY - s * 0.08f), Size(s * 0.12f, s * 0.08f))

    // Arms
    rotate(-30f + wave * 18f, Offset(cx + s * 0.15f, baseY - s * 0.32f)) {
        drawRoundRect(gold, Offset(cx + s * 0.12f, baseY - s * 0.36f), Size(s * 0.15f, s * 0.08f), CornerRadius(s * 0.04f))
    }
    rotate(24f - wave * 10f, Offset(cx - s * 0.15f, baseY - s * 0.32f)) {
        drawRoundRect(gold, Offset(cx - s * 0.27f, baseY - s * 0.36f), Size(s * 0.15f, s * 0.08f), CornerRadius(s * 0.04f))
    }

    // Body + belly
    drawShadedSphere(Offset(cx, baseY - s * 0.27f), s * 0.19f, gold, goldHi, goldSh, lowG)
    drawOval(Color(0xFFFFF3E0), Offset(cx - s * 0.11f, baseY - s * 0.36f), Size(s * 0.22f, s * 0.19f))

    // Fluffy scalloped mane
    for (i in 0 until 12) {
        val a = (i * 30.0) * PI / 180.0
        drawCircle(
            color = mane,
            radius = s * 0.09f,
            center = Offset(cx + cos(a).toFloat() * s * 0.185f, (baseY - s * 0.60f) + sin(a).toFloat() * s * 0.185f)
        )
    }

    // Ears
    drawCircle(gold, s * 0.06f, Offset(cx - s * 0.16f, baseY - s * 0.75f))
    drawCircle(gold, s * 0.06f, Offset(cx + s * 0.16f, baseY - s * 0.75f))

    // Face
    drawShadedSphere(Offset(cx, baseY - s * 0.60f), s * 0.175f, gold, goldHi, goldSh, lowG)
    drawOval(Color(0xFFFFF3E0), Offset(cx - s * 0.09f, baseY - s * 0.56f), Size(s * 0.18f, s * 0.105f))
    drawCartoonEyes(cx, baseY - s * 0.61f, s * 0.07f, s * 0.035f, blinking, mood)
    drawOval(Color(0xFF5D4037), Offset(cx - s * 0.03f, baseY - s * 0.565f), Size(s * 0.06f, s * 0.038f))
    drawMouth(cx, baseY - s * 0.525f, s * 0.085f, mouthOpen, mood)
}

private fun DrawScope.drawHoot(
    cx: Float, baseY: Float, s: Float, blinking: Boolean, mouthOpen: Float,
    wave: Float, mood: CharacterMood, lowG: Boolean
) {
    val brown = Color(0xFF9C6644)
    val brownHi = Color(0xFFC89B7B)
    val brownSh = Color(0xFF6B4226)
    val belly = Color(0xFFF3DEC7)

    // Feet
    drawOval(Color(0xFFFFB300), Offset(cx - s * 0.12f, baseY - s * 0.065f), Size(s * 0.10f, s * 0.06f))
    drawOval(Color(0xFFFFB300), Offset(cx + s * 0.02f, baseY - s * 0.065f), Size(s * 0.10f, s * 0.06f))

    // Flapping wings
    rotate(-28f + wave * 20f, Offset(cx + s * 0.19f, baseY - s * 0.36f)) {
        drawOval(brownSh, Offset(cx + s * 0.14f, baseY - s * 0.44f), Size(s * 0.16f, s * 0.25f))
    }
    rotate(28f - wave * 20f, Offset(cx - s * 0.19f, baseY - s * 0.36f)) {
        drawOval(brownSh, Offset(cx - s * 0.30f, baseY - s * 0.44f), Size(s * 0.16f, s * 0.25f))
    }

    // Round owl body
    drawShadedSphere(Offset(cx, baseY - s * 0.37f), s * 0.26f, brown, brownHi, brownSh, lowG)
    drawOval(belly, Offset(cx - s * 0.16f, baseY - s * 0.46f), Size(s * 0.32f, s * 0.29f))

    // Heart facial disc
    drawCircle(belly, s * 0.115f, Offset(cx - s * 0.075f, baseY - s * 0.56f))
    drawCircle(belly, s * 0.115f, Offset(cx + s * 0.075f, baseY - s * 0.56f))

    // Big wise eyes + round glasses
    drawCartoonEyes(cx, baseY - s * 0.56f, s * 0.08f, s * 0.048f, blinking, mood, Color(0xFF4E342E))
    drawCircle(Color(0xFF455A64), s * 0.078f, Offset(cx - s * 0.08f, baseY - s * 0.56f), style = Stroke(width = s * 0.015f))
    drawCircle(Color(0xFF455A64), s * 0.078f, Offset(cx + s * 0.08f, baseY - s * 0.56f), style = Stroke(width = s * 0.015f))
    drawLine(Color(0xFF455A64), Offset(cx - s * 0.005f, baseY - s * 0.56f), Offset(cx + s * 0.005f, baseY - s * 0.56f), strokeWidth = s * 0.015f)

    // Beak (opens when speaking!)
    val beakDrop = mouthOpen * s * 0.03f
    val beak = Path().apply {
        moveTo(cx - s * 0.04f, baseY - s * 0.515f)
        lineTo(cx + s * 0.04f, baseY - s * 0.515f)
        lineTo(cx, baseY - s * 0.44f + beakDrop)
        close()
    }
    drawPath(beak, Color(0xFFFFB300))

    // Cute teal graduation cap
    val cap = Path().apply {
        moveTo(cx, baseY - s * 0.85f)
        lineTo(cx + s * 0.22f, baseY - s * 0.76f)
        lineTo(cx, baseY - s * 0.67f)
        lineTo(cx - s * 0.22f, baseY - s * 0.76f)
        close()
    }
    drawPath(cap, Color(0xFF0097A7))
    drawLine(Color(0xFFFFD54F), Offset(cx + s * 0.16f, baseY - s * 0.73f), Offset(cx + s * 0.18f, baseY - s * 0.62f), strokeWidth = s * 0.015f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFB300), s * 0.02f, Offset(cx + s * 0.18f, baseY - s * 0.61f))
}
