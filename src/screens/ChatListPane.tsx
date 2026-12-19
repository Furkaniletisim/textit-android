import React from 'react';
import {
  Camera,
  Flame,
  Plus,
  Search,
  UserPlus,
  Users,
  X,
} from 'lucide-react';
import {
  type ChatMessage,
  type ChatThread,
  formatRelativeTime,
  type Friendship,
  MessageType,
  type StoryItem,
  type UserProfile,
} from '../types/models';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { friendshipBetween } from '../hooks/useTextitStore';
import { useI18n } from '../i18n/LanguageContext';

interface ChatListPaneProps {
  currentUser: UserProfile;
  users: UserProfile[];
  friendships: Friendship[];
  threads: ChatThread[];
  messages: ChatMessage[];
  stories: StoryItem[];
  selectedThreadId: string | null;
  searchQuery: string;
  onSearchChange: (q: string) => void;
  onSelectThread: (threadId: string) => void;
  onOpenStory: (userId: string) => void;
  onCreateGroup: () => void;
  onOpenProfile: () => void;
  onOpenFriends: () => void;
  onQuickSnap: () => void;
  className?: string;
}

export const ChatListPane: React.FC<ChatListPaneProps> = ({
  currentUser,
  users,
  friendships,
  threads,
  messages,
  stories,
  selectedThreadId,
  searchQuery,
  onSearchChange,
  onSelectThread,
  onOpenStory,
  onCreateGroup,
  onOpenProfile,
  onOpenFriends,
  onQuickSnap,
  className = '',
}) => {
  const { t } = useI18n();
  const query = searchQuery.trim().toLowerCase();
  const filteredThreads = threads.filter((t) => {
    if (!query) return true;
    if (t.title.toLowerCase().includes(query)) return true;
    if (t.lastMessagePreview.toLowerCase().includes(query)) return true;
    if (!t.isGroup) {
      const otherId = t.memberIds.find((id) => id !== currentUser.id);
      const other = users.find((u) => u.id === otherId);
      if (other && (other.name.toLowerCase().includes(query) || other.username.toLowerCase().includes(query))) {
        return true;
      }
    }
    return false;
  });

  const acceptedFriendIds = new Set<string>();
  friendships.forEach((f) => {
    if (f.status !== 'accepted') return;
    if (f.userA === currentUser.id) acceptedFriendIds.add(f.userB);
    if (f.userB === currentUser.id) acceptedFriendIds.add(f.userA);
  });

  const myStories = stories.filter((s) => s.userId === currentUser.id);
  const friendStoryAuthors = users.filter(
    (u) =>
      acceptedFriendIds.has(u.id) && stories.some((s) => s.userId === u.id)
  );

  return (
    <aside
      className={`h-full bg-deep-obsidian border-r border-subtle-border flex flex-col ${className}`}
    >
      {/* Header */}
      <div className="px-4 pt-4 pb-3 flex items-center justify-between gap-2">
        <div className="flex items-center gap-2.5 min-w-0">
          <button
            onClick={onOpenProfile}
            className="rounded-full ring-2 ring-transparent hover:ring-cyber-blue/60 transition-all shrink-0"
            title={t('nav.profile')}
          >
            <AvatarArtwork config={currentUser.avatar} className="w-9 h-9" />
          </button>
          <h2 className="text-[22px] font-bold tracking-tight text-ink-primary truncate">
            {t('chats.title')}
          </h2>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <button
            onClick={onCreateGroup}
            title="New group chat"
            className="w-9 h-9 rounded-full bg-charcoal-surface hover:bg-elevated-card border border-subtle-border flex items-center justify-center text-ink-secondary hover:text-ink-primary transition-colors"
          >
            <Users className="w-4 h-4" />
          </button>
          <button
            onClick={onQuickSnap}
            title="Take snap"
            className="w-9 h-9 rounded-full bg-cyber-blue-container hover:bg-cyber-blue border border-cyber-blue/30 flex items-center justify-center text-cyber-blue hover:text-matte-black transition-colors"
          >
            <Camera className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Search */}
      <div className="px-4 pb-3">
        <div className="relative flex items-center">
          <Search className="w-4 h-4 text-ink-tertiary absolute left-3" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder={t('chats.searchPlaceholder')}
            className="w-full bg-charcoal-surface border border-subtle-border focus:border-cyber-blue rounded-[14px] py-2 pl-9 pr-8 text-[13.5px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
          />
          {searchQuery && (
            <button
              onClick={() => onSearchChange('')}
              aria-label="Clear search"
              className="absolute right-2.5 text-ink-tertiary hover:text-ink-primary"
            >
              <X className="w-4 h-4" />
            </button>
          )}
        </div>
      </div>

      {/* Story strip */}
      <div className="px-4 pb-3 flex gap-3 overflow-x-auto no-scrollbar shrink-0 border-b border-subtle-border/60">
        <button
          onClick={() => (myStories.length > 0 ? onOpenStory(currentUser.id) : onQuickSnap())}
          className="flex flex-col items-center gap-1.5 shrink-0 group"
        >
          <div className="relative">
            <div
              className={`p-[2.5px] rounded-full ${
                myStories.length > 0
                  ? 'bg-gradient-to-tr from-cyber-blue to-snap-purple'
                  : 'bg-subtle-border'
              }`}
            >
              <AvatarArtwork
                config={currentUser.avatar}
                className="w-12 h-12 border-2 border-deep-obsidian"
              />
            </div>
            {myStories.length === 0 && (
              <span className="absolute -bottom-0.5 -right-0.5 w-5 h-5 rounded-full bg-cyber-blue text-matte-black flex items-center justify-center border-2 border-deep-obsidian">
                <Plus className="w-3 h-3 stroke-[3]" />
              </span>
            )}
          </div>
          <span className="text-[11px] font-medium text-ink-secondary group-hover:text-ink-primary max-w-[60px] truncate">
            {myStories.length > 0 ? t('chats.yourStory') : t('chats.addStory')}
          </span>
        </button>

        {friendStoryAuthors.map((author) => {
          const authorStories = stories.filter((s) => s.userId === author.id);
          const hasUnviewed = authorStories.some(
            (s) => !s.viewedByIds.includes(currentUser.id)
          );
          return (
            <button
              key={author.id}
              onClick={() => onOpenStory(author.id)}
              className="flex flex-col items-center gap-1.5 shrink-0 group"
            >
              <div
                className={`p-[2.5px] rounded-full ${
                  hasUnviewed
                    ? 'bg-gradient-to-tr from-cyber-blue via-snap-purple to-streak-fire'
                    : 'bg-subtle-border'
                }`}
              >
                <AvatarArtwork
                  config={author.avatar}
                  className="w-12 h-12 border-2 border-deep-obsidian"
                />
              </div>
              <span className="text-[11px] font-medium text-ink-secondary group-hover:text-ink-primary max-w-[60px] truncate">
                {author.name.split(' ')[0]}
              </span>
            </button>
          );
        })}
      </div>

      {/* Threads */}
      <div className="flex-1 overflow-y-auto px-2.5 py-2 space-y-1">
        {filteredThreads.length === 0 ? (
          <div className="h-full min-h-[240px] flex flex-col items-center justify-center text-center px-6">
            <div className="w-12 h-12 rounded-2xl bg-charcoal-surface border border-subtle-border flex items-center justify-center text-cyber-blue mb-3">
              <UserPlus className="w-5 h-5" />
            </div>
            <p className="text-[15px] font-semibold text-ink-primary">
              {searchQuery ? t('chats.noMatching') : t('chats.noChats')}
            </p>
            <p className="mt-1 text-[13px] text-ink-tertiary">
              {searchQuery
                ? t('chats.tryDifferent')
                : t('chats.addFriendPrompt')}
            </p>
            {!searchQuery && (
              <button
                onClick={onOpenFriends}
                className="mt-4 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-semibold text-[13px] px-4 py-2 rounded-full transition-colors"
              >
                {t('chats.findFriends')}
              </button>
            )}
          </div>
        ) : (
          filteredThreads.map((thread) => {
            const selected = selectedThreadId === thread.id;
            const otherId = thread.isGroup
              ? null
              : thread.memberIds.find((id) => id !== currentUser.id) ?? null;
            const other = otherId ? users.find((u) => u.id === otherId) : null;
            const friendship =
              otherId ? friendshipBetween(currentUser.id, otherId, friendships) : undefined;
            const unread = thread.unreadByUser[currentUser.id] ?? 0;

            const threadMessages = messages.filter((m) => m.threadId === thread.id);
            const lastSnap = [...threadMessages]
              .reverse()
              .find((m) => m.type === MessageType.SNAP && m.senderId !== currentUser.id);
            const hasUnopenedSnap =
              lastSnap?.snap && !lastSnap.snap.openedByIds.includes(currentUser.id);

            const displayName = thread.isGroup ? thread.title : other?.name ?? thread.title;
            const previewText = hasUnopenedSnap
              ? t('chats.newSnapTap')
              : thread.lastMessagePreview || t('chats.sayHi');

            return (
              <button
                key={thread.id}
                onClick={() => onSelectThread(thread.id)}
                className={`w-full flex items-center gap-3 p-2.5 rounded-[16px] text-left transition-colors ${
                  selected
                    ? 'bg-elevated-card border border-soft-border'
                    : 'hover:bg-charcoal-surface border border-transparent'
                }`}
              >
                <div className="relative shrink-0">
                  {thread.isGroup ? (
                    <div className="w-12 h-12 rounded-full bg-charcoal-surface border border-subtle-border flex items-center justify-center text-[22px]">
                      {thread.groupEmoji}
                    </div>
                  ) : other ? (
                    <AvatarArtwork
                      config={other.avatar}
                      className="w-12 h-12 border border-subtle-border"
                    />
                  ) : (
                    <div className="w-12 h-12 rounded-full bg-charcoal-surface border border-subtle-border flex items-center justify-center text-ink-secondary font-bold">
                      {displayName.charAt(0)}
                    </div>
                  )}
                  {!thread.isGroup && other?.isOnline && (
                    <span className="absolute bottom-0 right-0 w-3.5 h-3.5 rounded-full bg-online-emerald border-2 border-deep-obsidian" />
                  )}
                  {thread.isGroup && (
                    <span className="absolute -bottom-0.5 -right-0.5 min-w-[18px] h-[18px] px-1 rounded-full bg-elevated-card border border-soft-border text-[9.5px] font-bold text-ink-secondary flex items-center justify-center">
                      {thread.memberIds.length}
                    </span>
                  )}
                </div>

                <div className="flex-1 min-w-0">
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-[14.5px] font-semibold text-ink-primary truncate">
                      {displayName}
                    </span>
                    <span className="text-[11px] text-ink-tertiary shrink-0">
                      {formatRelativeTime(thread.lastMessageTime)}
                    </span>
                  </div>
                  <div className="mt-0.5 flex items-center justify-between gap-2">
                    <span
                      className={`text-[12.5px] truncate flex items-center gap-1 ${
                        hasUnopenedSnap
                          ? 'text-snap-crimson font-semibold'
                          : unread > 0
                            ? 'text-ink-primary font-semibold'
                            : 'text-ink-secondary'
                      }`}
                    >
                      {hasUnopenedSnap && (
                        <span className="w-2.5 h-2.5 rounded-[3px] bg-snap-crimson inline-block shrink-0" />
                      )}
                      <span className="truncate">{previewText}</span>
                    </span>

                    <div className="flex items-center gap-1.5 shrink-0">
                      {friendship && friendship.streakCount > 0 && (
                        <span className="inline-flex items-center gap-0.5 text-[11px] font-bold text-streak-fire">
                          <Flame className="w-3 h-3 fill-streak-fire" />
                          {friendship.streakCount}
                        </span>
                      )}
                      {unread > 0 && (
                        <span className="min-w-[18px] h-[18px] px-1 rounded-full bg-cyber-blue text-matte-black text-[10px] font-bold flex items-center justify-center">
                          {unread}
                        </span>
                      )}
                    </div>
                  </div>
                </div>
              </button>
            );
          })
        )}
      </div>
    </aside>
  );
};
