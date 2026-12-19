import React, { useRef, useState } from 'react';
import {
  Check,
  Clock,
  Pencil,
  Send,
  Smile,
  Trash2,
  Type,
  Undo2,
  X,
} from 'lucide-react';
import {
  AvatarMood,
  AVATAR_MOOD_META,
  type ChatThread,
  type DoodleStroke,
  type DrawPoint,
  type PlacedSticker,
  shortId,
  SnapFilter,
  SNAP_FILTER_LABELS,
  type SnapPayload,
  type UserProfile,
} from '../types/models';
import {
  DOODLE_COLORS,
  QUICK_STICKER_EMOJIS,
  TIMER_OPTIONS,
} from '../lib/avatarPresets';
import { SnapMediaSurface } from '../components/CommonUi';
import { AvatarMoodSticker } from '../components/AvatarCanvas';
import { useI18n } from '../i18n/LanguageContext';

interface SnapEditorScreenProps {
  sourceResKey: string | null;
  sourceUri: string | null;
  currentUser: UserProfile;
  threads: ChatThread[];
  onDiscard: () => void;
  onSendSnap: (payload: SnapPayload, targetThreadIds: string[], postToStory: boolean) => void;
}

type ToolMode = 'NONE' | 'TEXT' | 'DRAW' | 'STICKER';

