package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Square
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Square
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AvatarConfig
import com.example.model.AvatarMood
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.MessageType
import com.example.model.UserProfile
import com.example.model.formatRelativeTime
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.AvatarMoodSticker
import com.example.ui.components.StreakBadge
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GlassBlack
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SnapCrimson
import com.example.ui.theme.SubtleBorder

private val QuickReactionEmojis = listOf("🔥", "😂", "💙", "✨", "👀")

@Composable
fun ChatRoomPane(
    thread: ChatThread,
    messages: List<ChatMessage>,
    users: List<UserProfile>,
    currentUser: UserProfile,
    streakCount: Int,
    streakExpiringSoon: Boolean,
    replyingTo: ChatMessage?,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleInfo: () -> Unit,
    onViewProfile: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendSticker: (AvatarMood) -> Unit,
    onToggleSave: (String) -> Unit,
    onSetReply: (ChatMessage?) -> Unit,
    onToggleReaction: (String, String) -> Unit,
    onOpenSnap: (ChatMessage, Boolean) -> Unit,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val usersById = users.associateBy { it.id }
    val friend = if (!thread.isGroup) {
        val fid = thread.memberIds.firstOrNull { it != currentUser.id }
        usersById[fid]
    } else null

    var draftText by remember { mutableStateOf("") }
    var showStickerDrawer by remember { mutableStateOf(false) }
    var expandedActionMsgId by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .imePadding()
    ) {
        // Header (tap friend avatar/name to open their full Profile)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassBlack)
                .border(0.5.dp, SubtleBorder)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        if (friend != null) onViewProfile(friend.id) else onToggleInfo()
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (thread.isGroup) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(ElevatedCard)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(thread.groupEmoji, fontSize = 18.sp)
                    }
                } else if (friend != null) {
                    AvatarArtwork(
                        config = friend.avatar,
                        modifier = Modifier.size(40.dp).border(1.dp, SubtleBorder, CircleShape)
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (thread.isGroup) thread.title else (friend?.name ?: thread.title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (streakCount > 0) {
                            Spacer(Modifier.width(6.dp))
                            StreakBadge(count = streakCount, expiringSoon = streakExpiringSoon)
                        }
                    }
                    Text(
                        text = when {
                            thread.isGroup -> "${thread.memberIds.size} members"
                            friend != null -> "${friend.username} • Tap for profile"
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }

            IconButton(onClick = onToggleInfo, modifier = Modifier.testTag("chat_info_button")) {
                Icon(Icons.Rounded.Info, contentDescription = "Chat info", tint = InkSecondary)
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Say hi to start the conversation!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkTertiary
                        )
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                if (msg.type == MessageType.SYSTEM) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary,
                            modifier = Modifier
                                .background(CharcoalSurface, RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    val isMine = msg.senderId == currentUser.id
                    val senderProfile = if (isMine) currentUser else usersById[msg.senderId]
                    val isActionsOpen = expandedActionMsgId == msg.id

                    MessageRow(
                        message = msg,
                        currentUserId = currentUser.id,
                        isMine = isMine,
                        isGroup = thread.isGroup,
                        senderAvatar = senderProfile?.avatar ?: currentUser.avatar,
                        actionsOpen = isActionsOpen,
                        onTapMessage = {
                            if (msg.type == MessageType.SNAP) {
                                onOpenSnap(msg, false)
                            } else {
                                expandedActionMsgId = if (isActionsOpen) null else msg.id
                            }
                        },
                        onToggleSave = { onToggleSave(msg.id) },
                        onReply = {
                            onSetReply(msg)
                            expandedActionMsgId = null
                        },
                        onReact = { emoji ->
                            onToggleReaction(msg.id, emoji)
                            expandedActionMsgId = null
                        },
                        onReplaySnap = { onOpenSnap(msg, true) }
                    )
                }
            }
        }

        // Reply bar
        AnimatedVisibility(visible = replyingTo != null) {
            if (replyingTo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CharcoalSurface)
                        .border(0.5.dp, SubtleBorder)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(3.dp).height(28.dp).background(CyberBlue, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Replying to ${replyingTo.senderName}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CyberBlue)
                        Text(
                            replyingTo.text.ifBlank { if (replyingTo.type == MessageType.SNAP) "Snap" else "Sticker" },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onSetReply(null) }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancel reply", tint = InkSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Avatar Mood Sticker Drawer
        AnimatedVisibility(
            visible = showStickerDrawer,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CharcoalSurface)
                    .border(0.5.dp, SubtleBorder)
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Your Stickers", style = MaterialTheme.typography.labelLarge, color = CyberBlue)
                    Text("Tap to send", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(AvatarMood.entries) { mood ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .testTag("sticker_mood_${mood.name.lowercase()}")
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onSendSticker(mood)
                                    showStickerDrawer = false
                                }
                                .padding(4.dp)
                        ) {
                            AvatarMoodSticker(config = currentUser.avatar, mood = mood, size = 74.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(mood.label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    }
                }
            }
        }

        // Composer Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassBlack)
                .border(0.5.dp, SubtleBorder)
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenCamera,
                modifier = Modifier.testTag("chat_camera_button").clip(CircleShape).background(ElevatedCard)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = "Send snap", tint = CyberBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(6.dp))
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(23.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (draftText.isEmpty()) {
                        Text("Message...", color = InkTertiary, style = MaterialTheme.typography.bodyMedium)
                    }
                    BasicTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = InkPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(CyberBlue),
                        modifier = Modifier.fillMaxWidth().testTag("chat_message_input")
                    )
                }
                IconButton(onClick = { showStickerDrawer = !showStickerDrawer }, modifier = Modifier.testTag("sticker_drawer_button")) {
                    Icon(
                        Icons.Rounded.SentimentSatisfiedAlt,
                        contentDescription = "Stickers",
                        tint = if (showStickerDrawer) CyberBlue else InkSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = {
                    if (draftText.isNotBlank()) {
                        onSendMessage(draftText)
                        draftText = ""
                    }
                },
                modifier = Modifier
                    .testTag("send_message_button")
                    .clip(CircleShape)
                    .background(if (draftText.isNotBlank()) CyberBlue else ElevatedCard)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send",
                    tint = if (draftText.isNotBlank()) MatteBlack else InkTertiary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun MessageRow(
    message: ChatMessage,
    currentUserId: String,
    isMine: Boolean,
    isGroup: Boolean,
    senderAvatar: AvatarConfig,
    actionsOpen: Boolean,
    onTapMessage: () -> Unit,
    onToggleSave: () -> Unit,
    onReply: () -> Unit,
    onReact: (String) -> Unit,
    onReplaySnap: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        if (!isMine && isGroup) {
            Text(
                text = message.senderName,
                style = MaterialTheme.typography.labelSmall,
                color = CyberBlue,
                modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
            )
        }

        val accentColor = when {
            message.isSaved -> CyberBlue
            isMine -> CyberBlue.copy(alpha = 0.65f)
            else -> SnapCrimson.copy(alpha = 0.78f)
        }

        when (message.type) {
            MessageType.SNAP -> {
                val snap = message.snap
                val opened = snap != null && currentUserId in snap.openedByIds
                val replayAvailable = snap != null && currentUserId !in snap.replayedByIds
                Row(
                    modifier = Modifier
                        .testTag("snap_bubble_${message.id}")
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (opened) CharcoalSurface else SnapCrimson.copy(alpha = 0.14f))
                        .border(1.dp, if (opened) SubtleBorder else SnapCrimson.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onTapMessage)
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (opened) Icons.Outlined.Square else Icons.Rounded.Square,
                        contentDescription = if (opened) "Opened snap" else "Unopened snap",
                        tint = if (opened) InkTertiary else SnapCrimson,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = when {
                                opened && isMine -> "Sent Snap"
                                opened -> "Opened"
                                else -> "Tap to view Snap"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (opened) FontWeight.Medium else FontWeight.Bold),
                            color = if (opened) InkSecondary else SnapCrimson
                        )
                        Text(
                            text = "${if (snap?.timerSeconds == 0) "No limit" else "${snap?.timerSeconds ?: 5}s"} • ${formatRelativeTime(message.timestamp)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary
                        )
                    }
                    if (opened && replayAvailable) {
                        Spacer(Modifier.width(12.dp))
                        Row(
                            modifier = Modifier
                                .testTag("replay_snap_${message.id}")
                                .clip(RoundedCornerShape(999.dp))
                                .background(ElevatedCard)
                                .border(1.dp, CyberBlue.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                                .clickable(onClick = onReplaySnap)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Replay snap", tint = CyberBlue, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Replay", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                        }
                    }
                }
            }

            MessageType.STICKER -> {
                val mood = message.stickerMood ?: AvatarMood.WAVE
                Column(
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                    modifier = Modifier.clickable(onClick = onTapMessage)
                ) {
                    AvatarMoodSticker(config = senderAvatar, mood = mood, size = 100.dp)
                    Spacer(Modifier.height(2.dp))
                    Text(formatRelativeTime(message.timestamp), style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                }
            }

            else -> {
                Row(
                    modifier = Modifier
                        .testTag("chat_msg_${message.id}")
                        .widthIn(max = 310.dp)
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (message.isSaved) CyberBlueContainer.copy(alpha = 0.5f) else CharcoalSurface)
                        .border(0.7.dp, if (message.isSaved) CyberBlue.copy(alpha = 0.5f) else SubtleBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onTapMessage)
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (message.isSaved) 4.dp else 3.dp)
                            .fillMaxHeight()
                            .background(accentColor)
                    )
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                        if (!message.replyPreview.isNullOrBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MatteBlack.copy(alpha = 0.45f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(message.replySenderName ?: "Reply", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CyberBlue)
                                Text(message.replyPreview, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Text(message.text, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(formatRelativeTime(message.timestamp), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = InkTertiary)
                            if (message.isSaved) {
                                Text("Saved", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = CyberBlue)
                            }
                        }
                    }
                }
            }
        }

        if (message.reactions.isNotEmpty()) {
            Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                message.reactions.forEach { (emoji, count) ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(ElevatedCard)
                            .border(1.dp, CyberBlue.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                            .clickable { onReact(emoji) }
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(emoji, fontSize = 12.sp)
                        if (count > 1) {
                            Spacer(Modifier.width(2.dp))
                            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = InkPrimary)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = actionsOpen) {
            Row(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ElevatedCard)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(999.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickReactionEmojis.forEach { emoji ->
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).clickable { onReact(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 17.sp)
                    }
                }
                Box(modifier = Modifier.width(1.dp).height(18.dp).background(SubtleBorder))
                IconButton(onClick = onToggleSave, modifier = Modifier.testTag("action_save_${message.id}")) {
                    Icon(
                        if (message.isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save in chat",
                        tint = if (message.isSaved) CyberBlue else InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onReply, modifier = Modifier.testTag("action_reply_${message.id}")) {
                    Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = "Reply", tint = InkSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
