package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ForumCategory
import com.example.model.ForumLike
import com.example.model.ForumPost
import com.example.model.ForumReply
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ForumRepository(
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

    fun observeCommunityPosts(): Flow<List<ForumPost>> = flow {
        val uid = requireUserId()
        val path = "forum_posts"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "community")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ForumPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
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

    fun observeReplies(postId: String): Flow<List<ForumReply>> = flow {
        val uid = requireUserId()
        require(postId.isNotBlank()) { "ID post tidak boleh kosong" }
        val path = "forum_posts/$postId/replies"
        emitAll(
            db.collection("forum_posts").document(postId).collection("replies")
                .whereEqualTo("visibility", "community")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ForumReply::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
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

    fun observeLikes(postId: String): Flow<List<ForumLike>> = flow {
        val uid = requireUserId()
        require(postId.isNotBlank()) { "ID post tidak boleh kosong" }
        val path = "forum_posts/$postId/likes"
        emitAll(
            db.collection("forum_posts").document(postId).collection("likes")
                .whereEqualTo("postId", postId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ForumLike::class.java,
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

    suspend fun createPost(
        title: String,
        body: String,
        category: ForumCategory,
        deviceModel: String,
        authorName: String,
    ): Result<String> {
        var docPath = "forum_posts"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            val cleanDevice = deviceModel.trim()
            val cleanAuthor = authorName.trim().ifBlank { "Teknisi ServisLab" }.take(60)
            require(cleanTitle.length in 3..120) { "Judul harus 3 hingga 120 karakter." }
            require(cleanBody.length in 5..2000) { "Isi diskusi harus 5 hingga 2000 karakter." }
            require(cleanDevice.length in 1..60) { "Model HP harus 1 hingga 60 karakter." }

            val docRef = db.collection("forum_posts").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to cleanAuthor,
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "category" to category.label,
                    "deviceModel" to cleanDevice,
                    "visibility" to "community",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val docPath = "forum_posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "ID post tidak valid" }
            db.collection("forum_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addReply(
        postId: String,
        body: String,
        authorName: String,
    ): Result<Unit> {
        var docPath = "forum_posts/$postId/replies"
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim()
            val cleanAuthor = authorName.trim().ifBlank { "Teknisi ServisLab" }.take(60)
            require(postId.isNotBlank()) { "ID post tidak valid" }
            require(cleanBody.length in 2..1500) { "Balasan minimal 2 karakter." }

            val replyRef = db.collection("forum_posts").document(postId)
                .collection("replies").document()
            docPath = replyRef.path
            replyRef.set(
                mapOf(
                    "postId" to postId,
                    "authorId" to uid,
                    "authorName" to cleanAuthor,
                    "body" to cleanBody,
                    "visibility" to "community",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String, currentlyLiked: Boolean): Result<Unit> {
        var docPath = "forum_posts/$postId/likes"
        return try {
            val uid = requireUserId()
            require(postId.isNotBlank()) { "ID post tidak valid" }
            val likeRef = db.collection("forum_posts").document(postId)
                .collection("likes").document(uid)
            docPath = likeRef.path
            if (currentlyLiked) {
                likeRef.delete().await()
            } else {
                likeRef.set(
                    mapOf(
                        "postId" to postId,
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
