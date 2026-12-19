import React from 'react';
import {
  Camera,
  MessageCircle,
  UserMinus,
  UserPlus,
  X,
  Zap,
} from 'lucide-react';
import type { Friendship, UserProfile } from '../types/models';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { useI18n } from '../i18n/LanguageContext';

interface UserProfileModalProps {
  user: UserProfile;
  currentUserId: string;
  friendship: Friendship | undefined;
  onClose: () => void;
  onMessage: (userId: string) => void;
  onSnap: () => void;
  onSendFriendRequest: (userId: string) => void;
  onAcceptFriendRequest: (userId: string) => void;
  onRemoveFriend: (userId: string) => void;
}

export const UserProfileModal: React.FC<UserProfileModalProps> = ({
  user,
  currentUserId,
  friendship,
  onClose,
  onMessage,
  onSnap,
  onSendFriendRequest,
  onAcceptFriendRequest,
  onRemoveFriend,
}) => {
  const { t } = useI18n();
  const accepted = friendship?.status === 'accepted';
  const incoming = friendship?.status === 'pending' && friendship.requestedBy !== currentUserId;
  const outgoing = friendship?.status === 'pending' && friendship.requestedBy === currentUserId;

  return (
    <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-[380px] bg-charcoal-surface border border-subtle-border rounded-[26px] p-5 relative flex flex-col items-center text-center">
        <button
          onClick={onClose}
          aria-label={t('common.close')}
          className="absolute top-4 right-4 w-8 h-8 rounded-full hover:bg-elevated-card flex items-center justify-center text-ink-secondary"
        >
          <X className="w-4 h-4" />
        </button>

        <AvatarArtwork
          config={user.avatar}
          className="w-24 h-24 border-2 border-subtle-border mt-2"
        />

        <h3 className="mt-3.5 text-[21px] font-bold text-ink-primary">{user.name}</h3>
        <p className="text-[13px] font-medium text-cyber-blue">{user.username}</p>

        {user.bio && (
          <p className="mt-2 text-[13.5px] text-ink-secondary max-w-[290px]">{user.bio}</p>
        )}

        <div className="mt-3 inline-flex items-center gap-1.5 bg-matte-black/70 border border-subtle-border rounded-full px-3 py-1">
          <Zap className="w-3.5 h-3.5 text-cyber-blue" />
          <span className="text-[12px] font-medium text-ink-primary">
            {t('common.score')} {user.snapScore.toLocaleString()}
          </span>
        </div>

        <div className="mt-5 w-full flex gap-2.5">
          <button
            onClick={() => onMessage(user.id)}
            className="flex-1 inline-flex items-center justify-center gap-1.5 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13.5px] py-3 rounded-[14px] transition-colors"
          >
            <MessageCircle className="w-4 h-4" />
            {t('user.message')}
          </button>
          <button
            onClick={onSnap}
            className="flex-1 inline-flex items-center justify-center gap-1.5 bg-elevated-card hover:bg-soft-border/60 border border-soft-border text-ink-primary font-semibold text-[13.5px] py-3 rounded-[14px] transition-colors"
          >
            <Camera className="w-4 h-4 text-cyber-blue" />
            {t('user.snap')}
          </button>
        </div>

        <div className="mt-2.5 w-full">
          {accepted ? (
            <button
              onClick={() => onRemoveFriend(user.id)}
              className="w-full inline-flex items-center justify-center gap-1.5 border border-snap-crimson/40 text-snap-crimson hover:bg-snap-crimson-container/50 font-semibold text-[13px] py-2.5 rounded-[14px] transition-colors"
            >
              <UserMinus className="w-4 h-4" />
              {t('user.removeFriend')}
            </button>
          ) : incoming ? (
            <button
              onClick={() => onAcceptFriendRequest(user.id)}
              className="w-full inline-flex items-center justify-center gap-1.5 bg-online-emerald text-matte-black font-bold text-[13px] py-2.5 rounded-[14px]"
            >
              <UserPlus className="w-4 h-4" />
              {t('user.acceptRequest')}
            </button>
          ) : outgoing ? (
            <button
              disabled
              className="w-full bg-elevated-card text-ink-tertiary font-semibold text-[13px] py-2.5 rounded-[14px] border border-subtle-border"
            >
              {t('user.requestSent')}
            </button>
          ) : (
            <button
              onClick={() => onSendFriendRequest(user.id)}
              className="w-full inline-flex items-center justify-center gap-1.5 bg-cyber-blue-container border border-cyber-blue/40 text-ice-blue hover:bg-cyber-blue hover:text-matte-black font-semibold text-[13px] py-2.5 rounded-[14px] transition-colors"
            >
              <UserPlus className="w-4 h-4" />
              {t('user.addFriend')}
            </button>
          )}
        </div>
      </div>
    </div>
  );
};
