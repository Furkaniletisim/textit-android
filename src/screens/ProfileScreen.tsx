import React, { useState } from 'react';
import {
  LogOut,
  Pencil,
  Sparkles,
  Trash2,
} from 'lucide-react';
import {
  AvatarMood,
  AVATAR_MOOD_META,
  type UserProfile,
} from '../types/models';
import { AvatarMoodSticker } from '../components/AvatarCanvas';
import { TextitCodeCard } from '../components/CommonUi';
import { LanguageGrid } from '../components/LanguagePicker';
import { useI18n } from '../i18n/LanguageContext';

interface ProfileScreenProps {
  currentUser: UserProfile;
  friendsCount: number;
  storiesCount: number;
  savedMessagesCount: number;
  onEditProfile: (name: string, bio: string) => void;
  onOpenAvatarBuilder: () => void;
  onSignOut: () => void;
  onDeleteAccount: () => void;
}

export const ProfileScreen: React.FC<ProfileScreenProps> = ({
  currentUser,
  friendsCount,
  storiesCount,
  savedMessagesCount,
  onEditProfile,
  onOpenAvatarBuilder,
  onSignOut,
  onDeleteAccount,
}) => {
  const { t } = useI18n();
  const [editing, setEditing] = useState(false);
  const [editName, setEditName] = useState(currentUser.name);
  const [editBio, setEditBio] = useState(currentUser.bio);
  const [confirmDelete, setConfirmDelete] = useState(false);

  const openEdit = () => {
    setEditName(currentUser.name);
    setEditBio(currentUser.bio);
    setEditing(true);
  };

  const handleSaveEdit = (e: React.FormEvent) => {
    e.preventDefault();
    onEditProfile(editName, editBio);
    setEditing(false);
  };

  return (
    <div className="h-full w-full bg-matte-black overflow-y-auto p-4 sm:p-6">
      <div className="max-w-2xl mx-auto space-y-5 pb-6">
        <div className="flex items-center justify-between">
          <h1 className="text-[26px] font-bold tracking-tight text-ink-primary">{t('profile.title')}</h1>
          <button
            onClick={onOpenAvatarBuilder}
            className="inline-flex items-center gap-1.5 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13px] px-4 py-2 rounded-full transition-colors"
          >
            <Sparkles className="w-4 h-4" />
            {t('profile.editAvatar')}
          </button>
        </div>

        <TextitCodeCard user={currentUser} />

        {currentUser.bio && (
          <p className="text-[14px] text-ink-secondary text-center px-4">{currentUser.bio}</p>
        )}

        <div className="flex gap-2.5">
          <button
            onClick={openEdit}
            className="flex-1 inline-flex items-center justify-center gap-1.5 bg-charcoal-surface hover:bg-elevated-card border border-subtle-border text-ink-primary font-semibold text-[13.5px] py-3 rounded-[14px] transition-colors"
          >
            <Pencil className="w-4 h-4 text-cyber-blue" />
            {t('profile.editProfile')}
          </button>
          <button
            onClick={onOpenAvatarBuilder}
            className="flex-1 inline-flex items-center justify-center gap-1.5 bg-charcoal-surface hover:bg-elevated-card border border-subtle-border text-ink-primary font-semibold text-[13.5px] py-3 rounded-[14px] transition-colors"
          >
            <Sparkles className="w-4 h-4 text-snap-purple" />
            {t('profile.customizeAvatar')}
          </button>
        </div>

        {/* Stats row */}
        <div className="grid grid-cols-4 gap-2.5">
          {[
            { label: t('nav.friends'), value: friendsCount.toString() },
            { label: t('common.score'), value: currentUser.snapScore.toLocaleString() },
            { label: t('nav.stories'), value: storiesCount.toString() },
            { label: t('profile.saved'), value: savedMessagesCount.toString() },
          ].map((stat) => (
            <div
              key={stat.label}
              className="bg-charcoal-surface border border-subtle-border rounded-[16px] py-3 px-2 flex flex-col items-center"
            >
              <span className="text-[18px] font-bold text-ink-primary">{stat.value}</span>
              <span className="text-[11px] text-ink-tertiary mt-0.5 text-center truncate max-w-full">{stat.label}</span>
            </div>
          ))}
        </div>

        {/* Your stickers */}
        <section className="bg-charcoal-surface border border-subtle-border rounded-[20px] p-4">
          <h2 className="text-[14px] font-semibold text-ink-primary mb-3">{t('profile.yourStickers')}</h2>
          <div className="flex gap-3 overflow-x-auto no-scrollbar pb-1">
            {Object.values(AvatarMood).map((mood) => (
              <div key={mood} className="shrink-0 flex flex-col items-center gap-1">
                <AvatarMoodSticker config={currentUser.avatar} mood={mood} sizePx={68} />
                <span className="text-[11px] text-ink-secondary">
                  {AVATAR_MOOD_META[mood].label}
                </span>
              </div>
            ))}
          </div>
        </section>

        {/* Language picker */}
        <section className="bg-charcoal-surface border border-subtle-border rounded-[20px] p-4">
          <LanguageGrid />
        </section>

        {/* Account actions */}
        <section className="bg-charcoal-surface border border-subtle-border rounded-[20px] p-4 space-y-3">
          <h2 className="text-[14px] font-semibold text-ink-primary">{t('profile.account')}</h2>

          <button
            onClick={onSignOut}
            className="w-full flex items-center gap-3 bg-deep-obsidian hover:bg-elevated-card border border-subtle-border rounded-[14px] px-4 py-3 text-left transition-colors"
          >
            <LogOut className="w-4 h-4 text-cyber-blue" />
            <div>
              <p className="text-[13.5px] font-semibold text-ink-primary">
                {t('auth.signOut')}
              </p>
              <p className="text-[11.5px] text-ink-tertiary">
                {t('profile.signedInAs')} {currentUser.email}
              </p>
            </div>
          </button>

          <button
            onClick={() => setConfirmDelete(true)}
            className="w-full flex items-center gap-3 bg-snap-crimson-container/60 hover:bg-snap-crimson-container border border-snap-crimson/30 rounded-[14px] px-4 py-3 text-left transition-colors"
          >
            <Trash2 className="w-4 h-4 text-snap-crimson" />
            <span className="text-[13.5px] font-semibold text-snap-crimson">
              {t('profile.deleteAccount')}
            </span>
          </button>
        </section>
      </div>

      {/* Edit Profile Modal */}
      {editing && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <form
            onSubmit={handleSaveEdit}
            className="w-full max-w-[380px] bg-charcoal-surface border border-subtle-border rounded-[22px] p-5 space-y-3"
          >
            <h3 className="text-[18px] font-bold text-ink-primary">{t('profile.editProfile')}</h3>
            <label className="flex flex-col gap-1">
              <span className="text-[12px] text-ink-secondary">{t('auth.name')}</span>
              <input
                type="text"
                value={editName}
                onChange={(e) => setEditName(e.target.value)}
                className="bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[12px] px-3.5 py-2.5 text-[14px] text-ink-primary outline-none"
              />
            </label>
            <label className="flex flex-col gap-1">
              <span className="text-[12px] text-ink-secondary">{t('profile.bio')}</span>
              <textarea
                rows={3}
                value={editBio}
                onChange={(e) => setEditBio(e.target.value)}
                placeholder={t('profile.bioPlaceholder')}
                className="bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[12px] px-3.5 py-2.5 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none resize-none"
              />
            </label>
            <div className="flex gap-2 pt-1">
              <button
                type="button"
                onClick={() => setEditing(false)}
                className="flex-1 bg-elevated-card text-ink-primary font-semibold text-[13.5px] py-2.5 rounded-[12px]"
              >
                {t('common.cancel')}
              </button>
              <button
                type="submit"
                className="flex-1 bg-cyber-blue text-matte-black font-bold text-[13.5px] py-2.5 rounded-[12px]"
              >
                {t('common.save')}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Delete confirmation modal */}
      {confirmDelete && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-[360px] bg-charcoal-surface border border-subtle-border rounded-[22px] p-5">
            <h3 className="text-[18px] font-bold text-ink-primary">{t('profile.deleteConfirmTitle')}</h3>
            <p className="mt-1.5 text-[13.5px] text-ink-secondary">
              {t('profile.deleteConfirmBody')} ({currentUser.username})
            </p>
            <div className="flex gap-2 mt-5">
              <button
                onClick={() => setConfirmDelete(false)}
                className="flex-1 bg-elevated-card text-ink-primary font-semibold text-[13.5px] py-2.5 rounded-[12px]"
              >
                {t('common.cancel')}
              </button>
              <button
                onClick={() => {
                  setConfirmDelete(false);
                  onDeleteAccount();
                }}
                className="flex-1 bg-snap-crimson text-white font-bold text-[13.5px] py-2.5 rounded-[12px]"
              >
                {t('common.delete')}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
