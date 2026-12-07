package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LearningModule
import com.example.model.ModuleDifficulty
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

@Composable
fun hardwareDifficultyAccentColor(difficulty: ModuleDifficulty): Color = when (difficulty) {
    ModuleDifficulty.PEMULA -> EmeraldPass
    ModuleDifficulty.MENENGAH -> ElectricCyan
    ModuleDifficulty.MAHIR -> SolderAmber
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HardwareDifficultyCategoryStrip(
    modules: List<LearningModule>,
    completedModuleIds: Set<String>,
    selectedDifficulty: ModuleDifficulty?,
    onSelectDifficulty: (ModuleDifficulty?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    val activeAccent = selectedDifficulty?.let { hardwareDifficultyAccentColor(it) }
        ?: MaterialTheme.colorScheme.primary

    val activeLabel = if (selectedDifficulty == null) {
        "Semua Tahap (Tahap 1–3) • ${modules.size} Modul"
    } else {
        val count = modules.count { it.difficulty == selectedDifficulty }
        "${selectedDifficulty.stageBadge} • Tingkat ${selectedDifficulty.label} ($count Modul)"
    }

    val activeModules = remember(modules, selectedDifficulty) {
        if (selectedDifficulty == null) modules
        else modules.filter { it.difficulty == selectedDifficulty }
    }
    val activeCompleted = remember(activeModules, completedModuleIds) {
        activeModules.count { completedModuleIds.contains(it.id) }
    }
    val activeProgress = if (activeModules.isEmpty()) 0f
    else (activeCompleted.toFloat() / activeModules.size).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Kategori Tingkat Belajar",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "3 Tahap Kurikulum",
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = activeAccent,
            )
        }

        // Dropdown Box untuk memilih Kategori Tingkat Belajar (Semua Tahap, Tahap 1 Pemula, Tahap 2 Menengah, Tahap 3 Mahir)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = activeLabel,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = { Text("Pilih Kategori Tingkat Belajar") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = activeAccent,
                    )
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeAccent,
                    unfocusedBorderColor = activeAccent.copy(alpha = 0.55f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    .testTag("hardware_difficulty_dropdown"),
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                // Opsi 0: Semua Tahap
                val allCompleted = modules.count { completedModuleIds.contains(it.id) }
                val allSelected = selectedDifficulty == null
                DropdownMenuItem(
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(vertical = 4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(5.dp),
                                ) {
                                    Text(
                                        text = "SEMUA TAHAP (1–3)",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = "$allCompleted/${modules.size} Selesai",
                                    fontFamily = TechMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = "Semua Tingkat Belajar (${modules.size} Modul)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Tampilkan seluruh modul dari Tahap 1 Pemula hingga Tahap 3 Mahir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    trailingIcon = if (allSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Terpilih",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        onSelectDifficulty(null)
                        expanded = false
                    },
                    modifier = Modifier.testTag("hardware_filter_all"),
                )

                // Opsi Tahap 1, Tahap 2, Tahap 3
                ModuleDifficulty.entries.forEach { diff ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val tierModules = modules.filter { it.difficulty == diff }
                    val tierCompleted = tierModules.count { completedModuleIds.contains(it.id) }
                    val isSelected = selectedDifficulty == diff
                    val accent = hardwareDifficultyAccentColor(diff)

                    DropdownMenuItem(
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(vertical = 4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        color = accent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(5.dp),
                                    ) {
                                        Text(
                                            text = "${diff.stageBadge} • ${diff.label.uppercase()}",
                                            fontFamily = TechMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    Text(
                                        text = "$tierCompleted/${tierModules.size} Selesai",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                    )
                                }
                                Text(
                                    text = "Tingkat ${diff.label} (${tierModules.size} Modul)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = diff.focusDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Terpilih",
                                    tint = accent,
                                )
                            }
                        } else {
                            null
                        },
                        onClick = {
                            onSelectDifficulty(diff)
                            expanded = false
                        },
                        modifier = Modifier.testTag("hardware_filter_${diff.name.lowercase()}"),
                    )
                }
            }
        }

        // Ringkasan progres tahap yang dipilih di dropdown
        Card(
            colors = CardDefaults.cardColors(
                containerColor = activeAccent.copy(alpha = 0.09f),
            ),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.42f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (selectedDifficulty == null) {
                            "Progres Keseluruhan Tahap 1–3"
                        } else {
                            "${selectedDifficulty.stageBadge} • Fokus Tingkat ${selectedDifficulty.label}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = activeAccent,
                    )
                    Text(
                        text = "$activeCompleted/${activeModules.size} Selesai",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                    )
                }
                Text(
                    text = selectedDifficulty?.focusDescription
                        ?: "Pelajari berurutan dari Pemula (Tahap 1), Menengah (Tahap 2), hingga Mahir (Tahap 3).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { activeProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = activeAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )
            }
        }
    }
}

@Composable
fun HardwareDifficultySectionHeader(
    difficulty: ModuleDifficulty,
    completedCount: Int,
    totalCount: Int,
) {
    val accent = hardwareDifficultyAccentColor(difficulty)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Kategori ${difficulty.label} (${difficulty.stageBadge})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = difficulty.focusDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = accent.copy(alpha = 0.16f),
            shape = RoundedCornerShape(8.dp),
        ) {
            Text(
                text = "$completedCount/$totalCount Selesai",
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HardwareModuleCard(
    module: LearningModule,
    isCompleted: Boolean,
    isDownloaded: Boolean,
    onClick: () -> Unit,
    onToggleDownload: () -> Unit,
) {
    val diffColor = when (module.difficulty) {
        ModuleDifficulty.PEMULA -> EmeraldPass
        ModuleDifficulty.MENENGAH -> MaterialTheme.colorScheme.primary
        ModuleDifficulty.MAHIR -> SolderAmber
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isCompleted) EmeraldPass.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp),
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("module_card_${module.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        color = diffColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = module.difficulty.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = diffColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = module.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    if (isCompleted) {
                        Surface(
                            color = EmeraldPass.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selesai",
                                    tint = EmeraldPass,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Selesai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPass,
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleDownload,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("download_module_${module.id}"),
                ) {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                        contentDescription = if (isDownloaded) "Tersimpan offline" else "Unduh modul offline",
                        tint = if (isDownloaded) EmeraldPass else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = module.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = module.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${module.estimatedMinutes} mnt • ${module.quizQuestions.size} Kuis",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${module.videoChapters.size} Video Interaktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
