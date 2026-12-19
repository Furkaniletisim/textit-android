import React, { useState } from 'react';
import { Check, ChevronLeft, Dices } from 'lucide-react';
import {
  AccessoryStyle,
  ACCESSORY_STYLE_LABELS,
  type AvatarConfig,
  BrowStyle,
  BROW_STYLE_LABELS,
  EyeStyle,
  EYE_STYLE_LABELS,
  FaceShape,
  FACE_SHAPE_LABELS,
  HairStyle,
  HAIR_STYLE_LABELS,
  MouthStyle,
  MOUTH_STYLE_LABELS,
  type UserProfile,
} from '../types/models';
import {
  BACKDROP_PAIRS,
  EYE_COLORS,
  HAIR_COLORS,
  OUTFIT_COLORS,
  SKIN_SWATCHES,
} from '../lib/avatarPresets';
import { AvatarArtwork } from '../components/AvatarCanvas';
import { useI18n } from '../i18n/LanguageContext';
import type { TranslationKey } from '../i18n/translations';

interface AvatarBuilderScreenProps {
  currentUser: UserProfile;
  onRandomize: () => AvatarConfig;
  onSave: (config: AvatarConfig) => void;
  onBack: () => void;
}

const CATEGORIES = ['Skin', 'Face', 'Hair', 'Eyes', 'Mouth', 'Extras', 'Outfit', 'Backdrop'] as const;
type Category = (typeof CATEGORIES)[number];

const CATEGORY_KEYS: Record<Category, TranslationKey> = {
  Skin: 'avatar.skin',
  Face: 'avatar.face',
  Hair: 'avatar.hair',
  Eyes: 'avatar.eyes',
  Mouth: 'avatar.mouth',
  Extras: 'avatar.extras',
  Outfit: 'avatar.outfit',
  Backdrop: 'avatar.backdrop',
};

