import React, { useMemo } from 'react';
import { Zap } from 'lucide-react';
import {
  type AvatarConfig,
  type DoodleStroke,
  type PlacedSticker,
  SnapFilter,
  snapFilterCss,
  snapGradientCss,
  snapResUrl,
  type UserProfile,
} from '../types/models';
import { AvatarArtwork, AvatarMoodSticker } from './AvatarCanvas';

interface SnapMediaSurfaceProps {
  sourceResKey?: string | null;
  sourceUri?: string | null;
  filter: SnapFilter;
  doodles?: DoodleStroke[];
  stickers?: PlacedSticker[];
  ownerAvatar?: AvatarConfig | null;
  className?: string;
}

export const SnapMediaSurface: React.FC<SnapMediaSurfaceProps> = ({
  sourceResKey,
  sourceUri,
  filter,
  doodles = [],
  stickers = [],
  ownerAvatar = null,
  className = '',
}) => {
  const resUrl = snapResUrl(sourceResKey);
  const filterCss = snapFilterCss(filter);

  return (
    <div className={`relative overflow-hidden bg-matte-black select-none ${className}`}>
      {sourceUri ? (
        <img
          src={sourceUri}
          alt="Snap"
          className="absolute inset-0 w-full h-full object-cover"
          style={{ filter: filterCss }}
          draggable={false}
        />
      ) : resUrl ? (
        <img
          src={resUrl}
          alt="Snap"
          className="absolute inset-0 w-full h-full object-cover"
          style={{ filter: filterCss }}
          draggable={false}
        />
      ) : (
        <div
          className="absolute inset-0 w-full h-full"
          style={{
            background: snapGradientCss(sourceResKey),
            filter: filterCss,
          }}
        />
      )}

      {/* Glitch scanlines overlay */}
      {filter === SnapFilter.GLITCH && (
        <div
          className="absolute inset-0 pointer-events-none"
          style={{
            backgroundImage:
              'repeating-linear-gradient(to bottom, rgba(77,163,255,0.11) 0px, rgba(77,163,255,0.11) 3px, transparent 3px, transparent 12px, rgba(255,62,108,0.08) 12px, rgba(255,62,108,0.08) 15px, transparent 15px, transparent 24px)',
          }}
        />
      )}

      {/* Doodle strokes */}
      {doodles.length > 0 && (
        <svg
          viewBox="0 0 100 100"
          preserveAspectRatio="none"
          className="absolute inset-0 w-full h-full pointer-events-none"
        >
          {doodles.map((stroke, idx) => {
            if (stroke.points.length < 2) return null;
            const d = stroke.points
              .map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x * 100} ${p.y * 100}`)
              .join(' ');
            return (
              <path
                key={idx}
                d={d}
                fill="none"
                stroke={stroke.colorHex || '#4DA3FF'}
                strokeWidth={Math.max(0.6, stroke.strokeWidth / 5)}
                strokeLinecap="round"
                strokeLinejoin="round"
                vectorEffect="non-scaling-stroke"
                style={{ strokeWidth: `${stroke.strokeWidth}px` }}
              />
            );
          })}
        </svg>
      )}

      {/* Placed stickers */}
      {stickers.map((sticker) => (
        <div
          key={sticker.id}
          className="absolute pointer-events-none -translate-x-1/2 -translate-y-1/2"
          style={{
            left: `${Math.max(8, Math.min(92, sticker.xFraction * 100))}%`,
            top: `${Math.max(8, Math.min(92, sticker.yFraction * 100))}%`,
          }}
        >
          {sticker.mood && ownerAvatar ? (
            <AvatarMoodSticker
              config={ownerAvatar}
              mood={sticker.mood}
              sizePx={Math.round(76 * sticker.scale)}
            />
          ) : sticker.emoji ? (
            <span
              className="leading-none block drop-shadow-md"
              style={{ fontSize: `${Math.round(38 * sticker.scale)}px` }}
            >
              {sticker.emoji}
            </span>
          ) : null}
        </div>
      ))}
    </div>
  );
};

function hashString(str: string): number {
  let h = 0;
  for (let i = 0; i < str.length; i++) {
    h = (Math.imul(31, h) + str.charCodeAt(i)) | 0;
  }
  return h;
}

interface TextitCodeCardProps {
  user: UserProfile;
  className?: string;
}

export const TextitCodeCard: React.FC<TextitCodeCardProps> = ({ user, className = '' }) => {
  const dots = useMemo(() => {
    const seed = hashString(user.username);
    const cols = 9;
    const out: Array<{ r: number; c: number; active: boolean }> = [];
    for (let r = 0; r < cols; r++) {
      for (let c = 0; c < cols; c++) {
        const isCenter = r >= 2 && r <= 6 && c >= 2 && c <= 6;
        if (isCenter) continue;
        const bit = ((seed >>> ((r * cols + c) % 30)) ^ (r * 7 + c * 13)) & 1;
        const corner = (r === 0 || r === cols - 1) && (c === 0 || c === cols - 1);
        out.push({ r, c, active: bit === 1 || corner });
      }
    }
    return out;
  }, [user.username]);

  return (
    <div
      className={`w-full bg-charcoal-surface border border-subtle-border rounded-[24px] p-5 flex flex-col items-center ${className}`}
    >
      <div className="relative w-[164px] h-[164px] rounded-[28px] bg-cyber-blue p-2.5 flex items-center justify-center shadow-lg">
        <svg viewBox="0 0 90 90" className="w-full h-full">
          {dots.map(
            (d) =>
              d.active && (
                <circle
                  key={`${d.r}_${d.c}`}
                  cx={d.c * 10 + 5}
                  cy={d.r * 10 + 5}
                  r="2.8"
                  fill="#101012"
                  fillOpacity="0.88"
                />
              )
          )}
        </svg>
        <div className="absolute w-[86px] h-[86px] rounded-full bg-matte-black border-[3px] border-matte-black p-[3px] shadow">
          <AvatarArtwork config={user.avatar} className="w-full h-full" />
        </div>
      </div>

      <h3 className="mt-3.5 text-[20px] font-semibold tracking-tight text-ink-primary">
        {user.name}
      </h3>
      <p className="text-[12px] font-medium text-cyber-blue">{user.username}</p>

      <div className="mt-2.5 inline-flex items-center gap-1.5 bg-matte-black/70 border border-subtle-border rounded-full px-3 py-1">
        <Zap className="w-3.5 h-3.5 text-cyber-blue" />
        <span className="text-[12px] font-medium text-ink-primary">
          Score {user.snapScore.toLocaleString()}
        </span>
      </div>
    </div>
  );
};

interface ToastBannerProps {
  message: string | null;
}

export const ToastBanner: React.FC<ToastBannerProps> = ({ message }) => {
  if (!message) return null;
  return (
    <div className="fixed top-4 left-1/2 -translate-x-1/2 z-[100] pointer-events-none px-4 w-full max-w-md flex justify-center">
      <div className="bg-elevated-card/95 backdrop-blur-md border border-soft-border text-ink-primary text-[13px] font-semibold px-4 py-2.5 rounded-full shadow-xl transition-all">
        {message}
      </div>
    </div>
  );
};