export const SnapEditorScreen: React.FC<SnapEditorScreenProps> = ({
  sourceResKey,
  sourceUri,
  currentUser,
  threads,
  onDiscard,
  onSendSnap,
}) => {
  const { t } = useI18n();
  const stageRef = useRef<HTMLDivElement | null>(null);

  const [filter, setFilter] = useState<SnapFilter>(SnapFilter.NONE);
  const [caption, setCaption] = useState('');
  const [captionYFraction, setCaptionYFraction] = useState(0.55);
  const [doodles, setDoodles] = useState<DoodleStroke[]>([]);
  const [activeStroke, setActiveStroke] = useState<DrawPoint[] | null>(null);
  const [doodleColor, setDoodleColor] = useState(DOODLE_COLORS[0]);
  const [stickers, setStickers] = useState<PlacedSticker[]>([]);
  const [timerSeconds, setTimerSeconds] = useState(5);
  const [tool, setTool] = useState<ToolMode>('NONE');
  const [showSendSheet, setShowSendSheet] = useState(false);
  const [selectedThreads, setSelectedThreads] = useState<Set<string>>(new Set());
  const [postToStory, setPostToStory] = useState(true);

  const getNormalizedPoint = (e: React.PointerEvent<HTMLDivElement>): DrawPoint | null => {
    const rect = stageRef.current?.getBoundingClientRect();
    if (!rect || rect.width === 0 || rect.height === 0) return null;
    return {
      x: Math.max(0, Math.min(1, (e.clientX - rect.left) / rect.width)),
      y: Math.max(0, Math.min(1, (e.clientY - rect.top) / rect.height)),
    };
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (tool !== 'DRAW') return;
    e.currentTarget.setPointerCapture(e.pointerId);
    const p = getNormalizedPoint(e);
    if (p) setActiveStroke([p]);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (tool !== 'DRAW' || !activeStroke) return;
    const p = getNormalizedPoint(e);
    if (p) setActiveStroke((prev) => (prev ? [...prev, p] : [p]));
  };

  const handlePointerUp = () => {
    if (tool !== 'DRAW' || !activeStroke) return;
    if (activeStroke.length > 1) {
      setDoodles((prev) => [
        ...prev,
        { points: activeStroke, colorHex: doodleColor, strokeWidth: 5 },
      ]);
    }
    setActiveStroke(null);
  };

  const addEmojiSticker = (emoji: string) => {
    setStickers((prev) => [
      ...prev,
      {
        id: shortId('stk', 6),
        emoji,
        mood: null,
        xFraction: 0.35 + Math.random() * 0.3,
        yFraction: 0.25 + Math.random() * 0.3,
        scale: 1,
      },
    ]);
    setTool('NONE');
  };

  const addMoodSticker = (mood: AvatarMood) => {
    setStickers((prev) => [
      ...prev,
      {
        id: shortId('mstk', 6),
        emoji: '',
        mood,
        xFraction: 0.35 + Math.random() * 0.3,
        yFraction: 0.28 + Math.random() * 0.28,
        scale: 1.05,
      },
    ]);
    setTool('NONE');
  };

  const cycleTimer = () => {
    const idx = TIMER_OPTIONS.indexOf(timerSeconds);
    setTimerSeconds(TIMER_OPTIONS[(idx + 1) % TIMER_OPTIONS.length]);
  };

  const toggleThread = (tid: string) => {
    setSelectedThreads((prev) => {
      const next = new Set(prev);
      if (next.has(tid)) next.delete(tid);
      else next.add(tid);
      return next;
    });
  };

  const handleConfirmSend = () => {
    if (selectedThreads.size === 0 && !postToStory) return;
    const payload: SnapPayload = {
      id: shortId('snap'),
      sourceResKey,
      sourceUri,
      filter,
      caption: caption.trim(),
      captionYFraction,
      doodles,
      stickers,
      timerSeconds,
      openedByIds: [],
      replayedByIds: [],
    };
    onSendSnap(payload, Array.from(selectedThreads), postToStory);
  };

  const allDoodles = activeStroke
    ? [...doodles, { points: activeStroke, colorHex: doodleColor, strokeWidth: 5 }]
    : doodles;

  return (
    <div className="h-full w-full bg-matte-black relative overflow-hidden flex flex-col">
      {/* Editable Snap Stage */}
      <div
        ref={stageRef}
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onPointerCancel={handlePointerUp}
        className={`relative flex-1 overflow-hidden ${tool === 'DRAW' ? 'cursor-crosshair touch-none' : ''}`}
      >
        <SnapMediaSurface
          sourceResKey={sourceResKey}
          sourceUri={sourceUri}
          filter={filter}
          doodles={allDoodles}
          stickers={stickers}
          ownerAvatar={currentUser.avatar}
          className="w-full h-full"
        />

        {/* Caption banner */}
        {(caption || tool === 'TEXT') && (
          <div
            className="absolute left-0 right-0 -translate-y-1/2 bg-black/55 backdrop-blur-sm py-2 px-4 flex justify-center"
            style={{ top: `${captionYFraction * 100}%` }}
          >
            {tool === 'TEXT' ? (
              <div className="w-full max-w-md flex items-center gap-2">
                <input
                  type="text"
                  autoFocus
                  value={caption}
                  onChange={(e) => setCaption(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && setTool('NONE')}
                  placeholder={t('editor.writeCaption')}
                  className="flex-1 bg-transparent text-center text-white text-[16px] font-medium placeholder:text-white/60 outline-none"
                />
                <button
                  onClick={() => setTool('NONE')}
                  className="bg-cyber-blue text-matte-black rounded-full px-3 py-1 text-[12px] font-bold"
                >
                  {t('common.done')}
                </button>
              </div>
            ) : (
              <button
                onClick={() => setTool('TEXT')}
                className="text-white text-[16px] font-medium text-center"
              >
                {caption}
              </button>
            )}
          </div>
        )}

        {/* Top toolbar */}
        <div className="absolute top-4 left-4 right-4 z-10 flex items-start justify-between">
          <button
            onClick={onDiscard}
            title="Discard"
            className="w-10 h-10 rounded-full bg-black/55 backdrop-blur-md border border-white/15 flex items-center justify-center text-white hover:bg-black/75"
          >
            <X className="w-5 h-5" />
          </button>

          <div className="flex flex-col gap-2">
            {[
              { mode: 'TEXT' as ToolMode, icon: <Type className="w-4 h-4" />, label: 'Add caption' },
              { mode: 'DRAW' as ToolMode, icon: <Pencil className="w-4 h-4" />, label: 'Doodle draw' },
              { mode: 'STICKER' as ToolMode, icon: <Smile className="w-4 h-4" />, label: 'Stickers' },
            ].map((item) => (
              <button
                key={item.mode}
                onClick={() => setTool(tool === item.mode ? 'NONE' : item.mode)}
                title={item.label}
                className={`w-10 h-10 rounded-full backdrop-blur-md border flex items-center justify-center transition-colors ${
                  tool === item.mode
                    ? 'bg-cyber-blue border-cyber-blue text-matte-black'
                    : 'bg-black/55 border-white/15 text-white hover:bg-black/75'
                }`}
              >
                {item.icon}
              </button>
            ))}

            <button
              onClick={cycleTimer}
              title={t('editor.timer')}
              className="w-10 h-10 rounded-full bg-black/55 backdrop-blur-md border border-white/15 flex items-center justify-center text-white text-[11px] font-bold hover:bg-black/75"
            >
              {timerSeconds === 0 ? '∞' : `${timerSeconds}s`}
            </button>
          </div>
        </div>

        {/* Doodle controls */}
        {tool === 'DRAW' && (
          <div className="absolute top-16 left-4 z-10 flex items-center gap-2 bg-black/60 backdrop-blur-md border border-white/15 rounded-full px-3 py-1.5">
            {DOODLE_COLORS.map((hex) => (
              <button
                key={hex}
                onClick={() => setDoodleColor(hex)}
                className={`w-6 h-6 rounded-full border-2 ${
                  doodleColor === hex ? 'border-white scale-110' : 'border-transparent'
                }`}
                style={{ backgroundColor: hex }}
              />
            ))}
            <button
              onClick={() => setDoodles((prev) => prev.slice(0, -1))}
              title="Undo stroke"
              className="ml-1 text-white/80 hover:text-white"
            >
              <Undo2 className="w-4 h-4" />
            </button>
            <button
              onClick={() => setDoodles([])}
              title="Clear doodle"
              className="text-white/80 hover:text-snap-crimson"
            >
              <Trash2 className="w-4 h-4" />
            </button>
          </div>
        )}

        {/* Caption vertical position quick toggle when text editing */}
        {tool === 'TEXT' && (
          <div className="absolute bottom-4 left-1/2 -translate-x-1/2 z-10 flex items-center gap-2 bg-black/60 backdrop-blur-md border border-white/15 rounded-full px-3 py-1.5">
            <span className="text-[11px] text-white/80">{t('editor.position')}:</span>
            {[
              { label: 'Top', y: 0.25 },
              { label: 'Mid', y: 0.55 },
              { label: 'Low', y: 0.78 },
            ].map((pos) => (
              <button
                key={pos.label}
                onClick={() => setCaptionYFraction(pos.y)}
                className={`px-2.5 py-0.5 rounded-full text-[11px] font-semibold ${
                  Math.abs(captionYFraction - pos.y) < 0.05
                    ? 'bg-cyber-blue text-matte-black'
                    : 'text-white/80 hover:text-white'
                }`}
              >
                {pos.label}
              </button>
            ))}
          </div>
        )}

        {/* Sticker picker overlay */}
        {tool === 'STICKER' && (
          <div className="absolute inset-x-4 bottom-4 z-20 bg-charcoal-surface/95 backdrop-blur-lg border border-soft-border rounded-[22px] p-4 shadow-2xl">
            <div className="flex items-center justify-between mb-3">
              <span className="text-[13px] font-semibold text-ink-primary">{t('editor.addSticker')}</span>
              <button onClick={() => setTool('NONE')} className="text-ink-tertiary hover:text-ink-primary">
                <X className="w-4 h-4" />
              </button>
            </div>
            <div className="flex gap-2 overflow-x-auto no-scrollbar pb-2">
              {QUICK_STICKER_EMOJIS.map((emoji) => (
                <button
                  key={emoji}
                  onClick={() => addEmojiSticker(emoji)}
                  className="w-11 h-11 rounded-2xl bg-elevated-card hover:bg-soft-border/60 flex items-center justify-center text-[22px] shrink-0"
                >
                  {emoji}
                </button>
              ))}
            </div>
            <div className="mt-2 flex gap-2.5 overflow-x-auto no-scrollbar pt-2 border-t border-subtle-border">
              {Object.values(AvatarMood).map((mood) => (
                <button
                  key={mood}
                  onClick={() => addMoodSticker(mood)}
                  className="shrink-0 flex flex-col items-center gap-1 hover:scale-105 transition-transform"
                >
                  <AvatarMoodSticker config={currentUser.avatar} mood={mood} sizePx={62} />
                  <span className="text-[10px] text-ink-secondary">
                    {AVATAR_MOOD_META[mood].label}
                  </span>
                </button>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Bottom filter strip + Send To button */}
      <div className="shrink-0 bg-deep-obsidian border-t border-subtle-border px-4 py-3 flex items-center justify-between gap-3">
        <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
          {Object.values(SnapFilter).map((f) => (
            <button
              key={f}
              onClick={() => setFilter(f)}
              className={`px-3 py-1.5 rounded-full text-[12px] font-semibold shrink-0 transition-colors ${
                filter === f
                  ? 'bg-cyber-blue text-matte-black'
                  : 'bg-charcoal-surface text-ink-secondary hover:text-ink-primary border border-subtle-border'
              }`}
            >
              {SNAP_FILTER_LABELS[f]}
            </button>
          ))}
        </div>

        <button
          onClick={() => setShowSendSheet(true)}
          className="inline-flex items-center gap-1.5 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13.5px] px-4 py-2.5 rounded-full shrink-0 transition-colors"
        >
          {t('editor.sendTo')}
          <Send className="w-4 h-4" />
        </button>
      </div>

      {/* Send To modal */}
      {showSendSheet && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-end sm:items-center justify-center p-0 sm:p-4">
          <div className="w-full sm:max-w-[420px] bg-charcoal-surface border border-subtle-border rounded-t-[24px] sm:rounded-[24px] p-5 max-h-[80vh] flex flex-col">
            <div className="flex items-center justify-between mb-4">
              <div>
                <h3 className="text-[18px] font-bold text-ink-primary">{t('editor.sendSnap')}</h3>
                <p className="text-[12px] text-ink-tertiary flex items-center gap-1 mt-0.5">
                  <Clock className="w-3 h-3" />
                  {t('editor.timer')}: {timerSeconds === 0 ? '∞' : `${timerSeconds}s`}
                </p>
              </div>
              <button
                onClick={() => setShowSendSheet(false)}
                className="w-8 h-8 rounded-full hover:bg-elevated-card flex items-center justify-center text-ink-secondary"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="flex-1 overflow-y-auto space-y-2 pr-1">
              <button
                onClick={() => setPostToStory((v) => !v)}
                className={`w-full flex items-center justify-between p-3 rounded-[16px] border transition-colors ${
                  postToStory
                    ? 'bg-cyber-blue-container border-cyber-blue/50'
                    : 'bg-deep-obsidian border-subtle-border hover:bg-elevated-card'
                }`}
              >
                <div className="text-left">
                  <p className="text-[14px] font-semibold text-ink-primary">{t('chats.yourStory')}</p>
                  <p className="text-[12px] text-ink-tertiary">{t('editor.visible24h')}</p>
                </div>
                <span
                  className={`w-6 h-6 rounded-full flex items-center justify-center border ${
                    postToStory
                      ? 'bg-cyber-blue border-cyber-blue text-matte-black'
                      : 'border-soft-border'
                  }`}
                >
                  {postToStory && <Check className="w-3.5 h-3.5 stroke-[3]" />}
                </span>
              </button>

              {threads.length > 0 && (
                <p className="pt-2 px-1 text-[11px] font-semibold uppercase tracking-wider text-ink-tertiary">
                  {t('editor.chatsAndGroups')}
                </p>
              )}

              {threads.map((t) => {
                const active = selectedThreads.has(t.id);
                return (
                  <button
                    key={t.id}
                    onClick={() => toggleThread(t.id)}
                    className={`w-full flex items-center justify-between p-3 rounded-[16px] border transition-colors ${
                      active
                        ? 'bg-cyber-blue-container border-cyber-blue/50'
                        : 'bg-deep-obsidian border-subtle-border hover:bg-elevated-card'
                    }`}
                  >
                    <div className="flex items-center gap-2.5 min-w-0">
                      <span className="text-[18px]">{t.isGroup ? t.groupEmoji : '💬'}</span>
                      <span className="text-[14px] font-semibold text-ink-primary truncate">
                        {t.title}
                      </span>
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
              })}
            </div>

            <button
              onClick={handleConfirmSend}
              disabled={!postToStory && selectedThreads.size === 0}
              className="mt-4 w-full bg-cyber-blue hover:bg-cyber-blue-dim disabled:opacity-40 text-matte-black font-bold text-[14px] py-3.5 rounded-[14px] transition-colors flex items-center justify-center gap-2"
            >
              {t('editor.sendNow')}
              <Send className="w-4 h-4" />
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
