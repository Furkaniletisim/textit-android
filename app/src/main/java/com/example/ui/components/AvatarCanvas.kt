package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccessoryStyle
import com.example.model.AvatarConfig
import com.example.model.AvatarMood
import com.example.model.BrowStyle
import com.example.model.EyeStyle
import com.example.model.FaceShape
import com.example.model.HairStyle
import com.example.model.MouthStyle
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.MatteBlack

fun parseHexColor(hex: String, fallback: Color = CyberBlue): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

fun darken(color: Color, factor: Float = 0.78f): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

fun lighten(color: Color, factor: Float = 0.22f): Color = Color(
    red = (color.red + (1f - color.red) * factor).coerceIn(0f, 1f),
    green = (color.green + (1f - color.green) * factor).coerceIn(0f, 1f),
    blue = (color.blue + (1f - color.blue) * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

/**
 * Crisp layered Bitmoji-style avatar renderer driven entirely by [AvatarConfig].
 * Supports mood overrides for sticker generation across chats & snaps.
 */
@Composable
fun AvatarArtwork(
    config: AvatarConfig,
    modifier: Modifier = Modifier,
    moodOverride: AvatarMood? = null,
    circular: Boolean = true,
    showGradientBg: Boolean = true
) {
    val skin = parseHexColor(config.skinTone, Color(0xFFD9A47F))
    val hair = parseHexColor(config.hairColor, Color(0xFF1C1E28))
    val eyeTint = parseHexColor(config.eyeColor, CyberBlue)
    val outfit = parseHexColor(config.outfitColor, Color(0xFF00B8DE))
    val bgStart = parseHexColor(config.backgroundStart, Color(0xFF0A3647))
    val bgEnd = parseHexColor(config.backgroundEnd, Color(0xFF151520))

    val effectiveEye = when (moodOverride) {
        AvatarMood.SLEEPY -> EyeStyle.SLEEPY
        AvatarMood.FIRE, AvatarMood.HYPE -> EyeStyle.FOCUSED
        AvatarMood.HEART, AvatarMood.GG -> EyeStyle.HAPPY
        AvatarMood.WAVE -> EyeStyle.WINK
        null -> config.eyeStyle
    }

    val effectiveMouth = when (moodOverride) {
        AvatarMood.FIRE, AvatarMood.HYPE -> MouthStyle.GRIN
        AvatarMood.SLEEPY -> MouthStyle.OH
        AvatarMood.WAVE -> MouthStyle.SMILE
        AvatarMood.GG -> MouthStyle.SMIRK
        AvatarMood.HEART -> MouthStyle.SMILE
        null -> config.mouthStyle
    }

    val shape = if (circular) CircleShape else RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (showGradientBg) {
                    Modifier.background(
                        Brush.linearGradient(listOf(bgStart, bgEnd))
                    )
                } else Modifier
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Subtle ambient halo behind character
            if (showGradientBg) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = w * 0.38f,
                    center = Offset(cx, h * 0.44f)
                )
            }

            // Back hair layer
            drawBackHair(config.hairStyle, hair, cx, w, h)

            // Shoulders / Hoodie
            val hoodiePath = Path().apply {
                moveTo(cx - w * 0.37f, h * 1.05f)
                cubicTo(
                    cx - w * 0.36f, h * 0.77f,
                    cx - w * 0.22f, h * 0.73f,
                    cx - w * 0.11f, h * 0.72f
                )
                lineTo(cx + w * 0.11f, h * 0.72f)
                cubicTo(
                    cx + w * 0.22f, h * 0.73f,
                    cx + w * 0.36f, h * 0.77f,
                    cx + w * 0.37f, h * 1.05f
                )
                close()
            }
            drawPath(hoodiePath, color = outfit)
            // Hoodie inner collar shadow
            drawOval(
                color = darken(outfit, 0.72f),
                topLeft = Offset(cx - w * 0.145f, h * 0.695f),
                size = Size(w * 0.29f, h * 0.12f)
            )
            // Drawstrings
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(cx - w * 0.06f, h * 0.79f),
                end = Offset(cx - w * 0.065f, h * 0.91f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(cx + w * 0.06f, h * 0.79f),
                end = Offset(cx + w * 0.065f, h * 0.91f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
            // Subtle highlight edge on hoodie
            drawArc(
                color = lighten(outfit, 0.28f).copy(alpha = 0.5f),
                startAngle = 200f,
                sweepAngle = 45f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.33f, h * 0.73f),
                size = Size(w * 0.66f, h * 0.42f),
                style = Stroke(width = w * 0.02f, cap = StrokeCap.Round)
            )

            // Neck
            drawRoundRect(
                color = darken(skin, 0.90f),
                topLeft = Offset(cx - w * 0.078f, h * 0.635f),
                size = Size(w * 0.156f, h * 0.125f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )

            // Ears
            drawCircle(color = darken(skin, 0.94f), radius = w * 0.056f, center = Offset(cx - w * 0.225f, h * 0.47f))
            drawCircle(color = darken(skin, 0.94f), radius = w * 0.056f, center = Offset(cx + w * 0.225f, h * 0.47f))
            drawCircle(color = darken(skin, 0.80f), radius = w * 0.028f, center = Offset(cx - w * 0.225f, h * 0.47f))
            drawCircle(color = darken(skin, 0.80f), radius = w * 0.028f, center = Offset(cx + w * 0.225f, h * 0.47f))

            // Face Shape
            drawFace(config.faceShape, skin, cx, w, h)

            // Soft blush
            drawOval(
                color = Color(0xFFFF6B8A).copy(alpha = if (moodOverride == AvatarMood.HEART) 0.42f else 0.19f),
                topLeft = Offset(cx - w * 0.175f, h * 0.50f),
                size = Size(w * 0.085f, h * 0.045f)
            )
            drawOval(
                color = Color(0xFFFF6B8A).copy(alpha = if (moodOverride == AvatarMood.HEART) 0.42f else 0.19f),
                topLeft = Offset(cx + w * 0.09f, h * 0.50f),
                size = Size(w * 0.085f, h * 0.045f)
            )

            // Nose
            drawArc(
                color = darken(skin, 0.72f),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.032f, h * 0.465f),
                size = Size(w * 0.064f, h * 0.048f),
                style = Stroke(width = w * 0.017f, cap = StrokeCap.Round)
            )

            // Eyes & Eyebrows
            drawEyes(effectiveEye, eyeTint, cx, w, h)
            drawBrows(config.browStyle, darken(hair, 0.9f), cx, w, h)

            // Mouth
            drawMouth(effectiveMouth, cx, w, h)

            // Front hair layer
            drawFrontHair(config.hairStyle, hair, cx, w, h)

            // Accessories
            drawAccessory(config.accessory, cx, w, h)
        }
    }
}

