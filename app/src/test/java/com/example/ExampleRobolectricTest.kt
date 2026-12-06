package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ForumRepository
import com.example.data.LearningRepository
import com.example.data.local.ServisLabDatabase
import com.example.model.ForumCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: ServisLabDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ServisLabDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ServisLab", appName)
    }

    @Test
    fun `local profile and quiz progress persist without login`() = runBlocking {
        val repo = LearningRepository(db.servisLabDao())
        val created = repo.ensureUserProfile("Teknisi Uji").getOrThrow()
        assertEquals("Teknisi Uji", created.displayName)

        repo.recordModuleCompleted(
            moduleId = "mod_multimeter",
            estimatedMinutes = 15,
            currentProfile = created,
            downloadedCount = 1,
        ).getOrThrow()

        repo.recordQuizAttempt(
            moduleId = "mod_multimeter",
            moduleTitle = "Dasar Multimeter",
            score = 100,
            correctCount = 5,
            totalQuestions = 5,
            durationSeconds = 42,
            currentProfile = created,
            downloadedCount = 1,
        ).getOrThrow()

        val profile = repo.observeUserProfile().first()
        assertNotNull(profile)
        assertTrue(profile!!.completedModuleIds.contains("mod_multimeter"))
        assertTrue(profile.earnedBadgeIds.contains("badge_quiz_ace"))

        val attempts = repo.observeQuizAttempts().first()
        assertEquals(1, attempts.size)
        assertEquals(100L, attempts.first().score)
    }

    @Test
    fun `forum cases seed and accept new local posts without login`() = runBlocking {
        val forumRepo = ForumRepository(db.servisLabDao())
        forumRepo.ensureStarterCases()
        val initialPosts = forumRepo.observeCommunityPosts().first()
        assertTrue(initialPosts.size >= 4)

        val newId = forumRepo.createPost(
            title = "Uji jalur VBUS 5V drop",
            body = "Tegangan VBUS turun ke 1.2V saat kabel dipasang.",
            category = ForumCategory.DIAGNOSA,
            deviceModel = "Redmi Note 10",
            authorName = "Teknisi Uji",
        ).getOrThrow()

        val updatedPosts = forumRepo.observeCommunityPosts().first()
        assertTrue(updatedPosts.any { it.id == newId })
    }
}
