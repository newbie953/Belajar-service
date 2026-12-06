package com.example.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BlockDiagramCatalog
import com.example.model.BlockDiagramDomain
import com.example.ui.components.AndroidBlockDiagramSection
import com.example.ui.components.BlockDetailExplanationCard
import com.example.ui.components.DetailedBlockComponentSchematic
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BlockDiagramScreen(
    onBack: () -> Unit,
    onOpenNormalFlow: () -> Unit,
    onOpenWorkingVoltage: () -> Unit,
) {
    val flowSteps = BlockDiagramCatalog.flowSteps
    val allNodes = BlockDiagramCatalog.nodes
    var selectedDomain by remember { mutableStateOf<BlockDiagramDomain?>(null) }
    var detailedBlockId by remember { mutableStateOf("blk_charger") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val openDetailedSchematic: (String) -> Unit = { blockId ->
        detailedBlockId = blockId
        coroutineScope.launch {
            listState.animateScrollToItem(2)
        }
    }
    val filteredNodes = remember(selectedDomain) {
        if (selectedDomain == null) allNodes else allNodes.filter { it.domain == selectedDomain }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Block Diagram HP Android",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("block_diagram_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Overview card
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                ElectricCyan.copy(alpha = 0.45f),
                                RoundedCornerShape(18.dp),
                            ),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountTree,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(26.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    color = ElectricCyan.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "ARSITEKTUR PCB • 14 BLOK & SKEMA JALUR KOMPONEN",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Text(
                                    text = "Peta Alur & Skema Detail Komponen HP Android",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Mulai dari peta 14 blok utama hingga skema jalur komponen detail (Port USB-C, Fuse, Dioda TVS, Kapasitor, IC OVP, IC Charger, Koil, R-Sense) lengkap dengan volt syarat kerja dan titik pengetesan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Interactive Block Diagram Visual & Inspector
                item {
                    AndroidBlockDiagramSection(
                        onOpenDetailedSchematic = openDetailedSchematic,
                    )
                }

                // Detailed Component-Level Schematic Section (USB-C -> Diode -> Cap -> OVP -> IC Charger -> Coil -> Battery, etc.)
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Text(
                            text = "Bedah Skema Jalur Komponen Detail Per Blok",
                            style = MaterialTheme.typography.titleMedium,
                            color = SolderAmber,
                        )
                        Text(
                            text = "Pilih blok (Charger, PMIC, CPU, RAM, UFS, LCD, Touch, Kamera, Signal RF, Wi-Fi/BT, Audio) untuk menelusuri komponen dari awalan fungsi hingga akhir fungsi lengkap dengan gambar alur perkaki IC, volt syarat kerja, & titik ukurnya.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        DetailedBlockComponentSchematic(
                            selectedBlockId = detailedBlockId,
                            onSelectBlockId = { detailedBlockId = it },
                        )
                    }
                }

                // Complete 7-Step Flow Summary Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(18.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Ringkasan Urutan Alur Kerja pada Block Diagram",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            flowSteps.forEachIndexed { idx, step ->
                                if (idx > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = step.pathSummary,
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SolderAmber,
                                    )
                                    Text(
                                        text = step.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Per-block detailed guide header & domain filter
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Text(
                            text = "Penjelasan Per Block: Volt Syarat Kerja & Titik Pengetesan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Pelajari fungsi setiap blok (Charger, Signal RF, LCD, Wi-Fi & Bluetooth, Audio, PMIC, CPU, dll.), tegangan syarat kerja agar aktif, serta titik pin/kapasitor pengetesan di PCB.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilterChip(
                                selected = selectedDomain == null,
                                onClick = { selectedDomain = null },
                                label = { Text("Semua (${allNodes.size})") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("block_filter_all"),
                            )
                            BlockDiagramDomain.entries.forEach { domain ->
                                FilterChip(
                                    selected = selectedDomain == domain,
                                    onClick = {
                                        selectedDomain = if (selectedDomain == domain) null else domain
                                    },
                                    label = { Text(domain.label) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("block_filter_${domain.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                items(
                    items = filteredNodes,
                    key = { it.id },
                ) { node ->
                    BlockDetailExplanationCard(
                        node = node,
                        badgePrefix = "DETAIL BLOK",
                        onOpenDetailedSchematic = openDetailedSchematic,
                        modifier = Modifier.testTag("block_guide_${node.id}"),
                    )
                }

                // Action CTAs
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenNormalFlow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("diagram_open_normal_flow_button"),
                        ) {
                            Icon(imageVector = Icons.Default.PlayCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lihat Simulasi Nyala Normal (8 Tahap)",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenWorkingVoltage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("diagram_open_working_voltage_button"),
                        ) {
                            Icon(imageVector = Icons.Default.ElectricBolt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pelajari Tegangan Syarat Kerja Tiap Blok")
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