@Composable
fun AvatarMoodSticker(
    config: AvatarConfig,
    mood: AvatarMood,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        AvatarArtwork(
            config = config,
            moodOverride = mood,
            circular = true,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 2.dp)
                .background(CyberBlue, RoundedCornerShape(999.dp))
                .border(1.5.dp, MatteBlack, RoundedCornerShape(999.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = "${mood.emoji} ${mood.badgeText}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                ),
                color = MatteBlack
            )
        }
    }
}

private fun DrawScope.drawFace(shape: FaceShape, skin: Color, cx: Float, w: Float, h: Float) {
    val shadow = darken(skin, 0.93f)
    when (shape) {
        FaceShape.ROUND -> {
            drawOval(color = skin, topLeft = Offset(cx - w * 0.22f, h * 0.26f), size = Size(w * 0.44f, h * 0.42f))
        }
        FaceShape.OVAL -> {
            drawOval(color = skin, topLeft = Offset(cx - w * 0.21f, h * 0.23f), size = Size(w * 0.42f, h * 0.46f))
        }
        FaceShape.SQUARE -> {
            drawRoundRect(
                color = skin,
                topLeft = Offset(cx - w * 0.215f, h * 0.245f),
                size = Size(w * 0.43f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.14f)
            )
        }
        FaceShape.HEART -> {
            val path = Path().apply {
                moveTo(cx, h * 0.68f)
                cubicTo(cx - w * 0.24f, h * 0.60f, cx - w * 0.24f, h * 0.27f, cx, h * 0.245f)
                cubicTo(cx + w * 0.24f, h * 0.27f, cx + w * 0.24f, h * 0.60f, cx, h * 0.68f)
                close()
            }
            drawPath(path, color = skin)
        }
    }
    // Subtle chin shade
    drawArc(
        color = shadow.copy(alpha = 0.55f),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.15f, h * 0.54f),
        size = Size(w * 0.30f, h * 0.13f),
        style = Stroke(width = w * 0.015f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBackHair(style: HairStyle, hair: Color, cx: Float, w: Float, h: Float) {
    when (style) {
        HairStyle.AFRO -> {
            drawCircle(hair, radius = w * 0.32f, center = Offset(cx, h * 0.35f))
            drawCircle(hair, radius = w * 0.17f, center = Offset(cx - w * 0.21f, h * 0.31f))
            drawCircle(hair, radius = w * 0.17f, center = Offset(cx + w * 0.21f, h * 0.31f))
        }
        HairStyle.BOB -> {
            drawRoundRect(
                color = hair,
                topLeft = Offset(cx - w * 0.285f, h * 0.20f),
                size = Size(w * 0.57f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.19f, w * 0.22f)
            )
        }
        HairStyle.BUN -> {
            drawCircle(hair, radius = w * 0.145f, center = Offset(cx, h * 0.155f))
            drawOval(
                color = hair,
                topLeft = Offset(cx - w * 0.24f, h * 0.21f),
                size = Size(w * 0.48f, h * 0.30f)
            )
        }
        HairStyle.CURTAIN, HairStyle.SWEEP, HairStyle.SPIKY, HairStyle.BUZZ -> {
            drawOval(
                color = hair,
                topLeft = Offset(cx - w * 0.235f, h * 0.21f),
                size = Size(w * 0.47f, h * 0.26f)
            )
        }
    }
}

private fun DrawScope.drawFrontHair(style: HairStyle, hair: Color, cx: Float, w: Float, h: Float) {
    val highlight = lighten(hair, 0.22f)
    when (style) {
        HairStyle.BUZZ -> {
            drawArc(
                color = hair.copy(alpha = 0.85f),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.215f, h * 0.22f),
                size = Size(w * 0.43f, h * 0.22f)
            )
        }
        HairStyle.SPIKY -> {
            val path = Path().apply {
                moveTo(cx - w * 0.23f, h * 0.36f)
                lineTo(cx - w * 0.19f, h * 0.18f)
                lineTo(cx - w * 0.09f, h * 0.26f)
                lineTo(cx - w * 0.02f, h * 0.13f)
                lineTo(cx + w * 0.08f, h * 0.24f)
                lineTo(cx + w * 0.17f, h * 0.17f)
                lineTo(cx + w * 0.235f, h * 0.36f)
                quadraticTo(cx, h * 0.28f, cx - w * 0.23f, h * 0.36f)
                close()
            }
            drawPath(path, color = hair)
            drawPath(path, color = highlight.copy(alpha = 0.22f), style = Stroke(width = w * 0.01f))
        }
        HairStyle.CURTAIN -> {
            val left = Path().apply {
                moveTo(cx + w * 0.01f, h * 0.20f)
                cubicTo(cx - w * 0.18f, h * 0.18f, cx - w * 0.26f, h * 0.30f, cx - w * 0.22f, h * 0.44f)
                cubicTo(cx - w * 0.15f, h * 0.37f, cx - w * 0.08f, h * 0.31f, cx - w * 0.01f, h * 0.29f)
                close()
            }
            val right = Path().apply {
                moveTo(cx - w * 0.01f, h * 0.20f)
                cubicTo(cx + w * 0.18f, h * 0.18f, cx + w * 0.26f, h * 0.30f, cx + w * 0.22f, h * 0.44f)
                cubicTo(cx + w * 0.15f, h * 0.37f, cx + w * 0.08f, h * 0.31f, cx + w * 0.01f, h * 0.29f)
                close()
            }
            drawPath(left, color = hair)
            drawPath(right, color = hair)
            drawArc(
                color = highlight.copy(alpha = 0.32f),
                startAngle = 205f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.19f, h * 0.23f),
                size = Size(w * 0.38f, h * 0.18f),
                style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
            )
        }
        HairStyle.BOB -> {
            val bangs = Path().apply {
                moveTo(cx - w * 0.23f, h * 0.35f)
                cubicTo(cx - w * 0.18f, h * 0.18f, cx + w * 0.18f, h * 0.18f, cx + w * 0.23f, h * 0.35f)
                quadraticTo(cx + w * 0.08f, h * 0.31f, cx - w * 0.23f, h * 0.36f)
                close()
            }
            drawPath(bangs, color = hair)
        }
        HairStyle.AFRO -> {
            drawArc(
                color = hair,
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.24f, h * 0.20f),
                size = Size(w * 0.48f, h * 0.24f)
            )
        }
        HairStyle.BUN -> {
            drawArc(
                color = hair,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.23f, h * 0.215f),
                size = Size(w * 0.46f, h * 0.23f)
            )
            // Hair tie accent
            drawRoundRect(
                color = CyberBlue,
                topLeft = Offset(cx - w * 0.075f, h * 0.205f),
                size = Size(w * 0.15f, h * 0.032f),
                cornerRadius = CornerRadius(w * 0.02f)
            )
        }
        HairStyle.SWEEP -> {
            val path = Path().apply {
                moveTo(cx - w * 0.235f, h * 0.39f)
                cubicTo(cx - w * 0.25f, h * 0.18f, cx + w * 0.08f, h * 0.15f, cx + w * 0.245f, h * 0.28f)
                cubicTo(cx + w * 0.16f, h * 0.35f, cx - w * 0.08f, h * 0.29f, cx - w * 0.235f, h * 0.39f)
                close()
            }
            drawPath(path, color = hair)
        }
    }
}

