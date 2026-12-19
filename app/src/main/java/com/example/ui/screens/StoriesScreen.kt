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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Friendship
import com.example.model.StoryItem
import com.example.model.UserProfile
import com.example.model.formatRelativeTime
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.SnapMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder

@Composable
fun StoriesScreen(
    currentUser: UserProfile,
    users: List<UserProfile>,
    friendships: List<Friendship>,
    stories: List<StoryItem>,
    onOpenStory: (String) -> Unit,
    onAddStory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usersById = users.associateBy { it.id }
    val acceptedIds = friendships
        .filter { it.status == "accepted" && (it.userA == currentUser.id || it.userB == currentUser.id) }
        .map { if (it.userA == currentUser.id) it.userB else it.userA }
        .toSet()

    val visibleStories = stories.filter { it.userId == currentUser.id || it.userId in acceptedIds }
    val grouped = visibleStories.groupBy { it.userId }
    val myStories = grouped[currentUser.id].orEmpty()
    val friendStories = grouped.entries.filter { it.key != currentUser.id }

    Column(
        modifier = modifier.fillMaxSize().background(DeepObsidian)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Stories", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Text("Moments from you and your friends", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Row(
                modifier = Modifier
                    .testTag("stories_add_button")
                    .clip(RoundedCornerShape(999.dp))
                    .background(CyberBlue)
                    .clickable(onClick = onAddStory)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Post story", tint = MatteBlack, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Post", style = MaterialTheme.typography.labelLarge, color = MatteBlack)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .testTag("my_story_card")
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CharcoalSurface)
                        .border(1.dp, if (myStories.isNotEmpty()) CyberBlue.copy(alpha = 0.55f) else SubtleBorder, RoundedCornerShape(20.dp))
                        .clickable {
                            if (myStories.isNotEmpty()) onOpenStory(currentUser.id) else onAddStory()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StoryRingAvatar(
                        avatar = currentUser.avatar,
                        size = 56.dp,
                        hasUnviewedStory = myStories.isNotEmpty(),
                        hasViewedStory = false
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (myStories.isNotEmpty()) "Your Story (${myStories.size})" else "Share to Your Story",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = if (myStories.isNotEmpty()) "Tap to view what you posted" else "Post a photo for friends to see for 24h",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Icon(
                        if (myStories.isNotEmpty()) Icons.Rounded.AutoAwesome else Icons.Rounded.Add,
                        contentDescription = null,
                        tint = CyberBlue
                    )
                }
            }

            if (friendStories.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CharcoalSurface)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No stories from friends yet", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "When your friends share moments, they'll show up right here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onAddStory,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Share a Story", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                items(friendStories, key = { it.key }) { (userId, userStories) ->
                    val author = usersById[userId] ?: return@items
                    val latest = userStories.first()
                    val hasUnviewed = userStories.any { currentUser.id !in it.viewedByIds }

                    Box(
                        modifier = Modifier
                            .testTag("story_card_$userId")
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(width = if (hasUnviewed) 2.dp else 1.dp, color = if (hasUnviewed) CyberBlue else SubtleBorder, shape = RoundedCornerShape(22.dp))
                            .clickable { onOpenStory(userId) }
                    ) {
                        SnapMediaSurface(
                            sourceResKey = latest.sourceResKey,
                            sourceUri = latest.sourceUri,
                            filter = latest.filter,
                            doodles = latest.doodles,
                            stickers = latest.stickers,
                            ownerAvatar = author.avatar,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color(0xE6101012)))
                        )
                        if (hasUnviewed) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .background(CyberBlue, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("New", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MatteBlack)
                            }
                        }
                        Row(
                            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarArtwork(
                                config = author.avatar,
                                modifier = Modifier.size(34.dp).border(1.5.dp, if (hasUnviewed) CyberBlue else Color.White.copy(alpha = 0.5f), CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(author.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatRelativeTime(latest.timestamp), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
