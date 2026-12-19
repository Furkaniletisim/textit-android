package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_snapshot")
data class AppSnapshotEntity(
    @PrimaryKey val id: Int = 1,
    val jsonPayload: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface AppSnapshotDao {
    @Query("SELECT * FROM app_snapshot WHERE id = 1")
    fun observeSnapshot(): Flow<AppSnapshotEntity?>

    @Query("SELECT * FROM app_snapshot WHERE id = 1")
    suspend fun getSnapshot(): AppSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSnapshot(entity: AppSnapshotEntity)
}

// Bumped to version 2 to drop old pre-seeded placeholder accounts cleanly.
@Database(entities = [AppSnapshotEntity::class], version = 2, exportSchema = false)
abstract class TextitDatabase : RoomDatabase() {
    abstract fun snapshotDao(): AppSnapshotDao

    companion object {
        @Volatile
        private var INSTANCE: TextitDatabase? = null

        fun getInstance(context: Context): TextitDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TextitDatabase::class.java,
                    "textit_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
