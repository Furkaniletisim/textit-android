import React, { useEffect, useRef, useState } from 'react';
import {
  Bookmark,
  Camera,
  ChevronLeft,
  Flame,
  Info,
  Reply,
  RotateCcw,
  Send,
  Smile,
  X,
} from 'lucide-react';
import {
  AvatarMood,
  AVATAR_MOOD_META,
  type ChatMessage,
  type ChatThread,
  formatRelativeTime,
  MessageType,
  type UserProfile,
} from '../types/models';
import { QUICK_REACTION_EMOJIS } from '../lib/avatarPresets';
import { AvatarArtwork, AvatarMoodSticker } from '../components/AvatarCanvas';
import { useI18n } from '../i18n/LanguageContext';

interface ChatRoomPaneProps {
  thread: ChatThread;
  messages: ChatMessage[];
  users: UserProfile[];
  currentUser: UserProfile;
  streakCount: number;
  streakExpiringSoon: boolean;
  replyingTo: ChatMessage | null;
  showBackButton: boolean;
  onBack: () => void;
  onToggleInfo: () => void;
  onViewProfile: (userId: string) => void;
  onSendMessage: (text: string) => void;
  onSendSticker: (mood: AvatarMood, badgeText: string, emoji: string) => void;
  onToggleSave: (messageId: string) => void;
  onSetReply: (message: ChatMessage | null) => void;
  onToggleReaction: (messageId: string, emoji: string) => void;
  onOpenSnap: (message: ChatMessage, isReplay?: boolean) => void;
  onOpenCamera: () => void;
}

