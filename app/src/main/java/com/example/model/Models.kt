package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AppTab(val label: String) {
    CHATS("Chats"),
    STORIES("Stories"),
    CAMERA("Camera"),
    FRIENDS("Friends"),
    PROFILE("Profile")
}

enum class FaceShape(val label: String) {
    ROUND("Round"),
    OVAL("Oval"),
    SQUARE("Sharp"),
    HEART("Soft")
}

enum class HairStyle(val label: String) {
    BUZZ("Buzz"),
    SPIKY("Spiky"),
    CURTAIN("Curtain"),
    BOB("Bob"),
    AFRO("Curly"),
    BUN("Top Bun"),
    SWEEP("Side Sweep")
}

enum class EyeStyle(val label: String) {
    DEFAULT("Classic"),
    WINK("Wink"),
    HAPPY("Happy"),
    FOCUSED("Calm"),
    SLEEPY("Sleepy")
}

enum class BrowStyle(val label: String) {
    NEUTRAL("Natural"),
    ARCHED("Arched"),
    BOLD("Bold"),
    RAISED("Playful")
}

enum class MouthStyle(val label: String) {
    SMILE("Smile"),
    GRIN("Grin"),
    SMIRK("Smirk"),
    OH("Wow"),
    COOL("Neutral")
}

enum class AccessoryStyle(val label: String) {
    NONE("None"),
    ROUND_GLASSES("Round Glasses"),
    VISOR("Sport Shades"),
    SHADES("Sunglasses"),
    HEADPHONES("Headphones"),
    BEANIE("Beanie")
}

enum class AvatarMood(val label: String, val badgeText: String, val emoji: String) {
    WAVE("Wave", "HI!", "👋"),
    FIRE("Fire", "LIT", "🔥"),
    SLEEPY("Sleepy", "ZZZ", "😴"),
    GG("GG", "GG!", "🎮"),
    HEART("Love", "LOVE", "💙"),
    HYPE("Hype", "YAY!", "✨")
}

data class AvatarConfig(
    val skinTone: String = "#E0B18F",
    val faceShape: FaceShape = FaceShape.OVAL,
    val hairStyle: HairStyle = HairStyle.CURTAIN,
    val hairColor: String = "#2B1E1A",
    val eyeStyle: EyeStyle = EyeStyle.DEFAULT,
    val eyeColor: String = "#4E7AC7",
    val browStyle: BrowStyle = BrowStyle.NEUTRAL,
    val mouthStyle: MouthStyle = MouthStyle.SMILE,
    val accessory: AccessoryStyle = AccessoryStyle.NONE,
    val outfitColor: String = "#4DA3FF",
    val backgroundStart: String = "#233B55",
    val backgroundEnd: String = "#1A1D26"
)

data class AccountCredential(
    val userId: String,
    val email: String,
    val username: String,
    val passwordHash: String,
    val saltBase64: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserProfile(
    val id: String,
    val name: String,
    val username: String,
    val email: String = "",
    val bio: String = "",
    val avatar: AvatarConfig = AvatarConfig(),
    val streakCount: Int = 0,
    val streakExpiringSoon: Boolean = false,
    val isOnline: Boolean = true,
    val snapScore: Int = 0,
    val lastActiveLabel: String = "now",
    val joinedAt: Long = System.currentTimeMillis()
)

data class Friendship(
    val userA: String,
    val userB: String,
    val status: String = "accepted", // "pending" or "accepted"
    val requestedBy: String = userA,
    val streakCount: Int = 0,
    val streakExpiringSoon: Boolean = false
)

enum class MessageType {
    TEXT,
    SNAP,
    STICKER,
    SYSTEM
}

enum class SnapFilter(val label: String) {
    NONE("Original"),
    CYBER("Cool"),
    MATTE("Soft"),
    WARM("Warm"),
    BW("B&W"),
    GLITCH("Fade")
}

data class DrawPoint(val x: Float, val y: Float)

data class DoodleStroke(
    val points: List<DrawPoint>,
    val colorHex: String,
    val strokeWidth: Float = 8f
)

data class PlacedSticker(
    val id: String,
    val emoji: String = "",
    val mood: AvatarMood? = null,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.35f,
    val scale: Float = 1f
)

data class SnapPayload(
    val id: String,
    val sourceResKey: String? = null,
    val sourceUri: String? = null,
    val filter: SnapFilter = SnapFilter.NONE,
    val caption: String = "",
    val captionYFraction: Float = 0.55f,
    val doodles: List<DoodleStroke> = emptyList(),
    val stickers: List<PlacedSticker> = emptyList(),
    val timerSeconds: Int = 5, // 0 = no limit
    val openedByIds: List<String> = emptyList(),
    val replayedByIds: List<String> = emptyList()
)

data class ChatMessage(
    val id: String,
    val threadId: String,
    val senderId: String,
    val senderName: String,
    val type: MessageType,
    val text: String = "",
    val timestamp: Long,
    val isSaved: Boolean = false,
    val replyToId: String? = null,
    val replyPreview: String? = null,
    val replySenderName: String? = null,
    val reactions: Map<String, Int> = emptyMap(),
    val snap: SnapPayload? = null,
    val stickerMood: AvatarMood? = null
)

data class ChatThread(
    val id: String,
    val isGroup: Boolean,
    val title: String,
    val memberIds: List<String>,
    val adminId: String? = null,
    val groupEmoji: String = "👋",
    val lastMessagePreview: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val unreadByUser: Map<String, Int> = emptyMap()
)

data class StoryItem(
    val id: String,
    val userId: String,
    val authorName: String,
    val timestamp: Long,
    val caption: String,
    val sourceResKey: String? = null,
    val sourceUri: String? = null,
    val filter: SnapFilter = SnapFilter.NONE,
    val doodles: List<DoodleStroke> = emptyList(),
    val stickers: List<PlacedSticker> = emptyList(),
    val viewedByIds: List<String> = emptyList()
)

@DrawableRes
fun snapResDrawable(key: String?): Int? = when (key) {
    "neon_city" -> R.drawable.img_snap_neon_city
    "coffee" -> R.drawable.img_snap_coffee
    "sunset_roof" -> R.drawable.img_snap_sunset_roof
    else -> null
}

fun formatRelativeTime(timestamp: Long): String {
    val diffMs = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    return when {
        mins < 1 -> "now"
        mins < 60 -> "${mins}m"
        mins < 1440 -> "${mins / 60}h"
        else -> "${mins / 1440}d"
    }
}
