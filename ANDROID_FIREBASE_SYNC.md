# Connecting `Furkaniletisim/textit-android` to the Same Firebase Database

Your web app is now connected to:

- **Firebase Project ID**: `sustained-pulsar-wg33w`
- **Firestore Database ID**: `ai-studio-56ebf331-78ea-41cb-83fc-88addd00224a` *(critical: do NOT use `(default)`!)*
- **Auth Providers**: Email/Password + Google Sign-In (`email_verified == true` is required by security rules; enable Email/Password under **Authentication → Sign-in method** in Firebase Console)

## 1. Add Android App in Firebase Console
1. Open the Firebase Console for project **`sustained-pulsar-wg33w`**.
2. Go to **Project Settings → General → Your apps → Add app → Android**.
3. Enter your package name from `app/build.gradle.kts` (plus your debug SHA-1 key so Google Sign-In works).
4. Download **`google-services.json`** and place it in `app/google-services.json` of `textit-android`.

## 2. Add Gradle Dependencies
In root `build.gradle.kts`:
```kotlin
plugins {
    id("com.google.gms.google-services") version "4.4.2" apply false
}
```
In `app/build.gradle.kts`:
```kotlin
plugins {
    id("com.google.gms.google-services")
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
}
```

## 3. Connect to the Named Firestore Database
In your Kotlin data layer, ALWAYS pass the exact database ID:
```kotlin
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

val auth = Firebase.auth
val db = FirebaseFirestore.getInstance(
    "ai-studio-56ebf331-78ea-41cb-83fc-88addd00224a"
)
```

## 4. Shared Collection Paths (Web ↔ Android Real-Time Sync)
- `/users/{uid}` — Public profile (`id`, `name`, `username`, `usernameLower`, `bio`, `avatar`, `streakCount`, `streakExpiringSoon`, `isOnline`, `isDiscoverable`, `snapScore`, `lastActiveLabel`, `joinedAt`, `createdAt`, `updatedAt`)
- `/users/{uid}/private/info` — Owner-only private PII (`uid`, `email`, `createdAt`, `updatedAt`)
- `/usernames/{usernameLower}` — Handle uniqueness (`usernameLower`, `userId`, `createdAt`)
- `/friendships/{sortedUidA__sortedUidB}` — Requests & streaks (`id`, `userA`, `userB`, `memberIds`, `status`, `requestedBy`, `streakCount`, `streakExpiringSoon`, `createdAt`, `updatedAt`)
- `/threads/{threadId}` — DM & group metadata (`id`, `isGroup`, `title`, `memberIds`, `adminId`, `groupEmoji`, `lastMessagePreview`, `lastMessageTime`, `unreadByUser`, `createdAt`, `updatedAt`)
- `/threads/{threadId}/messages/{messageId}` — Messages, snaps & stickers (`id`, `threadId`, `senderId`, `senderName`, `type`, `text`, `timestamp`, `isSaved`, `replyToId`, `replyPreview`, `replySenderName`, `reactions`, `snap`, `stickerMood`, `createdAt`)
- `/stories/{storyId}` — 24h stories (`id`, `userId`, `authorName`, `audienceIds`, `timestamp`, `caption`, `sourceResKey`, `sourceUri`, `filter`, `doodles`, `stickers`, `viewedByIds`, `createdAt`)

Use `FieldValue.serverTimestamp()` for `createdAt` / `updatedAt` and match `firebase-blueprint.json` field names so security rules pass identically on both Android and Web.
