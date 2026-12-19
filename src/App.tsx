import React, { useEffect, useState } from 'react';
import { MessageCircle } from 'lucide-react';
import { AppTab } from './types/models';
import { randomAvatarConfig } from './lib/avatarPresets';
import { friendshipBetween, isFriends, useTextitStore } from './hooks/useTextitStore';
import { DesktopNavRail, MobileBottomNav } from './components/BottomNavBar';
import { ToastBanner } from './components/CommonUi';
import { AuthScreen } from './screens/AuthScreen';
import { ChatListPane } from './screens/ChatListPane';
import { ChatRoomPane } from './screens/ChatRoomPane';
import { ChatInfoDrawer } from './screens/ChatInfoDrawer';
import { CameraScreen } from './screens/CameraScreen';
import { SnapEditorScreen } from './screens/SnapEditorScreen';
import { SnapViewerOverlay } from './screens/SnapViewerOverlay';
import { StoriesScreen } from './screens/StoriesScreen';
import { StoryViewerOverlay } from './screens/StoryViewerOverlay';
import { FriendsScreen } from './screens/FriendsScreen';
import { GroupModal } from './screens/GroupModal';
import { ProfileScreen } from './screens/ProfileScreen';
import { AvatarBuilderScreen } from './screens/AvatarBuilderScreen';
import { UserProfileModal } from './screens/UserProfileModal';
import { useI18n } from './i18n/LanguageContext';

