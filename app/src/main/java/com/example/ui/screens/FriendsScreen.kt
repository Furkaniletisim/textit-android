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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatThread
import com.example.model.Friendship
import com.example.model.UserProfile
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.StreakBadge
import com.example.ui.components.TextitCodeCard
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder

@Composable
fun FriendsScreen(
    currentUser: UserProfile,
    users: List<UserProfile>,
    friendships: List<Friendship>,
    threads: List<ChatThread>,
    onAcceptRequest: (String) -> Unit,
    onSendRequest: (String) -> Unit,
    onAddByUsername: (String) -> Unit,
    onStartChat: (String) -> Unit,
    onViewProfile: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onCreateGroup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }

    val others = users.filter { it.id != currentUser.id }
    val relMap = others.associate { u ->
        u.id to friendships.firstOrNull { (it.userA == currentUser.id && it.userB == u.id) || (it.userA == u.id && it.userB == currentUser.id) }
    }

    val incoming = others.filter {
        val f = relMap[it.id]
        f != null && f.status == "pending" && f.requestedBy != currentUser.id
    }
    val friends = others.filter {
        relMap[it.id]?.status == "accepted"
    }.filter {
        search.isBlank() || it.name.contains(search, true) || it.username.contains(search, true)
    }
    val discover = others.filter {
        val f = relMap[it.id]
        f == null || (f.status == "pending" && f.requestedBy == currentUser.id)
    }.filter {
        search.isBlank() || it.name.contains(search, true) || it.username.contains(search, true)
    }
    val groups = threads.filter { it.isGroup && currentUser.id in it.memberIds }

    Box(
        modifier = modifier.fillMaxSize().background(DeepObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Friends", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                        Text("Connect with accounts and groups", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    IconButton(
                        onClick = onCreateGroup,
                        modifier = Modifier.testTag("friends_new_group_button").clip(CircleShape).background(CyberBlueContainer)
                    ) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = "Create group", tint = CyberBlue)
                    }
                }
            }

            item { TextitCodeCard(user = currentUser) }

            // Add by @username
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CharcoalSurface)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (search.isEmpty()) {
                                Text("Find @username", style = MaterialTheme.typography.bodyMedium, color = InkTertiary)
                            }
                            BasicTextField(
                                value = search,
                                onValueChange = { search = it },
                                singleLine = true,
                                textStyle = TextStyle(color = InkPrimary, fontSize = 14.sp),
                                cursorBrush = SolidColor(CyberBlue),
                                modifier = Modifier.fillMaxWidth().testTag("friends_search_input")
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (search.isNotBlank()) {
                                onAddByUsername(search)
                                search = ""
                            }
                        },
                        enabled = search.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("add_username_button")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            }

            if (incoming.isNotEmpty()) {
                item { Text("Friend requests (${incoming.size})", style = MaterialTheme.typography.labelLarge, color = CyberBlue) }
                items(incoming, key = { it.id }) { req ->
                    Row(
                        modifier = Modifier
                            .testTag("request_card_${req.id}")
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CyberBlueContainer.copy(alpha = 0.45f))
                            .border(1.dp, CyberBlue.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .clickable { onViewProfile(req.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarArtwork(config = req.avatar, modifier = Modifier.size(46.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(req.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                            Text(req.username, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        Button(
                            onClick = { onAcceptRequest(req.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("accept_request_${req.id}")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Accept", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (groups.isNotEmpty()) {
                item { Text("Groups (${groups.size})", style = MaterialTheme.typography.labelLarge, color = InkSecondary) }
                items(groups, key = { it.id }) { grp ->
                    Row(
                        modifier = Modifier
                            .testTag("friends_group_${grp.id}")
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CharcoalSurface)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
                            .clickable { onOpenThread(grp.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(ElevatedCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(grp.groupEmoji, fontSize = 20.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(grp.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                            Text("${grp.memberIds.size} members", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        Icon(Icons.Rounded.ChatBubble, contentDescription = "Open group", tint = CyberBlue, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (friends.isNotEmpty()) {
                item { Text("Your friends (${friends.size})", style = MaterialTheme.typography.labelLarge, color = InkSecondary) }
                items(friends, key = { it.id }) { friend ->
                    val fs = relMap[friend.id]
                    Row(
                        modifier = Modifier
                            .testTag("friend_row_${friend.id}")
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CharcoalSurface)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
                            .clickable { onViewProfile(friend.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarArtwork(config = friend.avatar, modifier = Modifier.size(46.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(friend.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                                StreakBadge(fs?.streakCount ?: 0, fs?.streakExpiringSoon ?: false)
                            }
                            Text(friend.username, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        IconButton(
                            onClick = { onStartChat(friend.id) },
                            modifier = Modifier.clip(CircleShape).background(ElevatedCard)
                        ) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = "Chat", tint = CyberBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (discover.isNotEmpty()) {
                item { Text("People on Textit", style = MaterialTheme.typography.labelLarge, color = InkSecondary) }
                items(discover, key = { it.id }) { user ->
                    val pendingOut = relMap[user.id]?.status == "pending"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CharcoalSurface)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
                            .clickable { onViewProfile(user.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarArtwork(config = user.avatar, modifier = Modifier.size(46.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                            Text(user.username, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        Button(
                            onClick = { if (!pendingOut) onSendRequest(user.id) },
                            enabled = !pendingOut,
                            colors = ButtonDefaults.buttonColors(containerColor = ElevatedCard, contentColor = CyberBlue),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("quick_add_${user.id}")
                        ) {
                            Text(if (pendingOut) "Sent" else "Add", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (others.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(CharcoalSurface)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No other accounts yet", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Create a second account from Profile → Log out or add another account to add friends, send snaps, and chat between accounts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
