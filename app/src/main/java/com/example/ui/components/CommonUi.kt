package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AvatarConfig
import com.example.model.DoodleStroke
import com.example.model.PlacedSticker
import com.example.model.SnapFilter
import com.example.model.UserProfile
import com.example.model.snapResDrawable
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.SnapPurple
import com.example.ui.theme.StreakFire
import com.example.ui.theme.StreakFireContainer
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarningAmber

@Composable
fun StoryRingAvatar(
    avatar: AvatarConfig,
    size: Dp = 56.dp,
    hasUnviewedStory: Boolean = false,
    hasViewedStory: Boolean = false,
    isOnline: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ringBrush = when {
        hasUnviewedStory -> Brush.sweepGradient(listOf(CyberBlue, Color(0xFF00FFB2), SnapPurple, CyberBlue))
        hasViewedStory -> Brush.linearGradient(listOf(SubtleBorder, SubtleBorder))
        else -> null
    }

    Box(
        modifier = modifier
            .size(size)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (ringBrush != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(if (hasUnviewedStory) 2.5.dp else 1.5.dp, ringBrush, CircleShape)
                    .padding(3.5.dp)
            ) {
                AvatarArtwork(config = avatar, modifier = Modifier.fillMaxSize())
            }
        } else {
            AvatarArtwork(
                config = avatar,
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, SubtleBorder, CircleShape)
            )
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .size(13.dp)
                    .background(MatteBlack, CircleShape)
                    .padding(2.dp)
                    .background(OnlineEmerald, CircleShape)
            )
        }
    }
}

