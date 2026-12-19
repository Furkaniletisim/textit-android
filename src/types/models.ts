export enum AppTab {
  CHATS = 'CHATS',
  STORIES = 'STORIES',
  CAMERA = 'CAMERA',
  FRIENDS = 'FRIENDS',
  PROFILE = 'PROFILE',
}

export const APP_TAB_LABELS: Record<AppTab, string> = {
  [AppTab.CHATS]: 'Chats',
  [AppTab.STORIES]: 'Stories',
  [AppTab.CAMERA]: 'Camera',
  [AppTab.FRIENDS]: 'Friends',
  [AppTab.PROFILE]: 'Profile',
};

export enum FaceShape {
  ROUND = 'ROUND',
  OVAL = 'OVAL',
  SQUARE = 'SQUARE',
  HEART = 'HEART',
}

export const FACE_SHAPE_LABELS: Record<FaceShape, string> = {
  [FaceShape.ROUND]: 'Round',
  [FaceShape.OVAL]: 'Oval',
  [FaceShape.SQUARE]: 'Sharp',
  [FaceShape.HEART]: 'Soft',
};

export enum HairStyle {
  BUZZ = 'BUZZ',
  SPIKY = 'SPIKY',
  CURTAIN = 'CURTAIN',
  BOB = 'BOB',
  AFRO = 'AFRO',
  BUN = 'BUN',
  SWEEP = 'SWEEP',
}

export const HAIR_STYLE_LABELS: Record<HairStyle, string> = {
  [HairStyle.BUZZ]: 'Buzz',
  [HairStyle.SPIKY]: 'Spiky',
  [HairStyle.CURTAIN]: 'Curtain',
  [HairStyle.BOB]: 'Bob',
  [HairStyle.AFRO]: 'Curly',
  [HairStyle.BUN]: 'Top Bun',
  [HairStyle.SWEEP]: 'Side Sweep',
};

export enum EyeStyle {
  DEFAULT = 'DEFAULT',
  WINK = 'WINK',
  HAPPY = 'HAPPY',
  FOCUSED = 'FOCUSED',
  SLEEPY = 'SLEEPY',
}

export const EYE_STYLE_LABELS: Record<EyeStyle, string> = {
  [EyeStyle.DEFAULT]: 'Classic',
  [EyeStyle.WINK]: 'Wink',
  [EyeStyle.HAPPY]: 'Happy',
  [EyeStyle.FOCUSED]: 'Calm',
  [EyeStyle.SLEEPY]: 'Sleepy',
};

export enum BrowStyle {
  NEUTRAL = 'NEUTRAL',
  ARCHED = 'ARCHED',
  BOLD = 'BOLD',
  RAISED = 'RAISED',
}

export const BROW_STYLE_LABELS: Record<BrowStyle, string> = {
  [BrowStyle.NEUTRAL]: 'Natural',
  [BrowStyle.ARCHED]: 'Arched',
  [BrowStyle.BOLD]: 'Bold',
  [BrowStyle.RAISED]: 'Playful',
};

export enum MouthStyle {
  SMILE = 'SMILE',
  GRIN = 'GRIN',
  SMIRK = 'SMIRK',
  OH = 'OH',
  COOL = 'COOL',
}

export const MOUTH_STYLE_LABELS: Record<MouthStyle, string> = {
  [MouthStyle.SMILE]: 'Smile',
  [MouthStyle.GRIN]: 'Grin',
  [MouthStyle.SMIRK]: 'Smirk',
  [MouthStyle.OH]: 'Wow',
  [MouthStyle.COOL]: 'Neutral',
};

export enum AccessoryStyle {
  NONE = 'NONE',
  ROUND_GLASSES = 'ROUND_GLASSES',
  VISOR = 'VISOR',
  SHADES = 'SHADES',
  HEADPHONES = 'HEADPHONES',
  BEANIE = 'BEANIE',
}

