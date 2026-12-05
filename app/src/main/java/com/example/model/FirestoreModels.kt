package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val levelTitle: String = "Pemula",
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val studyMinutes: Long = 0L,
    val completedModuleIds: List<String> = emptyList(),
    val completedSimIds: List<String> = emptyList(),
    val earnedBadgeIds: List<String> = emptyList(),
    val lastStudyDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val moduleId: String = "",
    val moduleTitle: String = "",
    val score: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 5L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

enum class ForumCategory(val label: String) {
    DIAGNOSA("Diagnosa"),
    SOLDER_IC("Solder & IC"),
    LCD_BATERAI("LCD & Baterai"),
    SOFTWARE_BASEBAND("Software/Baseband"),
    ;

    companion object {
        fun fromLabel(raw: String): ForumCategory =
            entries.firstOrNull { it.label == raw } ?: DIAGNOSA
    }
}

@Keep
@IgnoreExtraProperties
data class ForumPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = ForumCategory.DIAGNOSA.label,
    val deviceModel: String = "",
    val visibility: String = "community",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ForumReply(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val body: String = "",
    val visibility: String = "community",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ForumLike(
    @DocumentId val id: String = "",
    val postId: String = "",
    val userId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)
