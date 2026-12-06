package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BasicToolsCatalog
import com.example.model.BasicRepairToolSpec
import com.example.model.ToolCategory
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BasicToolsScreen(
    onBack: () -> Unit,
    onOpenSimulator: () -> Unit,
    onOpenSchematicDictionary: () -> Unit,
) {
    val allTools = BasicToolsCatalog.basicTools
    var selectedCategory by remember { mutableStateOf<ToolCategory?>(null) }
    var checkedToolIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val filteredTools = remember(allTools, selectedCategory) {
        if (selectedCategory == null) allTools
        else allTools.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Alat Dasar Service HP",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("basic_tools_back_button"),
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
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Pemula Workbench Checklist Summary Banner
                item {
                    val progress = (checkedToolIds.size.toFloat() / allTools.size.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    Card(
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
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Handyman,
                                    contentDescription = null,
                                    tint = EmeraldPass,
                                    modifier = Modifier.size(26.dp),
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(
                                        color = EmeraldPass.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "KATEGORI PEMULA • TAHAP 1",
                                            fontFamily = TechMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldPass,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                    Text(
                                        text = "Peralatan Dasar Teknisi Handphone Android",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Kenali 12 alat wajib meja servis mulai dari pembuka casing, alat ukur tegangan/arus, perangkat solder & blower, hingga bahan pembersih PCB.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Checklist Meja Kerja: ${checkedToolIds.size}/${allTools.size} Alat Siap",
                                    fontFamily = TechMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPass,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    fontFamily = TechMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPass,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = EmeraldPass,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                        }
                    }
                }

                // Category Filter Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("Semua (${allTools.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.testTag("tools_filter_all"),
                            )
                        }
                        items(ToolCategory.entries) { category ->
                            val count = allTools.count { it.category == category }
                            val accent = toolCategoryColor(category)
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = if (selectedCategory == category) null else category
                                },
                                label = { Text("${category.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.2f),
                                    selectedLabelColor = accent,
                                ),
                                modifier = Modifier.testTag("tools_filter_${category.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Tool Cards
                items(filteredTools, key = { it.id }) { tool ->
                    val isChecked = checkedToolIds.contains(tool.id)
                    BasicToolCard(
                        tool = tool,
                        isChecked = isChecked,
                        onToggleChecked = {
                            checkedToolIds = if (isChecked) {
                                checkedToolIds - tool.id
                            } else {
                                checkedToolIds + tool.id
                            }
                        },
                    )
                }

                // Bottom CTAs
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenSimulator,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("tools_open_simulator_button"),
                        ) {
                            Icon(imageVector = Icons.Default.Build, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Praktik Pakai Alat di Simulasi Lab",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenSchematicDictionary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tools_open_dictionary_button"),
                        ) {
                            Icon(imageVector = Icons.Default.Memory, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buka Kamus Komponen & Simbol Skema")
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

private fun toolCategoryColor(category: ToolCategory): Color = when (category) {
    ToolCategory.BONGKAR_ESD -> EmeraldPass
    ToolCategory.UKUR_DAYA -> ElectricCyan
    ToolCategory.SOLDER_PANAS -> SolderAmber
    ToolCategory.BAHAN_PENDUKUNG -> Color(0xFFA78BFA)
}

private fun toolCategoryIcon(category: ToolCategory): ImageVector = when (category) {
    ToolCategory.BONGKAR_ESD -> Icons.Default.Handyman
    ToolCategory.UKUR_DAYA -> Icons.Default.Speed
    ToolCategory.SOLDER_PANAS -> Icons.Default.LocalFireDepartment
    ToolCategory.BAHAN_PENDUKUNG -> Icons.Default.CleaningServices
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BasicToolCard(
    tool: BasicRepairToolSpec,
    isChecked: Boolean,
    onToggleChecked: () -> Unit,
) {
    val accent = toolCategoryColor(tool.category)
    val icon = toolCategoryIcon(tool.category)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isChecked) EmeraldPass.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp),
            )
            .testTag("basic_tool_card_${tool.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = tool.category.label.uppercase(),
                                fontFamily = TechMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = tool.priorityLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = tool.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                IconButton(
                    onClick = onToggleChecked,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_tool_${tool.id}"),
                ) {
                    Icon(
                        imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isChecked) "Sudah siap di meja kerja" else "Tandai alat siap",
                        tint = if (isChecked) EmeraldPass else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.ElectricBolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Acuan / Spek: ${tool.specBadge}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Fungsi Utama:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = tool.mainFunction,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Surface(
                color = EmeraldPass.copy(alpha = 0.08f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldPass.copy(alpha = 0.22f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Cara Pakai Aman (Pemula):",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPass,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tool.safeUsageTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Surface(
                color = CrimsonShort.copy(alpha = 0.09f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CrimsonShort.copy(alpha = 0.24f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = CrimsonShort,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Hindari: ${tool.commonMistake}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
