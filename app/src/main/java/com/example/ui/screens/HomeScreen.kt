package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OfflineAndReminderPrefs
import com.example.model.LearningModule
import com.example.model.ModuleDifficulty
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily
import com.example.viewmodel.AnalyticsSnapshot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    userName: String,
    modules: List<LearningModule>,
    analytics: AnalyticsSnapshot,
    offlinePrefs: OfflineAndReminderPrefs,
    isEffectiveOffline: Boolean,
    isNetworkOnline: Boolean,
    completedModuleIds: Set<String>,
    onModuleClick: (String) -> Unit,
    onToggleDownload: (String) -> Unit,
    onOpenSimulator: () -> Unit,
    onOpenNormalFlow: () -> Unit,
    onOpenBasicElectronics: () -> Unit,
    onOpenComponentMeasurement: () -> Unit,
    onOpenSchematicDictionary: () -> Unit,
    onOpenBasicTools: () -> Unit,
    onOpenWorkingVoltage: () -> Unit,
    onOpenBlockDiagram: () -> Unit,
    onToggleOfflineMode: (Boolean) -> Unit,
) {
    var selectedDifficulty by remember { mutableStateOf<ModuleDifficulty?>(null) }

    val filteredModules = remember(modules, selectedDifficulty) {
        if (selectedDifficulty == null) modules
        else modules.filter { it.difficulty == selectedDifficulty }
    }

    val nextRecommendedModule = remember(modules, completedModuleIds) {
        modules.firstOrNull { !completedModuleIds.contains(it.id) } ?: modules.first()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Workbench Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            RoundedCornerShape(24.dp),
                        ),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_workshop),
                                contentDescription = "Meja Kerja Servis HP",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.25f),
                                                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
                                            )
                                        )
                                    )
                            )

                            // Status chips on top
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = if (isEffectiveOffline) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .clickable { onToggleOfflineMode(!offlinePrefs.offlineModeEnabled) }
                                        .testTag("offline_status_pill"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (isEffectiveOffline) Icons.Default.WifiOff else Icons.Default.CloudDone,
                                            contentDescription = null,
                                            tint = if (isEffectiveOffline) SolderAmber else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                offlinePrefs.offlineModeEnabled -> "Mode Offline Aktif"
                                                !isNetworkOnline -> "Offline (Cache Lokal)"
                                                else -> "Cloud Sinkron"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isEffectiveOffline) SolderAmber else MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(20.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalFireDepartment,
                                            contentDescription = "Streak",
                                            tint = SolderAmber,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${analytics.streakDays} Hari",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SolderAmber,
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = "Halo, ${userName.substringBefore(" ")}!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${analytics.levelTitle} • ${analytics.xp} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Progres Kurikulum (${analytics.completedModulesCount}/${analytics.totalModulesCount} Modul)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${((analytics.completedModulesCount.toFloat() / analytics.totalModulesCount.coerceAtLeast(1)) * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            LinearProgressIndicator(
                                progress = {
                                    (analytics.completedModulesCount.toFloat() / analytics.totalModulesCount.coerceAtLeast(1))
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { onModuleClick(nextRecommendedModule.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("resume_learning_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Lanjut Belajar",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Button(
                                    onClick = onOpenSimulator,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.secondary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_simulator_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Build,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Simulasi Lab",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Offline info notice when offline
            item {
                AnimatedVisibility(visible = isEffectiveOffline) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = SolderAmber,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Anda sedang dalam Mode Offline. Semua modul materi, video interaktif, simulasi, dan kuis tetap dapat diakses penuh.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Quick-jump card for Normal Android Workflow: Pasang Baterai -> Menyala ke Menu Siap Pakai
            item {
                Card(
                    onClick = onOpenNormalFlow,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            SolderAmber.copy(alpha = 0.5f),
                            RoundedCornerShape(16.dp),
                        )
                        .testTag("home_normal_flow_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "SIMULASI ALUR KERJA NORMAL • 8 TAHAP",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolderAmber,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Alur HP Android Normal: Pasang Baterai -> Menu Siap Pakai",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Lihat proses berurutan dari pasang baterai, IC Charger, VPH_PWR, PWR_KEY, PMIC Buck/LDO, Bootloader, hingga menyala ke menu utama.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Buka Alur Kerja HP Android Normal",
                            tint = SolderAmber,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }

            // Quick-jump menu card for Alur Block Diagram HP Android Normal + Gambar Diagram
            item {
                Card(
                    onClick = onOpenBlockDiagram,
                    colors = CardDefaults.cardColors(
                        containerColor = ElectricCyan.copy(alpha = 0.12f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            ElectricCyan.copy(alpha = 0.5f),
                            RoundedCornerShape(16.dp),
                        )
                        .testTag("home_block_diagram_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "GAMBAR BLOCK DIAGRAM • 14 BLOK & SKEMA KOMPONEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Alur Block Diagram & Jalur Komponen Detail",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Lengkap dari Port USB-C, Dioda TVS, Kapasitor, IC OVP, Charger, Koil hingga LCD, Signal, Wi-Fi/BT, Audio & titik ukurnya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.AccountTree,
                            contentDescription = "Buka Block Diagram HP Android Normal",
                            tint = ElectricCyan,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }

            // Quick-jump menu card for Arus, Tegangan, Resistansi & Kapasitor, Resistor, Dioda, Transistor
            item {
                Card(
                    onClick = onOpenBasicElectronics,
                    colors = CardDefaults.cardColors(
                        containerColor = EmeraldPass.copy(alpha = 0.12f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            EmeraldPass.copy(alpha = 0.5f),
                            RoundedCornerShape(16.dp),
                        )
                        .testTag("home_basic_electronics_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "MENU MATERI INTI • ARUS, TEGANGAN & KOMPONEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPass,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Arus, Tegangan, Resistansi & Fungsi Komponen",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Pelajari Hukum Ohm interaktif serta fungsi, cara ukur, & gejala rusak Kapasitor, Resistor, Dioda, dan Transistor.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = "Buka Materi Arus, Tegangan, Resistansi & Komponen",
                            tint = EmeraldPass,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }

            // Quick-jump menu card for Component Measurement & Normal Resistance Values
            item {
                Card(
                    onClick = onOpenComponentMeasurement,
                    colors = CardDefaults.cardColors(
                        containerColor = ElectricCyan.copy(alpha = 0.12f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            ElectricCyan.copy(alpha = 0.5f),
                            RoundedCornerShape(16.dp),
                        )
                        .testTag("home_component_measurement_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "PANDUAN MULTIMETER • NILAI RESISTANSI NORMAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Pengukuran Komponen & Nilai Resistansi Normal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "SOP ukur komponen PCB + daftar nilai Ohm (Ω) normal vs rusak pada Resistor, Kapasitor, Koil, Fuse, Dioda, MOSFET & Speaker.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Buka Materi Pengukuran Komponen & Nilai Normal",
                            tint = ElectricCyan,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }

            // Quick-jump menu card for Penjelasan Tegangan Syarat Kerja
            item {
                Card(
                    onClick = onOpenWorkingVoltage,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.48f),
                            RoundedCornerShape(16.dp),
                        )
                        .testTag("home_working_voltage_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "SYARAT KERJA IC & BLOK • VIN, EN, CLK, RST",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Penjelasan Tegangan Syarat Kerja",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Pahami tegangan wajib agar PMIC, CPU, Charger, UFS, LCD/AMOLED, Touchscreen, Sinyal & Kamera bekerja normal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Buka Penjelasan Tegangan Syarat Kerja",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }

            // Kategori Tingkat Belajar: Pemula, Menengah, Mahir
            item {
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
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(ModuleDifficulty.entries) { diff ->
                            val diffModules = modules.filter { it.difficulty == diff }
                            val diffCompleted = diffModules.count { completedModuleIds.contains(it.id) }
                            val isSelected = selectedDifficulty == diff
                            val accent = difficultyAccentColor(diff)
                            val progress = if (diffModules.isEmpty()) 0f
                            else (diffCompleted.toFloat() / diffModules.size).coerceIn(0f, 1f)

                            Card(
                                onClick = {
                                    selectedDifficulty = if (selectedDifficulty == diff) null else diff
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) {
                                        accent.copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .width(236.dp)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .testTag("home_category_card_${diff.name.lowercase()}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            color = accent.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Text(
                                                text = "${diff.stageBadge} • ${diff.label.uppercase()}",
                                                fontFamily = TechMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                        Text(
                                            text = "$diffCompleted/${diffModules.size}",
                                            fontFamily = TechMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                        )
                                    }
                                    Text(
                                        text = "Tingkat ${diff.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = diff.focusDescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = accent,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = selectedDifficulty == null,
                                onClick = { selectedDifficulty = null },
                                label = { Text("Semua (${modules.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.testTag("home_filter_all"),
                            )
                        }
                        items(ModuleDifficulty.entries) { diff ->
                            val count = modules.count { it.difficulty == diff }
                            FilterChip(
                                selected = selectedDifficulty == diff,
                                onClick = {
                                    selectedDifficulty = if (selectedDifficulty == diff) null else diff
                                },
                                label = { Text("${diff.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = difficultyAccentColor(diff).copy(alpha = 0.2f),
                                    selectedLabelColor = difficultyAccentColor(diff),
                                ),
                                modifier = Modifier.testTag("home_filter_${diff.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Module Cards grouped by Pemula, Menengah, Mahir (or filtered)
            if (selectedDifficulty == null) {
                ModuleDifficulty.entries.forEach { diff ->
                    val tierModules = modules.filter { it.difficulty == diff }
                    if (tierModules.isNotEmpty()) {
                        item(key = "header_${diff.name}") {
                            DifficultySectionHeader(
                                difficulty = diff,
                                completedCount = tierModules.count { completedModuleIds.contains(it.id) },
                                totalCount = tierModules.size,
                            )
                        }
                        if (diff == ModuleDifficulty.PEMULA) {
                            item(key = "pemula_basic_tools") {
                                BasicToolsPemulaCard(onClick = onOpenBasicTools)
                            }
                            item(key = "pemula_schematic_dictionary") {
                                SchematicDictionaryPemulaCard(onClick = onOpenSchematicDictionary)
                            }
                        }
                        items(tierModules, key = { it.id }) { module ->
                            val isDone = completedModuleIds.contains(module.id)
                            val isDownloaded = offlinePrefs.downloadedModuleIds.contains(module.id)
                            ModuleCard(
                                module = module,
                                isCompleted = isDone,
                                isDownloaded = isDownloaded,
                                onClick = { onModuleClick(module.id) },
                                onToggleDownload = { onToggleDownload(module.id) },
                            )
                        }
                    }
                }
            } else {
                val activeDiff = selectedDifficulty!!
                item(key = "header_selected_${activeDiff.name}") {
                    DifficultySectionHeader(
                        difficulty = activeDiff,
                        completedCount = filteredModules.count { completedModuleIds.contains(it.id) },
                        totalCount = filteredModules.size,
                    )
                }
                if (activeDiff == ModuleDifficulty.PEMULA) {
                    item(key = "pemula_basic_tools_filtered") {
                        BasicToolsPemulaCard(onClick = onOpenBasicTools)
                    }
                    item(key = "pemula_schematic_dictionary_filtered") {
                        SchematicDictionaryPemulaCard(onClick = onOpenSchematicDictionary)
                    }
                }
                items(filteredModules, key = { it.id }) { module ->
                    val isDone = completedModuleIds.contains(module.id)
                    val isDownloaded = offlinePrefs.downloadedModuleIds.contains(module.id)
                    ModuleCard(
                        module = module,
                        isCompleted = isDone,
                        isDownloaded = isDownloaded,
                        onClick = { onModuleClick(module.id) },
                        onToggleDownload = { onToggleDownload(module.id) },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun BasicToolsPemulaCard(
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                ElectricCyan.copy(alpha = 0.48f),
                RoundedCornerShape(18.dp),
            )
            .testTag("home_basic_tools_card"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElectricCyan.copy(alpha = 0.16f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Handyman,
                    contentDescription = "Alat dasar servis HP Android",
                    tint = ElectricCyan,
                    modifier = Modifier.size(28.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    color = EmeraldPass.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "PEMULA • TAHAP 1 • 12 ALAT WAJIB",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPass,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = "Alat-Alat Dasar Service HP Android",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Obeng presisi, spudger, pinset ESD, multimeter, DC power supply, blower, solder, fluks & IPA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = "Buka Alat-Alat Dasar Service HP Android",
                tint = ElectricCyan,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun SchematicDictionaryPemulaCard(
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = EmeraldPass.copy(alpha = 0.12f),
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                EmeraldPass.copy(alpha = 0.45f),
                RoundedCornerShape(18.dp),
            )
            .testTag("home_schematic_guide_card"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_smd_passive_macro_1796548204059),
                contentDescription = "Contoh gambar komponen PCB HP",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, EmeraldPass.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    color = EmeraldPass.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "PEMULA • KAMUS KOMPONEN & SKEMA",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPass,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = "Kamus Komponen & Simbol Skema",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Contoh gambar fisik PCB, kode huruf (R, C, L, D, U, Q, F, J, Y, TP), dan simbol skema.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = "Buka Kamus Komponen dan Simbol Skema",
                tint = EmeraldPass,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun difficultyAccentColor(difficulty: ModuleDifficulty): Color = when (difficulty) {
    ModuleDifficulty.PEMULA -> EmeraldPass
    ModuleDifficulty.MENENGAH -> ElectricCyan
    ModuleDifficulty.MAHIR -> SolderAmber
}

@Composable
private fun DifficultySectionHeader(
    difficulty: ModuleDifficulty,
    completedCount: Int,
    totalCount: Int,
) {
    val accent = difficultyAccentColor(difficulty)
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
private fun ModuleCard(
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
                            .background(MaterialTheme.colorScheme.primary)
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
