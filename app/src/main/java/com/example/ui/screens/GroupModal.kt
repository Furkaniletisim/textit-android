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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ChatThread
import com.example.model.UserProfile
import com.example.ui.components.AvatarArtwork
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder

private val GroupEmojis = listOf("👋", "🎉", "🔥", "🎮", "☕", "🎧", "✨", "📸")

@Composable
fun GroupModal(
    currentUserId: String,
    friends: List<UserProfile>,
    editingThread: ChatThread?,
    onDismiss: () -> Unit,
    onSave: (title: String, emoji: String, memberIds: Set<String>) -> Unit
) {
    var title by remember(editingThread) { mutableStateOf(editingThread?.title ?: "") }
    var emoji by remember(editingThread) { mutableStateOf(editingThread?.groupEmoji ?: "👋") }
    var selectedIds by remember(editingThread) {
        mutableStateOf(
            editingThread?.memberIds?.filter { it != currentUserId }?.toSet() ?: emptySet()
        )
    }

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
                Text(
                    text = if (editingThread == null) "New Group Chat" else "Manage Group",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkSecondary)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Name input
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MatteBlack)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (title.isEmpty()) {
                    Text("Group name (e.g. Weekend Squad)", color = InkTertiary, style = MaterialTheme.typography.bodyMedium)
                }
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    textStyle = TextStyle(color = InkPrimary, fontSize = 15.sp),
                    cursorBrush = SolidColor(CyberBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("group_name_input")
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("GROUP ICON", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
            Spacer(Modifier.height(6.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GroupEmojis) { e ->
                    val selected = emoji == e
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) CyberBlueContainer else ElevatedCard)
                            .border(1.5.dp, if (selected) CyberBlue else SubtleBorder, RoundedCornerShape(12.dp))
                            .clickable { emoji = e },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(e, fontSize = 20.sp)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("SELECT MEMBERS (${selectedIds.size})", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
            Spacer(Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (friends.isEmpty()) {
                    item {
                        Text(
                            "Add a friend first to start a group chat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                items(friends, key = { it.id }) { friend ->
                    val picked = friend.id in selectedIds
                    Row(
                        modifier = Modifier
                            .testTag("group_member_${friend.id}")
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (picked) CyberBlueContainer.copy(alpha = 0.4f) else ElevatedCard)
                            .border(1.dp, if (picked) CyberBlue.copy(alpha = 0.6f) else SubtleBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                selectedIds = if (picked) selectedIds - friend.id else selectedIds + friend.id
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarArtwork(config = friend.avatar, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(friend.name, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(friend.username, style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (picked) CyberBlue else MatteBlack)
                                .border(1.dp, if (picked) CyberBlue else SubtleBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (picked) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = MatteBlack, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = { onSave(title, emoji, selectedIds) },
                enabled = title.isNotBlank() && selectedIds.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_group_button")
            ) {
                Text(
                    text = if (editingThread == null) "Create Group" else "Save Changes",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
