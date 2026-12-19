import React, { useState } from 'react';
import { Check, X } from 'lucide-react';
import type { ChatThread, UserProfile } from '../types/models';
import { GROUP_EMOJIS } from '../lib/avatarPresets';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { useI18n } from '../i18n/LanguageContext';

interface GroupModalProps {
  existingThread: ChatThread | null;
  friends: UserProfile[];
  currentUserId: string;
  onClose: () => void;
  onSave: (title: string, emoji: string, memberIds: string[]) => void;
}

export const GroupModal: React.FC<GroupModalProps> = ({
  existingThread,
  friends,
  currentUserId,
  onClose,
  onSave,
}) => {
  const { t } = useI18n();
  const [title, setTitle] = useState(existingThread?.title ?? '');
  const [emoji, setEmoji] = useState(existingThread?.groupEmoji ?? GROUP_EMOJIS[0]);
  const [selectedIds, setSelectedIds] = useState<Set<string>>(
    () =>
      new Set(
        existingThread
          ? existingThread.memberIds.filter((id) => id !== currentUserId)
          : []
      )
  );

  const toggleMember = (id: string) => {
    setSelectedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-[440px] bg-charcoal-surface border border-subtle-border rounded-[24px] p-5 flex flex-col max-h-[85vh]">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-[19px] font-bold text-ink-primary">
            {existingThread ? t('group.manageTitle') : t('group.newTitle')}
          </h3>
          <button
            onClick={onClose}
            aria-label={t('common.close')}
            className="w-8 h-8 rounded-full hover:bg-elevated-card flex items-center justify-center text-ink-secondary"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <input
          type="text"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder={t('group.namePlaceholder')}
          className="w-full bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[14px] py-3 px-4 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none mb-4"
        />

        <span className="text-[11px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2">
          {t('group.icon')}
        </span>
        <div className="flex gap-2 overflow-x-auto no-scrollbar pb-2 mb-4">
          {GROUP_EMOJIS.map((em) => (
            <button
              key={em}
              type="button"
              onClick={() => setEmoji(em)}
              className={`w-11 h-11 rounded-[14px] flex items-center justify-center text-[22px] shrink-0 border transition-colors ${
                emoji === em
                  ? 'bg-cyber-blue-container border-cyber-blue'
                  : 'bg-deep-obsidian border-subtle-border hover:bg-elevated-card'
              }`}
            >
              {em}
            </button>
          ))}
        </div>

        <span className="text-[11px] font-semibold uppercase tracking-wider text-ink-tertiary mb-2">
          {t('group.selectMembers')} ({selectedIds.size})
        </span>
        <div className="flex-1 overflow-y-auto space-y-1.5 min-h-[100px] pr-1">
          {friends.length === 0 ? (
            <div className="bg-deep-obsidian border border-subtle-border rounded-[14px] p-4 text-[13px] text-ink-tertiary text-center">
              {t('group.addFriendFirst')}
            </div>
          ) : (
            friends.map((friend) => {
              const active = selectedIds.has(friend.id);
              return (
                <button
                  key={friend.id}
                  type="button"
                  onClick={() => toggleMember(friend.id)}
                  className={`w-full flex items-center justify-between p-2.5 rounded-[14px] border transition-colors ${
                    active
                      ? 'bg-cyber-blue-container border-cyber-blue/45'
                      : 'bg-deep-obsidian border-subtle-border hover:bg-elevated-card'
                  }`}
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <AvatarArtwork config={friend.avatar} className="w-9 h-9" />
                    <div className="text-left min-w-0">
                      <p className="text-[13.5px] font-semibold text-ink-primary truncate">
                        {friend.name}
                      </p>
                      <p className="text-[11px] text-ink-tertiary truncate">{friend.username}</p>
                    </div>
                  </div>
                  <span
                    className={`w-6 h-6 rounded-full flex items-center justify-center border shrink-0 ${
                      active
                        ? 'bg-cyber-blue border-cyber-blue text-matte-black'
                        : 'border-soft-border'
                    }`}
                  >
                    {active && <Check className="w-3.5 h-3.5 stroke-[3]" />}
                  </span>
                </button>
              );
            })
          )}
        </div>

        <button
          onClick={() => onSave(title, emoji, Array.from(selectedIds))}
          className="mt-4 w-full bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[14px] py-3.5 rounded-[14px] transition-colors"
        >
          {existingThread ? t('group.saveChanges') : t('group.create')}
        </button>
      </div>
    </div>
  );
};
