import React from 'react';
import {
  Bookmark,
  Camera,
  Crown,
  Flame,
  Settings,
  X,
  Zap,
} from 'lucide-react';
import {
  type ChatMessage,
  type ChatThread,
  formatRelativeTime,
  MessageType,
  type UserProfile,
} from '../types/models';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { useI18n } from '../i18n/LanguageContext';

interface ChatInfoDrawerProps {
  thread: ChatThread;
  messages: ChatMessage[];
  users: UserProfile[];
  currentUser: UserProfile;
  streakCount: number;
  streakExpiringSoon: boolean;
  onClose: () => void;
  onManageGroup: (threadId: string) => void;
  onViewProfile: (userId: string) => void;
  onOpenSnap: (message: ChatMessage, isReplay?: boolean) => void;
  className?: string;
}

export const ChatInfoDrawer: React.FC<ChatInfoDrawerProps> = ({
  thread,
  messages,
  users,
  currentUser,
  streakCount,
  streakExpiringSoon,
  onClose,
  onManageGroup,
  onViewProfile,
  onOpenSnap,
  className = '',
}) => {
  const { t } = useI18n();
  const otherId = thread.isGroup
    ? null
    : thread.memberIds.find((id) => id !== currentUser.id) ?? null;
  const friend = otherId ? users.find((u) => u.id === otherId) : null;
  const members = thread.memberIds
    .map((id) => users.find((u) => u.id === id))
    .filter((u): u is UserProfile => Boolean(u));

  const sharedSnaps = messages.filter((m) => m.type === MessageType.SNAP && m.snap);
  const savedMessages = messages.filter((m) => m.isSaved);

  return (
    <aside
      className={`h-full bg-deep-obsidian border-l border-subtle-border flex flex-col overflow-hidden ${className}`}
    >
      <div className="shrink-0 h-[66px] px-4 border-b border-subtle-border flex items-center justify-between">
        <h3 className="text-[15.5px] font-semibold text-ink-primary">
          {thread.isGroup ? t('info.groupInfo') : t('info.profileChat')}
        </h3>
        <button
          onClick={onClose}
          aria-label={t('common.close')}
          className="w-8 h-8 rounded-full hover:bg-charcoal-surface flex items-center justify-center text-ink-secondary hover:text-ink-primary"
        >
          <X className="w-4 h-4" />
        </button>
      </div>

      <div className="flex-1 overflow-y-auto p-4 space-y-5">
        {/* Profile / Group Summary */}
        <div className="bg-charcoal-surface border border-subtle-border rounded-[20px] p-4 flex flex-col items-center text-center">
          {thread.isGroup ? (
            <>
              <div className="w-16 h-16 rounded-full bg-elevated-card border border-soft-border flex items-center justify-center text-[32px]">
                {thread.groupEmoji}
              </div>
              <h4 className="mt-3 text-[17px] font-bold text-ink-primary">{thread.title}</h4>
              <p className="text-[12px] text-ink-tertiary">{thread.memberIds.length} {t('common.members')}</p>
              <button
                onClick={() => onManageGroup(thread.id)}
                className="mt-3 inline-flex items-center gap-1.5 bg-elevated-card hover:bg-soft-border/60 border border-soft-border rounded-full px-3.5 py-1.5 text-[12px] font-semibold text-ink-primary transition-colors"
              >
                <Settings className="w-3.5 h-3.5" />
                {t('info.manageGroup')}
              </button>
            </>
          ) : friend ? (
            <>
              <button onClick={() => onViewProfile(friend.id)}>
                <AvatarArtwork
                  config={friend.avatar}
                  className="w-18 h-18 border border-subtle-border"
                />
              </button>
              <h4 className="mt-3 text-[17px] font-bold text-ink-primary">{friend.name}</h4>
              <p className="text-[12px] text-cyber-blue">{friend.username}</p>
              {friend.bio && (
                <p className="mt-1.5 text-[12.5px] text-ink-secondary">{friend.bio}</p>
              )}
              <div className="mt-2.5 inline-flex items-center gap-1.5 bg-matte-black/70 border border-subtle-border rounded-full px-3 py-1">
                <Zap className="w-3 h-3 text-cyber-blue" />
                <span className="text-[11.5px] font-medium text-ink-primary">
                  {t('common.score')} {friend.snapScore.toLocaleString()}
                </span>
              </div>
            </>
          ) : null}
        </div>

        {/* Streak card */}
        {!thread.isGroup && streakCount > 0 && (
          <div className="bg-streak-fire-container border border-streak-fire/30 rounded-[18px] p-3.5 flex items-center gap-3">
            <div className="w-10 h-10 rounded-full bg-streak-fire/20 flex items-center justify-center shrink-0">
              <Flame className="w-5 h-5 text-streak-fire fill-streak-fire" />
            </div>
            <div>
              <p className="text-[13.5px] font-bold text-ink-primary">
                {streakCount} {t('info.dayStreak')}
              </p>
              <p className="text-[11.5px] text-ink-secondary">
                {streakExpiringSoon
                  ? t('info.streakExpiring')
                  : t('info.streakActive')}
              </p>
            </div>
          </div>
        )}

        {/* Group members */}
        {thread.isGroup && (
          <div>
            <h5 className="text-[12px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2.5 px-1">
              Members ({members.length})
            </h5>
            <div className="space-y-1.5">
              {members.map((m) => (
                <button
                  key={m.id}
                  onClick={() => onViewProfile(m.id)}
                  className="w-full flex items-center gap-2.5 p-2 rounded-[14px] hover:bg-charcoal-surface transition-colors text-left"
                >
                  <AvatarArtwork config={m.avatar} className="w-9 h-9" />
                  <div className="min-w-0 flex-1">
                    <p className="text-[13px] font-semibold text-ink-primary truncate">
                      {m.name} {m.id === currentUser.id ? '(You)' : ''}
                    </p>
                    <p className="text-[11px] text-ink-tertiary truncate">{m.username}</p>
                  </div>
                  {thread.adminId === m.id && (
                    <span className="inline-flex items-center gap-1 text-[10px] font-semibold text-warning-amber bg-warning-amber/10 border border-warning-amber/30 rounded-full px-2 py-0.5">
                      <Crown className="w-2.5 h-2.5" />
                      {t('common.admin')}
                    </span>
                  )}
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Shared snaps */}
        <div>
          <h5 className="text-[12px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2.5 px-1">
            {t('info.sharedSnaps')} ({sharedSnaps.length})
          </h5>
          {sharedSnaps.length === 0 ? (
            <div className="bg-charcoal-surface border border-subtle-border rounded-[14px] p-3 text-[12.5px] text-ink-tertiary">
              {t('info.noSnaps')}
            </div>
          ) : (
            <div className="space-y-1.5">
              {sharedSnaps.slice(-6).reverse().map((m) => {
                const opened = m.snap?.openedByIds.includes(currentUser.id);
                return (
                  <button
                    key={m.id}
                    onClick={() => onOpenSnap(m, false)}
                    className="w-full flex items-center gap-2.5 p-2 rounded-[12px] bg-charcoal-surface hover:bg-elevated-card border border-subtle-border transition-colors text-left"
                  >
                    <div
                      className={`w-8 h-8 rounded-[9px] flex items-center justify-center shrink-0 ${
                        opened
                          ? 'bg-elevated-card text-ink-tertiary'
                          : 'bg-snap-crimson-container text-snap-crimson'
                      }`}
                    >
                      <Camera className="w-3.5 h-3.5" />
                    </div>
                    <div className="min-w-0 flex-1">
                      <p className="text-[12.5px] font-semibold text-ink-primary truncate">
                        {m.senderName.split(' ')[0]}
                      </p>
                      <p className="text-[11px] text-ink-tertiary">
                        {opened ? t('info.opened') : t('common.new')} • {formatRelativeTime(m.timestamp)}
                      </p>
                    </div>
                  </button>
                );
              })}
            </div>
          )}
        </div>

        {/* Saved messages */}
        <div>
          <h5 className="text-[12px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2.5 px-1">
            {t('info.savedInChat')} ({savedMessages.length})
          </h5>
          {savedMessages.length === 0 ? (
            <div className="bg-charcoal-surface border border-subtle-border rounded-[14px] p-3 text-[12.5px] text-ink-tertiary">
              {t('info.noSaved')}
            </div>
          ) : (
            <div className="space-y-1.5">
              {savedMessages.map((m) => (
                <div
                  key={m.id}
                  className="bg-charcoal-surface border border-subtle-border rounded-[12px] p-2.5"
                >
                  <div className="flex items-center justify-between gap-2 text-[11px] text-ink-tertiary mb-0.5">
                    <span className="font-semibold text-cyber-blue flex items-center gap-1">
                      <Bookmark className="w-2.5 h-2.5 fill-current" />
                      {m.senderName.split(' ')[0]}
                    </span>
                    <span>{formatRelativeTime(m.timestamp)}</span>
                  </div>
                  <p className="text-[12.5px] text-ink-primary break-words">{m.text}</p>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </aside>
  );
};
