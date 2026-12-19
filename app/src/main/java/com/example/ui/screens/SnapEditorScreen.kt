package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AvatarMood
import com.example.model.ChatThread
import com.example.model.DoodleStroke
import com.example.model.DrawPoint
import com.example.model.PlacedSticker
import com.example.model.SnapFilter
import com.example.model.SnapPayload
import com.example.model.UserProfile
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.AvatarMoodSticker
import com.example.ui.components.SnapMediaSurface
import com.example.ui.components.parseHexColor
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GlassBlack
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder
import java.util.UUID

private val DoodleColors = listOf("#00D4FF", "#FFFFFF", "#FF3E6C", "#FFC145", "#2BE38A", "#B56BFF")
private val TimerOptions = listOf(1, 3, 5, 10, 0) // 0 = infinity
private val QuickEmojis = listOf("🔥", "⚡", "😂", "💙", "🌙", "✨", "🎮", "📸")

@Composable
fun SnapEditorScreen(
    sourceResKey: String?,
    sourceUri: String?,
    currentUser: UserProfile,
    threads: List<ChatThread>,
    onDiscard: () -> Unit,
    onSendSnap: (SnapPayload, Set<String>, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(SnapFilter.NONE) }
    var drawingMode by remember { mutableStateOf(false) }
    var brushColor by remember { mutableStateOf("#00D4FF") }
    val strokes = remember { mutableStateListOf<DoodleStroke>() }
    var activeStrokePoints by remember { mutableStateOf<List<DrawPoint>>(emptyList()) }

    var caption by remember { mutableStateOf("") }
    var captionY by remember { mutableFloatStateOf(0.55f) }
    var showCaptionInput by remember { mutableStateOf(false) }

    val stickers = remember { mutableStateListOf<PlacedSticker>() }
    var showStickerTray by remember { mutableStateOf(false) }

    var timerSeconds by remember { mutableIntStateOf(5) }
    var showSendToModal by remember { mutableStateOf(false) }

    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .onSizeChanged { canvasSize = it }
    ) {
        // Live filtered image
        SnapMediaSurface(
            sourceResKey = sourceResKey,
            sourceUri = sourceUri,
            filter = activeFilter,
            doodles = emptyList(),
            stickers = emptyList(),
            modifier = Modifier.fillMaxSize()
        )

        // Doodle layer + gesture detector when drawingMode is ON
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (drawingMode) {
                        Modifier.pointerInput(brushColor, canvasSize) {
                            detectDragGestures(
                                onDragStart = { pos ->
                                    val p = DrawPoint(
                                        (pos.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                        (pos.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    )
                                    activeStrokePoints = listOf(p)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val p = DrawPoint(
                                        (change.position.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                        (change.position.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    )
                                    activeStrokePoints = activeStrokePoints + p
                                },
                                onDragEnd = {
                                    if (activeStrokePoints.size > 1) {
                                        strokes.add(DoodleStroke(activeStrokePoints, brushColor, 10f))
                                    }
                                    activeStrokePoints = emptyList()
                                }
                            )
                        }
                    } else Modifier
                )
        ) {
            fun renderStroke(points: List<DrawPoint>, hex: String, width: Float) {
                if (points.size < 2) return
                val path = Path().apply {
                    moveTo(points.first().x * size.width, points.first().y * size.height)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x * size.width, points[i].y * size.height)
                    }
                }
                drawPath(
                    path = path,
                    color = parseHexColor(hex, CyberBlue),
                    style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            strokes.forEach { renderStroke(it.points, it.colorHex, it.strokeWidth) }
            if (activeStrokePoints.size > 1) {
                renderStroke(activeStrokePoints, brushColor, 10f)
            }
        }

        // Draggable placed stickers
        stickers.forEachIndexed { idx, stk ->
            Box(
                modifier = Modifier
                    .align(
                        BiasAlignment(
                            horizontalBias = (stk.xFraction * 2f - 1f).coerceIn(-0.9f, 0.9f),
                            verticalBias = (stk.yFraction * 2f - 1f).coerceIn(-0.9f, 0.9f)
                        )
                    )
                    .pointerInput(stk.id, canvasSize) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val current = stickers[idx]
                            val nx = (current.xFraction + dragAmount.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                            val ny = (current.yFraction + dragAmount.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0.10f, 0.85f)
                            stickers[idx] = current.copy(xFraction = nx, yFraction = ny)
                        }
                    }
            ) {
                if (stk.mood != null) {
                    AvatarMoodSticker(config = currentUser.avatar, mood = stk.mood, size = 84.dp)
                } else {
                    Text(stk.emoji, fontSize = 44.sp)
                }
            }
        }

        // Draggable Snapchat-style translucent black caption strip
        if (caption.isNotBlank() && !showCaptionInput) {
            Box(
                modifier = Modifier
                    .align(BiasAlignment(0f, (captionY * 2f - 1f).coerceIn(-0.8f, 0.8f)))
                    .fillMaxWidth()
                    .pointerInput(canvasSize) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            captionY = (captionY + dragAmount.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0.12f, 0.82f)
                        }
                    }
                    .clickable { showCaptionInput = true }
                    .background(Color(0xB8000000))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = caption,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Caption Input Overlay
        if (showCaptionInput) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { showCaptionInput = false },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xDE000000))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = caption,
                        onValueChange = { caption = it.take(120) },
                        textStyle = TextStyle(color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center),
                        cursorBrush = SolidColor(CyberBlue),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("snap_caption_input")
                    )
                    IconButton(onClick = { showCaptionInput = false }) {
                        Icon(Icons.Rounded.Check, contentDescription = "Done caption", tint = CyberBlue)
                    }
                }
            }
        }

        // Top Bar Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            IconButton(
                onClick = onDiscard,
                modifier = Modifier
                    .testTag("editor_discard_button")
                    .clip(CircleShape)
                    .background(GlassBlack)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Discard", tint = InkPrimary)
            }

            // Right editing tool column
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                IconButton(
                    onClick = { showCaptionInput = true; drawingMode = false; showStickerTray = false },
                    modifier = Modifier
                        .testTag("editor_text_button")
                        .clip(CircleShape)
                        .background(if (showCaptionInput) CyberBlue else GlassBlack)
                ) {
                    Icon(
                        Icons.Rounded.TextFields,
                        contentDescription = "Add caption",
                        tint = if (showCaptionInput) MatteBlack else InkPrimary
                    )
                }
                IconButton(
                    onClick = { drawingMode = !drawingMode; showStickerTray = false },
                    modifier = Modifier
                        .testTag("editor_draw_button")
                        .clip(CircleShape)
                        .background(if (drawingMode) CyberBlue else GlassBlack)
                ) {
                    Icon(
                        Icons.Rounded.Brush,
                        contentDescription = "Doodle draw",
                        tint = if (drawingMode) MatteBlack else InkPrimary
                    )
                }
                IconButton(
                    onClick = { showStickerTray = !showStickerTray; drawingMode = false },
                    modifier = Modifier
                        .testTag("editor_sticker_button")
                        .clip(CircleShape)
                        .background(if (showStickerTray) CyberBlue else GlassBlack)
                ) {
                    Icon(
                        Icons.Rounded.EmojiEmotions,
                        contentDescription = "Stickers",
                        tint = if (showStickerTray) MatteBlack else InkPrimary
                    )
                }
                IconButton(
                    onClick = {
                        val idx = TimerOptions.indexOf(timerSeconds)
                        timerSeconds = TimerOptions[(idx + 1) % TimerOptions.size]
                    },
                    modifier = Modifier
                        .testTag("editor_timer_button")
                        .clip(RoundedCornerShape(999.dp))
                        .background(GlassBlack)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = "Timer", tint = CyberBlue, modifier = Modifier.size(16.dp))
                        Text(
                            if (timerSeconds == 0) "∞" else "${timerSeconds}s",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberBlue
                        )
                    }
                }
            }
        }

        // Drawing color bar + undo/clear
        AnimatedVisibility(
            visible = drawingMode,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp, top = 120.dp)
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(GlassBlack)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DoodleColors.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                            .border(if (brushColor == hex) 2.5.dp else 1.dp, Color.White, CircleShape)
                            .clickable { brushColor = hex }
                    )
                }
                IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo stroke", tint = InkPrimary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { strokes.clear() }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear doodle", tint = InkSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Sticker tray
        AnimatedVisibility(
            visible = showStickerTray,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 140.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(GlassBlack)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(QuickEmojis) { em ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElevatedCard)
                                .clickable {
                                    stickers.add(PlacedSticker(id = UUID.randomUUID().toString(), emoji = em))
                                    showStickerTray = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(em, fontSize = 26.sp)
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AvatarMood.entries) { mood ->
                        Box(
                            modifier = Modifier
                                .clickable {
                                    stickers.add(PlacedSticker(id = UUID.randomUUID().toString(), mood = mood, yFraction = 0.36f))
                                    showStickerTray = false
                                }
                        ) {
                            AvatarMoodSticker(config = currentUser.avatar, mood = mood, size = 68.dp)
                        }
                    }
                }
            }
        }

        // Bottom Filter Strip + Send Button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0x990B0B0D))
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SnapFilter.entries) { filter ->
                    val selected = filter == activeFilter
                    Box(
                        modifier = Modifier
                            .testTag("filter_chip_${filter.name.lowercase()}")
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) CyberBlue else GlassBlack)
                            .border(1.dp, if (selected) CyberBlue else SubtleBorder, RoundedCornerShape(999.dp))
                            .clickable { activeFilter = filter }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            filter.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MatteBlack else InkPrimary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (timerSeconds == 0) "Timer: ∞" else "Timer: ${timerSeconds}s",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
                Button(
                    onClick = { showSendToModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("editor_send_to_button")
                ) {
                    Text("Send To", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            }
        }
    }

    if (showSendToModal) {
        SendToModal(
            currentUser = currentUser,
            threads = threads,
            onDismiss = { showSendToModal = false },
            onConfirmSend = { selectedThreads, postToStory ->
                showSendToModal = false
                val payload = SnapPayload(
                    id = "draft_${UUID.randomUUID().toString().take(8)}",
                    sourceResKey = sourceResKey,
                    sourceUri = sourceUri,
                    filter = activeFilter,
                    caption = caption,
                    captionYFraction = captionY,
                    doodles = strokes.toList(),
                    stickers = stickers.toList(),
                    timerSeconds = timerSeconds
                )
                onSendSnap(payload, selectedThreads, postToStory)
            }
        )
    }
}

