import React from 'react';
import { Camera, Flame, Plus } from 'lucide-react';
import {
  formatRelativeTime,
  type Friendship,
  type StoryItem,
  type UserProfile,
} from '../types/models';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { SnapMediaSurface } from '../components/CommonUi';
import { useI18n } from '../i18n/LanguageContext';

interface StoriesScreenProps {
  currentUser: UserProfile;
  users: UserProfile[];
  friendships: Friendship[];
  stories: StoryItem[];
  onOpenStory: (userId: string) => void;
  onAddStory: () => void;
}

export const StoriesScreen: React.FC<StoriesScreenProps> = ({
  currentUser,
  users,
  friendships,
  stories,
  onOpenStory,
  onAddStory,
}) => {
  const { t } = useI18n();
  const myStories = stories.filter((s) => s.userId === currentUser.id);
  const friendIds = new Set<string>();
  friendships.forEach((f) => {
    if (f.status !== 'accepted') return;
    if (f.userA === currentUser.id) friendIds.add(f.userB);
    if (f.userB === currentUser.id) friendIds.add(f.userA);
  });

  const friendStoryGroups = users
    .filter((u) => friendIds.has(u.id))
    .map((author) => {
      const items = stories.filter((s) => s.userId === author.id);
      if (items.length === 0) return null;
      const latest = items[0];
      const hasUnviewed = items.some((s) => !s.viewedByIds.includes(currentUser.id));
      return { author, items, latest, hasUnviewed };
    })
    .filter((g): g is NonNullable<typeof g> => g !== null);

  return (
    <div className="h-full w-full bg-matte-black overflow-y-auto p-4 sm:p-6">
      <div className="max-w-4xl mx-auto">
        <div className="flex items-center justify-between gap-3 mb-6">
          <div>
            <h1 className="text-[26px] font-bold tracking-tight text-ink-primary">{t('stories.title')}</h1>
            <p className="text-[13.5px] text-ink-secondary">
              {t('stories.subtitle')}
            </p>
          </div>
          <button
            onClick={onAddStory}
            className="inline-flex items-center gap-1.5 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13px] px-4 py-2.5 rounded-full transition-colors"
          >
            <Camera className="w-4 h-4" />
            {t('stories.post')}
          </button>
        </div>

        {/* My Story card */}
        <button
          onClick={() => (myStories.length > 0 ? onOpenStory(currentUser.id) : onAddStory())}
          className="w-full bg-charcoal-surface hover:bg-elevated-card border border-subtle-border rounded-[22px] p-4 flex items-center gap-4 text-left transition-colors mb-6"
        >
          <div className="relative shrink-0">
            <div
              className={`p-[3px] rounded-full ${
                myStories.length > 0
                  ? 'bg-gradient-to-tr from-cyber-blue to-snap-purple'
                  : 'bg-subtle-border'
              }`}
            >
              <AvatarArtwork
                config={currentUser.avatar}
                className="w-14 h-14 border-2 border-charcoal-surface"
              />
            </div>
            <span className="absolute -bottom-0.5 -right-0.5 w-6 h-6 rounded-full bg-cyber-blue text-matte-black flex items-center justify-center border-2 border-charcoal-surface">
              <Plus className="w-3.5 h-3.5 stroke-[3]" />
            </span>
          </div>
          <div className="flex-1 min-w-0">
            <h3 className="text-[15.5px] font-bold text-ink-primary">
              {myStories.length > 0
                ? `${t('chats.yourStory')} (${myStories.length})`
                : t('stories.shareToStory')}
            </h3>
            <p className="text-[13px] text-ink-secondary mt-0.5">
              {myStories.length > 0
                ? t('stories.tapToView')
                : t('stories.postPrompt')}
            </p>
          </div>
          {myStories.length > 0 && (
            <span className="text-[12px] text-ink-tertiary shrink-0">
              {formatRelativeTime(myStories[0].timestamp)}
            </span>
          )}
        </button>

        {/* Friends' Stories */}
        {friendStoryGroups.length === 0 ? (
          <div className="bg-charcoal-surface border border-subtle-border rounded-[24px] p-10 flex flex-col items-center text-center">
            <div className="w-14 h-14 rounded-2xl bg-elevated-card border border-soft-border flex items-center justify-center text-streak-fire mb-3">
              <Flame className="w-6 h-6" />
            </div>
            <h3 className="text-[16px] font-semibold text-ink-primary">
              {t('stories.noFriendStories')}
            </h3>
            <p className="mt-1 text-[13px] text-ink-tertiary max-w-xs">
              {t('stories.noFriendStoriesDesc')}
            </p>
            <button
              onClick={onAddStory}
              className="mt-4 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-semibold text-[13px] px-4 py-2 rounded-full transition-colors"
            >
              {t('stories.shareStory')}
            </button>
          </div>
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3.5">
            {friendStoryGroups.map(({ author, latest, hasUnviewed }) => (
              <button
                key={author.id}
                onClick={() => onOpenStory(author.id)}
                className="group relative aspect-[3/4] rounded-[22px] overflow-hidden border border-subtle-border hover:border-cyber-blue/60 transition-all text-left"
              >
                <SnapMediaSurface
                  sourceResKey={latest.sourceResKey}
                  sourceUri={latest.sourceUri}
                  filter={latest.filter}
                  doodles={latest.doodles}
                  stickers={latest.stickers}
                  ownerAvatar={author.avatar}
                  className="w-full h-full"
                />
                <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/15 to-black/35" />

                <div className="absolute top-3 left-3 flex items-center justify-between right-3">
                  <div
                    className={`p-[2px] rounded-full ${
                      hasUnviewed
                        ? 'bg-gradient-to-tr from-cyber-blue to-streak-fire'
                        : 'bg-white/40'
                    }`}
                  >
                    <AvatarArtwork config={author.avatar} className="w-8 h-8" />
                  </div>
                  {hasUnviewed && (
                    <span className="bg-cyber-blue text-matte-black text-[10px] font-bold px-2 py-0.5 rounded-full">
                      {t('common.new')}
                    </span>
                  )}
                </div>

                <div className="absolute bottom-3 left-3 right-3">
                  <p className="text-[13.5px] font-bold text-white truncate">{author.name}</p>
                  <p className="text-[11px] text-white/75">
                    {formatRelativeTime(latest.timestamp)}
                  </p>
                </div>
              </button>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
