import React, { useEffect, useState } from 'react';
import { X } from 'lucide-react';
import type { ChatMessage, UserProfile } from '../types/models';
import { SnapMediaSurface } from '../components/CommonUi';
import { AvatarArtwork } from '../components/AvatarCanvas';

interface SnapViewerOverlayProps {
  message: ChatMessage;
  sender: UserProfile | undefined;
  isReplay: boolean;
  onClose: () => void;
}

export const SnapViewerOverlay: React.FC<SnapViewerOverlayProps> = ({
  message,
  sender,
  isReplay,
  onClose,
}) => {
  const snap = message.snap;
  const totalSeconds = snap?.timerSeconds ?? 5;
  const isUnlimited = totalSeconds === 0;
  const [elapsedMs, setElapsedMs] = useState(0);

  useEffect(() => {
    if (isUnlimited) return;
    const totalMs = totalSeconds * 1000;
    const started = Date.now();
    const id = window.setInterval(() => {
      const next = Date.now() - started;
      if (next >= totalMs) {
        window.clearInterval(id);
        onClose();
      } else {
        setElapsedMs(next);
      }
    }, 50);
    return () => window.clearInterval(id);
  }, [isUnlimited, onClose, totalSeconds]);

  if (!snap) return null;

  const remaining = isUnlimited
    ? null
    : Math.max(1, Math.ceil((totalSeconds * 1000 - elapsedMs) / 1000));
  const progress = isUnlimited ? 1 : Math.max(0, 1 - elapsedMs / (totalSeconds * 1000));

  return (
    <div
      onClick={onClose}
      className="fixed inset-0 z-50 bg-matte-black flex items-center justify-center cursor-pointer"
    >
      <div className="relative w-full h-full max-w-[540px] sm:max-h-[92vh] sm:rounded-[28px] overflow-hidden border-0 sm:border sm:border-subtle-border shadow-2xl">
        <SnapMediaSurface
          sourceResKey={snap.sourceResKey}
          sourceUri={snap.sourceUri}
          filter={snap.filter}
          doodles={snap.doodles}
          stickers={snap.stickers}
          ownerAvatar={sender?.avatar ?? null}
          className="w-full h-full"
        />

        {snap.caption && (
          <div
            className="absolute left-0 right-0 -translate-y-1/2 bg-black/60 py-2.5 px-4 text-center"
            style={{ top: `${snap.captionYFraction * 100}%` }}
          >
            <p className="text-white text-[16px] font-medium">{snap.caption}</p>
          </div>
        )}

        {/* Top bar */}
        <div className="absolute top-4 left-4 right-4 flex items-center justify-between">
          <div className="flex items-center gap-2.5 bg-black/50 backdrop-blur-md rounded-full pl-1.5 pr-3.5 py-1.5 border border-white/15">
            {sender && <AvatarArtwork config={sender.avatar} className="w-7 h-7" />}
            <span className="text-[13px] font-semibold text-white">
              {message.senderName}
              {isReplay ? ' • Replay' : ''}
            </span>
          </div>

          <div className="flex items-center gap-2">
            {!isUnlimited && (
              <div className="relative w-10 h-10 flex items-center justify-center bg-black/55 rounded-full">
                <svg viewBox="0 0 36 36" className="w-10 h-10 -rotate-90">
                  <circle cx="18" cy="18" r="15" fill="none" stroke="#FFFFFF33" strokeWidth="3" />
                  <circle
                    cx="18"
                    cy="18"
                    r="15"
                    fill="none"
                    stroke="#4DA3FF"
                    strokeWidth="3"
                    strokeDasharray={`${progress * 94.25} 94.25`}
                    strokeLinecap="round"
                  />
                </svg>
                <span className="absolute text-[12px] font-bold text-white">{remaining}</span>
              </div>
            )}
            <button
              onClick={(e) => {
                e.stopPropagation();
                onClose();
              }}
              aria-label="Close snap"
              className="w-10 h-10 rounded-full bg-black/55 backdrop-blur-md border border-white/15 flex items-center justify-center text-white"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        <div className="absolute bottom-5 inset-x-0 flex justify-center pointer-events-none">
          <span className="bg-black/50 backdrop-blur-md border border-white/10 rounded-full px-3.5 py-1 text-[11.5px] font-medium text-white/85">
            Tap anywhere to close
          </span>
        </div>
      </div>
    </div>
  );
};
