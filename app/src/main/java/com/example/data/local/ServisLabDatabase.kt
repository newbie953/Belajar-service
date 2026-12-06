package com.example.data.local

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

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_technician",
    val displayName: String = "Teknisi ServisLab",
    val levelTitle: String = "Teknisi Pemula",
    val xp: Long = 25L,
    val streakDays: Long = 1L,
    val studyMinutes: Long = 0L,
    val completedModuleIdsCsv: String = "",
    val completedSimIdsCsv: String = "",
    val earnedBadgeIdsCsv: String = "",
    val lastStudyDate: String = "",
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val moduleId: String,
    val moduleTitle: String,
    val score: Long,
    val correctCount: Long,
    val totalQuestions: Long,
    val durationSeconds: Long,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "forum_posts")
data class ForumPostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val title: String,
    val body: String,
    val category: String,
    val deviceModel: String,
    val createdAtMillis: Long,
)

@Entity(tableName = "forum_replies")
data class ForumReplyEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorId: String,
    val authorName: String,
    val body: String,
    val createdAtMillis: Long,
)

@Entity(tableName = "forum_likes")
data class ForumLikeEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val userId: String,
)

@Dao
interface ServisLabDao {
    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    fun observeUserProfile(id: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun getUserProfileOnce(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(entity: UserProfileEntity)

    @Query("SELECT * FROM quiz_attempts ORDER BY createdAtMillis DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(entity: QuizAttemptEntity)

    @Query("SELECT * FROM forum_posts ORDER BY createdAtMillis DESC")
    fun observeForumPosts(): Flow<List<ForumPostEntity>>

    @Query("SELECT COUNT(*) FROM forum_posts")
    suspend fun getForumPostCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForumPost(entity: ForumPostEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertForumPosts(entities: List<ForumPostEntity>)

    @Query("DELETE FROM forum_posts WHERE id = :postId")
    suspend fun deleteForumPost(postId: String)

    @Query("DELETE FROM forum_replies WHERE postId = :postId")
    suspend fun deleteRepliesForPost(postId: String)

    @Query("DELETE FROM forum_likes WHERE postId = :postId")
    suspend fun deleteLikesForPost(postId: String)

    @Query("SELECT * FROM forum_replies WHERE postId = :postId ORDER BY createdAtMillis ASC")
    fun observeReplies(postId: String): Flow<List<ForumReplyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForumReply(entity: ForumReplyEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertForumReplies(entities: List<ForumReplyEntity>)

    @Query("SELECT * FROM forum_likes WHERE postId = :postId")
    fun observeLikes(postId: String): Flow<List<ForumLikeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(entity: ForumLikeEntity)

    @Query("DELETE FROM forum_likes WHERE postId = :postId AND userId = :userId")
    suspend fun deleteLike(postId: String, userId: String)
}

@Database(
    entities = [
        UserProfileEntity::class,
        QuizAttemptEntity::class,
        ForumPostEntity::class,
        ForumReplyEntity::class,
        ForumLikeEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ServisLabDatabase : RoomDatabase() {
    abstract fun servisLabDao(): ServisLabDao

    companion object {
        @Volatile
        private var INSTANCE: ServisLabDatabase? = null

        fun getInstance(context: Context): ServisLabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ServisLabDatabase::class.java,
                    "servislab_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
