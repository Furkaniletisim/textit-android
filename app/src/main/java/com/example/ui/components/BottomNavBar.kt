package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppTab
import com.example.model.AvatarConfig
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassBlack
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.CHATS -> if (selected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
    AppTab.STORIES -> if (selected) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
    AppTab.CAMERA -> Icons.Rounded.CameraAlt
    AppTab.FRIENDS -> if (selected) Icons.Rounded.Groups else Icons.Outlined.Groups
    AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.PersonOutline
}

@Composable
fun TextitBottomNavBar(
    activeTab: AppTab,
    unreadChatsCount: Int,
    unviewedStoriesCount: Int,
    pendingFriendsCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val orderedTabs = listOf(AppTab.CHATS, AppTab.STORIES, AppTab.CAMERA, AppTab.FRIENDS, AppTab.PROFILE)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(GlassBlack)
            .border(width = 0.5.dp, color = SubtleBorder)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            orderedTabs.forEach { tab ->
                val selected = activeTab == tab
                if (tab == AppTab.CAMERA) {
                    Box(
                        modifier = Modifier
                            .testTag("nav_tab_camera")
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(CyberBlue)
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Camera",
                            tint = MatteBlack,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                } else {
                    val tint by animateColorAsState(
                        if (selected) CyberBlue else InkSecondary,
                        label = "navTint"
                    )
                    val badgeCount = when (tab) {
                        AppTab.CHATS -> unreadChatsCount
                        AppTab.STORIES -> unviewedStoriesCount
                        AppTab.FRIENDS -> pendingFriendsCount
                        else -> 0
                    }

                    Column(
                        modifier = Modifier
                            .testTag("nav_tab_${tab.name.lowercase()}")
                            .width(64.dp)
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = tabIcon(tab, selected),
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            if (badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 7.dp, y = (-4).dp)
                                        .size(16.dp)
                                        .background(CyberBlue, CircleShape)
                                        .border(1.5.dp, MatteBlack, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgeCount.coerceAtMost(9).toString(),
                                        color = MatteBlack,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TextitNavigationRail(
    activeTab: AppTab,
    currentUserAvatar: AvatarConfig,
    unreadChatsCount: Int,
    unviewedStoriesCount: Int,
    pendingFriendsCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(AppTab.CHATS, AppTab.CAMERA, AppTab.STORIES, AppTab.FRIENDS, AppTab.PROFILE)

    Column(
        modifier = modifier
            .width(72.dp)
            .fillMaxHeight()
            .background(DeepObsidian)
            .border(width = 0.5.dp, color = SubtleBorder)
            .statusBarsPadding()
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CyberBlueContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.ChatBubble, contentDescription = "Textit", tint = CyberBlue, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.height(10.dp))

        tabs.forEach { tab ->
            val selected = activeTab == tab
            val badgeCount = when (tab) {
                AppTab.CHATS -> unreadChatsCount
                AppTab.STORIES -> unviewedStoriesCount
                AppTab.FRIENDS -> pendingFriendsCount
                else -> 0
            }
            Box(
                modifier = Modifier
                    .testTag("rail_tab_${tab.name.lowercase()}")
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        when {
                            tab == AppTab.CAMERA -> CyberBlue
                            selected -> CyberBlueContainer
                            else -> androidx.compose.ui.graphics.Color.Transparent
                        }
                    )
                    .clickable { onSelectTab(tab) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                    tint = when {
                        tab == AppTab.CAMERA -> MatteBlack
                        selected -> CyberBlue
                        else -> InkSecondary
                    },
                    modifier = Modifier.size(23.dp)
                )
                if (badgeCount > 0 && tab != AppTab.CAMERA) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 6.dp)
                            .size(16.dp)
                            .background(CyberBlue, CircleShape)
                            .border(1.dp, MatteBlack, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            badgeCount.coerceAtMost(9).toString(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MatteBlack
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable { onSelectTab(AppTab.PROFILE) },
            contentAlignment = Alignment.Center
        ) {
            AvatarArtwork(
                config = currentUserAvatar,
                modifier = Modifier
                    .size(38.dp)
                    .border(1.5.dp, if (activeTab == AppTab.PROFILE) CyberBlue else CharcoalSurface, CircleShape)
            )
        }
    }
}