export const ACCESSORY_STYLE_LABELS: Record<AccessoryStyle, string> = {
  [AccessoryStyle.NONE]: 'None',
  [AccessoryStyle.ROUND_GLASSES]: 'Round Glasses',
  [AccessoryStyle.VISOR]: 'Sport Shades',
  [AccessoryStyle.SHADES]: 'Sunglasses',
  [AccessoryStyle.HEADPHONES]: 'Headphones',
  [AccessoryStyle.BEANIE]: 'Beanie',
};

export enum AvatarMood {
  WAVE = 'WAVE',
  FIRE = 'FIRE',
  SLEEPY = 'SLEEPY',
  GG = 'GG',
  HEART = 'HEART',
  HYPE = 'HYPE',
}

export const AVATAR_MOOD_META: Record<
  AvatarMood,
  { label: string; badgeText: string; emoji: string }
> = {
  [AvatarMood.WAVE]: { label: 'Wave', badgeText: 'HI!', emoji: '👋' },
  [AvatarMood.FIRE]: { label: 'Fire', badgeText: 'LIT', emoji: '🔥' },
  [AvatarMood.SLEEPY]: { label: 'Sleepy', badgeText: 'ZZZ', emoji: '😴' },
  [AvatarMood.GG]: { label: 'GG', badgeText: 'GG!', emoji: '🎮' },
  [AvatarMood.HEART]: { label: 'Love', badgeText: 'LOVE', emoji: '💙' },
  [AvatarMood.HYPE]: { label: 'Hype', badgeText: 'YAY!', emoji: '✨' },
};

export interface AvatarConfig {
  skinTone: string;
  faceShape: FaceShape;
  hairStyle: HairStyle;
  hairColor: string;
  eyeStyle: EyeStyle;
  eyeColor: string;
  browStyle: BrowStyle;
  mouthStyle: MouthStyle;
  accessory: AccessoryStyle;
  outfitColor: string;
  backgroundStart: string;
  backgroundEnd: string;
}

export const DEFAULT_AVATAR_CONFIG: AvatarConfig = {
  skinTone: '#E0B18F',
  faceShape: FaceShape.OVAL,
  hairStyle: HairStyle.CURTAIN,
  hairColor: '#2B1E1A',
  eyeStyle: EyeStyle.DEFAULT,
  eyeColor: '#4E7AC7',
  browStyle: BrowStyle.NEUTRAL,
  mouthStyle: MouthStyle.SMILE,
  accessory: AccessoryStyle.NONE,
  outfitColor: '#4DA3FF',
  backgroundStart: '#233B55',
  backgroundEnd: '#1A1D26',
};

export interface AccountCredential {
  userId: string;
  email: string;
  username: string;
  passwordHash: string;
  saltBase64: string;
  createdAt: number;
}

export interface UserProfile {
  id: string;
  name: string;
  username: string;
  email: string;
  bio: string;
  avatar: AvatarConfig;
  streakCount: number;
  streakExpiringSoon: boolean;
  isOnline: boolean;
  snapScore: number;
  lastActiveLabel: string;
  joinedAt: number;
}

export interface Friendship {
  userA: string;
  userB: string;
  status: 'pending' | 'accepted';
  requestedBy: string;
  streakCount: number;
  streakExpiringSoon: boolean;
}

export enum MessageType {
  TEXT = 'TEXT',
  SNAP = 'SNAP',
  STICKER = 'STICKER',
  SYSTEM = 'SYSTEM',
}

export enum SnapFilter {
  NONE = 'NONE',
  CYBER = 'CYBER',
  MATTE = 'MATTE',
  WARM = 'WARM',
  BW = 'BW',
  GLITCH = 'GLITCH',
}

export const SNAP_FILTER_LABELS: Record<SnapFilter, string> = {
  [SnapFilter.NONE]: 'Original',
  [SnapFilter.CYBER]: 'Cool',
  [SnapFilter.MATTE]: 'Soft',
  [SnapFilter.WARM]: 'Warm',
  [SnapFilter.BW]: 'B&W',
  [SnapFilter.GLITCH]: 'Fade',
};

export interface DrawPoint {
  x: number;
  y: number;
}

export interface DoodleStroke {
  points: DrawPoint[];
  colorHex: string;
  strokeWidth: number;
}