export default function App() {
  const { t } = useI18n();
  const store = useTextitStore();
  const [isWide, setIsWide] = useState(() =>
    typeof window !== 'undefined' ? window.innerWidth >= 860 : true
  );
  const [showMobileInfo, setShowMobileInfo] = useState(false);

  useEffect(() => {
    const mq = window.matchMedia('(min-width: 860px)');
    const onChange = () => setIsWide(mq.matches);
    onChange();
    mq.addEventListener('change', onChange);
    return () => mq.removeEventListener('change', onChange);
  }, []);

  const { data, currentUser } = store;

  const authHandlers = {
    onClearError: store.clearAuthError,
    onGoogleSignIn: () => void store.signInWithGoogle(),
    onEmailSignUp: (n: string, u: string, e: string, p: string) =>
      void store.signUpWithEmail(n, u, e, p),
    onEmailSignIn: (e: string, p: string) => void store.signInWithEmail(e, p),
    onResendVerification: () => void store.resendVerificationEmail(),
    onCheckVerification: () => void store.refreshVerificationStatus(),
    onCompleteOnboarding: (n: string, u: string) => void store.completeProfileSetup(n, u),
    onSignOut: () => void store.signOut(),
  };

  if (!store.authReady || (store.firebaseUser && store.emailVerified && !store.profileLoaded)) {
    return (
      <AuthScreen
        mode="loading"
        busy={true}
        errorMessage={null}
        {...authHandlers}
      />
    );
  }

  if (!store.firebaseUser) {
    return (
      <>
        <AuthScreen
          mode="signin"
          busy={store.authBusy}
          errorMessage={store.authError}
          {...authHandlers}
        />
        <ToastBanner message={store.toastMessage} />
      </>
    );
  }

  if (!store.emailVerified) {
    return (
      <>
        <AuthScreen
          mode="verify-email"
          userEmail={store.firebaseUser.email ?? ''}
          busy={store.authBusy}
          errorMessage={store.authError}
          {...authHandlers}
        />
        <ToastBanner message={store.toastMessage} />
      </>
    );
  }

  if (!currentUser) {
    return (
      <>
        <AuthScreen
          mode="onboarding"
          initialName={store.firebaseUser.displayName ?? ''}
          initialUsername={store.pendingHandle}
          userEmail={store.firebaseUser.email ?? ''}
          busy={store.authBusy}
          errorMessage={store.authError}
          {...authHandlers}
        />
        <ToastBanner message={store.toastMessage} />
      </>
    );
  }

  const myThreads = data.threads
    .filter((t) => t.memberIds.includes(currentUser.id))
    .sort((a, b) => b.lastMessageTime - a.lastMessageTime);

  const activeThread =
    myThreads.find((t) => t.id === store.selectedThreadId) ??
    (isWide ? myThreads[0] ?? null : null);

  const activeMessages = activeThread
    ? data.messages.filter((m) => m.threadId === activeThread.id)
    : [];

  const activeOtherId =
    activeThread && !activeThread.isGroup
      ? activeThread.memberIds.find((id) => id !== currentUser.id) ?? null
      : null;
  const activeFriendship = activeOtherId
    ? friendshipBetween(currentUser.id, activeOtherId, data.friendships)
    : undefined;

  const acceptedFriendUsers = data.users.filter(
    (u) => u.id !== currentUser.id && isFriends(currentUser.id, u.id, data.friendships)
  );
  const myStoriesCount = data.stories.filter((s) => s.userId === currentUser.id).length;
  const mySavedCount = data.messages.filter((m) => m.isSaved).length;

  const unreadChats = myThreads.reduce(
    (sum, t) => sum + (t.unreadByUser[currentUser.id] ?? 0),
    0
  );
  const pendingRequests = data.friendships.filter(
    (f) =>
      f.status === 'pending' &&
      f.requestedBy !== currentUser.id &&
      (f.userA === currentUser.id || f.userB === currentUser.id)
  ).length;

  const viewingUser = store.viewingProfileUserId
    ? data.users.find((u) => u.id === store.viewingProfileUserId) ?? null
    : null;

  const storyAuthor = store.activeStoryAuthorId
    ? data.users.find((u) => u.id === store.activeStoryAuthorId) ?? null
    : null;
  const storyAuthorItems = storyAuthor
    ? data.stories.filter((s) => s.userId === storyAuthor.id)
    : [];

  const editingGroupThread = store.editingGroupThreadId
    ? myThreads.find((t) => t.id === store.editingGroupThreadId) ?? null
    : null;

  const renderCameraOrEditor = () => {
    if (!store.pendingMedia) {
      return (
        <CameraScreen
          onMediaCaptured={store.capturePendingMedia}
          onClose={() => store.selectTab(AppTab.CHATS)}
        />
      );
    }
    return (
      <SnapEditorScreen
        sourceResKey={store.pendingMedia.sourceResKey}
        sourceUri={store.pendingMedia.sourceUri}
        currentUser={currentUser}
        threads={myThreads}
        onDiscard={store.clearPendingMedia}
        onSendSnap={(payload, tids, toStory) => void store.sendSnap(payload, tids, toStory)}
      />
    );
  };

  return (
    <div className="h-full w-full bg-matte-black text-ink-primary flex overflow-hidden">
      {isWide ? (
        <div className="h-full w-full flex overflow-hidden">
          <DesktopNavRail
            activeTab={store.activeTab}
            onSelectTab={store.selectTab}
            unreadChats={unreadChats}
            pendingRequests={pendingRequests}
          />

          <ChatListPane
            currentUser={currentUser}
            users={data.users}
            friendships={data.friendships}
            threads={myThreads}
            messages={data.messages}
            stories={data.stories}
            selectedThreadId={activeThread?.id ?? null}
            searchQuery={store.searchQuery}
            onSearchChange={store.setSearchQuery}
            onSelectThread={(tid) => void store.openThread(tid, false)}
            onOpenStory={store.openStoryForUser}
            onCreateGroup={store.openCreateGroupModal}
            onOpenProfile={() => store.selectTab(AppTab.PROFILE)}
            onOpenFriends={() => store.selectTab(AppTab.FRIENDS)}
            onQuickSnap={() => store.selectTab(AppTab.CAMERA)}
            className="w-[330px] shrink-0"
          />

          <main className="flex-1 h-full min-w-0 overflow-hidden bg-matte-black">
            {store.showAvatarEditor ? (
              <AvatarBuilderScreen
                currentUser={currentUser}
                onRandomize={randomAvatarConfig}
                onSave={(cfg) => void store.saveAvatar(cfg)}
                onBack={store.closeAvatarEditor}
              />
            ) : store.activeTab === AppTab.CHATS ? (
              activeThread ? (
                <ChatRoomPane
                  thread={activeThread}
                  messages={activeMessages}
                  users={data.users}
                  currentUser={currentUser}
                  streakCount={activeFriendship?.streakCount ?? 0}
                  streakExpiringSoon={activeFriendship?.streakExpiringSoon ?? false}
                  replyingTo={store.replyingTo}
                  showBackButton={false}
                  onBack={() => {}}
                  onToggleInfo={store.toggleRightDrawer}
                  onViewProfile={store.openUserProfile}
                  onSendMessage={(text) => void store.sendTextMessage(activeThread.id, text)}
                  onSendSticker={(mood, badge, emoji) =>
                    void store.sendSticker(activeThread.id, mood, badge, emoji)
                  }
                  onToggleSave={(id) => void store.toggleSaveMessage(id)}
                  onSetReply={store.setReplyingTo}
                  onToggleReaction={(id, emoji) => void store.toggleReaction(id, emoji)}
                  onOpenSnap={store.openSnap}
                  onOpenCamera={() => store.selectTab(AppTab.CAMERA)}
                />
              ) : (
                <div className="h-full w-full flex flex-col items-center justify-center text-center p-6">
                  <div className="w-16 h-16 rounded-2xl bg-charcoal-surface border border-subtle-border flex items-center justify-center text-cyber-blue mb-3">
                    <MessageCircle className="w-8 h-8" />
                  </div>
                  <h2 className="text-[17px] font-semibold text-ink-secondary">
                    {t('chats.selectPrompt')}
                  </h2>
                  <button
                    onClick={() => store.selectTab(AppTab.FRIENDS)}
                    className="mt-4 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13.5px] px-5 py-2.5 rounded-full"
                  >
                    {t('chats.goToFriends')}
                  </button>
                </div>
              )
            ) : store.activeTab === AppTab.CAMERA ? (
              renderCameraOrEditor()
            ) : store.activeTab === AppTab.STORIES ? (
              <StoriesScreen
                currentUser={currentUser}
                users={data.users}
                friendships={data.friendships}
                stories={data.stories}
                onOpenStory={store.openStoryForUser}
                onAddStory={() => store.selectTab(AppTab.CAMERA)}
              />
            ) : store.activeTab === AppTab.FRIENDS ? (
              <FriendsScreen
                currentUser={currentUser}
                users={data.users}
                friendships={data.friendships}
                threads={myThreads}
                onAcceptRequest={(id) => void store.acceptFriendRequest(id)}
                onSendRequest={(id) => void store.sendFriendRequest(id)}
                onAddByUsername={(raw) => void store.sendFriendRequestByUsername(raw)}
                onStartChat={(id) => void store.startChatWithFriend(id)}
                onViewProfile={store.openUserProfile}
                onOpenThread={(tid) => void store.openThread(tid, false)}
                onCreateGroup={store.openCreateGroupModal}
              />
            ) : (
              <ProfileScreen
                currentUser={currentUser}
                friendsCount={acceptedFriendUsers.length}
                storiesCount={myStoriesCount}
                savedMessagesCount={mySavedCount}
                onEditProfile={(n, b) => void store.updateProfile(n, b)}
                onOpenAvatarBuilder={store.openAvatarEditor}
                onSignOut={() => void store.signOut()}
                onDeleteAccount={() => void store.deleteActiveAccount()}
              />
            )}
          </main>

          {store.showRightDrawer &&
            store.activeTab === AppTab.CHATS &&
            activeThread &&
            !store.showAvatarEditor && (
              <ChatInfoDrawer
                thread={activeThread}
                messages={activeMessages}
                users={data.users}
                currentUser={currentUser}
                streakCount={activeFriendship?.streakCount ?? 0}
                streakExpiringSoon={activeFriendship?.streakExpiringSoon ?? false}
                onClose={store.toggleRightDrawer}
                onManageGroup={store.openEditGroupModal}
                onViewProfile={store.openUserProfile}
                onOpenSnap={store.openSnap}
                className="w-[292px] shrink-0"
              />
            )}
        </div>
      ) : (
        <div className="h-full w-full flex flex-col overflow-hidden">
          <div className="flex-1 min-h-0 overflow-hidden">
            {store.showAvatarEditor ? (
              <AvatarBuilderScreen
                currentUser={currentUser}
                onRandomize={randomAvatarConfig}
                onSave={(cfg) => void store.saveAvatar(cfg)}
                onBack={store.closeAvatarEditor}
              />
            ) : store.activeTab === AppTab.CAMERA ? (
              renderCameraOrEditor()
            ) : store.activeTab === AppTab.CHATS && store.mobileChatOpen && activeThread ? (
              <ChatRoomPane
                thread={activeThread}
                messages={activeMessages}
                users={data.users}
                currentUser={currentUser}
                streakCount={activeFriendship?.streakCount ?? 0}
                streakExpiringSoon={activeFriendship?.streakExpiringSoon ?? false}
                replyingTo={store.replyingTo}
                showBackButton={true}
                onBack={store.closeMobileChat}
                onToggleInfo={() => setShowMobileInfo(true)}
                onViewProfile={store.openUserProfile}
                onSendMessage={(text) => void store.sendTextMessage(activeThread.id, text)}
                onSendSticker={(mood, badge, emoji) =>
                  void store.sendSticker(activeThread.id, mood, badge, emoji)
                }
                onToggleSave={(id) => void store.toggleSaveMessage(id)}
                onSetReply={store.setReplyingTo}
                onToggleReaction={(id, emoji) => void store.toggleReaction(id, emoji)}
                onOpenSnap={store.openSnap}
                onOpenCamera={() => store.selectTab(AppTab.CAMERA)}
              />
            ) : store.activeTab === AppTab.CHATS ? (
              <ChatListPane
                currentUser={currentUser}
                users={data.users}
                friendships={data.friendships}
                threads={myThreads}
                messages={data.messages}
                stories={data.stories}
                selectedThreadId={activeThread?.id ?? null}
                searchQuery={store.searchQuery}
                onSearchChange={store.setSearchQuery}
                onSelectThread={(tid) => void store.openThread(tid, true)}
                onOpenStory={store.openStoryForUser}
                onCreateGroup={store.openCreateGroupModal}
                onOpenProfile={() => store.selectTab(AppTab.PROFILE)}
                onOpenFriends={() => store.selectTab(AppTab.FRIENDS)}
                onQuickSnap={() => store.selectTab(AppTab.CAMERA)}
                className="w-full"
              />
            ) : store.activeTab === AppTab.STORIES ? (
              <StoriesScreen
                currentUser={currentUser}
                users={data.users}
                friendships={data.friendships}
                stories={data.stories}
                onOpenStory={store.openStoryForUser}
                onAddStory={() => store.selectTab(AppTab.CAMERA)}
              />
            ) : store.activeTab === AppTab.FRIENDS ? (
              <FriendsScreen
                currentUser={currentUser}
                users={data.users}
                friendships={data.friendships}
                threads={myThreads}
                onAcceptRequest={(id) => void store.acceptFriendRequest(id)}
                onSendRequest={(id) => void store.sendFriendRequest(id)}
                onAddByUsername={(raw) => void store.sendFriendRequestByUsername(raw)}
                onStartChat={(id) => void store.startChatWithFriend(id)}
                onViewProfile={store.openUserProfile}
                onOpenThread={(tid) => void store.openThread(tid, true)}
                onCreateGroup={store.openCreateGroupModal}
              />
            ) : (
              <ProfileScreen
                currentUser={currentUser}
                friendsCount={acceptedFriendUsers.length}
                storiesCount={myStoriesCount}
                savedMessagesCount={mySavedCount}
                onEditProfile={(n, b) => void store.updateProfile(n, b)}
                onOpenAvatarBuilder={store.openAvatarEditor}
                onSignOut={() => void store.signOut()}
                onDeleteAccount={() => void store.deleteActiveAccount()}
              />
            )}
          </div>

          {!store.showAvatarEditor &&
            !(store.activeTab === AppTab.CHATS && store.mobileChatOpen) &&
            !(store.activeTab === AppTab.CAMERA && store.pendingMedia) && (
              <MobileBottomNav
                activeTab={store.activeTab}
                onSelectTab={store.selectTab}
                unreadChats={unreadChats}
                pendingRequests={pendingRequests}
              />
            )}

          {showMobileInfo && activeThread && (
            <div className="fixed inset-0 z-40 bg-black/65 flex justify-end">
              <ChatInfoDrawer
                thread={activeThread}
                messages={activeMessages}
                users={data.users}
                currentUser={currentUser}
                streakCount={activeFriendship?.streakCount ?? 0}
                streakExpiringSoon={activeFriendship?.streakExpiringSoon ?? false}
                onClose={() => setShowMobileInfo(false)}
                onManageGroup={(tid) => {
                  setShowMobileInfo(false);
                  store.openEditGroupModal(tid);
                }}
                onViewProfile={(uid) => {
                  setShowMobileInfo(false);
                  store.openUserProfile(uid);
                }}
                onOpenSnap={(msg, replay) => {
                  setShowMobileInfo(false);
                  store.openSnap(msg, replay);
                }}
                className="w-full max-w-[320px] shadow-2xl"
              />
            </div>
          )}
        </div>
      )}

      {store.activeSnapView && (
        <SnapViewerOverlay
          message={store.activeSnapView.message}
          sender={data.users.find((u) => u.id === store.activeSnapView?.message.senderId)}
          isReplay={store.activeSnapView.isReplay}
          onClose={() => void store.closeActiveSnap()}
        />
      )}

      {storyAuthor && storyAuthorItems.length > 0 && (
        <StoryViewerOverlay
          author={storyAuthor}
          stories={storyAuthorItems}
          isMe={storyAuthor.id === currentUser.id}
          onMarkViewed={(id) => void store.markStoryViewed(id)}
          onReply={(aid, cap, text) => void store.replyToStory(aid, cap, text)}
          onClose={store.closeStoryViewer}
        />
      )}

      {store.showGroupModal && (
        <GroupModal
          existingThread={editingGroupThread}
          friends={acceptedFriendUsers}
          currentUserId={currentUser.id}
          onClose={store.closeGroupModal}
          onSave={(t, e, m) => void store.saveGroup(t, e, m)}
        />
      )}

      {viewingUser && (
        <UserProfileModal
          user={viewingUser}
          currentUserId={currentUser.id}
          friendship={friendshipBetween(currentUser.id, viewingUser.id, data.friendships)}
          onClose={store.closeUserProfile}
          onMessage={(id) => void store.startChatWithFriend(id)}
          onSnap={() => {
            store.closeUserProfile();
            store.selectTab(AppTab.CAMERA);
          }}
          onSendFriendRequest={(id) => void store.sendFriendRequest(id)}
          onAcceptFriendRequest={(id) => void store.acceptFriendRequest(id)}
          onRemoveFriend={(id) => void store.removeFriend(id)}
        />
      )}

      <ToastBanner message={store.toastMessage} />
    </div>
  );
}