@Composable
private fun SendToModal(
    currentUser: UserProfile,
    threads: List<ChatThread>,
    onDismiss: () -> Unit,
    onConfirmSend: (Set<String>, Boolean) -> Unit
) {
    var postToStory by remember { mutableStateOf(false) }
    var selectedThreads by remember { mutableStateOf<Set<String>>(emptySet()) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CharcoalSurface)
                .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Send To", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkSecondary)
                }
            }

            Spacer(Modifier.height(8.dp))

            // My Story toggle
            Row(
                modifier = Modifier
                    .testTag("sendto_my_story")
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (postToStory) CyberBlueContainer else ElevatedCard)
                    .border(1.dp, if (postToStory) CyberBlue else SubtleBorder, RoundedCornerShape(14.dp))
                    .clickable { postToStory = !postToStory }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarArtwork(config = currentUser.avatar, modifier = Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("My Story", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                    Text("Visible to friends for 24h", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
                Icon(
                    if (postToStory) Icons.Rounded.Check else Icons.Rounded.AutoStories,
                    contentDescription = null,
                    tint = if (postToStory) CyberBlue else InkSecondary
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("FRIENDS & GROUPS", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
            Spacer(Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(threads, key = { it.id }) { t ->
                    val checked = t.id in selectedThreads
                    Row(
                        modifier = Modifier
                            .testTag("sendto_thread_${t.id}")
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (checked) CyberBlueContainer.copy(alpha = 0.45f) else ElevatedCard)
                            .border(1.dp, if (checked) CyberBlue.copy(alpha = 0.6f) else SubtleBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                selectedThreads = if (checked) selectedThreads - t.id else selectedThreads + t.id
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(MatteBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (t.isGroup) t.groupEmoji else t.title.take(1).uppercase(), color = CyberBlue, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(if (t.isGroup) "Group • ${t.memberIds.size} members" else "Direct chat", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (checked) CyberBlue else MatteBlack)
                                .border(1.dp, if (checked) CyberBlue else SubtleBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (checked) Icon(Icons.Rounded.Check, contentDescription = null, tint = MatteBlack, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onConfirmSend(selectedThreads, postToStory) },
                enabled = postToStory || selectedThreads.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_send_snap_button")
            ) {
                val count = selectedThreads.size + (if (postToStory) 1 else 0)
                Text("Send Snap${if (count > 0) " ($count)" else ""}", fontWeight = FontWeight.Bold)
            }
        }
    }
}