private fun DrawScope.drawEyes(style: EyeStyle, eyeColor: Color, cx: Float, w: Float, h: Float) {
    val eyeY = h * 0.435f
    val leftX = cx - w * 0.092f
    val rightX = cx + w * 0.092f
    val dark = Color(0xFF14151C)

    fun drawClassicEye(x: Float) {
        drawOval(Color.White, topLeft = Offset(x - w * 0.044f, eyeY - h * 0.030f), size = Size(w * 0.088f, h * 0.060f))
        drawCircle(eyeColor, radius = w * 0.027f, center = Offset(x, eyeY))
        drawCircle(dark, radius = w * 0.015f, center = Offset(x, eyeY))
        drawCircle(Color.White, radius = w * 0.008f, center = Offset(x - w * 0.009f, eyeY - w * 0.009f))
    }

    when (style) {
        EyeStyle.DEFAULT -> {
            drawClassicEye(leftX)
            drawClassicEye(rightX)
        }
        EyeStyle.WINK -> {
            drawClassicEye(leftX)
            drawArc(
                color = dark,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(rightX - w * 0.04f, eyeY - h * 0.018f),
                size = Size(w * 0.08f, h * 0.045f),
                style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
            )
        }
        EyeStyle.HAPPY -> {
            listOf(leftX, rightX).forEach { x ->
                drawArc(
                    color = dark,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(x - w * 0.042f, eyeY - h * 0.015f),
                    size = Size(w * 0.084f, h * 0.05f),
                    style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
                )
            }
        }
        EyeStyle.FOCUSED -> {
            listOf(leftX, rightX).forEach { x ->
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(x - w * 0.044f, eyeY - h * 0.022f),
                    size = Size(w * 0.088f, h * 0.044f),
                    cornerRadius = CornerRadius(w * 0.02f)
                )
                drawCircle(eyeColor, radius = w * 0.021f, center = Offset(x, eyeY))
                drawCircle(dark, radius = w * 0.012f, center = Offset(x, eyeY))
            }
        }
        EyeStyle.SLEEPY -> {
            listOf(leftX, rightX).forEach { x ->
                drawArc(
                    color = dark,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(x - w * 0.04f, eyeY - h * 0.018f),
                    size = Size(w * 0.08f, h * 0.036f),
                    style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

private fun DrawScope.drawBrows(style: BrowStyle, color: Color, cx: Float, w: Float, h: Float) {
    val y = h * 0.372f
    val strokeW = when (style) {
        BrowStyle.BOLD -> w * 0.028f
        else -> w * 0.018f
    }
    val liftLeft = if (style == BrowStyle.RAISED) -h * 0.018f else 0f
    when (style) {
        BrowStyle.ARCHED -> {
            drawArc(color, 200f, 140f, false, Offset(cx - w * 0.145f, y - h * 0.012f), Size(w * 0.105f, h * 0.04f), style = Stroke(strokeW, cap = StrokeCap.Round))
            drawArc(color, 200f, 140f, false, Offset(cx + w * 0.04f, y - h * 0.012f), Size(w * 0.105f, h * 0.04f), style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        else -> {
            drawLine(color, Offset(cx - w * 0.14f, y + liftLeft), Offset(cx - w * 0.045f, y + liftLeft - h * 0.008f), strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(color, Offset(cx + w * 0.045f, y - h * 0.006f), Offset(cx + w * 0.14f, y), strokeWidth = strokeW, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawMouth(style: MouthStyle, cx: Float, w: Float, h: Float) {
    val y = h * 0.56f
    val dark = Color(0xFF422126)
    when (style) {
        MouthStyle.SMILE -> {
            drawArc(
                color = dark,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.078f, y - h * 0.024f),
                size = Size(w * 0.156f, h * 0.068f),
                style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
            )
        }
        MouthStyle.GRIN -> {
            val path = Path().apply {
                moveTo(cx - w * 0.085f, y)
                quadraticTo(cx, y + h * 0.075f, cx + w * 0.085f, y)
                close()
            }
            drawPath(path, Color.White)
            drawPath(path, dark, style = Stroke(width = w * 0.017f, join = StrokeJoin.Round))
        }
        MouthStyle.SMIRK -> {
            val path = Path().apply {
                moveTo(cx - w * 0.062f, y + h * 0.012f)
                quadraticTo(cx + w * 0.02f, y + h * 0.03f, cx + w * 0.078f, y - h * 0.015f)
            }
            drawPath(path, dark, style = Stroke(width = w * 0.021f, cap = StrokeCap.Round))
        }
        MouthStyle.OH -> {
            drawOval(dark, topLeft = Offset(cx - w * 0.032f, y - h * 0.015f), size = Size(w * 0.064f, h * 0.056f))
        }
        MouthStyle.COOL -> {
            drawLine(dark, Offset(cx - w * 0.06f, y + h * 0.01f), Offset(cx + w * 0.06f, y + h * 0.01f), strokeWidth = w * 0.021f, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawAccessory(accessory: AccessoryStyle, cx: Float, w: Float, h: Float) {
    val eyeY = h * 0.435f
    when (accessory) {
        AccessoryStyle.NONE -> Unit
        AccessoryStyle.ROUND_GLASSES -> {
            val rim = Color(0xFF1A1D24)
            drawCircle(Color.White.copy(alpha = 0.14f), w * 0.068f, Offset(cx - w * 0.095f, eyeY))
            drawCircle(Color.White.copy(alpha = 0.14f), w * 0.068f, Offset(cx + w * 0.095f, eyeY))
            drawCircle(rim, w * 0.068f, Offset(cx - w * 0.095f, eyeY), style = Stroke(w * 0.019f))
            drawCircle(rim, w * 0.068f, Offset(cx + w * 0.095f, eyeY), style = Stroke(w * 0.019f))
            drawLine(rim, Offset(cx - w * 0.027f, eyeY), Offset(cx + w * 0.027f, eyeY), strokeWidth = w * 0.018f)
        }
        AccessoryStyle.SHADES -> {
            drawRoundRect(
                color = Color(0xFF111218),
                topLeft = Offset(cx - w * 0.185f, eyeY - h * 0.036f),
                size = Size(w * 0.155f, h * 0.075f),
                cornerRadius = CornerRadius(w * 0.03f)
            )
            drawRoundRect(
                color = Color(0xFF111218),
                topLeft = Offset(cx + w * 0.03f, eyeY - h * 0.036f),
                size = Size(w * 0.155f, h * 0.075f),
                cornerRadius = CornerRadius(w * 0.03f)
            )
            drawLine(Color(0xFF111218), Offset(cx - w * 0.03f, eyeY - h * 0.015f), Offset(cx + w * 0.03f, eyeY - h * 0.015f), strokeWidth = w * 0.022f)
            // Shine
            drawLine(Color.White.copy(alpha = 0.35f), Offset(cx - w * 0.15f, eyeY - h * 0.02f), Offset(cx - w * 0.10f, eyeY + h * 0.02f), strokeWidth = w * 0.016f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.35f), Offset(cx + w * 0.065f, eyeY - h * 0.02f), Offset(cx + w * 0.115f, eyeY + h * 0.02f), strokeWidth = w * 0.016f, cap = StrokeCap.Round)
        }
        AccessoryStyle.VISOR -> {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xCC00D4FF), Color(0xCC7B61FF))),
                topLeft = Offset(cx - w * 0.20f, eyeY - h * 0.042f),
                size = Size(w * 0.40f, h * 0.082f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(cx - w * 0.20f, eyeY - h * 0.042f),
                size = Size(w * 0.40f, h * 0.082f),
                cornerRadius = CornerRadius(w * 0.04f),
                style = Stroke(w * 0.012f)
            )
        }
        AccessoryStyle.HEADPHONES -> {
            drawArc(
                color = Color(0xFF1D202A),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.265f, h * 0.17f),
                size = Size(w * 0.53f, h * 0.56f),
                style = Stroke(w * 0.042f, cap = StrokeCap.Round)
            )
            drawRoundRect(
                color = CyberBlue,
                topLeft = Offset(cx - w * 0.295f, h * 0.40f),
                size = Size(w * 0.075f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.035f)
            )
            drawRoundRect(
                color = CyberBlue,
                topLeft = Offset(cx + w * 0.22f, h * 0.40f),
                size = Size(w * 0.075f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.035f)
            )
        }
        AccessoryStyle.BEANIE -> {
            val beanie = Path().apply {
                moveTo(cx - w * 0.245f, h * 0.30f)
                cubicTo(cx - w * 0.23f, h * 0.10f, cx + w * 0.23f, h * 0.10f, cx + w * 0.245f, h * 0.30f)
                close()
            }
            drawPath(beanie, color = Color(0xFF1E202B))
            drawRoundRect(
                color = Color(0xFF2D3140),
                topLeft = Offset(cx - w * 0.255f, h * 0.275f),
                size = Size(w * 0.51f, h * 0.075f),
                cornerRadius = CornerRadius(w * 0.035f)
            )
            drawCircle(CyberBlue, radius = w * 0.022f, center = Offset(cx + w * 0.14f, h * 0.312f))
        }
    }
}
