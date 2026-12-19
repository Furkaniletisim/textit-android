import React, { useState } from 'react';
import {
  Check,
  MessageCircle,
  Search,
  UserPlus,
  Users,
} from 'lucide-react';
import {
  type ChatThread,
  type Friendship,
  type UserProfile,
} from '../types/models';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { friendshipBetween } from '../hooks/useTextitStore';
import { useI18n } from '../i18n/LanguageContext';

interface FriendsScreenProps {
  currentUser: UserProfile;
  users: UserProfile[];
  friendships: Friendship[];
  threads: ChatThread[];
  onAcceptRequest: (userId: string) => void;
  onSendRequest: (userId: string) => void;
  onAddByUsername: (raw: string) => void;
  onStartChat: (userId: string) => void;
  onViewProfile: (userId: string) => void;
  onOpenThread: (threadId: string) => void;
  onCreateGroup: () => void;
}

export const FriendsScreen: React.FC<FriendsScreenProps> = ({
  currentUser,
  users,
  friendships,
  threads,
  onAcceptRequest,
  onSendRequest,
  onAddByUsername,
  onStartChat,
  onViewProfile,
  onOpenThread,
  onCreateGroup,
}) => {
  const { t } = useI18n();
  const [usernameQuery, setUsernameQuery] = useState('');

  const incoming = users.filter((u) => {
    if (u.id === currentUser.id) return false;
    const f = friendshipBetween(currentUser.id, u.id, friendships);
    return f?.status === 'pending' && f.requestedBy !== currentUser.id;
  });

  const friends = users.filter((u) => {
    if (u.id === currentUser.id) return false;
    return friendshipBetween(currentUser.id, u.id, friendships)?.status === 'accepted';
  });

  const discover = users.filter((u) => {
    if (u.id === currentUser.id) return false;
    const f = friendshipBetween(currentUser.id, u.id, friendships);
    return !f || (f.status === 'pending' && f.requestedBy === currentUser.id);
  });

  const groups = threads.filter((t) => t.isGroup);

  const handleAddSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!usernameQuery.trim()) return;
    onAddByUsername(usernameQuery);
    setUsernameQuery('');
  };

  return (
    <div className="h-full w-full bg-matte-black overflow-y-auto p-4 sm:p-6">
      <div className="max-w-3xl mx-auto space-y-6">
        <div className="flex items-center justify-between gap-3">
          <div>
            <h1 className="text-[26px] font-bold tracking-tight text-ink-primary">{t('friends.title')}</h1>
            <p className="text-[13.5px] text-ink-secondary">
              {t('friends.subtitle')}
            </p>
          </div>
          <button
            onClick={onCreateGroup}
            className="inline-flex items-center gap-1.5 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13px] px-4 py-2.5 rounded-full transition-colors"
          >
            <Users className="w-4 h-4" />
            {t('friends.newGroup')}
          </button>
        </div>

        {/* Add by username */}
        <form onSubmit={handleAddSubmit} className="flex gap-2">
          <div className="relative flex-1 flex items-center">
            <Search className="w-4 h-4 text-ink-tertiary absolute left-3.5" />
            <input
              type="text"
              value={usernameQuery}
              onChange={(e) => setUsernameQuery(e.target.value)}
              placeholder={t('friends.findPlaceholder')}
              className="w-full bg-charcoal-surface border border-subtle-border focus:border-cyber-blue rounded-[14px] py-2.5 pl-10 pr-4 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none"
            />
          </div>
          <button
            type="submit"
            disabled={!usernameQuery.trim()}
            className="bg-cyber-blue hover:bg-cyber-blue-dim disabled:opacity-40 text-matte-black font-bold text-[13.5px] px-5 rounded-[14px] transition-colors"
          >
            {t('common.add')}
          </button>
        </form>

        {/* Incoming requests */}
        {incoming.length > 0 && (
          <section>
            <h2 className="text-[13px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2.5 px-1">
              {t('friends.requests')} ({incoming.length})
            </h2>
            <div className="space-y-2">
              {incoming.map((req) => (
                <div
                  key={req.id}
                  className="bg-charcoal-surface border border-cyber-blue/35 rounded-[18px] p-3.5 flex items-center justify-between gap-3"
                >
                  <button
                    onClick={() => onViewProfile(req.id)}
                    className="flex items-center gap-3 min-w-0 text-left"
                  >
                    <AvatarArtwork config={req.avatar} className="w-11 h-11" />
                    <div className="min-w-0">
                      <p className="text-[14.5px] font-semibold text-ink-primary truncate">
                        {req.name}
                      </p>
                      <p className="text-[12px] text-cyber-blue truncate">{req.username}</p>
                    </div>
                  </button>
                  <button
                    onClick={() => onAcceptRequest(req.id)}
                    className="inline-flex items-center gap-1 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[12.5px] px-3.5 py-2 rounded-full shrink-0"
                  >
                    <Check className="w-3.5 h-3.5 stroke-[3]" />
                    {t('friends.accept')}
                  </button>
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Groups */}
        {groups.length > 0 && (
          <section>
            <h2 className="text-[13px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2.5 px-1">
              {t('friends.groups')} ({groups.length})
            </h2>
            <div className="space-y-2">
              {groups.map((grp) => (
                <button
                  key={grp.id}
                  onClick={() => onOpenThread(grp.id)}
                  className="w-full bg-charcoal-surface hover:bg-elevated-card border border-subtle-border rounded-[18px] p-3.5 flex items-center justify-between gap-3 text-left transition-colors"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <div className="w-11 h-11 rounded-full bg-elevated-card border border-soft-border flex items-center justify-center text-[22px] shrink-0">
                      {grp.groupEmoji}
                    </div>
                    <div className="min-w-0">
                      <p className="text-[14.5px] font-semibold text-ink-primary truncate">
                        {grp.title}
                      </p>
                      <p className="text-[12px] text-ink-tertiary">
                        {grp.memberIds.length} {t('common.members')}
                      </p>
                    </div>
                  </div>
                  <span className="text-[12px] font-semibold text-cyber-blue shrink-0">
                    {t('friends.openGroup')}
                  </span>
                </button>
              ))}
            </div>
          </section>
        )}

        {/* Accepted friends */}
        <section>
          <h2 className="text-[13px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2.5 px-1">
            {t('friends.yourFriends')} ({friends.length})
          </h2>
          {friends.length === 0 ? (
            <div className="bg-charcoal-surface border border-subtle-border rounded-[18px] p-6 text-center text-[13px] text-ink-tertiary">
              {t('friends.noneYet')}
            </div>
          ) : (
            <div className="space-y-2">
              {friends.map((friend) => (
                <div
                  key={friend.id}
                  className="bg-charcoal-surface border border-subtle-border rounded-[18px] p-3.5 flex items-center justify-between gap-3"
                >
                  <button
                    onClick={() => onViewProfile(friend.id)}
                    className="flex items-center gap-3 min-w-0 text-left"
                  >
                    <div className="relative">
                      <AvatarArtwork config={friend.avatar} className="w-11 h-11" />
                      {friend.isOnline && (
                        <span className="absolute bottom-0 right-0 w-3 h-3 rounded-full bg-online-emerald border-2 border-charcoal-surface" />
                      )}
                    </div>
                    <div className="min-w-0">
                      <p className="text-[14.5px] font-semibold text-ink-primary truncate">
                        {friend.name}
                      </p>
                      <p className="text-[12px] text-ink-secondary truncate">{friend.username}</p>
                    </div>
                  </button>
                  <button
                    onClick={() => onStartChat(friend.id)}
                    className="inline-flex items-center gap-1.5 bg-elevated-card hover:bg-soft-border/60 border border-soft-border text-ink-primary font-semibold text-[12.5px] px-3.5 py-2 rounded-full shrink-0"
                  >
                    <MessageCircle className="w-3.5 h-3.5 text-cyber-blue" />
                    {t('friends.chat')}
                  </button>
                </div>
              ))}
            </div>
          )}
        </section>

        {/* People on Textit */}
        <section>
          <h2 className="text-[13px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2.5 px-1">
            {t('friends.people')}
          </h2>
          {discover.length === 0 ? (
            <div className="bg-charcoal-surface border border-subtle-border rounded-[18px] p-6 text-center text-[13px] text-ink-tertiary">
              {t('friends.noOthers')}
            </div>
          ) : (
            <div className="space-y-2">
              {discover.map((u) => {
                const pending = friendshipBetween(currentUser.id, u.id, friendships)?.status === 'pending';
                return (
                  <div
                    key={u.id}
                    className="bg-charcoal-surface border border-subtle-border rounded-[18px] p-3.5 flex items-center justify-between gap-3"
                  >
                    <button
                      onClick={() => onViewProfile(u.id)}
                      className="flex items-center gap-3 min-w-0 text-left"
                    >
                      <AvatarArtwork config={u.avatar} className="w-11 h-11" />
                      <div className="min-w-0">
                        <p className="text-[14.5px] font-semibold text-ink-primary truncate">
                          {u.name}
                        </p>
                        <p className="text-[12px] text-ink-tertiary truncate">{u.username}</p>
                      </div>
                    </button>
                    <button
                      disabled={pending}
                      onClick={() => onSendRequest(u.id)}
                      className={`inline-flex items-center gap-1 text-[12.5px] font-bold px-3.5 py-2 rounded-full shrink-0 transition-colors ${
                        pending
                          ? 'bg-elevated-card text-ink-tertiary border border-subtle-border'
                          : 'bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black'
                      }`}
                    >
                      <UserPlus className="w-3.5 h-3.5" />
                      {pending ? t('friends.sent') : t('common.add')}
                    </button>
                  </div>
                );
              })}
            </div>
          )}
        </section>
      </div>
    </div>
  );
};
