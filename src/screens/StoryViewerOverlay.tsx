import React, { useEffect, useState } from 'react';
import { ChevronLeft, ChevronRight, Send, X } from 'lucide-react';
import {
  formatRelativeTime,
  type StoryItem,
  type UserProfile,
} from '../types/models';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { SnapMediaSurface } from '../components/CommonUi';

interface StoryViewerOverlayProps {
  author: UserProfile;
  stories: StoryItem[];
  isMe: boolean;
  onMarkViewed: (storyId: string) => void;
  onReply: (authorId: string, captionRef: string, replyText: string) => void;
  onClose: () => void;
}

const STORY_DURATION_MS = 5500;

export const StoryViewerOverlay: React.FC<StoryViewerOverlayProps> = ({
  author,
  stories,
  isMe,
  onMarkViewed,
  onReply,
  onClose,
}) => {
  const [index, setIndex] = useState(0);
  const [progress, setProgress] = useState(0);
  const [paused, setPaused] = useState(false);
  const [replyText, setReplyText] = useState('');

  const current = stories[index];

  useEffect(() => {
    if (!current) {
      onClose();
      return;
    }
    onMarkViewed(current.id);
    setProgress(0);
  }, [current?.id]);

  useEffect(() => {
    if (!current || paused) return;
    let last = Date.now();
    const id = window.setInterval(() => {
      const now = Date.now();
      const delta = now - last;
      last = now;
      setProgress((prev) => {
        const next = prev + delta / STORY_DURATION_MS;
        if (next >= 1) {
          if (index < stories.length - 1) {
            setIndex((i) => i + 1);
          } else {
            onClose();
          }
          return 0;
        }
        return next;
      });
    }, 50);
    return () => window.clearInterval(id);
  }, [current, index, onClose, paused, stories.length]);

  if (!current) return null;

  const goPrev = () => {
    if (index > 0) {
      setIndex(index - 1);
      setProgress(0);
    } else {
      setProgress(0);
    }
  };

  const goNext = () => {
    if (index < stories.length - 1) {
      setIndex(index + 1);
      setProgress(0);
    } else {
      onClose();
    }
  };

  const handleReplySubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!replyText.trim()) return;
    onReply(author.id, current.caption, replyText);
    setReplyText('');
    setPaused(false);
  };

  return (
    <div className="fixed inset-0 z-50 bg-matte-black flex items-center justify-center">
      <div className="relative w-full h-full max-w-[500px] sm:max-h-[92vh] sm:rounded-[28px] overflow-hidden border-0 sm:border sm:border-subtle-border shadow-2xl flex flex-col">
        <SnapMediaSurface
          sourceResKey={current.sourceResKey}
          sourceUri={current.sourceUri}
          filter={current.filter}
          doodles={current.doodles}
          stickers={current.stickers}
          ownerAvatar={author.avatar}
          className="w-full h-full"
        />

        {/* Tap zones */}
        <div
          onPointerDown={() => setPaused(true)}
          onPointerUp={() => setPaused(false)}
          onPointerCancel={() => setPaused(false)}
          className="absolute inset-0 flex z-10"
        >
          <button
            type="button"
            aria-label="Previous story"
            onClick={goPrev}
            className="w-1/3 h-full opacity-0 hover:opacity-100 flex items-center justify-start pl-2 transition-opacity"
          >
            <ChevronLeft className="w-7 h-7 text-white/70 drop-shadow" />
          </button>
          <div className="w-1/3 h-full" />
          <button
            type="button"
            aria-label="Next story"
            onClick={goNext}
            className="w-1/3 h-full opacity-0 hover:opacity-100 flex items-center justify-end pr-2 transition-opacity"
          >
            <ChevronRight className="w-7 h-7 text-white/70 drop-shadow" />
          </button>
        </div>

        {/* Progress bars + Header */}
        <div className="absolute top-0 inset-x-0 z-20 p-4 bg-gradient-to-b from-black/65 to-transparent">
          <div className="flex gap-1.5 mb-3">
            {stories.map((s, i) => (
              <div key={s.id} className="h-[3px] flex-1 bg-white/25 rounded-full overflow-hidden">
                <div
                  className="h-full bg-white rounded-full transition-all duration-75"
                  style={{
                    width:
                      i < index ? '100%' : i === index ? `${Math.min(100, progress * 100)}%` : '0%',
                  }}
                />
              </div>
            ))}
          </div>

          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <AvatarArtwork
                config={author.avatar}
                className="w-9 h-9 border border-white/25"
              />
              <div>
                <p className="text-[13.5px] font-bold text-white leading-tight">
                  {isMe ? 'My Story' : author.name}
                </p>
                <p className="text-[11px] text-white/75">
                  {formatRelativeTime(current.timestamp)}
                </p>
              </div>
            </div>
            <button
              onClick={onClose}
              aria-label="Close story"
              className="w-9 h-9 rounded-full bg-black/45 backdrop-blur-md border border-white/15 flex items-center justify-center text-white"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Caption */}
        {current.caption && (
          <div className="absolute bottom-20 left-0 right-0 z-20 bg-black/55 py-2 px-4 text-center pointer-events-none">
            <p className="text-white text-[15px] font-medium">{current.caption}</p>
          </div>
        )}

        {/* Reply bar for friends' stories */}
        {!isMe && (
          <form
            onSubmit={handleReplySubmit}
            className="absolute bottom-0 inset-x-0 z-20 p-3.5 bg-gradient-to-t from-black/80 to-transparent flex items-center gap-2"
          >
            <input
              type="text"
              value={replyText}
              onFocus={() => setPaused(true)}
              onBlur={() => setPaused(false)}
              onChange={(e) => setReplyText(e.target.value)}
              placeholder={`Reply to ${author.name.split(' ')[0]}...`}
              className="flex-1 bg-black/55 backdrop-blur-md border border-white/25 focus:border-cyber-blue rounded-full py-2.5 px-4 text-[13.5px] text-white placeholder:text-white/60 outline-none"
            />
            <button
              type="submit"
              disabled={!replyText.trim()}
              aria-label="Send reply"
              className="w-10 h-10 rounded-full bg-cyber-blue hover:bg-cyber-blue-dim disabled:opacity-40 text-matte-black flex items-center justify-center shrink-0"
            >
              <Send className="w-4 h-4" />
            </button>
          </form>
        )}
      </div>
    </div>
  );
};
