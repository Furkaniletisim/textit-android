# Textit Firestore Security Specification

## 1. Data Invariants
1. **PII Isolation**: User emails live exclusively at `/users/{userId}/private/info` and are only readable/writable by `request.auth.uid == userId`. Public profiles at `/users/{userId}` never contain emails or tokens.
2. **Identity Integrity**: Users can only create profiles, username claims, friendships (as `requestedBy`), messages (as `senderId`), and stories (as `userId`) matching their own `request.auth.uid`.
3. **Master Gate Membership**: Every read/write inside `/threads/{threadId}/messages/{messageId}` verifies the caller is listed in the parent `/threads/{threadId}` document's `memberIds`.
4. **Username Uniqueness**: `/usernames/{usernameLower}` cannot be overwritten by another user.
5. **Bounded Data**: Every string, array, and document ID enforces strict `.size()` and regex bounds to prevent resource exhaustion and stay well under Firestore's 1MB document limit.
6. **Temporal Integrity**: All `createdAt` fields require `request.time` on create and remain immutable on update; `updatedAt` requires `request.time` on update.

## 2. The "Dirty Dozen" Attack Payloads
1. **Cross-user PII Read**: User A attempts `GET /users/{userB}/private/info` -> `PERMISSION_DENIED`.
2. **Profile Spoofing**: User A attempts `CREATE /users/{userB}` with `id: userB` -> `PERMISSION_DENIED`.
3. **Shadow Field Injection**: User A attempts `CREATE /users/{userA}` adding `isAdmin: true` -> `PERMISSION_DENIED`.
4. **Unverified Email Write**: User A with `email_verified: false` attempts `CREATE /stories/st_1` -> `PERMISSION_DENIED`.
5. **ID Poisoning**: User A attempts `CREATE /threads/<200-char-junk>` -> `PERMISSION_DENIED`.
6. **Sender Impersonation**: User A attempts `CREATE /threads/{t}/messages/m1` with `senderId: userB` -> `PERMISSION_DENIED`.
7. **Unauthorized Thread Snooping**: User C (not in `memberIds`) attempts `GET /threads/{t}/messages/m1` -> `PERMISSION_DENIED`.
8. **Blanket List Scraping**: User A attempts `LIST /threads` without filtering `array-contains` on `memberIds` -> `PERMISSION_DENIED`.
9. **Friendship Hijack**: User A attempts `UPDATE /friendships/{f}` setting `status: 'accepted'` on a pending request that User A sent -> `PERMISSION_DENIED`.
10. **Username Steal**: User A attempts `UPDATE /usernames/taken` owned by User B -> `PERMISSION_DENIED`.
11. **Oversized Media Bomb**: User A attempts `CREATE /stories/s1` with `sourceUri` > 250,000 chars -> `PERMISSION_DENIED`.
12. **Client Timestamp Forgery**: User A attempts `CREATE /threads/{t}` with backdated `createdAt` != `request.time` -> `PERMISSION_DENIED`.

## 3. Collection & Query Matrix
- `/users/{userId}`: `get` (verified signed-in), `list` (verified signed-in && `resource.data.isDiscoverable == true`), `create/update/delete` (owner).
- `/users/{userId}/private/{docId}`: `get/list/create/update/delete` (owner only).
- `/usernames/{usernameLower}`: `get` (verified signed-in), `create` (verified owner), `delete` (owner).
- `/friendships/{friendshipId}`: `get/list` (member in `memberIds`), `create` (requester in `memberIds`), `update` (action-gated accept or streak increment), `delete` (member).
- `/threads/{threadId}`: `get/list` (member in `memberIds`), `create` (creator in `memberIds`), `update` (action-gated message summary/unread or admin group edit), `delete` (admin or 1:1 member).
- `/threads/{threadId}/messages/{messageId}`: `get/list` (parent thread member), `create` (sender == auth.uid && parent member), `update` (action-gated save/reaction/snap open-replay by parent member).
- `/stories/{storyId}`: `get/list` (author or in `audienceIds`), `create` (author == auth.uid), `update` (author or viewer appending self to `viewedByIds`), `delete` (author).
