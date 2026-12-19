import React, { useId } from 'react';
import {
  AccessoryStyle,
  type AvatarConfig,
  AvatarMood,
  AVATAR_MOOD_META,
  BrowStyle,
  EyeStyle,
  FaceShape,
  HairStyle,
  MouthStyle,
} from '../types/models';

function parseHexToRgb(hex: string, fallback: [number, number, number]): [number, number, number] {
  const clean = hex.replace('#', '');
  if (clean.length === 6) {
    const num = parseInt(clean, 16);
    if (!Number.isNaN(num)) {
      return [(num >> 16) & 255, (num >> 8) & 255, num & 255];
    }
  }
  return fallback;
}

function rgbToHex(r: number, g: number, b: number): string {
  const c = (v: number) =>
    Math.max(0, Math.min(255, Math.round(v)))
      .toString(16)
      .padStart(2, '0');
  return `#${c(r)}${c(g)}${c(b)}`;
}

function darkenHex(hex: string, factor = 0.78): string {
  const [r, g, b] = parseHexToRgb(hex, [77, 163, 255]);
  return rgbToHex(r * factor, g * factor, b * factor);
}

function lightenHex(hex: string, factor = 0.22): string {
  const [r, g, b] = parseHexToRgb(hex, [77, 163, 255]);
  return rgbToHex(r + (255 - r) * factor, g + (255 - g) * factor, b + (255 - b) * factor);
}

interface AvatarArtworkProps {
  config: AvatarConfig;
  className?: string;
  moodOverride?: AvatarMood | null;
  circular?: boolean;
  showGradientBg?: boolean;
}

