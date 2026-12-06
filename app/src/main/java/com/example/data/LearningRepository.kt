package com.example.data

import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ServisLabDao
import com.example.data.local.UserProfileEntity
import com.example.model.QuizAttempt
import com.example.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LearningRepository(
    private val dao: ServisLabDao,
) {
    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun parseCsv(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    private fun toCsv(items: List<String>): String =
        items.distinct().take(30).joinToString(",")

    private fun UserProfileEntity.toDomain(): UserProfile = UserProfile(
        id = id,
        userId = id,
        displayName = displayName,
        levelTitle = levelTitle,
        xp = xp,
        streakDays = streakDays,
        studyMinutes = studyMinutes,
        completedModuleIds = parseCsv(completedModuleIdsCsv),
        completedSimIds = parseCsv(completedSimIdsCsv),
        earnedBadgeIds = parseCsv(earnedBadgeIdsCsv),
        lastStudyDate = lastStudyDate,
    )

    fun observeUserProfile(userId: String = LOCAL_USER_ID): Flow<UserProfile?> =
        dao.observeUserProfile(userId).map { it?.toDomain() }

    fun observeQuizAttempts(userId: String = LOCAL_USER_ID): Flow<List<QuizAttempt>> =
        dao.observeQuizAttempts().map { entities ->
            entities.map { entity ->
                QuizAttempt(
                    id = entity.id.toString(),
                    moduleId = entity.moduleId,
                    moduleTitle = entity.moduleTitle,
                    score = entity.score,
                    correctCount = entity.correctCount,
                    totalQuestions = entity.totalQuestions,
                    durationSeconds = entity.durationSeconds,
                    createdAtMillis = entity.createdAtMillis,
                )
            }
        }

    suspend fun ensureUserProfile(
        displayName: String,
        userId: String = LOCAL_USER_ID,
    ): Result<UserProfile> = try {
        val safeName = displayName.trim().ifBlank { "Teknisi ServisLab" }.take(60)
        val existing = dao.getUserProfileOnce(userId)
        if (existing == null) {
            val today = todayDateString()
            val entity = UserProfileEntity(
                id = userId,
                displayName = safeName,
                levelTitle = "Teknisi Pemula",
                xp = 25L,
                streakDays = 1L,
                studyMinutes = 0L,
                lastStudyDate = today,
            )
            dao.upsertUserProfile(entity)
            Result.success(entity.toDomain())
        } else {
            Result.success(existing.toDomain())
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateDisplayName(
        displayName: String,
        userId: String = LOCAL_USER_ID,
    ): Result<Unit> = try {
        val safeName = displayName.trim().ifBlank { "Teknisi ServisLab" }.take(60)
        val existing = dao.getUserProfileOnce(userId)
        if (existing == null) {
            ensureUserProfile(safeName, userId)
        } else {
            dao.upsertUserProfile(existing.copy(displayName = safeName))
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun recordModuleCompleted(
        moduleId: String,
        estimatedMinutes: Int,
        currentProfile: UserProfile?,
        downloadedCount: Int,
        userId: String = LOCAL_USER_ID,
    ): Result<List<String>> = try {
        val existing = dao.getUserProfileOnce(userId) ?: run {
            ensureUserProfile(currentProfile?.displayName ?: "Teknisi ServisLab", userId)
            dao.getUserProfileOnce(userId)!!
        }
        val currentModules = parseCsv(existing.completedModuleIdsCsv)
        val newModules = (currentModules + moduleId).distinct().take(30)
        val isNewCompletion = !currentModules.contains(moduleId)
        val xpGain = if (isNewCompletion) 100L else 20L
        val newXp = (existing.xp + xpGain).coerceAtMost(1_000_000L)
        val (newLevel, _) = SimulatorCatalog.computeTechnicianLevel(newXp)
        val today = todayDateString()
        val newStreak = updateStreakCount(existing.lastStudyDate, today, existing.streakDays)
        val newMinutes = (existing.studyMinutes + estimatedMinutes.coerceAtLeast(5)).coerceAtMost(1_000_000L)

        val newBadges = computeEarnedBadges(
            existingBadges = parseCsv(existing.earnedBadgeIdsCsv),
            completedModules = newModules,
            completedSims = parseCsv(existing.completedSimIdsCsv),
            bestQuizScore = 0,
            downloadedCount = downloadedCount,
            hasCommunityActivity = false,
        )

        dao.upsertUserProfile(
            existing.copy(
                completedModuleIdsCsv = toCsv(newModules),
                xp = newXp,
                levelTitle = newLevel,
                streakDays = newStreak,
                studyMinutes = newMinutes,
                earnedBadgeIdsCsv = toCsv(newBadges),
                lastStudyDate = today,
            )
        )
        Result.success(newBadges)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun recordQuizAttempt(
        moduleId: String,
        moduleTitle: String,
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        durationSeconds: Int,
        currentProfile: UserProfile?,
        downloadedCount: Int,
        userId: String = LOCAL_USER_ID,
    ): Result<List<String>> = try {
        val existing = dao.getUserProfileOnce(userId) ?: run {
            ensureUserProfile(currentProfile?.displayName ?: "Teknisi ServisLab", userId)
            dao.getUserProfileOnce(userId)!!
        }

        val clampedScore = score.coerceIn(0, 100)
        val clampedTotal = totalQuestions.coerceIn(1, 20)
        val clampedCorrect = correctCount.coerceIn(0, clampedTotal)
        val clampedDuration = durationSeconds.coerceIn(0, 3600)

        dao.insertQuizAttempt(
            QuizAttemptEntity(
                moduleId = moduleId.take(50),
                moduleTitle = moduleTitle.take(100),
                score = clampedScore.toLong(),
                correctCount = clampedCorrect.toLong(),
                totalQuestions = clampedTotal.toLong(),
                durationSeconds = clampedDuration.toLong(),
                createdAtMillis = System.currentTimeMillis(),
            )
        )

        val currentModules = parseCsv(existing.completedModuleIdsCsv)
        val newModules = if (clampedScore >= 60) {
            (currentModules + moduleId).distinct().take(30)
        } else {
            currentModules
        }
        val xpGain = (clampedCorrect * 25L) + if (clampedScore == 100) 50L else 0L
        val newXp = (existing.xp + xpGain).coerceAtMost(1_000_000L)
        val (newLevel, _) = SimulatorCatalog.computeTechnicianLevel(newXp)
        val today = todayDateString()
        val newStreak = updateStreakCount(existing.lastStudyDate, today, existing.streakDays)
        val newBadges = computeEarnedBadges(
            existingBadges = parseCsv(existing.earnedBadgeIdsCsv),
            completedModules = newModules,
            completedSims = parseCsv(existing.completedSimIdsCsv),
            bestQuizScore = clampedScore,
            downloadedCount = downloadedCount,
            hasCommunityActivity = false,
        )

        dao.upsertUserProfile(
            existing.copy(
                completedModuleIdsCsv = toCsv(newModules),
                xp = newXp,
                levelTitle = newLevel,
                streakDays = newStreak,
                studyMinutes = (existing.studyMinutes + 5L).coerceAtMost(1_000_000L),
                earnedBadgeIdsCsv = toCsv(newBadges),
                lastStudyDate = today,
            )
        )
        Result.success(newBadges)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun recordSimulationCompleted(
        scenarioId: String,
        xpReward: Int,
        currentProfile: UserProfile?,
        downloadedCount: Int,
        userId: String = LOCAL_USER_ID,
    ): Result<List<String>> = try {
        val existing = dao.getUserProfileOnce(userId) ?: run {
            ensureUserProfile(currentProfile?.displayName ?: "Teknisi ServisLab", userId)
            dao.getUserProfileOnce(userId)!!
        }

        val currentSims = parseCsv(existing.completedSimIdsCsv)
        val newSims = (currentSims + scenarioId).distinct().take(30)
        val isNew = !currentSims.contains(scenarioId)
        val newXp = (existing.xp + if (isNew) xpReward.toLong() else 35L).coerceAtMost(1_000_000L)
        val (newLevel, _) = SimulatorCatalog.computeTechnicianLevel(newXp)
        val today = todayDateString()
        val newStreak = updateStreakCount(existing.lastStudyDate, today, existing.streakDays)
        val newBadges = computeEarnedBadges(
            existingBadges = parseCsv(existing.earnedBadgeIdsCsv),
            completedModules = parseCsv(existing.completedModuleIdsCsv),
            completedSims = newSims,
            bestQuizScore = 0,
            downloadedCount = downloadedCount,
            hasCommunityActivity = false,
        )

        dao.upsertUserProfile(
            existing.copy(
                completedSimIdsCsv = toCsv(newSims),
                xp = newXp,
                levelTitle = newLevel,
                streakDays = newStreak,
                studyMinutes = (existing.studyMinutes + 10L).coerceAtMost(1_000_000L),
                earnedBadgeIdsCsv = toCsv(newBadges),
                lastStudyDate = today,
            )
        )
        Result.success(newBadges)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun syncAuxiliaryBadges(
        currentProfile: UserProfile?,
        downloadedCount: Int,
        hasCommunityActivity: Boolean,
        userId: String = LOCAL_USER_ID,
    ): Result<List<String>> = try {
        val existing = dao.getUserProfileOnce(userId)
            ?: return Result.success(currentProfile?.earnedBadgeIds.orEmpty())
        val existingBadges = parseCsv(existing.earnedBadgeIdsCsv)
        val newBadges = computeEarnedBadges(
            existingBadges = existingBadges,
            completedModules = parseCsv(existing.completedModuleIdsCsv),
            completedSims = parseCsv(existing.completedSimIdsCsv),
            bestQuizScore = 0,
            downloadedCount = downloadedCount,
            hasCommunityActivity = hasCommunityActivity,
        )
        if (newBadges.toSet() != existingBadges.toSet()) {
            dao.upsertUserProfile(existing.copy(earnedBadgeIdsCsv = toCsv(newBadges)))
        }
        Result.success(newBadges)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun updateStreakCount(lastDate: String, today: String, currentStreak: Long): Long {
        if (lastDate == today) return currentStreak.coerceAtLeast(1L)
        if (lastDate.isBlank()) return 1L
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d1 = fmt.parse(lastDate)?.time ?: return 1L
            val d2 = fmt.parse(today)?.time ?: return 1L
            val diffDays = ((d2 - d1) / (1000L * 60L * 60L * 24L))
            when (diffDays) {
                1L -> (currentStreak + 1L).coerceAtMost(3650L)
                0L -> currentStreak.coerceAtLeast(1L)
                else -> 1L
            }
        } catch (_: Exception) {
            1L
        }
    }

    private fun computeEarnedBadges(
        existingBadges: List<String>,
        completedModules: List<String>,
        completedSims: List<String>,
        bestQuizScore: Int,
        downloadedCount: Int,
        hasCommunityActivity: Boolean,
    ): List<String> {
        val result = existingBadges.toMutableSet()
        if (completedModules.isNotEmpty()) result.add("badge_first_step")
        if (completedModules.contains("mod_multimeter")) result.add("badge_multimeter_pro")
        if (completedModules.size >= CurriculumCatalog.modules.size) result.add("badge_hardware_master")
        if (completedSims.isNotEmpty()) result.add("badge_sim_rookie")
        if (completedSims.size >= SimulatorCatalog.scenarios.size) result.add("badge_sim_master")
        if (bestQuizScore >= 100) result.add("badge_quiz_ace")
        if (downloadedCount >= 1) result.add("badge_offline_ready")
        if (hasCommunityActivity) result.add("badge_community_helper")
        return result.toList().take(30)
    }

    companion object {
        const val LOCAL_USER_ID = "local_technician"
    }
}
