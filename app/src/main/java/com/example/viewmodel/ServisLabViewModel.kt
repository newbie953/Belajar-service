package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurriculumCatalog
import com.example.data.ForumRepository
import com.example.data.LearningRepository
import com.example.data.NetworkStatusMonitor
import com.example.data.OfflineAndReminderPrefs
import com.example.data.OfflinePreferencesRepository
import com.example.data.SimulatorCatalog
import com.example.model.ForumCategory
import com.example.model.ForumLike
import com.example.model.ForumPost
import com.example.model.ForumReply
import com.example.model.LearningModule
import com.example.model.MasteryCategory
import com.example.model.ModuleDifficulty
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.QuizAttempt
import com.example.notifications.DailyReminderScheduler
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DifficultyProgress(
    val difficulty: ModuleDifficulty,
    val completedModules: Int,
    val totalModules: Int,
    val completedSims: Int,
    val totalSims: Int,
) {
    val combinedRatio: Float
        get() {
            val total = totalModules + totalSims
            return if (total <= 0) 0f else ((completedModules + completedSims).toFloat() / total).coerceIn(0f, 1f)
        }
}

data class AnalyticsSnapshot(
    val xp: Long = 0L,
    val levelTitle: String = "Teknisi Pemula",
    val nextLevelXp: Long = 250L,
    val streakDays: Long = 1L,
    val studyMinutes: Long = 0L,
    val completedModulesCount: Int = 0,
    val totalModulesCount: Int = CurriculumCatalog.modules.size,
    val completedSimsCount: Int = 0,
    val totalSimsCount: Int = SimulatorCatalog.scenarios.size,
    val averageQuizScore: Int = 0,
    val quizScoresTrend: List<Pair<String, Int>> = emptyList(),
    val categoryMastery: List<Pair<MasteryCategory, Float>> = emptyList(),
    val difficultyProgress: List<DifficultyProgress> = emptyList(),
    val earnedBadgeIds: Set<String> = emptySet(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class ServisLabViewModel(
    private val learningRepository: LearningRepository,
    private val forumRepository: ForumRepository,
    private val offlinePrefsRepository: OfflinePreferencesRepository,
    networkMonitor: NetworkStatusMonitor,
    val currentUserId: String,
    val userDisplayName: String,
) : ViewModel() {

    val modules: List<LearningModule> = CurriculumCatalog.modules

    val offlinePrefs: StateFlow<OfflineAndReminderPrefs> = offlinePrefsRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = OfflineAndReminderPrefs(),
        )

    val isNetworkOnline: StateFlow<Boolean> = networkMonitor.observeIsOnline()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = true,
        )

    val isEffectiveOffline: StateFlow<Boolean> = combine(offlinePrefs, isNetworkOnline) { prefs, online ->
        prefs.offlineModeEnabled || !online
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false,
    )

    val userProfileState: StateFlow<UiState<UserProfile>> =
        learningRepository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile>> { profile ->
                UiState.Success(
                    profile ?: UserProfile(
                        id = currentUserId,
                        userId = currentUserId,
                        displayName = userDisplayName.ifBlank { "Teknisi ServisLab" },
                    )
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing profile", root)
                emit(UiState.Error(root.message ?: "Gagal memuat profil belajar"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val quizAttemptsState: StateFlow<UiState<List<QuizAttempt>>> =
        learningRepository.observeQuizAttempts(currentUserId)
            .map<List<QuizAttempt>, UiState<List<QuizAttempt>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing quiz attempts", root)
                emit(UiState.Error(root.message ?: "Gagal memuat riwayat kuis"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val forumPostsState: StateFlow<UiState<List<ForumPost>>> =
        forumRepository.observeCommunityPosts()
            .map<List<ForumPost>, UiState<List<ForumPost>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing forum posts", root)
                emit(UiState.Error(root.message ?: "Gagal memuat forum komunitas"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    private val _selectedPostId = MutableStateFlow<String?>(null)
    val selectedPostId: StateFlow<String?> = _selectedPostId.asStateFlow()

    val selectedPostRepliesState: StateFlow<UiState<List<ForumReply>>> =
        _selectedPostId.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                forumRepository.observeReplies(postId)
                    .map<List<ForumReply>, UiState<List<ForumReply>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        Log.w(TAG, "Error observing replies", root)
                        emit(UiState.Error(root.message ?: "Gagal memuat balasan"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList()),
        )

    val selectedPostLikes: StateFlow<List<ForumLike>> =
        _selectedPostId.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                forumRepository.observeLikes(postId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(emptyList())
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList(),
        )

    val analyticsSnapshot: StateFlow<AnalyticsSnapshot> = combine(
        userProfileState,
        quizAttemptsState,
        offlinePrefs,
    ) { profileUi, attemptsUi, prefs ->
        val profile = (profileUi as? UiState.Success)?.data
        val attempts = (attemptsUi as? UiState.Success)?.data.orEmpty()

        val completedModules = ((profile?.completedModuleIds.orEmpty()) + prefs.localCompletedModules).toSet()
        val completedSims = ((profile?.completedSimIds.orEmpty()) + prefs.localCompletedSims).toSet()
        val earnedBadges = ((profile?.earnedBadgeIds.orEmpty()) + prefs.localEarnedBadges).toMutableSet()
        if (prefs.downloadedModuleIds.isNotEmpty()) earnedBadges.add("badge_offline_ready")
        if (completedModules.isNotEmpty()) earnedBadges.add("badge_first_step")
        if (completedModules.contains("mod_multimeter")) earnedBadges.add("badge_multimeter_pro")
        if (completedModules.size >= CurriculumCatalog.modules.size) earnedBadges.add("badge_hardware_master")
        if (completedSims.isNotEmpty()) earnedBadges.add("badge_sim_rookie")
        if (completedSims.size >= SimulatorCatalog.scenarios.size) earnedBadges.add("badge_sim_master")
        if (attempts.any { it.score >= 100L }) earnedBadges.add("badge_quiz_ace")

        val xp = maxOf(
            profile?.xp ?: 0L,
            (completedModules.size * 100L) + (completedSims.size * 150L),
        )
        val (levelTitle, nextXp) = SimulatorCatalog.computeTechnicianLevel(xp)
        val avgQuiz = if (attempts.isNotEmpty()) {
            attempts.map { it.score.toInt() }.average().toInt()
        } else 0

        val trend = attempts.take(7).reversed().mapIndexed { idx, att ->
            val shortLabel = att.moduleTitle.take(6).trim().ifBlank { "Kuis ${idx + 1}" }
            shortLabel to att.score.toInt()
        }

        val categoryMastery = MasteryCategory.entries.map { cat ->
            val catModules = CurriculumCatalog.modules.filter { it.category == cat }
            val completedInCat = catModules.count { completedModules.contains(it.id) }
            val moduleRatio = if (catModules.isEmpty()) 0f else completedInCat.toFloat() / catModules.size
            val catModuleIds = catModules.map { it.id }.toSet()
            val catScores = attempts.filter { catModuleIds.contains(it.moduleId) }.map { it.score / 100f }
            val quizRatio = if (catScores.isEmpty()) 0f else catScores.average().toFloat()
            val combined = ((moduleRatio * 0.6f) + (quizRatio * 0.4f)).coerceIn(0f, 1f)
            cat to combined
        }

        val difficultyProgress = ModuleDifficulty.entries.map { diff ->
            val mods = CurriculumCatalog.modules.filter { it.difficulty == diff }
            val sims = SimulatorCatalog.scenarios.filter { it.difficulty == diff }
            DifficultyProgress(
                difficulty = diff,
                completedModules = mods.count { completedModules.contains(it.id) },
                totalModules = mods.size,
                completedSims = sims.count { completedSims.contains(it.id) },
                totalSims = sims.size,
            )
        }

        AnalyticsSnapshot(
            xp = xp,
            levelTitle = levelTitle,
            nextLevelXp = nextXp,
            streakDays = profile?.streakDays ?: 1L,
            studyMinutes = profile?.studyMinutes ?: (completedModules.size * 15L),
            completedModulesCount = completedModules.size,
            totalModulesCount = CurriculumCatalog.modules.size,
            completedSimsCount = completedSims.size,
            totalSimsCount = SimulatorCatalog.scenarios.size,
            averageQuizScore = avgQuiz,
            quizScoresTrend = trend,
            categoryMastery = categoryMastery,
            difficultyProgress = difficultyProgress,
            earnedBadgeIds = earnedBadges,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AnalyticsSnapshot(),
    )

    private val _actionBanner = MutableStateFlow<String?>(null)
    val actionBanner: StateFlow<String?> = _actionBanner.asStateFlow()

    init {
        viewModelScope.launch {
            learningRepository.ensureUserProfile(userDisplayName)
        }
    }

    fun clearBanner() {
        _actionBanner.value = null
    }

    fun markModuleCompleted(module: LearningModule) {
        viewModelScope.launch {
            offlinePrefsRepository.addLocalCompletedModule(module.id)
            val profile = (userProfileState.value as? UiState.Success)?.data
            val downloaded = offlinePrefs.value.downloadedModuleIds.size
            val res = learningRepository.recordModuleCompleted(
                moduleId = module.id,
                estimatedMinutes = module.estimatedMinutes,
                currentProfile = profile,
                downloadedCount = downloaded,
            )
            res.onSuccess { badges ->
                offlinePrefsRepository.addLocalBadges(badges)
                _actionBanner.value = "Modul '${module.title}' selesai! +XP ditambahkan."
            }.onFailure {
                _actionBanner.value = "Progres disimpan secara offline dan akan sinkron saat online."
            }
        }
    }

    fun submitQuizResult(
        module: LearningModule,
        correctCount: Int,
        durationSeconds: Int,
    ) {
        viewModelScope.launch {
            val total = module.quizQuestions.size.coerceAtLeast(1)
            val score = ((correctCount * 100f) / total).toInt().coerceIn(0, 100)
            if (score >= 60) {
                offlinePrefsRepository.addLocalCompletedModule(module.id)
            }
            if (score == 100) {
                offlinePrefsRepository.addLocalBadges(listOf("badge_quiz_ace"))
            }
            val profile = (userProfileState.value as? UiState.Success)?.data
            val downloaded = offlinePrefs.value.downloadedModuleIds.size
            val res = learningRepository.recordQuizAttempt(
                moduleId = module.id,
                moduleTitle = module.title,
                score = score,
                correctCount = correctCount,
                totalQuestions = total,
                durationSeconds = durationSeconds,
                currentProfile = profile,
                downloadedCount = downloaded,
            )
            res.onSuccess { badges ->
                offlinePrefsRepository.addLocalBadges(badges)
            }
        }
    }

    fun completeSimulation(scenarioId: String, xpReward: Int) {
        viewModelScope.launch {
            offlinePrefsRepository.addLocalCompletedSim(scenarioId)
            offlinePrefsRepository.addLocalBadges(listOf("badge_sim_rookie"))
            val profile = (userProfileState.value as? UiState.Success)?.data
            val downloaded = offlinePrefs.value.downloadedModuleIds.size
            val res = learningRepository.recordSimulationCompleted(
                scenarioId = scenarioId,
                xpReward = xpReward,
                currentProfile = profile,
                downloadedCount = downloaded,
            )
            res.onSuccess { badges ->
                offlinePrefsRepository.addLocalBadges(badges)
                _actionBanner.value = "Perbaikan Virtual berhasil! +$xpReward XP diraih."
            }.onFailure {
                _actionBanner.value = "Simulasi selesai (tersimpan di cache offline)."
            }
        }
    }

    fun toggleOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            offlinePrefsRepository.setOfflineMode(enabled)
            _actionBanner.value = if (enabled) {
                "Mode Offline diaktifkan. Semua modul terunduh siap diakses tanpa internet."
            } else {
                "Mode Offline dimatikan. Sinkronisasi cloud aktif kembali."
            }
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            offlinePrefsRepository.setDarkTheme(enabled)
        }
    }

    fun toggleModuleOfflineDownload(moduleId: String) {
        viewModelScope.launch {
            offlinePrefsRepository.toggleModuleDownload(moduleId)
            offlinePrefsRepository.addLocalBadges(listOf("badge_offline_ready"))
            val profile = (userProfileState.value as? UiState.Success)?.data
            val downloadedCount = offlinePrefs.value.downloadedModuleIds.size + 1
            learningRepository.syncAuxiliaryBadges(
                currentProfile = profile,
                downloadedCount = downloadedCount,
                hasCommunityActivity = false,
            )
        }
    }

    fun downloadAllModulesOffline() {
        viewModelScope.launch {
            offlinePrefsRepository.downloadAllModules(modules.map { it.id })
            offlinePrefsRepository.addLocalBadges(listOf("badge_offline_ready"))
            val profile = (userProfileState.value as? UiState.Success)?.data
            learningRepository.syncAuxiliaryBadges(
                currentProfile = profile,
                downloadedCount = modules.size,
                hasCommunityActivity = false,
            )
            _actionBanner.value = "Seluruh ${modules.size} modul berhasil diunduh ke penyimpanan offline!"
        }
    }

    fun updateDailyReminder(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            offlinePrefsRepository.updateReminder(enabled, hour, minute)
            if (enabled) {
                DailyReminderScheduler.scheduleDailyReminder(context, hour, minute)
                _actionBanner.value = String.format(
                    "Pengingat belajar harian dijadwalkan pukul %02d:%02d.",
                    hour,
                    minute,
                )
            } else {
                DailyReminderScheduler.cancelDailyReminder(context)
                _actionBanner.value = "Pengingat harian dinonaktifkan."
            }
        }
    }

    fun sendTestReminder(context: Context) {
        DailyReminderScheduler.sendTestNotificationNow(context)
        _actionBanner.value = "Notifikasi pengingat uji coba dikirim."
    }

    fun selectForumPost(postId: String?) {
        _selectedPostId.value = postId
    }

    fun createForumPost(
        title: String,
        body: String,
        category: ForumCategory,
        deviceModel: String,
        onDone: (Boolean, String?) -> Unit,
    ) {
        viewModelScope.launch {
            val res = forumRepository.createPost(
                title = title,
                body = body,
                category = category,
                deviceModel = deviceModel,
                authorName = userDisplayName,
            )
            res.onSuccess {
                offlinePrefsRepository.addLocalBadges(listOf("badge_community_helper"))
                val profile = (userProfileState.value as? UiState.Success)?.data
                learningRepository.syncAuxiliaryBadges(
                    currentProfile = profile,
                    downloadedCount = offlinePrefs.value.downloadedModuleIds.size,
                    hasCommunityActivity = true,
                )
                onDone(true, null)
            }.onFailure { err ->
                onDone(false, err.message ?: "Gagal membuat utas diskusi.")
            }
        }
    }

    fun addForumReply(
        postId: String,
        body: String,
        onDone: (Boolean, String?) -> Unit,
    ) {
        viewModelScope.launch {
            val res = forumRepository.addReply(
                postId = postId,
                body = body,
                authorName = userDisplayName,
            )
            res.onSuccess {
                offlinePrefsRepository.addLocalBadges(listOf("badge_community_helper"))
                val profile = (userProfileState.value as? UiState.Success)?.data
                learningRepository.syncAuxiliaryBadges(
                    currentProfile = profile,
                    downloadedCount = offlinePrefs.value.downloadedModuleIds.size,
                    hasCommunityActivity = true,
                )
                onDone(true, null)
            }.onFailure { err ->
                onDone(false, err.message ?: "Gagal mengirim balasan.")
            }
        }
    }

    fun toggleForumLike(postId: String, currentlyLiked: Boolean) {
        viewModelScope.launch {
            forumRepository.toggleLike(postId, currentlyLiked)
        }
    }

    fun deleteForumPost(postId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            forumRepository.deletePost(postId).onSuccess {
                _selectedPostId.value = null
                onDeleted()
            }
        }
    }

    private companion object {
        const val TAG = "ServisLabVM"
    }
}