export const AvatarArtwork: React.FC<AvatarArtworkProps> = ({
  config,
  className = 'w-12 h-12',
  moodOverride = null,
  circular = true,
  showGradientBg = true,
}) => {
  const uid = useId().replace(/:/g, '');
  const skin = config.skinTone || '#D9A47F';
  const hair = config.hairColor || '#1C1E28';
  const eyeTint = config.eyeColor || '#4DA3FF';
  const outfit = config.outfitColor || '#4DA3FF';
  const bgStart = config.backgroundStart || '#233B55';
  const bgEnd = config.backgroundEnd || '#1A1D26';

  const effectiveEye: EyeStyle = (() => {
    switch (moodOverride) {
      case AvatarMood.SLEEPY:
        return EyeStyle.SLEEPY;
      case AvatarMood.FIRE:
      case AvatarMood.HYPE:
        return EyeStyle.FOCUSED;
      case AvatarMood.HEART:
      case AvatarMood.GG:
        return EyeStyle.HAPPY;
      case AvatarMood.WAVE:
        return EyeStyle.WINK;
      default:
        return config.eyeStyle;
    }
  })();

  const effectiveMouth: MouthStyle = (() => {
    switch (moodOverride) {
      case AvatarMood.FIRE:
      case AvatarMood.HYPE:
        return MouthStyle.GRIN;
      case AvatarMood.SLEEPY:
        return MouthStyle.OH;
      case AvatarMood.WAVE:
      case AvatarMood.HEART:
        return MouthStyle.SMILE;
      case AvatarMood.GG:
        return MouthStyle.SMIRK;
      default:
        return config.mouthStyle;
    }
  })();

  const hairHighlight = lightenHex(hair, 0.22);
  const browColor = darkenHex(hair, 0.9);
  const darkEye = '#14151C';
  const darkMouth = '#422126';

  const bgGradId = `bg_${uid}`;
  const visorGradId = `visor_${uid}`;

  return (
    <div
      className={`relative overflow-hidden shrink-0 select-none ${
        circular ? 'rounded-full' : 'rounded-[22px]'
      } ${className}`}
    >
      <svg
        viewBox="0 0 100 100"
        className="w-full h-full block"
        preserveAspectRatio="xMidYMid slice"
        aria-hidden="true"
      >
        <defs>
          <linearGradient id={bgGradId} x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stopColor={bgStart} />
            <stop offset="100%" stopColor={bgEnd} />
          </linearGradient>
          <linearGradient id={visorGradId} x1="0%" y1="50%" x2="100%" y2="50%">
            <stop offset="0%" stopColor="#00D4FF" stopOpacity="0.82" />
            <stop offset="100%" stopColor="#7B61FF" stopOpacity="0.82" />
          </linearGradient>
        </defs>

        {showGradientBg && (
          <>
            <rect width="100" height="100" fill={`url(#${bgGradId})`} />
            <circle cx="50" cy="44" r="38" fill="#FFFFFF" fillOpacity="0.08" />
          </>
        )}

        {/* Back hair */}
        {config.hairStyle === HairStyle.AFRO && (
          <g fill={hair}>
            <circle cx="50" cy="35" r="32" />
            <circle cx="29" cy="31" r="17" />
            <circle cx="71" cy="31" r="17" />
          </g>
        )}
        {config.hairStyle === HairStyle.BOB && (
          <rect x="21.5" y="20" width="57" height="48" rx="19" ry="22" fill={hair} />
        )}
        {config.hairStyle === HairStyle.BUN && (
          <g fill={hair}>
            <circle cx="50" cy="15.5" r="14.5" />
            <ellipse cx="50" cy="36" rx="24" ry="15" />
          </g>
        )}
        {(config.hairStyle === HairStyle.CURTAIN ||
          config.hairStyle === HairStyle.SWEEP ||
          config.hairStyle === HairStyle.SPIKY ||
          config.hairStyle === HairStyle.BUZZ) && (
          <ellipse cx="50" cy="34" rx="23.5" ry="13" fill={hair} />
        )}

        {/* Shoulders / Hoodie */}
        <path
          d="M 13 105 C 14 77 28 73 39 72 L 61 72 C 72 73 86 77 87 105 Z"
          fill={outfit}
        />
        {/* Inner collar shadow */}
        <ellipse cx="50" cy="75.5" rx="14.5" ry="6" fill={darkenHex(outfit, 0.72)} />
        {/* Drawstrings */}
        <line
          x1="44"
          y1="79"
          x2="43.5"
          y2="91"
          stroke="#FFFFFF"
          strokeOpacity="0.85"
          strokeWidth="1.8"
          strokeLinecap="round"
        />
        <line
          x1="56"
          y1="79"
          x2="56.5"
          y2="91"
          stroke="#FFFFFF"
          strokeOpacity="0.85"
          strokeWidth="1.8"
          strokeLinecap="round"
        />
        {/* Hoodie highlight */}
        <path
          d="M 19 85 A 33 21 0 0 1 38 74"
          fill="none"
          stroke={lightenHex(outfit, 0.28)}
          strokeOpacity="0.5"
          strokeWidth="2"
          strokeLinecap="round"
        />

        {/* Neck */}
        <rect x="42.2" y="63.5" width="15.6" height="12.5" rx="4" fill={darkenHex(skin, 0.9)} />

        {/* Ears */}
        <circle cx="27.5" cy="47" r="5.6" fill={darkenHex(skin, 0.94)} />
        <circle cx="72.5" cy="47" r="5.6" fill={darkenHex(skin, 0.94)} />
        <circle cx="27.5" cy="47" r="2.8" fill={darkenHex(skin, 0.8)} />
        <circle cx="72.5" cy="47" r="2.8" fill={darkenHex(skin, 0.8)} />

        {/* Face shape */}
        {config.faceShape === FaceShape.ROUND && (
          <ellipse cx="50" cy="47" rx="22" ry="21" fill={skin} />
        )}
        {config.faceShape === FaceShape.OVAL && (
          <ellipse cx="50" cy="46" rx="21" ry="23" fill={skin} />
        )}
        {config.faceShape === FaceShape.SQUARE && (
          <rect x="28.5" y="24.5" width="43" height="42" rx="12" ry="14" fill={skin} />
        )}
        {config.faceShape === FaceShape.HEART && (
          <path
            d="M 50 68 C 26 60 26 27 50 24.5 C 74 27 74 60 50 68 Z"
            fill={skin}
          />
        )}
        {/* Chin shade */}
        <path
          d="M 36.5 62 A 15 6.5 0 0 0 63.5 62"
          fill="none"
          stroke={darkenHex(skin, 0.93)}
          strokeOpacity="0.55"
          strokeWidth="1.5"
          strokeLinecap="round"
        />

        {/* Soft blush */}
        <ellipse
          cx="36.75"
          cy="52.25"
          rx="4.25"
          ry="2.25"
          fill="#FF6B8A"
          fillOpacity={moodOverride === AvatarMood.HEART ? 0.42 : 0.19}
        />
        <ellipse
          cx="63.25"
          cy="52.25"
          rx="4.25"
          ry="2.25"
          fill="#FF6B8A"
          fillOpacity={moodOverride === AvatarMood.HEART ? 0.42 : 0.19}
        />

        {/* Nose */}
        <path
          d="M 47.2 49.5 A 3.2 2.4 0 0 0 52.8 49.5"
          fill="none"
          stroke={darkenHex(skin, 0.72)}
          strokeWidth="1.7"
          strokeLinecap="round"
        />

        {/* Eyes */}
        {effectiveEye === EyeStyle.DEFAULT &&
          [40.8, 59.2].map((x) => (
            <g key={x}>
              <ellipse cx={x} cy="43.5" rx="4.4" ry="3.0" fill="#FFFFFF" />
              <circle cx={x} cy="43.5" r="2.7" fill={eyeTint} />
              <circle cx={x} cy="43.5" r="1.5" fill={darkEye} />
              <circle cx={x - 0.9} cy="42.6" r="0.8" fill="#FFFFFF" />
            </g>
          ))}
        {effectiveEye === EyeStyle.WINK && (
          <g>
            <ellipse cx="40.8" cy="43.5" rx="4.4" ry="3.0" fill="#FFFFFF" />
            <circle cx="40.8" cy="43.5" r="2.7" fill={eyeTint} />
            <circle cx="40.8" cy="43.5" r="1.5" fill={darkEye} />
            <circle cx="39.9" cy="42.6" r="0.8" fill="#FFFFFF" />
            <path
              d="M 55.4 44.2 Q 59.2 40.5 63 44.2"
              fill="none"
              stroke={darkEye}
              strokeWidth="2.2"
              strokeLinecap="round"
            />
          </g>
        )}
        {effectiveEye === EyeStyle.HAPPY &&
          [40.8, 59.2].map((x) => (
            <path
              key={x}
              d={`M ${x - 4} 44.5 Q ${x} 40.2 ${x + 4} 44.5`}
              fill="none"
              stroke={darkEye}
              strokeWidth="2.4"
              strokeLinecap="round"
            />
          ))}
        {effectiveEye === EyeStyle.FOCUSED &&
          [40.8, 59.2].map((x) => (
            <g key={x}>
              <rect x={x - 4.4} y="41.3" width="8.8" height="4.4" rx="2" fill="#FFFFFF" />
              <circle cx={x} cy="43.5" r="2.1" fill={eyeTint} />
              <circle cx={x} cy="43.5" r="1.2" fill={darkEye} />
            </g>
          ))}
        {effectiveEye === EyeStyle.SLEEPY &&
          [40.8, 59.2].map((x) => (
            <path
              key={x}
              d={`M ${x - 4} 43.2 Q ${x} 46.5 ${x + 4} 43.2`}
              fill="none"
              stroke={darkEye}
              strokeWidth="2.2"
              strokeLinecap="round"
            />
          ))}

        {/* Brows */}
        {config.browStyle === BrowStyle.ARCHED ? (
          <g fill="none" stroke={browColor} strokeWidth="1.8" strokeLinecap="round">
            <path d="M 35.8 37.8 Q 40.8 34.4 45.8 37.8" />
            <path d="M 54.2 37.8 Q 59.2 34.4 64.2 37.8" />
          </g>
        ) : (
          <g
            stroke={browColor}
            strokeWidth={config.browStyle === BrowStyle.BOLD ? 2.8 : 1.8}
            strokeLinecap="round"
          >
            <line
              x1="36"
              y1={config.browStyle === BrowStyle.RAISED ? 35.4 : 37.2}
              x2="45.5"
              y2={config.browStyle === BrowStyle.RAISED ? 34.6 : 36.4}
            />
            <line x1="54.5" y1="36.6" x2="64" y2="37.2" />
          </g>
        )}

        {/* Mouth */}
        {effectiveMouth === MouthStyle.SMILE && (
          <path
            d="M 42.6 57.5 A 7.8 3.4 0 0 0 57.4 57.5"
            fill="none"
            stroke={darkMouth}
            strokeWidth="2.2"
            strokeLinecap="round"
          />
        )}
        {effectiveMouth === MouthStyle.GRIN && (
          <path
            d="M 41.5 56 Q 50 63.5 58.5 56 Z"
            fill="#FFFFFF"
            stroke={darkMouth}
            strokeWidth="1.7"
            strokeLinejoin="round"
          />
        )}
        {effectiveMouth === MouthStyle.SMIRK && (
          <path
            d="M 43.8 57.2 Q 52 59 57.8 54.5"
            fill="none"
            stroke={darkMouth}
            strokeWidth="2.1"
            strokeLinecap="round"
          />
        )}
        {effectiveMouth === MouthStyle.OH && (
          <ellipse cx="50" cy="57.3" rx="3.2" ry="2.8" fill={darkMouth} />
        )}
        {effectiveMouth === MouthStyle.COOL && (
          <line
            x1="44"
            y1="57"
            x2="56"
            y2="57"
            stroke={darkMouth}
            strokeWidth="2.1"
            strokeLinecap="round"
          />
        )}

        {/* Front hair */}
        {config.hairStyle === HairStyle.BUZZ && (
          <path
            d="M 28.5 33 A 21.5 11 0 0 1 71.5 33 Z"
            fill={hair}
            fillOpacity="0.85"
          />
        )}
        {config.hairStyle === HairStyle.SPIKY && (
          <path
            d="M 27 36 L 31 18 L 41 26 L 48 13 L 58 24 L 67 17 L 73.5 36 Q 50 28 27 36 Z"
            fill={hair}
            stroke={hairHighlight}
            strokeOpacity="0.22"
            strokeWidth="1"
            strokeLinejoin="round"
          />
        )}
        {config.hairStyle === HairStyle.CURTAIN && (
          <g>
            <path
              d="M 51 20 C 32 18 24 30 28 44 C 35 37 42 31 49 29 Z"
              fill={hair}
            />
            <path
              d="M 49 20 C 68 18 76 30 72 44 C 65 37 58 31 51 29 Z"
              fill={hair}
            />
            <path
              d="M 33 28 A 19 9 0 0 1 48 23.2"
              fill="none"
              stroke={hairHighlight}
              strokeOpacity="0.32"
              strokeWidth="1.8"
              strokeLinecap="round"
            />
          </g>
        )}
        {config.hairStyle === HairStyle.BOB && (
          <path
            d="M 27 35 C 32 18 68 18 73 35 Q 58 31 27 36 Z"
            fill={hair}
          />
        )}
        {config.hairStyle === HairStyle.AFRO && (
          <path d="M 26 32 A 24 12 0 0 1 74 32 Z" fill={hair} />
        )}
        {config.hairStyle === HairStyle.BUN && (
          <g>
            <path d="M 27 33 A 23 11.5 0 0 1 73 33 Z" fill={hair} />
            <rect x="42.5" y="20.5" width="15" height="3.2" rx="1.6" fill="#4DA3FF" />
          </g>
        )}
        {config.hairStyle === HairStyle.SWEEP && (
          <path
            d="M 26.5 39 C 25 18 58 15 74.5 28 C 66 35 42 29 26.5 39 Z"
            fill={hair}
          />
        )}

        {/* Accessories */}
        {config.accessory === AccessoryStyle.ROUND_GLASSES && (
          <g>
            <circle cx="40.5" cy="43.5" r="6.8" fill="#FFFFFF" fillOpacity="0.14" stroke="#1A1D24" strokeWidth="1.9" />
            <circle cx="59.5" cy="43.5" r="6.8" fill="#FFFFFF" fillOpacity="0.14" stroke="#1A1D24" strokeWidth="1.9" />
            <line x1="47.3" y1="43.5" x2="52.7" y2="43.5" stroke="#1A1D24" strokeWidth="1.8" />
          </g>
        )}
        {config.accessory === AccessoryStyle.SHADES && (
          <g>
            <rect x="31.5" y="39.9" width="15.5" height="7.5" rx="3" fill="#111218" />
            <rect x="53" y="39.9" width="15.5" height="7.5" rx="3" fill="#111218" />
            <line x1="47" y1="42" x2="53" y2="42" stroke="#111218" strokeWidth="2.2" />
            <line x1="35" y1="41.5" x2="40" y2="45.5" stroke="#FFFFFF" strokeOpacity="0.35" strokeWidth="1.6" strokeLinecap="round" />
            <line x1="56.5" y1="41.5" x2="61.5" y2="45.5" stroke="#FFFFFF" strokeOpacity="0.35" strokeWidth="1.6" strokeLinecap="round" />
          </g>
        )}
        {config.accessory === AccessoryStyle.VISOR && (
          <rect
            x="30"
            y="39.3"
            width="40"
            height="8.2"
            rx="4"
            fill={`url(#${visorGradId})`}
            stroke="#FFFFFF"
            strokeOpacity="0.65"
            strokeWidth="1.2"
          />
        )}
        {config.accessory === AccessoryStyle.HEADPHONES && (
          <g>
            <path
              d="M 23.5 45 A 26.5 28 0 0 1 76.5 45"
              fill="none"
              stroke="#1D202A"
              strokeWidth="4.2"
              strokeLinecap="round"
            />
            <rect x="20.5" y="40" width="7.5" height="14" rx="3.5" fill="#4DA3FF" />
            <rect x="72" y="40" width="7.5" height="14" rx="3.5" fill="#4DA3FF" />
          </g>
        )}
        {config.accessory === AccessoryStyle.BEANIE && (
          <g>
            <path d="M 25.5 30 C 27 10 73 10 74.5 30 Z" fill="#1E202B" />
            <rect x="24.5" y="27.5" width="51" height="7.5" rx="3.5" fill="#2D3140" />
            <circle cx="64" cy="31.2" r="2.2" fill="#4DA3FF" />
          </g>
        )}
      </svg>
    </div>
  );
};

interface AvatarMoodStickerProps {
  config: AvatarConfig;
  mood: AvatarMood;
  sizePx?: number;
  className?: string;
}

export const AvatarMoodSticker: React.FC<AvatarMoodStickerProps> = ({
  config,
  mood,
  sizePx = 84,
  className = '',
}) => {
  const meta = AVATAR_MOOD_META[mood];
  return (
    <div
      className={`relative flex items-center justify-center shrink-0 select-none ${className}`}
      style={{ width: sizePx, height: sizePx }}
    >
      <div className="w-[calc(100%-8px)] h-[calc(100%-8px)] rounded-full border-2 border-white/90 overflow-hidden shadow-lg">
        <AvatarArtwork config={config} moodOverride={mood} className="w-full h-full" />
      </div>
      <div className="absolute -bottom-0.5 left-1/2 -translate-x-1/2 bg-cyber-blue border-[1.5px] border-matte-black rounded-full px-2 py-0.5 whitespace-nowrap shadow">
        <span className="text-[9px] leading-none font-bold text-matte-black">
          {meta.emoji} {meta.badgeText}
        </span>
      </div>
    </div>
  );
};
