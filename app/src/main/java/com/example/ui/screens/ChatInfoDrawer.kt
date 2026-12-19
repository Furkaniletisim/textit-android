package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.MessageType
import com.example.model.UserProfile
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.SnapMediaSurface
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
import com.example.ui.theme.StreakFire
import com.example.ui.theme.SubtleBorder

@Composable
fun ChatInfoDrawer(
    thread: ChatThread,
    messages: List<ChatMessage>,
    users: List<UserProfile>,
    currentUser: UserProfile,
    streakCount: Int,
    streakExpiringSoon: Boolean,
    onClose: () -> Unit,
    onManageGroup: (String) -> Unit,
    onViewProfile: (String) -> Unit,
    onOpenSnap: (ChatMessage, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val allUsers = users.associateBy { it.id }
    val friend = if (!thread.isGroup) {
        val fid = thread.memberIds.firstOrNull { it != currentUser.id }
        allUsers[fid]
    } else null

    val savedMessages = messages.filter { it.isSaved && it.type == MessageType.TEXT }
    val sharedSnaps = messages.filter { it.type == MessageType.SNAP && it.snap != null }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(DeepObsidian)
            .border(0.5.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (thread.isGroup) "Group Info" else "Profile & Chat",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_info_drawer")) {
                Icon(Icons.Rounded.Close, contentDescription = "Close drawer", tint = InkSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CharcoalSurface)
                        .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (thread.isGroup) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(ElevatedCard)
                                .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(thread.groupEmoji, fontSize = 30.sp)
                        }
                    } else if (friend != null) {
                        AvatarArtwork(
                            config = friend.avatar,
                            modifier = Modifier
                                .size(78.dp)
                                .border(2.dp, CyberBlue.copy(alpha = 0.5f), CircleShape)
                                .clickable { onViewProfile(friend.id) }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(if (thread.isGroup) thread.title else (friend?.name ?: thread.title), style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                    if (friend != null) {
                        Text(friend.username, style = MaterialTheme.typography.labelMedium, color = CyberBlue)
                        if (friend.bio.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(friend.bio, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (streakCount > 0) StreakBadge(streakCount, streakExpiringSoon)
                            Text("Score ${"%,d".format(friend.snapScore)}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    } else {
                        Text("${thread.memberIds.size} members", style = MaterialTheme.typography.labelMedium, color = CyberBlue)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onManageGroup(thread.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlueContainer, contentColor = CyberBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("manage_group_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Manage Group")
                        }
                    }
                }
            }

            if (friend != null && streakCount > 0) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StreakFire.copy(alpha = 0.12f))
                            .border(1.dp, StreakFire.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = StreakFire, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("$streakCount-Day Streak", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                            Text(
                                if (streakExpiringSoon) "Send a snap today to keep it going" else "Keep snapping together daily",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            if (thread.isGroup) {
                item {
                    Text("Members", style = MaterialTheme.typography.labelMedium, color = InkTertiary)
                }
                items(thread.memberIds, key = { it }) { mid ->
                    val member = allUsers[mid] ?: return@items
                    val isAdmin = mid == thread.adminId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CharcoalSurface)
                            .clickable { onViewProfile(member.id) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarArtwork(config = member.avatar, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.name, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(member.username, style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        }
                        if (isAdmin) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(CyberBlueContainer, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin", tint = CyberBlue, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("Admin", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                            }
                        }
                    }
                }
            }

            item {
                Text("Shared snaps (${sharedSnaps.size})", style = MaterialTheme.typography.labelMedium, color = InkTertiary)
                Spacer(Modifier.height(8.dp))
                if (sharedSnaps.isEmpty()) {
                    Text("No snaps shared yet", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        sharedSnaps.take(3).forEach { sm ->
                            val s = sm.snap ?: return@forEach
                            val opened = currentUser.id in s.openedByIds
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.75f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp))
                                    .clickable { onOpenSnap(sm, opened) }
                            ) {
                                SnapMediaSurface(
                                    sourceResKey = s.sourceResKey,
                                    sourceUri = s.sourceUri,
                                    filter = s.filter,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(MatteBlack.copy(alpha = 0.65f))
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        if (opened) "Opened" else "New",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (opened) InkSecondary else CyberBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Saved in chat (${savedMessages.size})", style = MaterialTheme.typography.labelMedium, color = InkTertiary)
                Spacer(Modifier.height(8.dp))
                if (savedMessages.isEmpty()) {
                    Text("Tap a message and save it to keep it here.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        savedMessages.forEach { sm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyberBlueContainer.copy(alpha = 0.4f))
                                    .border(1.dp, CyberBlue.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(sm.senderName, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CyberBlue)
                                    Text(sm.text, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
