package com.example.model

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class UserProfile(
    val id: String = "local_technician",
    val userId: String = "local_technician",
    val displayName: String = "Teknisi ServisLab",
    val levelTitle: String = "Teknisi Pemula",
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val studyMinutes: Long = 0L,
    val completedModuleIds: List<String> = emptyList(),
    val completedSimIds: List<String> = emptyList(),
    val earnedBadgeIds: List<String> = emptyList(),
    val lastStudyDate: String = "",
)

data class QuizAttempt(
    val id: String = "",
    val moduleId: String = "",
    val moduleTitle: String = "",
    val score: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 5L,
    val durationSeconds: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis(),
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

data class ForumPost(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = ForumCategory.DIAGNOSA.label,
    val deviceModel: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class ForumReply(
    val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val body: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class ForumLike(
    val id: String = "",
    val postId: String = "",
    val userId: String = "",
)
