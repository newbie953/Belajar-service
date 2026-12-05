package com.example.data

import android.content.Context
import com.example.R
import com.example.model.QuizAttempt
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid/quiz_attempts"
        emitAll(
            db.collection("users").document(uid)
                .collection("quiz_attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String): Result<UserProfile> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "Teknisi ServisLab" }.take(60)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val today = todayDateString()
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "levelTitle" to "Teknisi Pemula",
                    "xp" to 25L,
                    "streakDays" to 1L,
                    "studyMinutes" to 0L,
                    "completedModuleIds" to emptyList<String>(),
                    "completedSimIds" to emptyList<String>(),
                    "earnedBadgeIds" to emptyList<String>(),
                    "lastStudyDate" to today,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                Result.success(
                    UserProfile(
                        id = uid,
                        userId = uid,
                        displayName = safeName,
                        levelTitle = "Teknisi Pemula",
                        xp = 25L,
                        streakDays = 1L,
                        lastStudyDate = today,
                    )
                )
            } else {
                val profile = existing.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(id = uid, userId = uid, displayName = safeName)
                Result.success(profile)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordModuleCompleted(
        moduleId: String,
        estimatedMinutes: Int,
        currentProfile: UserProfile?,
        downloadedCount: Int,
    ): Result<List<String>> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val profile = currentProfile ?: ensureUserProfile(
                auth.currentUser?.displayName ?: "Teknisi ServisLab"
            ).getOrThrow()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val newModules = (profile.completedModuleIds + moduleId).distinct().take(30)
            val isNewCompletion = !profile.completedModuleIds.contains(moduleId)
            val xpGain = if (isNewCompletion) 100L else 20L
            val newXp = (profile.xp + xpGain).coerceAtMost(1_000_000L)
            val (newLevel, _) = SimulatorCatalog.computeTechnicianLevel(newXp)
            val today = todayDateString()
            val newStreak = updateStreakCount(profile.lastStudyDate, today, profile.streakDays)
            val newMinutes = (profile.studyMinutes + estimatedMinutes.coerceAtLeast(5)).coerceAtMost(1_000_000L)

            val newBadges = computeEarnedBadges(
                existingBadges = profile.earnedBadgeIds,
                completedModules = newModules,
                completedSims = profile.completedSimIds,
                bestQuizScore = 0,
                downloadedCount = downloadedCount,
                hasCommunityActivity = false,
            )

            docRef.update(
                mapOf(
                    "completedModuleIds" to newModules,
                    "xp" to newXp,
                    "levelTitle" to newLevel,
                    "streakDays" to newStreak,
                    "studyMinutes" to newMinutes,
                    "earnedBadgeIds" to newBadges,
                    "lastStudyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(newBadges)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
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
    ): Result<List<String>> {
        var docPath = "users/unknown/quiz_attempts"
        return try {
            val uid = requireUserId()
            val profile = currentProfile ?: ensureUserProfile(
                auth.currentUser?.displayName ?: "Teknisi ServisLab"
            ).getOrThrow()
            val attemptRef = db.collection("users").document(uid)
                .collection("quiz_attempts").document()
            docPath = attemptRef.path

            val clampedScore = score.coerceIn(0, 100)
            val clampedTotal = totalQuestions.coerceIn(1, 20)
            val clampedCorrect = correctCount.coerceIn(0, clampedTotal)
            val clampedDuration = durationSeconds.coerceIn(0, 3600)

            attemptRef.set(
                mapOf(
                    "moduleId" to moduleId.take(50),
                    "moduleTitle" to moduleTitle.take(100),
                    "score" to clampedScore,
                    "correctCount" to clampedCorrect,
                    "totalQuestions" to clampedTotal,
                    "durationSeconds" to clampedDuration,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val xpGain = (clampedCorrect * 25L) + if (clampedScore == 100) 50L else 0L
            val newXp = (profile.xp + xpGain).coerceAtMost(1_000_000L)
            val (newLevel, _) = SimulatorCatalog.computeTechnicianLevel(newXp)
            val newModules = if (clampedScore >= 60) {
                (profile.completedModuleIds + moduleId).distinct().take(30)
            } else {
                profile.completedModuleIds
            }
            val today = todayDateString()
            val newStreak = updateStreakCount(profile.lastStudyDate, today, profile.streakDays)
            val newBadges = computeEarnedBadges(
                existingBadges = profile.earnedBadgeIds,
                completedModules = newModules,
                completedSims = profile.completedSimIds,
                bestQuizScore = clampedScore,
                downloadedCount = downloadedCount,
                hasCommunityActivity = false,
            )

            userRef.update(
                mapOf(
                    "completedModuleIds" to newModules,
                    "xp" to newXp,
                    "levelTitle" to newLevel,
                    "streakDays" to newStreak,
                    "studyMinutes" to (profile.studyMinutes + 5L).coerceAtMost(1_000_000L),
                    "earnedBadgeIds" to newBadges,
                    "lastStudyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(newBadges)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordSimulationCompleted(
        scenarioId: String,
        xpReward: Int,
        currentProfile: UserProfile?,
        downloadedCount: Int,
    ): Result<List<String>> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val profile = currentProfile ?: ensureUserProfile(
                auth.currentUser?.displayName ?: "Teknisi ServisLab"
            ).getOrThrow()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path

            val newSims = (profile.completedSimIds + scenarioId).distinct().take(30)
            val isNew = !profile.completedSimIds.contains(scenarioId)
            val newXp = (profile.xp + if (isNew) xpReward.toLong() else 35L).coerceAtMost(1_000_000L)
            val (newLevel, _) = SimulatorCatalog.computeTechnicianLevel(newXp)
            val today = todayDateString()
            val newStreak = updateStreakCount(profile.lastStudyDate, today, profile.streakDays)
            val newBadges = computeEarnedBadges(
                existingBadges = profile.earnedBadgeIds,
                completedModules = profile.completedModuleIds,
                completedSims = newSims,
                bestQuizScore = 0,
                downloadedCount = downloadedCount,
                hasCommunityActivity = false,
            )

            userRef.update(
                mapOf(
                    "completedSimIds" to newSims,
                    "xp" to newXp,
                    "levelTitle" to newLevel,
                    "streakDays" to newStreak,
                    "studyMinutes" to (profile.studyMinutes + 10L).coerceAtMost(1_000_000L),
                    "earnedBadgeIds" to newBadges,
                    "lastStudyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(newBadges)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncAuxiliaryBadges(
        currentProfile: UserProfile?,
        downloadedCount: Int,
        hasCommunityActivity: Boolean,
    ): Result<List<String>> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val profile = currentProfile ?: return Result.success(emptyList())
            val newBadges = computeEarnedBadges(
                existingBadges = profile.earnedBadgeIds,
                completedModules = profile.completedModuleIds,
                completedSims = profile.completedSimIds,
                bestQuizScore = 0,
                downloadedCount = downloadedCount,
                hasCommunityActivity = hasCommunityActivity,
            )
            if (newBadges.toSet() == profile.earnedBadgeIds.toSet()) {
                return Result.success(newBadges)
            }
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "earnedBadgeIds" to newBadges,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(newBadges)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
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
}
