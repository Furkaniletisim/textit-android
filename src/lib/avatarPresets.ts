import {
  AccessoryStyle,
  type AvatarConfig,
  BrowStyle,
  EyeStyle,
  FaceShape,
  HairStyle,
  MouthStyle,
} from '../types/models';

export const SKIN_SWATCHES = [
  '#F4D6C1',
  '#F0C9A9',
  '#E0B18F',
  '#D9A47F',
  '#C98E67',
  '#B97D56',
  '#A96F49',
  '#8A5638',
  '#653B24',
];

export const HAIR_COLORS = [
  '#141418',
  '#2B1E1A',
  '#5A3825',
  '#A46B39',
  '#E1B866',
  '#3B62FF',
  '#00D4FF',
  '#A855F7',
  '#FF4F79',
];

export const EYE_COLORS = [
  '#00D4FF',
  '#65E8FF',
  '#6AD98B',
  '#FFB454',
  '#B56BFF',
  '#FF7CA3',
  '#4B3621',
  '#22242E',
];

export const OUTFIT_COLORS = [
  '#00B8DE',
  '#A855F7',
  '#FF6B35',
  '#22C58B',
  '#FF4F79',
  '#3B62FF',
  '#1F212B',
  '#EAB308',
];

export const BACKDROP_PAIRS: Array<[string, string]> = [
  ['#0A3647', '#151520'],
  ['#2D1842', '#12131B'],
  ['#3B1D14', '#14141A'],
  ['#0D352B', '#12131A'],
  ['#1E2240', '#111218'],
  ['#3A1826', '#121319'],
  ['#1A1C24', '#0B0B0D'],
  ['#004C66', '#1D0E30'],
];

export const GROUP_EMOJIS = ['👋', '🎉', '🔥', '🎮', '☕', '🎧', '✨', '📸'];
export const QUICK_REACTION_EMOJIS = ['🔥', '😂', '💙', '✨', '👀'];
export const DOODLE_COLORS = ['#00D4FF', '#FFFFFF', '#FF3E6C', '#FFC145', '#2BE38A', '#B56BFF'];
export const TIMER_OPTIONS = [1, 3, 5, 10, 0];
export const QUICK_STICKER_EMOJIS = ['🔥', '⚡', '😂', '💙', '🌙', '✨', '🎮', '📸'];

export interface CameraScenePreset {
  key: string;
  label: string;
  isGradient: boolean;
}

export const CAMERA_SCENES: CameraScenePreset[] = [
  { key: 'neon_city', label: 'Neon', isGradient: false },
  { key: 'sunset_roof', label: 'Rooftop', isGradient: false },
  { key: 'coffee', label: 'Cafe', isGradient: false },
  { key: 'gradient_cyber', label: 'Blue', isGradient: true },
  { key: 'gradient_sunset', label: 'Sunset', isGradient: true },
  { key: 'gradient_emerald', label: 'Mint', isGradient: true },
];

function pick<T>(arr: T[]): T {
  return arr[Math.floor(Math.random() * arr.length)];
}

export function randomAvatarConfig(): AvatarConfig {
  const skins = ['#F4D6C1', '#F0C9A9', '#E0B18F', '#C98E67', '#A96F49', '#78492E'];
  const hairs = ['#1D1D22', '#2B1E1A', '#5A3825', '#C79248', '#3B62FF', '#4DA3FF', '#A78BFA', '#E56B7F'];
  const eyes = ['#4E7AC7', '#5BA88E', '#C89352', '#8E7CC3', '#4B3621', '#6D5045'];
  const outfits = ['#4DA3FF', '#A78BFA', '#FF8C42', '#3ED598', '#FF6B81', '#5C7CFA', '#2C2E38'];
  const bgs: Array<[string, string]> = [
    ['#233B55', '#171A24'],
    ['#3A2848', '#1A1722'],
    ['#442C22', '#1A1617'],
    ['#203A34', '#151A1C'],
    ['#262B45', '#171822'],
    ['#422631', '#1B161B'],
  ];
  const [backgroundStart, backgroundEnd] = pick(bgs);
  return {
    skinTone: pick(skins),
    faceShape: pick(Object.values(FaceShape)),
    hairStyle: pick(Object.values(HairStyle)),
    hairColor: pick(hairs),
    eyeStyle: pick(Object.values(EyeStyle)),
    eyeColor: pick(eyes),
    browStyle: pick(Object.values(BrowStyle)),
    mouthStyle: pick(Object.values(MouthStyle)),
    accessory: pick(Object.values(AccessoryStyle)),
    outfitColor: pick(outfits),
    backgroundStart,
    backgroundEnd,
  };
}