export const ChatRoomPane: React.FC<ChatRoomPaneProps> = ({
  thread,
  messages,
  users,
  currentUser,
  streakCount,
  streakExpiringSoon,
  replyingTo,
  showBackButton,
  onBack,
  onToggleInfo,
  onViewProfile,
  onSendMessage,
  onSendSticker,
  onToggleSave,
  onSetReply,
  onToggleReaction,
  onOpenSnap,
  onOpenCamera,
}) => {
  const { t } = useI18n();
  const [draft, setDraft] = useState('');
  const [showStickers, setShowStickers] = useState(false);
  const [activeActionId, setActiveActionId] = useState<string | null>(null);
  const scrollEndRef = useRef<HTMLDivElement | null>(null);

  const otherId = thread.isGroup
    ? null
    : thread.memberIds.find((id) => id !== currentUser.id) ?? null;
  const friend = otherId ? users.find((u) => u.id === otherId) : null;
  const headerTitle = thread.isGroup ? thread.title : friend?.name ?? thread.title;

  useEffect(() => {
    scrollEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length, thread.id]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!draft.trim()) return;
    onSendMessage(draft);
    setDraft('');
    setShowStickers(false);
  };

  return (
    <div className="h-full w-full flex flex-col bg-matte-black">
      {/* Header */}
      <header className="shrink-0 h-[66px] px-3 sm:px-4 bg-deep-obsidian border-b border-subtle-border flex items-center justify-between gap-2">
        <div className="flex items-center gap-2.5 min-w-0">
          {showBackButton && (
            <button
              onClick={onBack}
              aria-label={t('common.back')}
              className="w-9 h-9 rounded-full hover:bg-charcoal-surface flex items-center justify-center text-ink-secondary hover:text-ink-primary shrink-0"
            >
              <ChevronLeft className="w-5 h-5" />
            </button>
          )}

          <button
            onClick={() => (friend ? onViewProfile(friend.id) : onToggleInfo())}
            className="flex items-center gap-2.5 min-w-0 text-left group"
          >
            {thread.isGroup ? (
              <div className="w-10 h-10 rounded-full bg-charcoal-surface border border-subtle-border flex items-center justify-center text-[20px] shrink-0">
                {thread.groupEmoji}
              </div>
            ) : friend ? (
              <div className="relative shrink-0">
                <AvatarArtwork
                  config={friend.avatar}
                  className="w-10 h-10 border border-subtle-border group-hover:border-cyber-blue/60 transition-colors"
                />
                {friend.isOnline && (
                  <span className="absolute bottom-0 right-0 w-3 h-3 rounded-full bg-online-emerald border-2 border-deep-obsidian" />
                )}
              </div>
            ) : null}

            <div className="min-w-0">
              <h3 className="text-[15.5px] font-semibold text-ink-primary truncate group-hover:text-cyber-blue transition-colors">
                {headerTitle}
              </h3>
              <p className="text-[11.5px] text-ink-tertiary truncate">
                {thread.isGroup
                  ? `${thread.memberIds.length} ${t('common.members')}`
                  : friend
                    ? `${friend.username} • ${t('chats.tapForProfile')}`
                    : 'Direct message'}
              </p>
            </div>
          </button>
        </div>

        <div className="flex items-center gap-2 shrink-0">
          {!thread.isGroup && streakCount > 0 && (
            <div
              className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[12px] font-bold border ${
                streakExpiringSoon
                  ? 'bg-streak-fire-container border-warning-amber/40 text-warning-amber'
                  : 'bg-streak-fire-container border-streak-fire/35 text-streak-fire'
              }`}
            >
              <Flame className="w-3.5 h-3.5 fill-current" />
              {streakCount}
            </div>
          )}
          <button
            onClick={onToggleInfo}
            title="Chat info"
            className="w-9 h-9 rounded-full bg-charcoal-surface hover:bg-elevated-card border border-subtle-border flex items-center justify-center text-ink-secondary hover:text-ink-primary transition-colors"
          >
            <Info className="w-4 h-4" />
          </button>
        </div>
      </header>

      {/* Messages */}
      <div
        className="flex-1 overflow-y-auto px-3 sm:px-5 py-4 space-y-3"
        onClick={() => setActiveActionId(null)}
      >
        {messages.length === 0 ? (
          <div className="h-full flex flex-col items-center justify-center text-center py-10">
            <div className="w-16 h-16 rounded-full bg-charcoal-surface border border-subtle-border flex items-center justify-center text-[26px] mb-3">
              {thread.isGroup ? thread.groupEmoji : '👋'}
            </div>
            <p className="text-[15px] font-semibold text-ink-primary">
              {t('chats.sayHi')}
            </p>
            <p className="mt-1 text-[13px] text-ink-tertiary">
              {t('chats.sendPrompt')}
            </p>
          </div>
        ) : (
          messages.map((msg) => {
            if (msg.type === MessageType.SYSTEM) {
              return (
                <div key={msg.id} className="flex justify-center py-1">
                  <span className="text-[11.5px] font-medium text-ink-tertiary bg-charcoal-surface border border-subtle-border rounded-full px-3 py-1">
                    {msg.text}
                  </span>
                </div>
              );
            }

            const isMe = msg.senderId === currentUser.id;
            const sender = users.find((u) => u.id === msg.senderId);
            const showActions = activeActionId === msg.id;
            const reactionEntries = Object.entries(msg.reactions).filter(([, c]) => c > 0);

            if (msg.type === MessageType.SNAP && msg.snap) {
              const snap = msg.snap;
              const opened = snap.openedByIds.includes(currentUser.id);
              const replayed = snap.replayedByIds.includes(currentUser.id);
              const timerLabel = snap.timerSeconds === 0 ? '∞' : `${snap.timerSeconds}s`;

              return (
                <div
                  key={msg.id}
                  className={`flex flex-col ${isMe ? 'items-end' : 'items-start'}`}
                >
                  <div className="flex items-end gap-2 max-w-[82%] sm:max-w-[360px]">
                    {!isMe && sender && (
                      <button onClick={() => onViewProfile(sender.id)} className="shrink-0">
                        <AvatarArtwork config={sender.avatar} className="w-7 h-7" />
                      </button>
                    )}

                    <div
                      className={`rounded-[18px] border px-3.5 py-2.5 flex items-center gap-3 ${
                        isMe
                          ? 'bg-charcoal-surface border-subtle-border'
                          : opened
                            ? 'bg-charcoal-surface border-subtle-border'
                            : 'bg-snap-crimson-container border-snap-crimson/40'
                      }`}
                    >
                      <button
                        onClick={(e) => {
                          e.stopPropagation();
                          if (isMe) {
                            onOpenSnap(msg, false);
                          } else {
                            onOpenSnap(msg, opened && !replayed);
                          }
                        }}
                        className="flex items-center gap-3 text-left"
                      >
                        <div
                          className={`w-9 h-9 rounded-[11px] flex items-center justify-center shrink-0 ${
                            isMe
                              ? 'bg-cyber-blue-container text-cyber-blue'
                              : opened
                                ? 'bg-elevated-card text-ink-tertiary'
                                : 'bg-snap-crimson text-white'
                          }`}
                        >
                          <Camera className="w-4 h-4" />
                        </div>
                        <div>
                          <div className="text-[13.5px] font-semibold text-ink-primary">
                            {isMe
                              ? t('chats.sentSnap')
                              : opened
                                ? t('chats.openedSnap')
                                : t('chats.tapViewSnap')}
                          </div>
                          <div className="text-[11px] text-ink-tertiary flex items-center gap-1.5">
                            <span>{timerLabel}</span>
                            <span>•</span>
                            <span>{formatRelativeTime(msg.timestamp)}</span>
                          </div>
                        </div>
                      </button>

                      {!isMe && opened && !replayed && (
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            onOpenSnap(msg, true);
                          }}
                          title={t('chats.replay')}
                          className="ml-1 px-2 py-1 rounded-full bg-elevated-card border border-soft-border text-[11px] font-semibold text-cyber-blue flex items-center gap-1 hover:bg-cyber-blue hover:text-matte-black transition-colors"
                        >
                          <RotateCcw className="w-3 h-3" />
                          {t('chats.replay')}
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              );
            }

            if (msg.type === MessageType.STICKER && msg.stickerMood && sender) {
              return (
                <div
                  key={msg.id}
                  className={`flex flex-col ${isMe ? 'items-end' : 'items-start'}`}
                >
                  <div className="flex items-end gap-2">
                    {!isMe && (
                      <button onClick={() => onViewProfile(sender.id)} className="shrink-0">
                        <AvatarArtwork config={sender.avatar} className="w-7 h-7" />
                      </button>
                    )}
                    <button
                      onClick={(e) => {
                        e.stopPropagation();
                        setActiveActionId(showActions ? null : msg.id);
                      }}
                      className="flex flex-col items-center"
                    >
                      <AvatarMoodSticker
                        config={sender.avatar}
                        mood={msg.stickerMood}
                        sizePx={92}
                      />
                      <span className="mt-1 text-[10px] text-ink-tertiary">
                        {formatRelativeTime(msg.timestamp)}
                      </span>
                    </button>
                  </div>
                </div>
              );
            }

            // Text message
            return (
              <div
                key={msg.id}
                className={`flex flex-col ${isMe ? 'items-end' : 'items-start'}`}
              >
                {thread.isGroup && !isMe && (
                  <span className="text-[11px] font-medium text-ink-tertiary mb-0.5 ml-9">
                    {msg.senderName}
                  </span>
                )}
                <div className="flex items-end gap-2 max-w-[85%] sm:max-w-[70%]">
                  {!isMe && sender && (
                    <button onClick={() => onViewProfile(sender.id)} className="shrink-0">
                      <AvatarArtwork config={sender.avatar} className="w-7 h-7" />
                    </button>
                  )}

                  <div className="flex flex-col">
                    <button
                      onClick={(e) => {
                        e.stopPropagation();
                        setActiveActionId(showActions ? null : msg.id);
                      }}
                      className={`text-left rounded-[18px] px-3.5 py-2.5 border transition-colors ${
                        isMe
                          ? 'bg-cyber-blue-container border-cyber-blue/30 text-ink-primary'
                          : 'bg-charcoal-surface border-subtle-border text-ink-primary'
                      } ${msg.isSaved ? 'ring-1 ring-cyber-blue/70' : ''}`}
                    >
                      {msg.replyPreview && (
                        <div className="mb-1.5 pl-2 border-l-2 border-cyber-blue/70 text-[11.5px] text-ink-secondary">
                          <span className="font-semibold text-ice-blue">
                            {msg.replySenderName ?? 'Reply'}:{' '}
                          </span>
                          <span className="italic">{msg.replyPreview}</span>
                        </div>
                      )}
                      <p className="text-[14px] leading-relaxed whitespace-pre-wrap break-words">
                        {msg.text}
                      </p>
                      <div className="mt-1 flex items-center justify-end gap-1.5 text-[10px] text-ink-tertiary">
                        {msg.isSaved && <Bookmark className="w-2.5 h-2.5 text-cyber-blue fill-cyber-blue" />}
                        <span>{formatRelativeTime(msg.timestamp)}</span>
                      </div>
                    </button>

                    {/* Reactions */}
                    {reactionEntries.length > 0 && (
                      <div className={`mt-1 flex flex-wrap gap-1 ${isMe ? 'justify-end' : 'justify-start'}`}>
                        {reactionEntries.map(([emoji]) => (
                          <button
                            key={emoji}
                            onClick={(e) => {
                              e.stopPropagation();
                              onToggleReaction(msg.id, emoji);
                            }}
                            className="bg-elevated-card border border-soft-border rounded-full px-2 py-0.5 text-[12px]"
                          >
                            {emoji}
                          </button>
                        ))}
                      </div>
                    )}

                    {/* Action bar */}
                    {showActions && (
                      <div
                        onClick={(e) => e.stopPropagation()}
                        className={`mt-1.5 flex items-center gap-1 bg-elevated-card border border-soft-border rounded-full px-2 py-1 shadow-lg ${
                          isMe ? 'self-end' : 'self-start'
                        }`}
                      >
                        {QUICK_REACTION_EMOJIS.map((emoji) => (
                          <button
                            key={emoji}
                            onClick={() => {
                              onToggleReaction(msg.id, emoji);
                              setActiveActionId(null);
                            }}
                            className="w-7 h-7 rounded-full hover:bg-charcoal-surface flex items-center justify-center text-[14px]"
                          >
                            {emoji}
                          </button>
                        ))}
                        <span className="w-px h-4 bg-soft-border mx-0.5" />
                        <button
                          onClick={() => {
                            onSetReply(msg);
                            setActiveActionId(null);
                          }}
                          title="Reply"
                          className="w-7 h-7 rounded-full hover:bg-charcoal-surface flex items-center justify-center text-ink-secondary hover:text-ink-primary"
                        >
                          <Reply className="w-3.5 h-3.5" />
                        </button>
                        <button
                          onClick={() => {
                            onToggleSave(msg.id);
                            setActiveActionId(null);
                          }}
                          title={msg.isSaved ? 'Unsave' : 'Save'}
                          className={`w-7 h-7 rounded-full hover:bg-charcoal-surface flex items-center justify-center ${
                            msg.isSaved ? 'text-cyber-blue' : 'text-ink-secondary hover:text-ink-primary'
                          }`}
                        >
                          <Bookmark className={`w-3.5 h-3.5 ${msg.isSaved ? 'fill-current' : ''}`} />
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            );
          })
        )}
        <div ref={scrollEndRef} />
      </div>

      {/* Sticker drawer */}
      {showStickers && (
        <div className="shrink-0 bg-deep-obsidian border-t border-subtle-border px-4 py-3">
          <div className="flex items-center justify-between mb-2">
            <span className="text-[12px] font-semibold text-ink-primary">
              {t('chats.yourStickers')} <span className="text-ink-tertiary font-normal">• {t('chats.tapToSend')}</span>
            </span>
            <button
              onClick={() => setShowStickers(false)}
              className="text-ink-tertiary hover:text-ink-primary"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
          <div className="flex gap-3 overflow-x-auto no-scrollbar pb-1">
            {Object.values(AvatarMood).map((mood) => {
              const meta = AVATAR_MOOD_META[mood];
              return (
                <button
                  key={mood}
                  onClick={() => {
                    onSendSticker(mood, meta.badgeText, meta.emoji);
                    setShowStickers(false);
                  }}
                  className="shrink-0 flex flex-col items-center gap-1 p-1.5 rounded-2xl hover:bg-charcoal-surface transition-colors"
                >
                  <AvatarMoodSticker config={currentUser.avatar} mood={mood} sizePx={68} />
                  <span className="text-[11px] font-medium text-ink-secondary">
                    {meta.label}
                  </span>
                </button>
              );
            })}
          </div>
        </div>
      )}

      {/* Reply bar */}
      {replyingTo && (
        <div className="shrink-0 bg-deep-obsidian border-t border-subtle-border px-4 py-2 flex items-center justify-between gap-2">
          <div className="min-w-0 border-l-2 border-cyber-blue pl-2.5">
            <p className="text-[11.5px] font-semibold text-cyber-blue">
              {t('chats.replyingTo')} {replyingTo.senderName}
            </p>
            <p className="text-[12px] text-ink-secondary truncate">
              {replyingTo.type === MessageType.SNAP
                ? 'Snap'
                : replyingTo.type === MessageType.STICKER
                  ? 'Sticker'
                  : replyingTo.text}
            </p>
          </div>
          <button
            onClick={() => onSetReply(null)}
            aria-label="Cancel reply"
            className="text-ink-tertiary hover:text-ink-primary"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Composer */}
      <form
        onSubmit={handleSubmit}
        className="shrink-0 bg-deep-obsidian border-t border-subtle-border px-3 sm:px-4 py-3 flex items-center gap-2"
      >
        <button
          type="button"
          onClick={onOpenCamera}
          title="Send snap"
          className="w-10 h-10 rounded-full bg-charcoal-surface hover:bg-elevated-card border border-subtle-border flex items-center justify-center text-cyber-blue shrink-0 transition-colors"
        >
          <Camera className="w-[18px] h-[18px]" />
        </button>

        <input
          type="text"
          value={draft}
          onChange={(e) => setDraft(e.target.value)}
          placeholder={t('chats.messagePlaceholder')}
          className="flex-1 bg-charcoal-surface border border-subtle-border focus:border-cyber-blue rounded-full py-2.5 px-4 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
        />

        <button
          type="button"
          onClick={() => setShowStickers((v) => !v)}
          title="Stickers"
          className={`w-10 h-10 rounded-full border flex items-center justify-center shrink-0 transition-colors ${
            showStickers
              ? 'bg-cyber-blue-container border-cyber-blue text-cyber-blue'
              : 'bg-charcoal-surface border-subtle-border text-ink-secondary hover:text-ink-primary'
          }`}
        >
          <Smile className="w-[18px] h-[18px]" />
        </button>

        <button
          type="submit"
          disabled={!draft.trim()}
          title={t('common.send')}
          className="w-10 h-10 rounded-full bg-cyber-blue hover:bg-cyber-blue-dim disabled:opacity-40 text-matte-black flex items-center justify-center shrink-0 transition-colors"
        >
          <Send className="w-[17px] h-[17px]" />
        </button>
      </form>
    </div>
  );
};
