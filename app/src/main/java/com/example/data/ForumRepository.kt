package com.example.data

import com.example.data.local.ForumLikeEntity
import com.example.data.local.ForumPostEntity
import com.example.data.local.ForumReplyEntity
import com.example.data.local.ServisLabDao
import com.example.model.ForumCategory
import com.example.model.ForumLike
import com.example.model.ForumPost
import com.example.model.ForumReply
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ForumRepository(
    private val dao: ServisLabDao,
    private val localUserId: String = LearningRepository.LOCAL_USER_ID,
) {
    suspend fun ensureStarterCases() {
        if (dao.getForumPostCount() > 0) return
        val now = System.currentTimeMillis()
        val starterPosts = listOf(
            ForumPostEntity(
                id = "case_vph_short",
                authorId = "mentor_lab",
                authorName = "Mentor Hendra",
                title = "Redmi Note 11 Mati Total Short VPH_PWR 0.00V",
                body = "Saat diukur dengan DC Power Supply sebelum tombol power ditekan, arus langsung melonjak ke 2.5A. Cek mode dioda di jalur VPH_PWR dekat IC Charger terbaca 0.002V. Suntik tegangan 1V 2A menunjukkan kapasitor C3204 di area RF PA memanas.",
                category = ForumCategory.DIAGNOSA.label,
                deviceModel = "Redmi Note 11",
                createdAtMillis = now - 86_400_000L * 3,
            ),
            ForumPostEntity(
                id = "case_ovp_charge",
                authorId = "mentor_lab",
                authorName = "Teknisi Rian",
                title = "Samsung A12 Tidak Mengisi, Tegangan Berhenti di IC OVP",
                body = "VBUS di kaki konektor USB terukur normal 5.05V, namun di kapasitor output setelah IC OVP terukur 0V. Setelah IC OVP di-bypass sementara untuk pengujian, jalur VBUS_IN masuk normal dan baterai mengisi 1.8A.",
                category = ForumCategory.DIAGNOSA.label,
                deviceModel = "Samsung Galaxy A12",
                createdAtMillis = now - 86_400_000L * 2,
            ),
            ForumPostEntity(
                id = "case_backlight_water",
                authorId = "mentor_lab",
                authorName = "Teknisi Dimas",
                title = "Layar IPS Gelap Tanpa Backlight Setelah Kena Air",
                body = "Gambar samar terlihat jika disenter, tegangan VBAT masuk ke koil boost backlight 3.9V tapi dioda anoda LED_A hanya 3.8V (tidak naik ke 18-24V). Ditemukan korosi di kaki anoda dioda schottky dan kapasitor filter.",
                category = ForumCategory.LCD_BATERAI.label,
                deviceModel = "Vivo Y20",
                createdAtMillis = now - 86_400_000L,
            ),
            ForumPostEntity(
                id = "case_baseband_drop",
                authorId = "mentor_lab",
                authorName = "Mentor Hendra",
                title = "Sinyal Hilang / Baseband Unknown Setelah Terjatuh",
                body = "Cek pengaturan IMEI kosong dan pita dasar tidak diketahui. Pemeriksaan jalur VREG_L12_1P8 ke WTR/Transceiver tidak keluar tegangan saat hidup. Setelah reball IC Transceiver RF dan membersihkan pad timah yang retak, sinyal 4G kembali normal.",
                category = ForumCategory.SOFTWARE_BASEBAND.label,
                deviceModel = "POCO X3 Pro",
                createdAtMillis = now - 3_600_000L * 8,
            ),
        )
        val starterReplies = listOf(
            ForumReplyEntity(
                id = "reply_1",
                postId = "case_vph_short",
                authorId = "mentor_lab",
                authorName = "Teknisi Rian",
                body = "Tips tambahan: pastikan gunakan flux rosin/IPA atau kamera thermal saat suntik tegangan 1V-1.8V agar tidak merusak PMIC.",
                createdAtMillis = now - 86_400_000L * 2,
            ),
            ForumReplyEntity(
                id = "reply_2",
                postId = "case_ovp_charge",
                authorId = "mentor_lab",
                authorName = "Mentor Hendra",
                body = "Untuk pemakaian jangka panjang sebaiknya ganti IC OVP baru agar perlindungan lonjakan adaptor tetap aktif.",
                createdAtMillis = now - 86_400_000L,
            ),
        )
        dao.insertForumPosts(starterPosts)
        dao.insertForumReplies(starterReplies)
    }

    fun observeCommunityPosts(): Flow<List<ForumPost>> =
        dao.observeForumPosts().map { entities ->
            entities.map {
                ForumPost(
                    id = it.id,
                    authorId = it.authorId,
                    authorName = it.authorName,
                    title = it.title,
                    body = it.body,
                    category = it.category,
                    deviceModel = it.deviceModel,
                    createdAtMillis = it.createdAtMillis,
                )
            }
        }

    fun observeReplies(postId: String): Flow<List<ForumReply>> =
        dao.observeReplies(postId).map { entities ->
            entities.map {
                ForumReply(
                    id = it.id,
                    postId = it.postId,
                    authorId = it.authorId,
                    authorName = it.authorName,
                    body = it.body,
                    createdAtMillis = it.createdAtMillis,
                )
            }
        }

    fun observeLikes(postId: String): Flow<List<ForumLike>> =
        dao.observeLikes(postId).map { entities ->
            entities.map {
                ForumLike(
                    id = it.id,
                    postId = it.postId,
                    userId = it.userId,
                )
            }
        }

    suspend fun createPost(
        title: String,
        body: String,
        category: ForumCategory,
        deviceModel: String,
        authorName: String,
    ): Result<String> = try {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        val cleanDevice = deviceModel.trim()
        val cleanAuthor = authorName.trim().ifBlank { "Teknisi ServisLab" }.take(60)
        require(cleanTitle.length in 3..120) { "Judul harus 3 hingga 120 karakter." }
        require(cleanBody.length in 5..2000) { "Isi diskusi harus 5 hingga 2000 karakter." }
        require(cleanDevice.length in 1..60) { "Model HP harus 1 hingga 60 karakter." }

        val id = "post_${UUID.randomUUID()}"
        dao.insertForumPost(
            ForumPostEntity(
                id = id,
                authorId = localUserId,
                authorName = cleanAuthor,
                title = cleanTitle,
                body = cleanBody,
                category = category.label,
                deviceModel = cleanDevice,
                createdAtMillis = System.currentTimeMillis(),
            )
        )
        Result.success(id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deletePost(postId: String): Result<Unit> = try {
        require(postId.isNotBlank()) { "ID post tidak valid" }
        dao.deleteRepliesForPost(postId)
        dao.deleteLikesForPost(postId)
        dao.deleteForumPost(postId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addReply(
        postId: String,
        body: String,
        authorName: String,
    ): Result<Unit> = try {
        val cleanBody = body.trim()
        val cleanAuthor = authorName.trim().ifBlank { "Teknisi ServisLab" }.take(60)
        require(postId.isNotBlank()) { "ID post tidak valid" }
        require(cleanBody.length in 2..1500) { "Balasan minimal 2 karakter." }

        dao.insertForumReply(
            ForumReplyEntity(
                id = "reply_${UUID.randomUUID()}",
                postId = postId,
                authorId = localUserId,
                authorName = cleanAuthor,
                body = cleanBody,
                createdAtMillis = System.currentTimeMillis(),
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun toggleLike(postId: String, currentlyLiked: Boolean): Result<Unit> = try {
        require(postId.isNotBlank()) { "ID post tidak valid" }
        if (currentlyLiked) {
            dao.deleteLike(postId, localUserId)
        } else {
            dao.insertLike(
                ForumLikeEntity(
                    id = "${postId}_$localUserId",
                    postId = postId,
                    userId = localUserId,
                )
            )
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
