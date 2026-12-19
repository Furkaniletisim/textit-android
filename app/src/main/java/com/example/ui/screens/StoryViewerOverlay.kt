package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StoryItem
import com.example.model.UserProfile
import com.example.model.formatRelativeTime
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.SnapMediaSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.GlassBlack
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay

@Composable
fun StoryViewerOverlay(
    currentUserId: String,
    author: UserProfile,
    stories: List<StoryItem>,
    onMarkViewed: (String) -> Unit,
    onReply: (authorUserId: String, captionRef: String, replyText: String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    if (stories.isEmpty()) return

    var index by remember(author.id) { mutableIntStateOf(0) }
    var progress by remember(index) { mutableFloatStateOf(0f) }
    var replyText by remember { mutableStateOf("") }
    var isPaused by remember { mutableStateOf(false) }

    val current = stories.getOrNull(index) ?: return

    LaunchedEffect(current.id) {
        onMarkViewed(current.id)
    }

    LaunchedEffect(current.id, isPaused) {
        val durationMs = 5000L
        val step = 50L
        while (progress < 1f) {
            delay(step)
            if (!isPaused && replyText.isEmpty()) {
                progress = (progress + step.toFloat() / durationMs).coerceAtMost(1f)
            }
        }
        if (index < stories.lastIndex) {
            index++
            progress = 0f
        } else {
            onClose()
        }
    }

    Box(
        modifier = Modifier
            .testTag("story_viewer_overlay")
            .fillMaxSize()
            .background(MatteBlack)
            .imePadding()
    ) {
        SnapMediaSurface(
            sourceResKey = current.sourceResKey,
            sourceUri = current.sourceUri,
            filter = current.filter,
            doodles = current.doodles,
            stickers = current.stickers,
            ownerAvatar = author.avatar,
            modifier = Modifier.fillMaxSize()
        )

        // Tap Left / Right navigation zones
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(index) {
                        detectTapGestures(
                            onLongPress = { isPaused = true },
                            onPress = {
                                tryAwaitRelease()
                                isPaused = false
                            },
                            onTap = {
                                if (index > 0) {
                                    index--
                                    progress = 0f
                                } else {
                                    progress = 0f
                                }
                            }
                        )
                    }
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(index) {
                        detectTapGestures(
                            onLongPress = { isPaused = true },
                            onPress = {
                                tryAwaitRelease()
                                isPaused = false
                            },
                            onTap = {
                                if (index < stories.lastIndex) {
                                    index++
                                    progress = 0f
                                } else {
                                    onClose()
                                }
                            }
                        )
                    }
            )
        }

        // Caption
        if (current.caption.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 110.dp)
                    .fillMaxWidth()
                    .background(Color(0xA6000000))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(current.caption, color = Color.White, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            }
        }

        // Top Progress Bars + Author Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xB80B0B0D), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                stories.forEachIndexed { i, _ ->
                    val segProgress = when {
                        i < index -> 1f
                        i == index -> progress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.28f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(segProgress)
                                .background(CyberBlue)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarArtwork(
                        config = author.avatar,
                        modifier = Modifier
                            .size(36.dp)
                            .border(1.5.dp, CyberBlue, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            if (current.userId == currentUserId) "My Story" else author.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(formatRelativeTime(current.timestamp), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .testTag("story_viewer_close")
                        .clip(CircleShape)
                        .background(GlassBlack)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close story", tint = InkPrimary)
                }
            }
        }

        // Story Reply bar (only for friends' stories)
        if (current.userId != currentUserId) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(GlassBlack)
                        .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (replyText.isEmpty()) {
                            Text("Reply to ${author.name.substringBefore(" ")}...", color = InkSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                        BasicTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = InkPrimary, fontSize = 15.sp),
                            cursorBrush = SolidColor(CyberBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            onReply(author.id, current.caption, replyText)
                            replyText = ""
                            onClose()
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CyberBlue)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = MatteBlack)
                }
            }
        }
    }
}