export interface PlacedSticker {
  id: string;
  emoji: string;
  mood: AvatarMood | null;
  xFraction: number;
  yFraction: number;
  scale: number;
}

export interface SnapPayload {
  id: string;
  sourceResKey: string | null;
  sourceUri: string | null;
  filter: SnapFilter;
  caption: string;
  captionYFraction: number;
  doodles: DoodleStroke[];
  stickers: PlacedSticker[];
  timerSeconds: number; // 0 = no limit
  openedByIds: string[];
  replayedByIds: string[];
}

export interface ChatMessage {
  id: string;
  threadId: string;
  senderId: string;
  senderName: string;
  type: MessageType;
  text: string;
  timestamp: number;
  isSaved: boolean;
  replyToId: string | null;
  replyPreview: string | null;
  replySenderName: string | null;
  reactions: Record<string, number>;
  snap: SnapPayload | null;
  stickerMood: AvatarMood | null;
}

export interface ChatThread {
  id: string;
  isGroup: boolean;
  title: string;
  memberIds: string[];
  adminId: string | null;
  groupEmoji: string;
  lastMessagePreview: string;
  lastMessageTime: number;
  unreadByUser: Record<string, number>;
}

export interface StoryItem {
  id: string;
  userId: string;
  authorName: string;
  timestamp: number;
  caption: string;
  sourceResKey: string | null;
  sourceUri: string | null;
  filter: SnapFilter;
  doodles: DoodleStroke[];
  stickers: PlacedSticker[];
  viewedByIds: string[];
}

export interface TextitStateSnapshot {
  activeUserId: string | null;
  accounts: AccountCredential[];
  users: UserProfile[];
  friendships: Friendship[];
  threads: ChatThread[];
  messages: ChatMessage[];
  stories: StoryItem[];
}

export function snapResUrl(key: string | null | undefined): string | null {
  switch (key) {
    case 'neon_city':
      return '/src/assets/images/img_snap_neon_city.jpg';
    case 'coffee':
      return '/src/assets/images/img_snap_coffee.jpg';
    case 'sunset_roof':
      return '/src/assets/images/img_snap_sunset_roof.jpg';
    default:
      return null;
  }
}

export function snapGradientCss(key: string | null | undefined): string {
  switch (key) {
    case 'gradient_sunset':
      return 'linear-gradient(135deg, #2E1437 0%, #FF5E62 50%, #1A1025 100%)';
    case 'gradient_emerald':
      return 'linear-gradient(135deg, #0A2424 0%, #00C9A7 50%, #09141C 100%)';
    default:
      return 'linear-gradient(135deg, #071926 0%, #006F96 50%, #0B0B14 100%)';
  }
}

export function snapFilterCss(filter: SnapFilter): string {
  switch (filter) {
    case SnapFilter.CYBER:
      return 'contrast(1.12) saturate(1.22) hue-rotate(-10deg) brightness(1.02)';
    case SnapFilter.MATTE:
      return 'contrast(0.86) saturate(0.85) brightness(1.06)';
    case SnapFilter.WARM:
      return 'sepia(0.28) saturate(1.18) contrast(1.04) brightness(1.02)';
    case SnapFilter.BW:
      return 'grayscale(1) contrast(1.16)';
    case SnapFilter.GLITCH:
      return 'contrast(1.22) saturate(1.28) hue-rotate(8deg) brightness(1.04)';
    case SnapFilter.NONE:
    default:
      return 'none';
  }
}

export function formatRelativeTime(timestamp: number): string {
  const diffMs = Math.max(0, Date.now() - timestamp);
  const mins = Math.floor(diffMs / 60_000);
  if (mins < 1) return 'now';
  if (mins < 60) return `${mins}m`;
  if (mins < 1440) return `${Math.floor(mins / 60)}h`;
  return `${Math.floor(mins / 1440)}d`;
}

export function shortId(prefix: string, len = 8): string {
  const raw =
    typeof crypto !== 'undefined' && crypto.randomUUID
      ? crypto.randomUUID().replace(/-/g, '')
      : Math.random().toString(36).slice(2) + Date.now().toString(36);
  return `${prefix}_${raw.slice(0, len)}`;
}
