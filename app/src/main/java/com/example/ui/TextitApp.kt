package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTab
import com.example.model.MessageType
import com.example.ui.components.TextitBottomNavBar
import com.example.ui.components.TextitNavigationRail
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AvatarBuilderScreen
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.ChatInfoDrawer
import com.example.ui.screens.ChatListPane
import com.example.ui.screens.ChatRoomPane
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GroupModal
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SnapEditorScreen
import com.example.ui.screens.SnapViewerOverlay
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.StoryViewerOverlay
import com.example.ui.screens.UserProfileModal
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder
import com.example.viewmodel.TextitViewModel

@Composable
fun TextitApp(viewModel: TextitViewModel) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val data = ui.data

    if (ui.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize().background(MatteBlack),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CyberBlue)
        }
        return
    }

    val currentUser = ui.currentUser
    if (currentUser == null) {
        AuthScreen(
            existingUsers = data.users,
            errorMessage = ui.authError,
            onClearError = viewModel::clearAuthError,
            onSignUp = viewModel::signUp,
            onSignIn = viewModel::signIn,
            onQuickSwitch = viewModel::switchAccount
        )
        return
    }

    val myThreads = data.threads.filter { currentUser.id in it.memberIds }
    val activeThread = myThreads.find { it.id == ui.selectedThreadId } ?: myThreads.firstOrNull()
    val activeMessages = if (activeThread != null) {
        data.messages.filter { it.threadId == activeThread.id }
    } else emptyList()

    val activeFriendship = if (activeThread != null && !activeThread.isGroup) {
        val otherId = activeThread.memberIds.firstOrNull { it != currentUser.id }
        otherId?.let { viewModel.friendshipBetween(currentUser.id, it, data.friendships) }
    } else null

    val acceptedFriendUsers = data.users.filter { u ->
        u.id != currentUser.id && viewModel.isFriends(currentUser.id, u.id, data.friendships)
    }
    val acceptedFriendIds = acceptedFriendUsers.map { it.id }.toSet()

    val unreadChatsCount = myThreads.count { t ->
        (t.unreadByUser[currentUser.id] ?: 0) > 0 ||
            data.messages.any { m ->
                m.threadId == t.id && m.type == MessageType.SNAP && m.senderId != currentUser.id &&
                    m.snap != null && currentUser.id !in m.snap.openedByIds
            }
    }
    val unviewedStoriesCount = data.stories
        .filter { it.userId in acceptedFriendIds && currentUser.id !in it.viewedByIds }
        .map { it.userId }
        .distinct()
        .size
    val pendingFriendsCount = data.friendships.count {
        it.status == "pending" && it.requestedBy != currentUser.id &&
            (it.userA == currentUser.id || it.userB == currentUser.id)
    }

    val myStoriesCount = data.stories.count { it.userId == currentUser.id }
    val mySavedCount = data.messages.count { m -> m.isSaved && myThreads.any { it.id == m.threadId } }
    val otherAccounts = data.users.filter { it.id != currentUser.id }

    var showMobileInfoSheet by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(MatteBlack)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                TextitNavigationRail(
                    activeTab = ui.activeTab,
                    currentUserAvatar = currentUser.avatar,
                    unreadChatsCount = unreadChatsCount,
                    unviewedStoriesCount = unviewedStoriesCount,
                    pendingFriendsCount = pendingFriendsCount,
                    onSelectTab = viewModel::selectTab
                )

                ChatListPane(
                    currentUser = currentUser,
                    users = data.users,
                    friendships = data.friendships,
                    threads = data.threads,
                    messages = data.messages,
                    stories = data.stories,
                    selectedThreadId = activeThread?.id,
                    searchQuery = ui.searchQuery,
                    onSearchChange = viewModel::updateSearch,
                    onThreadClick = { viewModel.openThread(it, openFullScreenOnMobile = false) },
                    onStoryClick = viewModel::openStoryForUser,
                    onAddStoryClick = { viewModel.selectTab(AppTab.CAMERA) },
                    onCreateGroupClick = viewModel::openCreateGroupModal,
                    onOpenProfile = { viewModel.selectTab(AppTab.PROFILE) },
                    onOpenFriends = { viewModel.selectTab(AppTab.FRIENDS) },
                    onQuickSnap = { viewModel.selectTab(AppTab.CAMERA) },
                    modifier = Modifier.width(330.dp).fillMaxHeight().statusBarsPadding()
                )

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight().background(MatteBlack).statusBarsPadding()
                ) {
                    if (ui.showAvatarEditor) {
                        AvatarBuilderScreen(
                            currentUser = currentUser,
                            onRandomize = viewModel::randomAvatarConfig,
                            onSave = viewModel::saveAvatar,
                            onBack = viewModel::closeAvatarEditor
                        )
                    } else {
                        when (ui.activeTab) {
                            AppTab.CHATS -> {
                                if (activeThread != null) {
                                    ChatRoomPane(
                                        thread = activeThread,
                                        messages = activeMessages,
                                        users = data.users,
                                        currentUser = currentUser,
                                        streakCount = activeFriendship?.streakCount ?: 0,
                                        streakExpiringSoon = activeFriendship?.streakExpiringSoon ?: false,
                                        replyingTo = ui.replyingTo,
                                        showBackButton = false,
                                        onBack = {},
                                        onToggleInfo = viewModel::toggleRightDrawer,
                                        onViewProfile = viewModel::openUserProfile,
                                        onSendMessage = { viewModel.sendTextMessage(activeThread.id, it) },
                                        onSendSticker = { viewModel.sendSticker(activeThread.id, it) },
                                        onToggleSave = viewModel::toggleSaveMessage,
                                        onSetReply = viewModel::setReplyingTo,
                                        onToggleReaction = viewModel::toggleReaction,
                                        onOpenSnap = viewModel::openSnap,
                                        onOpenCamera = { viewModel.selectTab(AppTab.CAMERA) }
                                    )
                                } else {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(40.dp))
                                            Spacer(Modifier.height(10.dp))
                                            Text("Select a chat or add a friend", style = MaterialTheme.typography.titleMedium, color = InkSecondary)
                                        }
                                    }
                                }
                            }
                            AppTab.CAMERA -> {
                                val pending = ui.pendingMedia
                                if (pending == null) {
                                    CameraScreen(
                                        onMediaCaptured = { resKey, uri -> viewModel.setPendingMedia(resKey, uri) },
                                        onClose = { viewModel.selectTab(AppTab.CHATS) }
                                    )
                                } else {
                                    SnapEditorScreen(
                                        sourceResKey = pending.sourceResKey,
                                        sourceUri = pending.sourceUri,
                                        currentUser = currentUser,
                                        threads = myThreads,
                                        onDiscard = viewModel::clearPendingMedia,
                                        onSendSnap = viewModel::sendSnap
                                    )
                                }
                            }
                            AppTab.STORIES -> StoriesScreen(
                                currentUser = currentUser,
                                users = data.users,
                                friendships = data.friendships,
                                stories = data.stories,
                                onOpenStory = viewModel::openStoryForUser,
                                onAddStory = { viewModel.selectTab(AppTab.CAMERA) }
                            )
                            AppTab.FRIENDS -> FriendsScreen(
                                currentUser = currentUser,
                                users = data.users,
                                friendships = data.friendships,
                                threads = myThreads,
                                onAcceptRequest = viewModel::acceptFriendRequest,
                                onSendRequest = viewModel::sendFriendRequest,
                                onAddByUsername = viewModel::sendFriendRequestByUsername,
                                onStartChat = viewModel::startChatWithFriend,
                                onViewProfile = viewModel::openUserProfile,
                                onOpenThread = { viewModel.openThread(it, false) },
                                onCreateGroup = viewModel::openCreateGroupModal
                            )
                            AppTab.PROFILE -> ProfileScreen(
                                currentUser = currentUser,
                                otherAccounts = otherAccounts,
                                friendsCount = acceptedFriendUsers.size,
                                storiesCount = myStoriesCount,
                                savedMessagesCount = mySavedCount,
                                onEditProfile = viewModel::updateProfile,
                                onOpenAvatarBuilder = viewModel::openAvatarEditor,
                                onSwitchAccount = viewModel::switchAccount,
                                onSignOut = viewModel::signOut,
                                onDeleteAccount = viewModel::deleteActiveAccount
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = ui.showRightDrawer && ui.activeTab == AppTab.CHATS && activeThread != null && !ui.showAvatarEditor,
                    enter = slideInHorizontally { it } + fadeIn(),
                    exit = slideOutHorizontally { it } + fadeOut()
                ) {
                    if (activeThread != null) {
                        ChatInfoDrawer(
                            thread = activeThread,
                            messages = activeMessages,
                            users = data.users,
                            currentUser = currentUser,
                            streakCount = activeFriendship?.streakCount ?: 0,
                            streakExpiringSoon = activeFriendship?.streakExpiringSoon ?: false,
                            onClose = viewModel::toggleRightDrawer,
                            onManageGroup = viewModel::openEditGroupModal,
                            onViewProfile = viewModel::openUserProfile,
                            onOpenSnap = viewModel::openSnap,
                            modifier = Modifier.width(292.dp).statusBarsPadding()
                        )
                    }
                }
            }
        } else {
            // Mobile layout
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    ui.showAvatarEditor -> {
                        AvatarBuilderScreen(
                            currentUser = currentUser,
                            onRandomize = viewModel::randomAvatarConfig,
                            onSave = viewModel::saveAvatar,
                            onBack = viewModel::closeAvatarEditor,
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                    ui.mobileChatOpen && ui.activeTab == AppTab.CHATS && activeThread != null -> {
                        ChatRoomPane(
                            thread = activeThread,
                            messages = activeMessages,
                            users = data.users,
                            currentUser = currentUser,
                            streakCount = activeFriendship?.streakCount ?: 0,
                            streakExpiringSoon = activeFriendship?.streakExpiringSoon ?: false,
                            replyingTo = ui.replyingTo,
                            showBackButton = true,
                            onBack = {
                                showMobileInfoSheet = false
                                viewModel.closeMobileChat()
                            },
                            onToggleInfo = { showMobileInfoSheet = !showMobileInfoSheet },
                            onViewProfile = viewModel::openUserProfile,
                            onSendMessage = { viewModel.sendTextMessage(activeThread.id, it) },
                            onSendSticker = { viewModel.sendSticker(activeThread.id, it) },
                            onToggleSave = viewModel::toggleSaveMessage,
                            onSetReply = viewModel::setReplyingTo,
                            onToggleReaction = viewModel::toggleReaction,
                            onOpenSnap = viewModel::openSnap,
                            onOpenCamera = { viewModel.selectTab(AppTab.CAMERA) },
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                    ui.activeTab == AppTab.CHATS -> ChatListPane(
                        currentUser = currentUser,
                        users = data.users,
                        friendships = data.friendships,
                        threads = data.threads,
                        messages = data.messages,
                        stories = data.stories,
                        selectedThreadId = null,
                        searchQuery = ui.searchQuery,
                        onSearchChange = viewModel::updateSearch,
                        onThreadClick = { viewModel.openThread(it, openFullScreenOnMobile = true) },
                        onStoryClick = viewModel::openStoryForUser,
                        onAddStoryClick = { viewModel.selectTab(AppTab.CAMERA) },
                        onCreateGroupClick = viewModel::openCreateGroupModal,
                        onOpenProfile = { viewModel.selectTab(AppTab.PROFILE) },
                        onOpenFriends = { viewModel.selectTab(AppTab.FRIENDS) },
                        onQuickSnap = { viewModel.selectTab(AppTab.CAMERA) },
                        modifier = Modifier.statusBarsPadding()
                    )
                    ui.activeTab == AppTab.STORIES -> StoriesScreen(
                        currentUser = currentUser,
                        users = data.users,
                        friendships = data.friendships,
                        stories = data.stories,
                        onOpenStory = viewModel::openStoryForUser,
                        onAddStory = { viewModel.selectTab(AppTab.CAMERA) },
                        modifier = Modifier.statusBarsPadding()
                    )
                    ui.activeTab == AppTab.CAMERA -> {
                        val pending = ui.pendingMedia
                        if (pending == null) {
                            CameraScreen(
                                onMediaCaptured = { resKey, uri -> viewModel.setPendingMedia(resKey, uri) },
                                onClose = { viewModel.selectTab(AppTab.CHATS) },
                                modifier = Modifier.statusBarsPadding()
                            )
                        } else {
                            SnapEditorScreen(
                                sourceResKey = pending.sourceResKey,
                                sourceUri = pending.sourceUri,
                                currentUser = currentUser,
                                threads = myThreads,
                                onDiscard = viewModel::clearPendingMedia,
                                onSendSnap = viewModel::sendSnap,
                                modifier = Modifier.statusBarsPadding()
                            )
                        }
                    }
                    ui.activeTab == AppTab.FRIENDS -> FriendsScreen(
                        currentUser = currentUser,
                        users = data.users,
                        friendships = data.friendships,
                        threads = myThreads,
                        onAcceptRequest = viewModel::acceptFriendRequest,
                        onSendRequest = viewModel::sendFriendRequest,
                        onAddByUsername = viewModel::sendFriendRequestByUsername,
                        onStartChat = viewModel::startChatWithFriend,
                        onViewProfile = viewModel::openUserProfile,
                        onOpenThread = { viewModel.openThread(it, true) },
                        onCreateGroup = viewModel::openCreateGroupModal,
                        modifier = Modifier.statusBarsPadding()
                    )
                    ui.activeTab == AppTab.PROFILE -> ProfileScreen(
                        currentUser = currentUser,
                        otherAccounts = otherAccounts,
                        friendsCount = acceptedFriendUsers.size,
                        storiesCount = myStoriesCount,
                        savedMessagesCount = mySavedCount,
                        onEditProfile = viewModel::updateProfile,
                        onOpenAvatarBuilder = viewModel::openAvatarEditor,
                        onSwitchAccount = viewModel::switchAccount,
                        onSignOut = viewModel::signOut,
                        onDeleteAccount = viewModel::deleteActiveAccount,
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                val showBottomNav = !ui.showAvatarEditor &&
                    !(ui.mobileChatOpen && ui.activeTab == AppTab.CHATS) &&
                    !(ui.activeTab == AppTab.CAMERA && ui.pendingMedia != null)

                if (showBottomNav) {
                    TextitBottomNavBar(
                        activeTab = ui.activeTab,
                        unreadChatsCount = unreadChatsCount,
                        unviewedStoriesCount = unviewedStoriesCount,
                        pendingFriendsCount = pendingFriendsCount,
                        onSelectTab = viewModel::selectTab,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                AnimatedVisibility(
                    visible = showMobileInfoSheet && activeThread != null && ui.mobileChatOpen,
                    enter = slideInHorizontally { it },
                    exit = slideOutHorizontally { it }
                ) {
                    if (activeThread != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MatteBlack.copy(alpha = 0.6f))
                                .clickable { showMobileInfoSheet = false },
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            ChatInfoDrawer(
                                thread = activeThread,
                                messages = activeMessages,
                                users = data.users,
                                currentUser = currentUser,
                                streakCount = activeFriendship?.streakCount ?: 0,
                                streakExpiringSoon = activeFriendship?.streakExpiringSoon ?: false,
                                onClose = { showMobileInfoSheet = false },
                                onManageGroup = { tid ->
                                    showMobileInfoSheet = false
                                    viewModel.openEditGroupModal(tid)
                                },
                                onViewProfile = { uid ->
                                    showMobileInfoSheet = false
                                    viewModel.openUserProfile(uid)
                                },
                                onOpenSnap = { msg, replay ->
                                    showMobileInfoSheet = false
                                    viewModel.openSnap(msg, replay)
                                },
                                modifier = Modifier
                                    .width(310.dp)
                                    .statusBarsPadding()
                                    .clickable(enabled = false) {}
                            )
                        }
                    }
                }
            }
        }

        // User Profile Modal (view any friend or member)
        val viewingId = ui.viewingProfileUserId
        if (viewingId != null) {
            val targetUser = data.users.find { it.id == viewingId }
            if (targetUser != null) {
                val rel = viewModel.friendshipBetween(currentUser.id, targetUser.id, data.friendships)
                UserProfileModal(
                    user = targetUser,
                    isFriend = rel?.status == "accepted",
                    isPendingOutgoing = rel?.status == "pending" && rel.requestedBy == currentUser.id,
                    isPendingIncoming = rel?.status == "pending" && rel.requestedBy != currentUser.id,
                    streakCount = rel?.streakCount ?: 0,
                    streakExpiringSoon = rel?.streakExpiringSoon ?: false,
                    onMessage = { viewModel.startChatWithFriend(targetUser.id) },
                    onSendSnap = {
                        viewModel.closeUserProfile()
                        viewModel.selectTab(AppTab.CAMERA)
                    },
                    onAddFriend = { viewModel.sendFriendRequest(targetUser.id) },
                    onAcceptFriend = { viewModel.acceptFriendRequest(targetUser.id) },
                    onRemoveFriend = { viewModel.removeFriend(targetUser.id) },
                    onDismiss = viewModel::closeUserProfile
                )
            }
        }

        // Snap Viewer Overlay
        val activeSnap = ui.activeSnapView
        AnimatedVisibility(visible = activeSnap != null, enter = fadeIn(), exit = fadeOut()) {
            if (activeSnap != null) {
                val senderAvatar = data.users.find { it.id == activeSnap.message.senderId }?.avatar ?: currentUser.avatar
                SnapViewerOverlay(
                    message = activeSnap.message,
                    senderAvatar = senderAvatar,
                    isReplay = activeSnap.isReplay,
                    onClose = viewModel::closeActiveSnap
                )
            }
        }

        // Story Viewer Overlay
        val storyAuthorId = ui.activeStoryAuthorId
        AnimatedVisibility(visible = storyAuthorId != null, enter = fadeIn(), exit = fadeOut()) {
            if (storyAuthorId != null) {
                val author = data.users.find { it.id == storyAuthorId }
                val authorStories = data.stories.filter { it.userId == storyAuthorId }
                if (author != null && authorStories.isNotEmpty()) {
                    StoryViewerOverlay(
                        currentUserId = currentUser.id,
                        author = author,
                        stories = authorStories,
                        onMarkViewed = viewModel::markStoryViewed,
                        onReply = viewModel::replyToStory,
                        onClose = viewModel::closeStoryViewer
                    )
                }
            }
        }

        // Group Modal
        if (ui.showGroupModal) {
            val editingThread = ui.editingGroupThreadId?.let { id -> myThreads.find { it.id == id } }
            GroupModal(
                currentUserId = currentUser.id,
                friends = acceptedFriendUsers,
                editingThread = editingThread,
                onDismiss = viewModel::closeGroupModal,
                onSave = viewModel::saveGroup
            )
        }

        // Toast
        AnimatedVisibility(
            visible = ui.toastMessage != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            ui.toastMessage?.let { msg ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ElevatedCard)
                        .border(1.dp, CyberBlue.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(msg, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                }
            }
        }
    }
}