@Composable
fun StreakBadge(
    count: Int,
    expiringSoon: Boolean,
    modifier: Modifier = Modifier
) {
    if (count <= 0) return
    Row(
        modifier = modifier
            .background(
                if (expiringSoon) WarningAmber.copy(alpha = 0.16f) else StreakFireContainer,
                RoundedCornerShape(999.dp)
            )
            .border(
                1.dp,
                if (expiringSoon) WarningAmber.copy(alpha = 0.45f) else StreakFire.copy(alpha = 0.35f),
                RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (expiringSoon) {
            Icon(
                imageVector = Icons.Rounded.HourglassBottom,
                contentDescription = "Streak expiring soon",
                tint = WarningAmber,
                modifier = Modifier.size(12.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Active streak",
                tint = StreakFire,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (expiringSoon) WarningAmber else StreakFire
        )
    }
}

fun snapColorFilter(filter: SnapFilter): ColorFilter? {
    return when (filter) {
        SnapFilter.NONE -> null
        SnapFilter.BW -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        SnapFilter.CYBER -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.78f, 0f, 0.15f, 0f, -10f,
                    0.05f, 1.08f, 0.18f, 0f, 12f,
                    0.12f, 0.20f, 1.30f, 0f, 24f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        SnapFilter.MATTE -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.86f, 0.05f, 0.05f, 0f, 18f,
                    0.04f, 0.86f, 0.04f, 0f, 18f,
                    0.04f, 0.04f, 0.90f, 0f, 20f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        SnapFilter.WARM -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0.08f, 0f, 0f, 14f,
                    0.02f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 0.80f, 0f, -8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        SnapFilter.GLITCH -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.28f, -0.10f, 0.25f, 0f, 0f,
                    0f, 0.92f, 0.18f, 0f, 0f,
                    0.22f, 0.15f, 1.35f, 0f, 18f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }
}

@Composable
fun SnapMediaSurface(
    sourceResKey: String?,
    sourceUri: String?,
    filter: SnapFilter,
    modifier: Modifier = Modifier,
    doodles: List<DoodleStroke> = emptyList(),
    stickers: List<PlacedSticker> = emptyList(),
    ownerAvatar: AvatarConfig? = null
) {
    val colorFilter = snapColorFilter(filter)
    val resId = snapResDrawable(sourceResKey)

    Box(modifier = modifier.background(MatteBlack)) {
        when {
            !sourceUri.isNullOrBlank() -> {
                AsyncImage(
                    model = Uri.parse(sourceUri),
                    contentDescription = "Snap image",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            resId != null -> {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "Snap photo",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val gradient = when (sourceResKey) {
                    "gradient_sunset" -> listOf(Color(0xFF2E1437), Color(0xFFFF5E62), Color(0xFF1A1025))
                    "gradient_emerald" -> listOf(Color(0xFF0A2424), Color(0xFF00C9A7), Color(0xFF09141C))
                    else -> listOf(Color(0xFF071926), Color(0xFF006F96), Color(0xFF0B0B14))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(gradient))
                )
            }
        }

        // Glitch scanline overlay when GLITCH filter is active
        if (filter == SnapFilter.GLITCH) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 12.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawRect(
                        color = if ((y / step).toInt() % 2 == 0) CyberBlue.copy(alpha = 0.11f) else Color(0xFFFF3E6C).copy(alpha = 0.08f),
                        topLeft = Offset(0f, y),
                        size = Size(size.width, 3.dp.toPx())
                    )
                    y += step
                }
            }
        }

        // Doodle strokes
        if (doodles.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                doodles.forEach { stroke ->
                    if (stroke.points.size > 1) {
                        val path = Path().apply {
                            moveTo(stroke.points.first().x * size.width, stroke.points.first().y * size.height)
                            for (i in 1 until stroke.points.size) {
                                lineTo(stroke.points[i].x * size.width, stroke.points[i].y * size.height)
                            }
                        }
                        drawPath(
                            path = path,
                            color = parseHexColor(stroke.colorHex, CyberBlue),
                            style = Stroke(width = stroke.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        // Placed stickers
        stickers.forEach { sticker ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val alignmentBias = androidx.compose.ui.BiasAlignment(
                    horizontalBias = (sticker.xFraction * 2f - 1f).coerceIn(-0.9f, 0.9f),
                    verticalBias = (sticker.yFraction * 2f - 1f).coerceIn(-0.9f, 0.9f)
                )
                Box(modifier = Modifier.align(alignmentBias)) {
                    if (sticker.mood != null && ownerAvatar != null) {
                        AvatarMoodSticker(
                            config = ownerAvatar,
                            mood = sticker.mood,
                            size = (76f * sticker.scale).dp
                        )
                    } else if (sticker.emoji.isNotEmpty()) {
                        Text(
                            text = sticker.emoji,
                            fontSize = (38f * sticker.scale).sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Friendly shareable "Textit Code" profile card inspired by Snapcode.
 */
@Composable
fun TextitCodeCard(
    user: UserProfile,
    modifier: Modifier = Modifier
) {
    val seed = user.username.hashCode()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CharcoalSurface, RoundedCornerShape(24.dp))
            .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(164.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(CyberBlue)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            // Deterministic QR dots pattern
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = 9
                val cellW = size.width / cols
                val cellH = size.height / cols
                for (r in 0 until cols) {
                    for (c in 0 until cols) {
                        val isCenter = r in 2..6 && c in 2..6
                        if (!isCenter) {
                            val bit = ((seed ushr ((r * cols + c) % 30)) xor (r * 7 + c * 13)) and 1
                            if (bit == 1 || ((r == 0 || r == cols - 1) && (c == 0 || c == cols - 1))) {
                                drawCircle(
                                    color = MatteBlack.copy(alpha = 0.88f),
                                    radius = cellW * 0.28f,
                                    center = Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
                                )
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .background(MatteBlack, CircleShape)
                    .border(3.dp, MatteBlack, CircleShape)
                    .padding(3.dp)
            ) {
                AvatarArtwork(config = user.avatar, modifier = Modifier.fillMaxSize())
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = user.name,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = user.username,
            style = MaterialTheme.typography.labelMedium,
            color = CyberBlue
        )
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .background(MatteBlack.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                .border(1.dp, SubtleBorder, RoundedCornerShape(999.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Icon(
                Icons.Rounded.Bolt,
                contentDescription = "Snap score",
                tint = CyberBlue,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Score ${"%,d".format(user.snapScore)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
