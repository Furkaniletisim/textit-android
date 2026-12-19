package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AvatarConfig
import com.example.model.ChatMessage
import com.example.model.formatRelativeTime
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.SnapMediaSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.GlassBlack
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MatteBlack
import kotlinx.coroutines.delay

@Composable
fun SnapViewerOverlay(
    message: ChatMessage,
    senderAvatar: AvatarConfig,
    isReplay: Boolean,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val snap = message.snap ?: return
    val totalSeconds = snap.timerSeconds
    var progress by remember(message.id, isReplay) { mutableFloatStateOf(1f) }
    var remainingSec by remember(message.id, isReplay) { mutableIntStateOf(totalSeconds) }

    LaunchedEffect(message.id, isReplay) {
        if (totalSeconds > 0) {
            val totalMs = totalSeconds * 1000L
            val stepMs = 50L
            var elapsed = 0L
            while (elapsed < totalMs) {
                delay(stepMs)
                elapsed += stepMs
                progress = (1f - elapsed.toFloat() / totalMs).coerceIn(0f, 1f)
                remainingSec = ((totalMs - elapsed) / 1000L + 1L).toInt().coerceIn(0, totalSeconds)
            }
            onClose()
        }
    }

    Box(
        modifier = Modifier
            .testTag("snap_viewer_overlay")
            .fillMaxSize()
            .background(MatteBlack)
            .clickable(onClick = onClose)
    ) {
        SnapMediaSurface(
            sourceResKey = snap.sourceResKey,
            sourceUri = snap.sourceUri,
            filter = snap.filter,
            doodles = snap.doodles,
            stickers = snap.stickers,
            ownerAvatar = senderAvatar,
            modifier = Modifier.fillMaxSize()
        )

        if (snap.caption.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(BiasAlignment(0f, (snap.captionYFraction * 2f - 1f).coerceIn(-0.8f, 0.8f)))
                    .fillMaxWidth()
                    .background(Color(0xB8000000))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(snap.caption, color = Color.White, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            }
        }

        // Top HUD with Circular Countdown Timer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GlassBlack)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                AvatarArtwork(config = senderAvatar, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isReplay) "${message.senderName} • Replay" else message.senderName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(formatRelativeTime(message.timestamp), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Circular SVG-style Countdown Timer
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.25f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = CyberBlue,
                            startAngle = -90f,
                            sweepAngle = if (totalSeconds == 0) 360f else 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = if (totalSeconds == 0) "∞" else "$remainingSec",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .testTag("snap_viewer_close")
                        .clip(CircleShape)
                        .background(GlassBlack)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close snap", tint = InkPrimary)
                }
            }
        }

        Text(
            text = "Tap anywhere to close",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}
