package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LearningModule
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    module: LearningModule,
    onBack: () -> Unit,
    onSubmitQuiz: (correctCount: Int, durationSeconds: Int) -> Unit,
) {
    val questions = module.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var hasAnswered by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    LaunchedEffect(isFinished) {
        while (!isFinished) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kuis: ${module.title}", maxLines = 1) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quiz_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                        )
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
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
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!isFinished && questions.isNotEmpty()) {
                    val q = questions[currentIndex]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Pertanyaan ${currentIndex + 1} dari ${questions.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Benar: $correctCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPass,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(18.dp),
                        )
                    }

                    q.options.forEachIndexed { idx, optionText ->
                        val isCorrectOption = idx == q.correctIndex
                        val isSelected = selectedOption == idx
                        val borderColor = when {
                            !hasAnswered && isSelected -> MaterialTheme.colorScheme.primary
                            hasAnswered && isCorrectOption -> EmeraldPass
                            hasAnswered && isSelected && !isCorrectOption -> CrimsonShort
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        val bgColor = when {
                            hasAnswered && isCorrectOption -> EmeraldPass.copy(alpha = 0.14f)
                            hasAnswered && isSelected && !isCorrectOption -> CrimsonShort.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surfaceContainer
                        }

                        Card(
                            onClick = {
                                if (!hasAnswered) {
                                    selectedOption = idx
                                    hasAnswered = true
                                    if (idx == q.correctIndex) {
                                        correctCount += 1
                                    }
                                }
                            },
                            colors = CardDefaults.cardColors(containerColor = bgColor),
                            border = BorderStroke(1.5.dp, borderColor),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$idx"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${'A' + idx}.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                if (hasAnswered && isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Benar",
                                        tint = EmeraldPass,
                                    )
                                } else if (hasAnswered && isSelected && !isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = "Salah",
                                        tint = CrimsonShort,
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = hasAnswered) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Pembahasan Teknis",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }

                    if (hasAnswered) {
                        Button(
                            onClick = {
                                if (currentIndex < questions.lastIndex) {
                                    currentIndex += 1
                                    selectedOption = null
                                    hasAnswered = false
                                } else {
                                    isFinished = true
                                    onSubmitQuiz(correctCount, elapsedSeconds)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quiz_next_button"),
                        ) {
                            Text(
                                text = if (currentIndex < questions.lastIndex) {
                                    "Pertanyaan Berikutnya"
                                } else {
                                    "Lihat Hasil Kuis"
                                }
                            )
                        }
                    }
                } else {
                    val scorePct = ((correctCount * 100f) / questions.size.coerceAtLeast(1)).toInt()
                    val passed = scorePct >= 60

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = if (passed) SolderAmber else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(64.dp),
                            )
                            Text(
                                text = if (scorePct == 100) "Luar Biasa! Nilai Sempurna!" else if (passed) "Kuis Lulus!" else "Terus Berlatih!",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "$scorePct%",
                                style = MaterialTheme.typography.displaySmall,
                                color = if (passed) EmeraldPass else SolderAmber,
                            )
                            Text(
                                text = "Benar $correctCount dari ${questions.size} soal • Waktu ${elapsedSeconds}s",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (passed) {
                                    "Modul '${module.title}' ditandai selesai dan progres tercatat di dashboard analitik."
                                } else {
                                    "Minimal skor kelulusan adalah 60%. Pelajari kembali catatan pinout dan ulangi kuis!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quiz_finish_back_button"),
                    ) {
                        Text("Kembali ke Materi")
                    }
                    OutlinedButton(
                        onClick = {
                            currentIndex = 0
                            selectedOption = null
                            hasAnswered = false
                            correctCount = 0
                            elapsedSeconds = 0
                            isFinished = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("quiz_retry_button"),
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ulangi Kuis")
                    }
                }
            }
        }
    }
}
