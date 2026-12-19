package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.Square
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Square
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Friendship
import com.example.model.MessageType
import com.example.model.StoryItem
import com.example.model.UserProfile
import com.example.model.formatRelativeTime
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StreakBadge
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SnapCrimson
import com.example.ui.theme.SubtleBorder

@Composable
fun ChatListPane(
    currentUser: UserProfile,
    users: List<UserProfile>,
    friendships: List<Friendship>,
    threads: List<ChatThread>,
    messages: List<ChatMessage>,
    stories: List<StoryItem>,
    selectedThreadId: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onThreadClick: (String) -> Unit,
    onStoryClick: (String) -> Unit,
    onAddStoryClick: () -> Unit,
    onCreateGroupClick: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenFriends: () -> Unit,
    onQuickSnap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usersById = users.associateBy { it.id }
    val myThreads = threads.filter { currentUser.id in it.memberIds }
    val filteredThreads = if (searchQuery.isBlank()) myThreads else {
        myThreads.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.lastMessagePreview.contains(searchQuery, ignoreCase = true)
        }
    }

    val acceptedFriendIds = friendships
        .filter { it.status == "accepted" && (it.userA == currentUser.id || it.userB == currentUser.id) }
        .map { if (it.userA == currentUser.id) it.userB else it.userA }
        .toSet()

    val visibleStories = stories.filter { it.userId == currentUser.id || it.userId in acceptedFriendIds }
    val storyGroups = visibleStories.groupBy { it.userId }
    val myStories = storyGroups[currentUser.id].orEmpty()
    val friendStoryAuthors = storyGroups.keys.filter { it != currentUser.id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepObsidian)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .testTag("header_profile_button")
                    .size(48.dp)
                    .clickable(onClick = onOpenProfile),
                contentAlignment = Alignment.Center
            ) {
                AvatarArtwork(
                    config = currentUser.avatar,
                    modifier = Modifier
                        .size(38.dp)
                        .border(1.5.dp, CyberBlue.copy(alpha = 0.5f), CircleShape)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Chats",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onCreateGroupClick,
                modifier = Modifier
                    .testTag("create_group_button")
                    .clip(CircleShape)
                    .background(CharcoalSurface)
            ) {
                Icon(Icons.Rounded.GroupAdd, contentDescription = "New group chat", tint = CyberBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = onQuickSnap,
                modifier = Modifier
                    .testTag("quick_camera_button")
                    .clip(CircleShape)
                    .background(CharcoalSurface)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = "Take snap", tint = InkPrimary, modifier = Modifier.size(20.dp))
            }
        }

        // Search input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CharcoalSurface)
                .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = InkSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text("Search chats or groups...", style = MaterialTheme.typography.bodyMedium, color = InkTertiary)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = TextStyle(color = InkPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(CyberBlue),
                    modifier = Modifier.fillMaxWidth().testTag("chat_search_input")
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchChange("") }, modifier = Modifier.testTag("clear_search_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InkSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Stories strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .testTag("my_story_ring")
                        .width(64.dp)
                        .clickable {
                            if (myStories.isNotEmpty()) onStoryClick(currentUser.id) else onAddStoryClick()
                        }
                ) {
                    Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                        StoryRingAvatar(
                            avatar = currentUser.avatar,
                            size = 58.dp,
                            hasUnviewedStory = myStories.isNotEmpty(),
                            hasViewedStory = false
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 1.dp, y = 1.dp)
                                .size(22.dp)
                                .background(CyberBlue, CircleShape)
                                .border(2.dp, MatteBlack, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add story", tint = MatteBlack, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = if (myStories.isNotEmpty()) "Your Story" else "Add Story",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            items(friendStoryAuthors, key = { it }) { authorId ->
                val author = usersById[authorId] ?: return@items
                val authorStories = storyGroups[authorId].orEmpty()
                val hasUnviewed = authorStories.any { currentUser.id !in it.viewedByIds }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .testTag("story_ring_$authorId")
                        .width(64.dp)
                        .clickable { onStoryClick(authorId) }
                ) {
                    StoryRingAvatar(
                        avatar = author.avatar,
                        size = 58.dp,
                        hasUnviewedStory = hasUnviewed,
                        hasViewedStory = !hasUnviewed,
                        isOnline = author.isOnline
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = author.name.substringBefore(" "),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (hasUnviewed) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (hasUnviewed) InkPrimary else InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(SubtleBorder))

        // Chat & Group List (or friendly empty state)
        if (filteredThreads.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(CharcoalSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "No matching chats" else "No chats yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "Try a different name or group." else "Add a friend by their username or create a group chat to get started.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (searchQuery.isBlank()) {
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onOpenFriends,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("empty_chats_add_friend_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Find Friends", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp)
            ) {
                items(filteredThreads, key = { it.id }) { thread ->
                    val friend = if (!thread.isGroup) {
                        val fid = thread.memberIds.firstOrNull { it != currentUser.id }
                        usersById[fid]
                    } else null
                    val fs = friend?.let { f ->
                        friendships.firstOrNull { (it.userA == currentUser.id && it.userB == f.id) || (it.userA == f.id && it.userB == currentUser.id) }
                    }
                    val threadSnaps = messages.filter { it.threadId == thread.id && it.type == MessageType.SNAP && it.senderId != currentUser.id }
                    val hasUnopenedSnap = threadSnaps.any { it.snap != null && currentUser.id !in it.snap.openedByIds }
                    val lastSnapOpened = threadSnaps.isNotEmpty() && !hasUnopenedSnap
                    val unreadCount = thread.unreadByUser[currentUser.id] ?: 0
                    val isSelected = thread.id == selectedThreadId
                    val hasUnviewedStory = friend != null && storyGroups[friend.id]?.any { currentUser.id !in it.viewedByIds } == true

                    ChatThreadRow(
                        thread = thread,
                        displayTitle = if (thread.isGroup) thread.title else (friend?.name ?: thread.title),
                        friend = friend,
                        streakCount = fs?.streakCount ?: 0,
                        streakExpiringSoon = fs?.streakExpiringSoon ?: false,
                        unreadCount = unreadCount,
                        hasUnopenedSnap = hasUnopenedSnap,
                        lastSnapOpened = lastSnapOpened,
                        isSelected = isSelected,
                        hasUnviewedStory = hasUnviewedStory,
                        onClick = { onThreadClick(thread.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatThreadRow(
    thread: ChatThread,
    displayTitle: String,
    friend: UserProfile?,
    streakCount: Int,
    streakExpiringSoon: Boolean,
    unreadCount: Int,
    hasUnopenedSnap: Boolean,
    lastSnapOpened: Boolean,
    isSelected: Boolean,
    hasUnviewedStory: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag("thread_row_${thread.id}")
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) CyberBlueContainer.copy(alpha = 0.6f) else CharcoalSurface.copy(alpha = 0.65f))
            .border(
                width = 1.dp,
                color = if (isSelected) CyberBlue.copy(alpha = 0.45f) else SubtleBorder.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (thread.isGroup) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ElevatedCard)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(thread.groupEmoji, fontSize = 22.sp)
            }
        } else if (friend != null) {
            StoryRingAvatar(
                avatar = friend.avatar,
                size = 50.dp,
                hasUnviewedStory = hasUnviewedStory,
                isOnline = friend.isOnline
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (unreadCount > 0 || hasUnopenedSnap) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (thread.isGroup) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${thread.memberIds.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberBlue,
                        modifier = Modifier
                            .background(CyberBlueContainer, RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                if (streakCount > 0) {
                    Spacer(Modifier.width(6.dp))
                    StreakBadge(count = streakCount, expiringSoon = streakExpiringSoon)
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                when {
                    hasUnopenedSnap -> {
                        Icon(Icons.Rounded.Square, contentDescription = "New Snap", tint = SnapCrimson, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "New Snap • Tap to view",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SnapCrimson,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    lastSnapOpened -> {
                        Icon(Icons.Outlined.Square, contentDescription = "Opened snap", tint = InkTertiary, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = thread.lastMessagePreview,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    else -> {
                        Text(
                            text = thread.lastMessagePreview,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (unreadCount > 0) InkPrimary else InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatRelativeTime(thread.lastMessageTime),
                style = MaterialTheme.typography.labelSmall,
                color = if (hasUnopenedSnap || unreadCount > 0) CyberBlue else InkTertiary
            )
            if (unreadCount > 0) {
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .background(if (hasUnopenedSnap) SnapCrimson else CyberBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = unreadCount.coerceAtMost(9).toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = MatteBlack
                    )
                }
            }
        }
    }
}
