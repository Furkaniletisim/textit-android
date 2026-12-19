package com.example.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PasswordHasher
import com.example.data.TextitDatabase
import com.example.data.TextitRepository
import com.example.data.TextitStateSnapshot
import com.example.model.AccessoryStyle
import com.example.model.AccountCredential
import com.example.model.AppTab
import com.example.model.AvatarConfig
import com.example.model.AvatarMood
import com.example.model.BrowStyle
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.EyeStyle
import com.example.model.FaceShape
import com.example.model.Friendship
import com.example.model.HairStyle
import com.example.model.MessageType
import com.example.model.MouthStyle
import com.example.model.SnapPayload
import com.example.model.StoryItem
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.random.Random

data class PendingMedia(
    val sourceResKey: String? = null,
    val sourceUri: String? = null
)

data class ActiveSnapView(
    val message: ChatMessage,
    val isReplay: Boolean
)

data class TextitUiState(
    val data: TextitStateSnapshot = TextitStateSnapshot(),
    val isLoading: Boolean = true,
    val authError: String? = null,
    val activeTab: AppTab = AppTab.CHATS,
    val selectedThreadId: String? = null,
    val mobileChatOpen: Boolean = false,
    val showRightDrawer: Boolean = true,
    val showAvatarEditor: Boolean = false,
    val viewingProfileUserId: String? = null,
    val searchQuery: String = "",
    val replyingTo: ChatMessage? = null,
    val pendingMedia: PendingMedia? = null,
    val activeSnapView: ActiveSnapView? = null,
    val activeStoryAuthorId: String? = null,
    val showGroupModal: Boolean = false,
    val editingGroupThreadId: String? = null,
    val toastMessage: String? = null
) {
    val currentUser: UserProfile?
        get() = data.activeUserId?.let { id -> data.users.find { it.id == id } }
}

class TextitViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TextitRepository(TextitDatabase.getInstance(application).snapshotDao())

    private val _uiState = MutableStateFlow(TextitUiState())
    val uiState: StateFlow<TextitUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initial = repository.loadOrEmpty()
            _uiState.update { it.copy(data = initial, isLoading = false) }
            repository.stateFlow.collect { latest ->
                _uiState.update { it.copy(data = latest) }
            }
        }
    }

    private fun commit(transform: (TextitStateSnapshot) -> TextitStateSnapshot) {
        val next = transform(_uiState.value.data)
        _uiState.update { it.copy(data = next) }
        viewModelScope.launch {
            repository.save(next)
        }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
        viewModelScope.launch {
            delay(2500)
            _uiState.update { if (it.toastMessage == msg) it.copy(toastMessage = null) else it }
        }
    }

    fun clearAuthError() = _uiState.update { it.copy(authError = null) }

    // --- Authentication ---
    fun signUp(nameRaw: String, usernameRaw: String, emailRaw: String, password: String) {
        val name = nameRaw.trim()
        val handleClean = usernameRaw.trim().removePrefix("@").lowercase()
        val email = emailRaw.trim().lowercase()

        when {
            name.length < 2 -> {
                _uiState.update { it.copy(authError = "Please enter your name.") }
                return
            }
            !Regex("^[a-z0-9._]{3,20}$").matches(handleClean) -> {
                _uiState.update { it.copy(authError = "Username must be 3–20 letters, numbers, dots, or underscores.") }
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _uiState.update { it.copy(authError = "Please enter a valid email address.") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(authError = "Password must be at least 6 characters.") }
                return
            }
        }

        val currentAccounts = _uiState.value.data.accounts
        if (currentAccounts.any { it.username.equals("@$handleClean", ignoreCase = true) }) {
            _uiState.update { it.copy(authError = "That username is already taken.") }
            return
        }
        if (currentAccounts.any { it.email.equals(email, ignoreCase = true) }) {
            _uiState.update { it.copy(authError = "An account with this email already exists.") }
            return
        }

        viewModelScope.launch {
            val (salt, hash) = withContext(Dispatchers.Default) {
                val s = PasswordHasher.generateSaltBase64()
                s to PasswordHasher.hashPassword(password, s)
            }
            val userId = "u_${UUID.randomUUID().toString().take(10)}"
            val formattedHandle = "@$handleClean"
            val now = System.currentTimeMillis()
            val credential = AccountCredential(
                userId = userId,
                email = email,
                username = formattedHandle,
                passwordHash = hash,
                saltBase64 = salt,
                createdAt = now
            )
            val profile = UserProfile(
                id = userId,
                name = name.take(40),
                username = formattedHandle,
                email = email,
                bio = "",
                avatar = randomAvatarConfig(),
                isOnline = true,
                snapScore = 0,
                joinedAt = now
            )
            commit { state ->
                state.copy(
                    activeUserId = userId,
                    accounts = state.accounts + credential,
                    users = state.users + profile
                )
            }
            _uiState.update {
                it.copy(
                    authError = null,
                    activeTab = AppTab.CHATS,
                    selectedThreadId = null,
                    mobileChatOpen = false,
                    showAvatarEditor = false,
                    viewingProfileUserId = null
                )
            }
            showToast("Welcome to Textit, ${name.substringBefore(" ")}!")
        }
    }

    fun signIn(identifierRaw: String, password: String) {
        val identifier = identifierRaw.trim().lowercase()
        if (identifier.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(authError = "Enter your email or username and password.") }
            return
        }
        val handleCandidate = if (identifier.startsWith("@")) identifier else "@$identifier"
        val account = _uiState.value.data.accounts.firstOrNull {
            it.email.equals(identifier, ignoreCase = true) ||
                it.username.equals(handleCandidate, ignoreCase = true)
        }
        if (account == null) {
            _uiState.update { it.copy(authError = "No account found with that email or username.") }
            return
        }

        viewModelScope.launch {
            val valid = withContext(Dispatchers.Default) {
                PasswordHasher.verifyPassword(password, account.saltBase64, account.passwordHash)
            }
            if (!valid) {
                _uiState.update { it.copy(authError = "Incorrect password. Please try again.") }
                return@launch
            }
            commit { state ->
                state.copy(
                    activeUserId = account.userId,
                    users = state.users.map {
                        if (it.id == account.userId) it.copy(isOnline = true, lastActiveLabel = "now") else it
                    }
                )
            }
            _uiState.update {
                it.copy(
                    authError = null,
                    activeTab = AppTab.CHATS,
                    selectedThreadId = null,
                    mobileChatOpen = false,
                    showAvatarEditor = false,
                    viewingProfileUserId = null
                )
            }
            val name = _uiState.value.data.users.find { it.id == account.userId }?.name?.substringBefore(" ") ?: "back"
            showToast("Welcome back, $name")
        }
    }

    fun signOut() {
        val uid = _uiState.value.data.activeUserId
        commit { state ->
            state.copy(
                activeUserId = null,
                users = state.users.map { if (it.id == uid) it.copy(isOnline = false) else it }
            )
        }
        _uiState.update {
            it.copy(
                selectedThreadId = null,
                mobileChatOpen = false,
                showAvatarEditor = false,
                viewingProfileUserId = null,
                authError = null
            )
        }
    }

    fun switchAccount(userId: String) {
        if (_uiState.value.data.accounts.none { it.userId == userId }) return
        commit { it.copy(activeUserId = userId) }
        _uiState.update {
            it.copy(
                selectedThreadId = null,
                mobileChatOpen = false,
                showAvatarEditor = false,
                viewingProfileUserId = null,
                activeTab = AppTab.CHATS
            )
        }
        val name = _uiState.value.data.users.find { it.id == userId }?.name ?: "account"
        showToast("Switched to $name")
    }

    fun deleteActiveAccount() {
        val uid = _uiState.value.data.activeUserId ?: return
        commit { state ->
            state.copy(
                activeUserId = null,
                accounts = state.accounts.filterNot { it.userId == uid },
                users = state.users.filterNot { it.id == uid },
                friendships = state.friendships.filterNot { it.userA == uid || it.userB == uid },
                stories = state.stories.filterNot { it.userId == uid },
                threads = state.threads.mapNotNull { t ->
                    if (!t.isGroup && uid in t.memberIds) null
                    else if (t.isGroup && uid in t.memberIds) {
                        val remaining = t.memberIds.filterNot { it == uid }
                        if (remaining.isEmpty()) null else t.copy(memberIds = remaining)
                    } else t
                }
            )
        }
        _uiState.update {
            it.copy(
                selectedThreadId = null,
                mobileChatOpen = false,
                showAvatarEditor = false,
                viewingProfileUserId = null
            )
        }
        showToast("Account deleted")
    }

    // --- Profile ---
    fun updateProfile(nameRaw: String, bioRaw: String) {
        val uid = _uiState.value.data.activeUserId ?: return
        val name = nameRaw.trim().take(40)
        val bio = bioRaw.trim().take(140)
        if (name.length < 2) {
            showToast("Name must be at least 2 characters")
            return
        }
        commit { state ->
            state.copy(
                users = state.users.map {
                    if (it.id == uid) it.copy(name = name, bio = bio) else it
                }
            )
        }
        showToast("Profile updated")
    }

    fun openAvatarEditor() = _uiState.update { it.copy(showAvatarEditor = true) }
    fun closeAvatarEditor() = _uiState.update { it.copy(showAvatarEditor = false) }

    fun openUserProfile(userId: String) {
        if (userId == _uiState.value.data.activeUserId) {
            _uiState.update { it.copy(activeTab = AppTab.PROFILE, mobileChatOpen = false, showAvatarEditor = false) }
        } else {
            _uiState.update { it.copy(viewingProfileUserId = userId) }
        }
    }

    fun closeUserProfile() = _uiState.update { it.copy(viewingProfileUserId = null) }

    // --- Navigation ---
    fun selectTab(tab: AppTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                showAvatarEditor = false,
                mobileChatOpen = if (tab != AppTab.CHATS) false else it.mobileChatOpen,
                pendingMedia = if (tab != AppTab.CAMERA) null else it.pendingMedia
            )
        }
    }

    fun updateSearch(query: String) = _uiState.update { it.copy(searchQuery = query) }
    fun toggleRightDrawer() = _uiState.update { it.copy(showRightDrawer = !it.showRightDrawer) }

    fun openThread(threadId: String, openFullScreenOnMobile: Boolean = true) {
        val uid = _uiState.value.data.activeUserId ?: return
        _uiState.update {
            it.copy(
                selectedThreadId = threadId,
                mobileChatOpen = openFullScreenOnMobile,
                activeTab = AppTab.CHATS,
                showAvatarEditor = false,
                viewingProfileUserId = null,
                replyingTo = null
            )
        }
        commit { state ->
            state.copy(
                threads = state.threads.map { t ->
                    if (t.id == threadId) t.copy(unreadByUser = t.unreadByUser + (uid to 0)) else t
                }
            )
        }
    }

    fun closeMobileChat() = _uiState.update { it.copy(mobileChatOpen = false, replyingTo = null) }
    fun setReplyingTo(message: ChatMessage?) = _uiState.update { it.copy(replyingTo = message) }

    // --- Helpers for current user relationships ---
    fun friendshipBetween(a: String, b: String, list: List<Friendship>): Friendship? {
        return list.firstOrNull { (it.userA == a && it.userB == b) || (it.userA == b && it.userB == a) }
    }

    fun isFriends(a: String, b: String, list: List<Friendship>): Boolean =
        friendshipBetween(a, b, list)?.status == "accepted"

    fun sendFriendRequest(targetUserId: String) {
        val me = _uiState.value.data.activeUserId ?: return
        if (targetUserId == me) return
        val existing = friendshipBetween(me, targetUserId, _uiState.value.data.friendships)
        if (existing != null) {
            if (existing.status == "pending" && existing.requestedBy != me) {
                acceptFriendRequest(targetUserId)
            } else {
                showToast("Request already sent")
            }
            return
        }
        commit { state ->
            state.copy(
                friendships = state.friendships + Friendship(
                    userA = me,
                    userB = targetUserId,
                    status = "pending",
                    requestedBy = me
                )
            )
        }
        showToast("Friend request sent")
    }

    fun sendFriendRequestByUsername(raw: String) {
        val me = _uiState.value.data.activeUserId ?: return
        val clean = raw.trim().removePrefix("@").lowercase()
        if (clean.isBlank()) return
        val target = _uiState.value.data.users.firstOrNull {
            it.id != me && it.username.equals("@$clean", ignoreCase = true)
        }
        if (target == null) {
            showToast("No account found for @$clean yet. Create another account to connect!")
            return
        }
        sendFriendRequest(target.id)
    }

    fun acceptFriendRequest(otherUserId: String) {
        val me = _uiState.value.data.activeUserId ?: return
        val other = _uiState.value.data.users.find { it.id == otherUserId } ?: return
        commit { state ->
            val updatedFriendships = state.friendships.map { f ->
                if ((f.userA == me && f.userB == otherUserId) || (f.userA == otherUserId && f.userB == me)) {
                    f.copy(status = "accepted")
                } else f
            }
            val existsThread = state.threads.any { !it.isGroup && me in it.memberIds && otherUserId in it.memberIds }
            val updatedThreads = if (existsThread) state.threads else listOf(
                ChatThread(
                    id = "t_${UUID.randomUUID().toString().take(8)}",
                    isGroup = false,
                    title = other.name,
                    memberIds = listOf(me, otherUserId),
                    lastMessagePreview = "You're now friends — say hi!",
                    lastMessageTime = System.currentTimeMillis()
                )
            ) + state.threads
            state.copy(friendships = updatedFriendships, threads = updatedThreads)
        }
        showToast("You're now friends with ${other.name}")
    }

    fun removeFriend(otherUserId: String) {
        val me = _uiState.value.data.activeUserId ?: return
        commit { state ->
            state.copy(
                friendships = state.friendships.filterNot {
                    (it.userA == me && it.userB == otherUserId) || (it.userA == otherUserId && it.userB == me)
                }
            )
        }
        _uiState.update { it.copy(viewingProfileUserId = null) }
        showToast("Friend removed")
    }

    fun startChatWithFriend(otherUserId: String) {
        val me = _uiState.value.data.activeUserId ?: return
        val other = _uiState.value.data.users.find { it.id == otherUserId } ?: return
        val existing = _uiState.value.data.threads.firstOrNull { !it.isGroup && me in it.memberIds && otherUserId in it.memberIds }
        if (existing != null) {
            openThread(existing.id, true)
        } else {
            val tid = "t_${UUID.randomUUID().toString().take(8)}"
            val thread = ChatThread(
                id = tid,
                isGroup = false,
                title = other.name,
                memberIds = listOf(me, otherUserId),
                lastMessagePreview = "Say hi to ${other.name.substringBefore(" ")}",
                lastMessageTime = System.currentTimeMillis()
            )
            commit { it.copy(threads = listOf(thread) + it.threads) }
            openThread(tid, true)
        }
    }

    // --- Messaging ---
    fun sendTextMessage(threadId: String, rawText: String) {
        val me = _uiState.value.currentUser ?: return
        val text = rawText.trim()
        if (text.isEmpty()) return
        val reply = _uiState.value.replyingTo
        val msg = ChatMessage(
            id = "m_${UUID.randomUUID().toString().take(8)}",
            threadId = threadId,
            senderId = me.id,
            senderName = me.name,
            type = MessageType.TEXT,
            text = text,
            timestamp = System.currentTimeMillis(),
            replyToId = reply?.id,
            replyPreview = reply?.text?.take(48) ?: if (reply?.type == MessageType.SNAP) "Snap" else reply?.stickerMood?.label,
            replySenderName = reply?.senderName
        )
        _uiState.update { it.copy(replyingTo = null) }
        commit { data ->
            data.copy(
                messages = data.messages + msg,
                threads = data.threads.map { t ->
                    if (t.id == threadId) {
                        val unread = t.memberIds.associateWith { memberId ->
                            if (memberId == me.id) 0 else (t.unreadByUser[memberId] ?: 0) + 1
                        }
                        t.copy(
                            lastMessagePreview = if (t.isGroup) "${me.name.substringBefore(" ")}: $text" else text,
                            lastMessageTime = msg.timestamp,
                            unreadByUser = unread
                        )
                    } else t
                }.sortedByDescending { it.lastMessageTime },
                users = data.users.map { if (it.id == me.id) it.copy(snapScore = it.snapScore + 1) else it }
            )
        }
    }

    fun sendSticker(threadId: String, mood: AvatarMood) {
        val me = _uiState.value.currentUser ?: return
        val msg = ChatMessage(
            id = "stk_${UUID.randomUUID().toString().take(8)}",
            threadId = threadId,
            senderId = me.id,
            senderName = me.name,
            type = MessageType.STICKER,
            text = mood.badgeText,
            stickerMood = mood,
            timestamp = System.currentTimeMillis()
        )
        commit { data ->
            data.copy(
                messages = data.messages + msg,
                threads = data.threads.map { t ->
                    if (t.id == threadId) {
                        val unread = t.memberIds.associateWith { memberId ->
                            if (memberId == me.id) 0 else (t.unreadByUser[memberId] ?: 0) + 1
                        }
                        t.copy(
                            lastMessagePreview = "Sent ${mood.emoji} sticker",
                            lastMessageTime = msg.timestamp,
                            unreadByUser = unread
                        )
                    } else t
                }.sortedByDescending { it.lastMessageTime }
            )
        }
    }

    fun toggleSaveMessage(messageId: String) {
        commit { data ->
            data.copy(messages = data.messages.map { if (it.id == messageId) it.copy(isSaved = !it.isSaved) else it })
        }
    }

    fun toggleReaction(messageId: String, emoji: String) {
        commit { data ->
            data.copy(
                messages = data.messages.map { msg ->
                    if (msg.id == messageId) {
                        val updated = msg.reactions.toMutableMap()
                        val current = updated[emoji] ?: 0
                        if (current > 0) updated.remove(emoji) else updated[emoji] = 1
                        msg.copy(reactions = updated)
                    } else msg
                }
            )
        }
    }

    // --- Camera & Snaps ---
    fun setPendingMedia(resKey: String? = null, uri: String? = null) {
        _uiState.update { it.copy(pendingMedia = PendingMedia(resKey, uri), activeTab = AppTab.CAMERA) }
    }

    fun clearPendingMedia() = _uiState.update { it.copy(pendingMedia = null) }

    fun sendSnap(payload: SnapPayload, targetThreadIds: Set<String>, postToStory: Boolean) {
        val me = _uiState.value.currentUser ?: return
        val now = System.currentTimeMillis()
        var newMessages = _uiState.value.data.messages
        var newThreads = _uiState.value.data.threads
        var newStories = _uiState.value.data.stories
        var newFriendships = _uiState.value.data.friendships
        var scoreGain = 0

        targetThreadIds.forEach { tid ->
            val msg = ChatMessage(
                id = "snapmsg_${UUID.randomUUID().toString().take(8)}",
                threadId = tid,
                senderId = me.id,
                senderName = me.name,
                type = MessageType.SNAP,
                text = payload.caption,
                timestamp = now,
                snap = payload.copy(id = "snap_${UUID.randomUUID().toString().take(8)}")
            )
            newMessages = newMessages + msg
            scoreGain += 10
            val thread = newThreads.find { it.id == tid }
            newThreads = newThreads.map { t ->
                if (t.id == tid) {
                    val unread = t.memberIds.associateWith { mid ->
                        if (mid == me.id) 0 else (t.unreadByUser[mid] ?: 0) + 1
                    }
                    t.copy(lastMessagePreview = "Sent a Snap", lastMessageTime = now, unreadByUser = unread)
                } else t
            }
            if (thread != null && !thread.isGroup) {
                val otherId = thread.memberIds.firstOrNull { it != me.id }
                if (otherId != null) {
                    newFriendships = newFriendships.map { f ->
                        if ((f.userA == me.id && f.userB == otherId) || (f.userA == otherId && f.userB == me.id)) {
                            f.copy(streakCount = (f.streakCount + 1).coerceAtLeast(1), streakExpiringSoon = false)
                        } else f
                    }
                }
            }
        }

        if (postToStory) {
            scoreGain += 15
            newStories = listOf(
                StoryItem(
                    id = "st_${UUID.randomUUID().toString().take(8)}",
                    userId = me.id,
                    authorName = me.name,
                    timestamp = now,
                    caption = payload.caption,
                    sourceResKey = payload.sourceResKey,
                    sourceUri = payload.sourceUri,
                    filter = payload.filter,
                    doodles = payload.doodles,
                    stickers = payload.stickers
                )
            ) + newStories
        }

        commit { state ->
            state.copy(
                messages = newMessages,
                threads = newThreads.sortedByDescending { it.lastMessageTime },
                stories = newStories,
                friendships = newFriendships,
                users = state.users.map { if (it.id == me.id) it.copy(snapScore = it.snapScore + scoreGain) else it }
            )
        }

        val firstTarget = targetThreadIds.firstOrNull()
        _uiState.update {
            it.copy(
                pendingMedia = null,
                activeTab = if (firstTarget != null) AppTab.CHATS else AppTab.STORIES,
                selectedThreadId = firstTarget ?: it.selectedThreadId,
                mobileChatOpen = firstTarget != null
            )
        }
        val destLabel = buildList {
            if (targetThreadIds.isNotEmpty()) add("${targetThreadIds.size} chat${if (targetThreadIds.size > 1) "s" else ""}")
            if (postToStory) add("Your Story")
        }.joinToString(" & ")
        showToast("Sent to $destLabel")
    }

    fun openSnap(message: ChatMessage, isReplay: Boolean = false) {
        val meId = _uiState.value.data.activeUserId ?: return
        val snap = message.snap ?: return
        val opened = meId in snap.openedByIds
        val replayed = meId in snap.replayedByIds
        if (!isReplay && opened) {
            showToast("Already opened — tap Replay to view once more")
            return
        }
        if (isReplay && replayed) {
            showToast("Replay already used")
            return
        }
        _uiState.update { it.copy(activeSnapView = ActiveSnapView(message, isReplay)) }
    }

    fun closeActiveSnap() {
        val meId = _uiState.value.data.activeUserId ?: return
        val active = _uiState.value.activeSnapView ?: return
        val msgId = active.message.id
        val isReplay = active.isReplay
        _uiState.update { it.copy(activeSnapView = null) }

        commit { data ->
            data.copy(
                messages = data.messages.map { m ->
                    if (m.id == msgId && m.snap != null) {
                        val newOpened = (m.snap.openedByIds + meId).distinct()
                        val newReplayed = if (isReplay) (m.snap.replayedByIds + meId).distinct() else m.snap.replayedByIds
                        m.copy(snap = m.snap.copy(openedByIds = newOpened, replayedByIds = newReplayed))
                    } else m
                }
            )
        }
    }

    // --- Stories ---
    fun openStoryForUser(userId: String) = _uiState.update { it.copy(activeStoryAuthorId = userId) }
    fun closeStoryViewer() = _uiState.update { it.copy(activeStoryAuthorId = null) }

    fun markStoryViewed(storyId: String) {
        val meId = _uiState.value.data.activeUserId ?: return
        commit { data ->
            data.copy(
                stories = data.stories.map { s ->
                    if (s.id == storyId) s.copy(viewedByIds = (s.viewedByIds + meId).distinct()) else s
                }
            )
        }
    }

    fun replyToStory(authorUserId: String, captionRef: String, replyText: String) {
        val me = _uiState.value.currentUser ?: return
        val clean = replyText.trim()
        if (clean.isEmpty()) return
        val other = _uiState.value.data.users.find { it.id == authorUserId } ?: return
        val existingThread = _uiState.value.data.threads.firstOrNull { !it.isGroup && me.id in it.memberIds && authorUserId in it.memberIds }
        val threadId = existingThread?.id ?: "t_${UUID.randomUUID().toString().take(8)}"
        val msg = ChatMessage(
            id = "sr_${UUID.randomUUID().toString().take(8)}",
            threadId = threadId,
            senderId = me.id,
            senderName = me.name,
            type = MessageType.TEXT,
            text = clean,
            timestamp = System.currentTimeMillis(),
            replyPreview = "Story: ${captionRef.ifBlank { "Photo" }}",
            replySenderName = other.name
        )
        commit { data ->
            val threads = if (existingThread != null) {
                data.threads.map {
                    if (it.id == threadId) it.copy(lastMessagePreview = clean, lastMessageTime = msg.timestamp) else it
                }
            } else {
                listOf(
                    ChatThread(
                        id = threadId,
                        isGroup = false,
                        title = other.name,
                        memberIds = listOf(me.id, other.id),
                        lastMessagePreview = clean,
                        lastMessageTime = msg.timestamp
                    )
                ) + data.threads
            }
            data.copy(messages = data.messages + msg, threads = threads.sortedByDescending { it.lastMessageTime })
        }
        showToast("Replied to ${other.name.substringBefore(" ")}'s story")
    }

    // --- Groups ---
    fun openCreateGroupModal() = _uiState.update { it.copy(showGroupModal = true, editingGroupThreadId = null) }
    fun openEditGroupModal(threadId: String) = _uiState.update { it.copy(showGroupModal = true, editingGroupThreadId = threadId) }
    fun closeGroupModal() = _uiState.update { it.copy(showGroupModal = false, editingGroupThreadId = null) }

    fun saveGroup(title: String, emoji: String, memberIds: Set<String>) {
        val me = _uiState.value.currentUser ?: return
        val cleanTitle = title.trim().ifBlank { "New Group" }
        val finalMembers = (memberIds + me.id).toList()
        val editingId = _uiState.value.editingGroupThreadId

        if (editingId == null) {
            val newId = "t_grp_${UUID.randomUUID().toString().take(6)}"
            val now = System.currentTimeMillis()
            val thread = ChatThread(
                id = newId,
                isGroup = true,
                title = cleanTitle,
                memberIds = finalMembers,
                adminId = me.id,
                groupEmoji = emoji,
                lastMessagePreview = "Group created",
                lastMessageTime = now
            )
            val sysMsg = ChatMessage(
                id = "sys_${UUID.randomUUID().toString().take(6)}",
                threadId = newId,
                senderId = me.id,
                senderName = me.name,
                type = MessageType.SYSTEM,
                text = "${me.name.substringBefore(" ")} created $cleanTitle",
                timestamp = now
            )
            commit { data -> data.copy(threads = listOf(thread) + data.threads, messages = data.messages + sysMsg) }
            _uiState.update {
                it.copy(
                    showGroupModal = false,
                    editingGroupThreadId = null,
                    selectedThreadId = newId,
                    activeTab = AppTab.CHATS,
                    mobileChatOpen = true
                )
            }
            showToast("Created $cleanTitle")
        } else {
            commit { data ->
                data.copy(
                    threads = data.threads.map {
                        if (it.id == editingId) it.copy(title = cleanTitle, groupEmoji = emoji, memberIds = finalMembers) else it
                    }
                )
            }
            _uiState.update { it.copy(showGroupModal = false, editingGroupThreadId = null) }
            showToast("Updated $cleanTitle")
        }
    }

    // --- Avatar ---
    fun saveAvatar(config: AvatarConfig) {
        val uid = _uiState.value.data.activeUserId ?: return
        commit { data ->
            data.copy(users = data.users.map { if (it.id == uid) it.copy(avatar = config) else it })
        }
        _uiState.update { it.copy(showAvatarEditor = false) }
        showToast("Avatar saved")
    }

    fun randomAvatarConfig(): AvatarConfig {
        val skins = listOf("#F4D6C1", "#F0C9A9", "#E0B18F", "#C98E67", "#A96F49", "#78492E")
        val hairs = listOf("#1D1D22", "#2B1E1A", "#5A3825", "#C79248", "#3B62FF", "#4DA3FF", "#A78BFA", "#E56B7F")
        val eyes = listOf("#4E7AC7", "#5BA88E", "#C89352", "#8E7CC3", "#4B3621", "#6D5045")
        val outfits = listOf("#4DA3FF", "#A78BFA", "#FF8C42", "#3ED598", "#FF6B81", "#5C7CFA", "#2C2E38")
        val bgs = listOf(
            "#233B55" to "#171A24",
            "#3A2848" to "#1A1722",
            "#442C22" to "#1A1617",
            "#203A34" to "#151A1C",
            "#262B45" to "#171822",
            "#422631" to "#1B161B"
        )
        val pickBg = bgs[Random.nextInt(bgs.size)]
        return AvatarConfig(
            skinTone = skins.random(),
            faceShape = FaceShape.entries.random(),
            hairStyle = HairStyle.entries.random(),
            hairColor = hairs.random(),
            eyeStyle = EyeStyle.entries.random(),
            eyeColor = eyes.random(),
            browStyle = BrowStyle.entries.random(),
            mouthStyle = MouthStyle.entries.random(),
            accessory = AccessoryStyle.entries.random(),
            outfitColor = outfits.random(),
            backgroundStart = pickBg.first,
            backgroundEnd = pickBg.second
        )
    }
}
