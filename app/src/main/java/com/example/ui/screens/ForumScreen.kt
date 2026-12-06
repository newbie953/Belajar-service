package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ForumCategory
import com.example.model.ForumLike
import com.example.model.ForumPost
import com.example.model.ForumReply
import com.example.model.UiState
import com.example.ui.theme.SolderAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ForumScreen(
    currentUserId: String,
    postsState: UiState<List<ForumPost>>,
    selectedPostId: String?,
    repliesState: UiState<List<ForumReply>>,
    selectedPostLikes: List<ForumLike>,
    isEffectiveOffline: Boolean,
    onSelectPost: (String?) -> Unit,
    onCreatePost: (
        title: String,
        body: String,
        category: ForumCategory,
        deviceModel: String,
        onDone: (Boolean, String?) -> Unit,
    ) -> Unit,
    onAddReply: (postId: String, body: String, onDone: (Boolean, String?) -> Unit) -> Unit,
    onToggleLike: (postId: String, currentlyLiked: Boolean) -> Unit,
    onDeletePost: (postId: String) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf<ForumCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val selectedPost = remember(postsState, selectedPostId) {
        val list = (postsState as? UiState.Success)?.data.orEmpty()
        list.firstOrNull { it.id == selectedPostId }
    }

    if (selectedPost != null) {
        ForumPostDetailView(
            post = selectedPost,
            currentUserId = currentUserId,
            repliesState = repliesState,
            likes = selectedPostLikes,
            onBack = { onSelectPost(null) },
            onToggleLike = { liked -> onToggleLike(selectedPost.id, liked) },
            onAddReply = { body, onDone -> onAddReply(selectedPost.id, body, onDone) },
            onDeletePost = { onDeletePost(selectedPost.id) },
        )
        return
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("forum_new_post_fab"),
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Buat Diskusi Baru")
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Forum Diskusi Komunitas",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = if (isEffectiveOffline) {
                                "Mode Offline aktif: seluruh catatan kasus & diskusi tersimpan aman di perangkat."
                            } else {
                                "Catatan kasus servis, analisa jalur skema, dan referensi troubleshooting teknisi."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari gejala, IC, atau seri HP...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("forum_search_input"),
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("Semua") },
                            )
                        }
                        items(ForumCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat) null else cat
                                },
                                label = { Text(cat.label) },
                            )
                        }
                    }
                }

                when (postsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                ),
                            ) {
                                Text(
                                    text = postsState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val filtered = postsState.data.filter { post ->
                            val matchesCat = selectedCategory == null || post.category == selectedCategory?.label
                            val q = searchQuery.trim().lowercase()
                            val matchesSearch = q.isEmpty() ||
                                post.title.lowercase().contains(q) ||
                                post.deviceModel.lowercase().contains(q) ||
                                post.body.lowercase().contains(q)
                            matchesCat && matchesSearch
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Forum,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(44.dp),
                                        )
                                        Text(
                                            text = "Belum Ada Utas Diskusi",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = "Jadilah yang pertama membagikan kasus servis atau pertanyaan diagnosa!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Button(onClick = { showCreateDialog = true }) {
                                            Text("Buat Utas Pertama")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { post ->
                                ForumPostCard(
                                    post = post,
                                    onClick = { onSelectPost(post.id) },
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showCreateDialog) {
        CreateForumPostDialog(
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, body, category, deviceModel, setError ->
                onCreatePost(title, body, category, deviceModel) { ok, errMsg ->
                    if (ok) showCreateDialog = false
                    else setError(errMsg ?: "Gagal mengirim utas.")
                }
            },
        )
    }
}

@Composable
private fun ForumPostCard(
    post: ForumPost,
    onClick: () -> Unit,
) {
    val dateStr = remember(post.createdAtMillis) {
        if (post.createdAtMillis > 0L) {
            SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(post.createdAtMillis))
        } else "Baru saja"
    }

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("forum_post_${post.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = post.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = SolderAmber,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = post.deviceModel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SolderAmber,
                    )
                }
            }

            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Oleh ${post.authorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForumPostDetailView(
    post: ForumPost,
    currentUserId: String,
    repliesState: UiState<List<ForumReply>>,
    likes: List<ForumLike>,
    onBack: () -> Unit,
    onToggleLike: (Boolean) -> Unit,
    onAddReply: (String, (Boolean, String?) -> Unit) -> Unit,
    onDeletePost: () -> Unit,
) {
    var replyText by remember { mutableStateOf("") }
    var replyError by remember { mutableStateOf<String?>(null) }
    var isSending by remember { mutableStateOf(false) }

    val likedByMe = remember(likes, currentUserId) {
        likes.any { it.userId == currentUserId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Diskusi", maxLines = 1) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("forum_detail_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                        )
                    }
                },
                actions = {
                    if (post.authorId == currentUserId) {
                        IconButton(
                            onClick = onDeletePost,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("forum_delete_post"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Utas",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${post.category} • ${post.deviceModel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = post.authorName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = post.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                Text(
                                    text = post.body,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { onToggleLike(likedByMe) },
                                        modifier = Modifier.testTag("forum_like_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (likedByMe) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                                            contentDescription = "Bermanfaat",
                                            tint = if (likedByMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${likes.size} Bermanfaat")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Balasan Teknisi",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }

                    when (repliesState) {
                        is UiState.Loading -> {
                            item { CircularProgressIndicator() }
                        }
                        is UiState.Error -> {
                            item {
                                Text(
                                    text = repliesState.message,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        is UiState.Success -> {
                            if (repliesState.data.isEmpty()) {
                                item {
                                    Text(
                                        text = "Belum ada balasan. Bagikan analisa atau saran perbaikan Anda!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                items(repliesState.data, key = { it.id }) { reply ->
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = reply.authorName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                text = reply.body,
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Reply Input Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (replyError != null) {
                            Text(
                                text = replyError.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = {
                                    replyText = it
                                    replyError = null
                                },
                                placeholder = { Text("Tulis balasan atau solusi...") },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("forum_reply_input"),
                            )
                            IconButton(
                                onClick = {
                                    val clean = replyText.trim()
                                    if (clean.length < 2) {
                                        replyError = "Balasan minimal 2 karakter."
                                        return@IconButton
                                    }
                                    isSending = true
                                    onAddReply(clean) { ok, err ->
                                        isSending = false
                                        if (ok) {
                                            replyText = ""
                                            replyError = null
                                        } else {
                                            replyError = err
                                        }
                                    }
                                },
                                enabled = !isSending,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("forum_send_reply_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Kirim Balasan",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateForumPostDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        body: String,
        category: ForumCategory,
        deviceModel: String,
        setError: (String) -> Unit,
    ) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var deviceModel by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ForumCategory.DIAGNOSA) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Utas Diskusi Baru") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Judul Kasus (3-120 karakter)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_post_title"),
                )
                OutlinedTextField(
                    value = deviceModel,
                    onValueChange = { deviceModel = it; errorMsg = null },
                    label = { Text("Model HP (cth: Redmi Note 12)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_post_device"),
                )
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.labelMedium,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ForumCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it; errorMsg = null },
                    label = { Text("Detail gejala & pengukuran") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_post_body"),
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val t = title.trim()
                    val d = deviceModel.trim()
                    val b = body.trim()
                    when {
                        t.length !in 3..120 -> errorMsg = "Judul wajib 3-120 karakter."
                        d.length !in 1..60 -> errorMsg = "Model HP wajib diisi."
                        b.length !in 5..2000 -> errorMsg = "Detail gejala minimal 5 karakter."
                        else -> onSubmit(t, b, category, d) { err -> errorMsg = err }
                    }
                },
                modifier = Modifier.testTag("submit_new_post_button"),
            ) {
                Text("Terbitkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