export const AvatarBuilderScreen: React.FC<AvatarBuilderScreenProps> = ({
  currentUser,
  onRandomize,
  onSave,
  onBack,
}) => {
  const { t } = useI18n();
  const [draft, setDraft] = useState<AvatarConfig>(currentUser.avatar);
  const [category, setCategory] = useState<Category>('Hair');

  const update = (patch: Partial<AvatarConfig>) =>
    setDraft((prev) => ({ ...prev, ...patch }));

  return (
    <div className="h-full w-full bg-matte-black flex flex-col overflow-hidden">
      {/* Header */}
      <header className="shrink-0 h-[66px] px-4 bg-deep-obsidian border-b border-subtle-border flex items-center justify-between gap-2">
        <button
          onClick={onBack}
          className="inline-flex items-center gap-1 text-ink-secondary hover:text-ink-primary font-semibold text-[14px]"
        >
          <ChevronLeft className="w-5 h-5" />
          {t('common.back')}
        </button>

        <h2 className="text-[16px] font-bold text-ink-primary">{t('avatar.title')}</h2>

        <div className="flex items-center gap-2">
          <button
            onClick={() => setDraft(onRandomize())}
            title="Randomize"
            className="w-9 h-9 rounded-full bg-charcoal-surface hover:bg-elevated-card border border-subtle-border flex items-center justify-center text-ink-primary"
          >
            <Dices className="w-4 h-4 text-cyber-blue" />
          </button>
          <button
            onClick={() => onSave(draft)}
            className="inline-flex items-center gap-1 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13px] px-4 py-2 rounded-full"
          >
            <Check className="w-4 h-4 stroke-[2.5]" />
            {t('common.save')}
          </button>
        </div>
      </header>

      {/* Live Preview */}
      <div className="shrink-0 py-6 flex flex-col items-center justify-center bg-gradient-to-b from-deep-obsidian to-matte-black border-b border-subtle-border">
        <AvatarArtwork
          config={draft}
          circular={false}
          className="w-44 h-44 sm:w-52 sm:h-52 border-2 border-subtle-border shadow-2xl"
        />
      </div>

      {/* Category tabs */}
      <div className="shrink-0 px-4 py-3 bg-deep-obsidian border-b border-subtle-border flex gap-2 overflow-x-auto no-scrollbar">
        {CATEGORIES.map((cat) => (
          <button
            key={cat}
            onClick={() => setCategory(cat)}
            className={`px-4 py-1.5 rounded-full text-[13px] font-semibold shrink-0 transition-colors ${
              category === cat
                ? 'bg-cyber-blue text-matte-black'
                : 'bg-charcoal-surface text-ink-secondary hover:text-ink-primary border border-subtle-border'
            }`}
          >
            {t(CATEGORY_KEYS[cat])}
          </button>
        ))}
      </div>

      {/* Options */}
      <div className="flex-1 overflow-y-auto p-4 sm:p-6">
        <div className="max-w-xl mx-auto space-y-5">
          {category === 'Skin' && (
            <SwatchRow
              label="Skin Tone"
              colors={SKIN_SWATCHES}
              selected={draft.skinTone}
              onSelect={(skinTone) => update({ skinTone })}
            />
          )}

          {category === 'Face' && (
            <OptionGrid
              label="Face Shape"
              items={Object.values(FaceShape).map((s) => ({
                value: s,
                label: FACE_SHAPE_LABELS[s],
              }))}
              selected={draft.faceShape}
              onSelect={(faceShape) => update({ faceShape })}
            />
          )}

          {category === 'Hair' && (
            <>
              <OptionGrid
                label="Hair Style"
                items={Object.values(HairStyle).map((s) => ({
                  value: s,
                  label: HAIR_STYLE_LABELS[s],
                }))}
                selected={draft.hairStyle}
                onSelect={(hairStyle) => update({ hairStyle })}
              />
              <SwatchRow
                label="Hair Color"
                colors={HAIR_COLORS}
                selected={draft.hairColor}
                onSelect={(hairColor) => update({ hairColor })}
              />
            </>
          )}

          {category === 'Eyes' && (
            <>
              <OptionGrid
                label="Eye Style"
                items={Object.values(EyeStyle).map((s) => ({
                  value: s,
                  label: EYE_STYLE_LABELS[s],
                }))}
                selected={draft.eyeStyle}
                onSelect={(eyeStyle) => update({ eyeStyle })}
              />
              <SwatchRow
                label="Eye Color"
                colors={EYE_COLORS}
                selected={draft.eyeColor}
                onSelect={(eyeColor) => update({ eyeColor })}
              />
              <OptionGrid
                label="Eyebrows"
                items={Object.values(BrowStyle).map((s) => ({
                  value: s,
                  label: BROW_STYLE_LABELS[s],
                }))}
                selected={draft.browStyle}
                onSelect={(browStyle) => update({ browStyle })}
              />
            </>
          )}

          {category === 'Mouth' && (
            <OptionGrid
              label="Expression"
              items={Object.values(MouthStyle).map((s) => ({
                value: s,
                label: MOUTH_STYLE_LABELS[s],
              }))}
              selected={draft.mouthStyle}
              onSelect={(mouthStyle) => update({ mouthStyle })}
            />
          )}

          {category === 'Extras' && (
            <OptionGrid
              label="Accessories"
              items={Object.values(AccessoryStyle).map((s) => ({
                value: s,
                label: ACCESSORY_STYLE_LABELS[s],
              }))}
              selected={draft.accessory}
              onSelect={(accessory) => update({ accessory })}
            />
          )}

          {category === 'Outfit' && (
            <SwatchRow
              label="Hoodie Color"
              colors={OUTFIT_COLORS}
              selected={draft.outfitColor}
              onSelect={(outfitColor) => update({ outfitColor })}
            />
          )}

          {category === 'Backdrop' && (
            <div>
              <p className="text-[12px] font-semibold uppercase tracking-wider text-ink-tertiary mb-3">
                Backdrop Gradient
              </p>
              <div className="grid grid-cols-4 gap-3">
                {BACKDROP_PAIRS.map(([start, end]) => {
                  const active = draft.backgroundStart === start && draft.backgroundEnd === end;
                  return (
                    <button
                      key={`${start}_${end}`}
                      onClick={() => update({ backgroundStart: start, backgroundEnd: end })}
                      className={`h-16 rounded-[16px] border-2 transition-transform ${
                        active ? 'border-cyber-blue scale-105' : 'border-subtle-border'
                      }`}
                      style={{ background: `linear-gradient(135deg, ${start}, ${end})` }}
                    />
                  );
                })}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

function SwatchRow({
  label,
  colors,
  selected,
  onSelect,
}: {
  label: string;
  colors: string[];
  selected: string;
  onSelect: (hex: string) => void;
}) {
  return (
    <div>
      <p className="text-[12px] font-semibold uppercase tracking-wider text-ink-tertiary mb-3">
        {label}
      </p>
      <div className="flex flex-wrap gap-3">
        {colors.map((hex) => {
          const active = selected.toLowerCase() === hex.toLowerCase();
          return (
            <button
              key={hex}
              onClick={() => onSelect(hex)}
              className={`w-12 h-12 rounded-full border-2 transition-transform flex items-center justify-center ${
                active ? 'border-white scale-110 shadow-lg' : 'border-subtle-border'
              }`}
              style={{ backgroundColor: hex }}
            >
              {active && <Check className="w-5 h-5 text-white drop-shadow" />}
            </button>
          );
        })}
      </div>
    </div>
  );
}

function OptionGrid<T extends string>({
  label,
  items,
  selected,
  onSelect,
}: {
  label: string;
  items: Array<{ value: T; label: string }>;
  selected: T;
  onSelect: (val: T) => void;
}) {
  return (
    <div>
      <p className="text-[12px] font-semibold uppercase tracking-wider text-ink-tertiary mb-3">
        {label}
      </p>
      <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
        {items.map((item) => {
          const active = selected === item.value;
          return (
            <button
              key={item.value}
              onClick={() => onSelect(item.value)}
              className={`py-3 px-3 rounded-[14px] text-[13.5px] font-semibold border transition-colors ${
                active
                  ? 'bg-cyber-blue-container border-cyber-blue text-ice-blue'
                  : 'bg-charcoal-surface border-subtle-border text-ink-secondary hover:text-ink-primary hover:bg-elevated-card'
              }`}
            >
              {item.label}
            </button>
          );
        })}
      </div>
    </div>
  );
}
