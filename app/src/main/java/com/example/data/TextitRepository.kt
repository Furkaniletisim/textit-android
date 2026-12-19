package com.example.data

import com.example.model.AccountCredential
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Friendship
import com.example.model.StoryItem
import com.example.model.UserProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class TextitStateSnapshot(
    val activeUserId: String? = null,
    val accounts: List<AccountCredential> = emptyList(),
    val users: List<UserProfile> = emptyList(),
    val friendships: List<Friendship> = emptyList(),
    val threads: List<ChatThread> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val stories: List<StoryItem> = emptyList()
)

class TextitRepository(private val dao: AppSnapshotDao) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(TextitStateSnapshot::class.java)

    val stateFlow: Flow<TextitStateSnapshot> = dao.observeSnapshot().map { entity ->
        if (entity == null) {
            TextitStateSnapshot()
        } else {
            runCatching { adapter.fromJson(entity.jsonPayload) }.getOrNull()
                ?: TextitStateSnapshot()
        }
    }

    suspend fun loadOrEmpty(): TextitStateSnapshot {
        val existing = dao.getSnapshot()
        if (existing != null) {
            val parsed = runCatching { adapter.fromJson(existing.jsonPayload) }.getOrNull()
            if (parsed != null) return parsed
        }
        val empty = TextitStateSnapshot()
        save(empty)
        return empty
    }

    suspend fun save(state: TextitStateSnapshot) {
        val json = adapter.toJson(state)
        dao.saveSnapshot(AppSnapshotEntity(id = 1, jsonPayload = json, updatedAt = System.currentTimeMillis()))
    }
}
