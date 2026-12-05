package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SimulatorCatalog
import com.example.model.ModuleDifficulty
import com.example.model.QuizAttempt
import com.example.model.UiState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily
import com.example.viewmodel.AnalyticsSnapshot

@Composable
fun AnalyticsScreen(
    analytics: AnalyticsSnapshot,
    quizAttemptsState: UiState<List<QuizAttempt>>,
) {
    val badges = SimulatorCatalog.badges
    val earnedCount = badges.count { analytics.earnedBadgeIds.contains(it.id) }
    val attempts = (quizAttemptsState as? UiState.Success)?.data.orEmpty()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Dashboard Analitik & Lencana",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Pantau penguasaan materi diagnosa, tren nilai kuis, dan pencapaian lencana Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Technician Rank & XP Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            RoundedCornerShape(22.dp),
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_badge_master),
                            contentDescription = "Emblem Level Teknisi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(16.dp)),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = analytics.levelTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = SolderAmber,
                            )
                            Text(
                                text = "${analytics.xp} / ${analytics.nextLevelXp} XP • ${analytics.streakDays} Hari Streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            LinearProgressIndicator(
                                progress = {
                                    (analytics.xp.toFloat() / analytics.nextLevelXp.coerceAtLeast(1L))
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = SolderAmber,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                        }
                    }
                }
            }

            // 4 KPI Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AnalyticsKpiCard(
                            icon = Icons.Default.Quiz,
                            label = "Rata-Rata Kuis",
                            value = "${analytics.averageQuizScore}%",
                            accent = EmeraldPass,
                            modifier = Modifier.weight(1f),
                        )
                        AnalyticsKpiCard(
                            icon = Icons.Default.MenuBook,
                            label = "Modul Selesai",
                            value = "${analytics.completedModulesCount}/${analytics.totalModulesCount}",
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AnalyticsKpiCard(
                            icon = Icons.Default.Build,
                            label = "Simulasi Lulus",
                            value = "${analytics.completedSimsCount}/${analytics.totalSimsCount}",
                            accent = SolderAmber,
                            modifier = Modifier.weight(1f),
                        )
                        AnalyticsKpiCard(
                            icon = Icons.Default.Timer,
                            label = "Total Belajar",
                            value = "${analytics.studyMinutes} mnt",
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Quiz Score Trend Chart (Compose Canvas)
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Grafik Tren Skor Kuis",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (analytics.quizScoresTrend.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Selesaikan minimal 1 kuis akhir modul untuk melihat grafik performa Anda.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            QuizTrendChart(points = analytics.quizScoresTrend)
                        }
                    }
                }
            }

            // Kategori Tingkat Progress: Pemula, Menengah, Mahir
            if (analytics.difficultyProgress.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Progres Kategori: Pemula, Menengah & Mahir",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            analytics.difficultyProgress.forEach { tier ->
                                val accent = when (tier.difficulty) {
                                    ModuleDifficulty.PEMULA -> EmeraldPass
                                    ModuleDifficulty.MENENGAH -> ElectricCyan
                                    ModuleDifficulty.MAHIR -> SolderAmber
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${tier.difficulty.stageBadge} • ${tier.difficulty.label}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = accent,
                                        )
                                        Text(
                                            text = "${tier.completedModules}/${tier.totalModules} Modul • ${tier.completedSims}/${tier.totalSims} Lab",
                                            fontFamily = TechMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { tier.combinedRatio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = accent,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6-Category Mastery Breakdown
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Penguasaan Bidang Hardware",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        analytics.categoryMastery.forEach { (cat, ratio) ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Text(
                                        text = "${(ratio * 100).toInt()}%",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ratio >= 0.7f) EmeraldPass else MaterialTheme.colorScheme.primary,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (ratio >= 0.7f) EmeraldPass else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                )
                            }
                        }
                    }
                }
            }

            // Recent Quiz Attempts
            if (attempts.isNotEmpty()) {
                item {
                    Text(
                        text = "Riwayat Kuis Terakhir",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                items(attempts.take(5), key = { it.id }) { attempt ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.moduleTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "${attempt.correctCount}/${attempt.totalQuestions} benar • ${attempt.durationSeconds}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${attempt.score}%",
                                fontFamily = TechMonoFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (attempt.score >= 60) EmeraldPass else SolderAmber,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Badges Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Lencana Penghargaan",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "$earnedCount / ${badges.size} Diraih",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolderAmber,
                    )
                }
            }

            items(badges, key = { it.id }) { badge ->
                val unlocked = analytics.earnedBadgeIds.contains(badge.id)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f)
                        },
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (unlocked) SolderAmber.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(16.dp),
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (unlocked) SolderAmber.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceContainer
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (unlocked) SolderAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (unlocked) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Terbuka",
                                        tint = EmeraldPass,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                            Text(
                                text = badge.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AnalyticsKpiCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = value,
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuizTrendChart(
    points: List<Pair<String, Int>>,
) {
    val lineColor = ElectricCyan
    val fillTop = ElectricCyan.copy(alpha = 0.28f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            val w = size.width
            val h = size.height
            val padX = 20f
            val padY = 16f
            val usableW = (w - padX * 2).coerceAtLeast(1f)
            val usableH = (h - padY * 2).coerceAtLeast(1f)

            // Reference horizontal grid lines (0%, 50%, 100%)
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = padY + usableH * (1f - frac)
                drawLine(
                    color = gridColor,
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 1.5f,
                )
            }

            val coords = points.mapIndexed { idx, (_, score) ->
                val x = if (points.size == 1) w / 2f
                else padX + (usableW * idx / (points.size - 1).toFloat())
                val y = padY + usableH * (1f - (score.coerceIn(0, 100) / 100f))
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val areaPath = Path().apply {
                    moveTo(coords.first().x, h - padY)
                    coords.forEach { lineTo(it.x, it.y) }
                    lineTo(coords.last().x, h - padY)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(listOf(fillTop, Color.Transparent)),
                )
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    coords.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round),
                )
            }

            coords.forEach { pt ->
                drawCircle(color = Color(0xFF0B132B), radius = 10f, center = pt)
                drawCircle(color = SolderAmber, radius = 6f, center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEach { (label, score) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score%",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
