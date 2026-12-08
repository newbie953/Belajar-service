package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LearningModule
import com.example.model.ModuleDifficulty
import com.example.ui.components.HardwareDifficultyCategoryStrip
import com.example.ui.components.HardwareDifficultySectionHeader
import com.example.ui.components.HardwareModuleCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

private enum class HardwareBasicMaterialOption(
    val tierBadge: String,
    val dropdownLabel: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val actionLabel: String,
    val icon: ImageVector,
    val accent: Color,
    val testTagKey: String,
) {
    BASIC_TOOLS(
        tierBadge = "TAHAP 1 • 12 ALAT WAJIB",
        dropdownLabel = "Tahap 1 • Perkenalan Alat",
        title = "Perkenalan Alat",
        subtitle = "12 alat wajib service HP Android & SOP aman",
        description = "Kenali obeng presisi, spudger, pinset ESD, multimeter, DC power supply, hot air blower, solder, fluks & cairan IPA beserta cara pakai aman.",
        actionLabel = "Buka Perkenalan Alat",
        icon = Icons.Default.Handyman,
        accent = ElectricCyan,
        testTagKey = "basic_tools",
    ),
    COMPONENTS_AND_FUNCTIONS(
        tierBadge = "TAHAP 2 • LISTRIK & KOMPONEN",
        dropdownLabel = "Tahap 2 • Perkenalan Komponen dan Fungsi",
        title = "Perkenalan Komponen dan Fungsi",
        subtitle = "Arus, Tegangan, Resistansi, C, R, D & Q",
        description = "Pelajari Arus, Tegangan, Resistansi (Hukum Ohm interaktif) serta fungsi, cara kerja, & gejala rusak Kapasitor, Resistor, Dioda, dan Transistor.",
        actionLabel = "Buka Komponen & Fungsi",
        icon = Icons.Default.ElectricBolt,
        accent = EmeraldPass,
        testTagKey = "components_functions",
    ),
    SCHEMATIC_AND_PCB_DICTIONARY(
        tierBadge = "TAHAP 3 • KAMUS SIMBOL & PCB",
        dropdownLabel = "Tahap 3 • Kamus Simbol dan PCB",
        title = "Kamus Simbol & Gambar PCB",
        subtitle = "Foto fisik PCB, kode R/C/L/D/U/Q/F & simbol skema",
        description = "Kenali contoh gambar fisik komponen SMD di papan mesin HP Android, kode huruf pada skema (R, C, L, D, U, Q, F, J, Y, TP), dan arti simbolnya.",
        actionLabel = "Buka Kamus Simbol & PCB",
        icon = Icons.AutoMirrored.Filled.MenuBook,
        accent = SolderAmber,
        testTagKey = "schematic_dictionary",
    ),
    SCHEMATIC_READING(
        tierBadge = "TAHAP 4 • PANDUAN SKEMATIK",
        dropdownLabel = "Tahap 4 • Belajar Membaca Skematik",
        title = "Belajar Membaca Skematik",
        subtitle = "Titik dot vs silang, kode part, net label & latihan",
        description = "Pelajari cara membaca skematik resmi HP Android: arti titik sambungan dot vs garis bersilangan, nama jalur (VPH_PWR, _N), tanda panah halaman, Pin 1 & DNP.",
        actionLabel = "Buka Belajar Membaca Skematik",
        icon = Icons.Default.Schema,
        accent = ElectricCyan,
        testTagKey = "schematic_reading",
    ),
    COMPONENT_MEASUREMENT(
        tierBadge = "TAHAP 5 • UKUR & NILAI Ω",
        dropdownLabel = "Tahap 5 • Pengukuran Komponen & Nilai Ω",
        title = "Pengukuran Komponen & Nilai Normal",
        subtitle = "SOP multimeter & nilai resistansi normal PCB",
        description = "Panduan SOP pengukuran komponen di papan PCB serta daftar nilai Ohm (Ω) dan dioda mode normal vs short/putus pada komponen utama.",
        actionLabel = "Buka Pengukuran Komponen",
        icon = Icons.Default.Speed,
        accent = ElectricCyan,
        testTagKey = "component_measurement",
    ),
    WORKING_VOLTAGE(
        tierBadge = "TAHAP 6 • SYARAT KERJA IC",
        dropdownLabel = "Tahap 6 • Tegangan Syarat Kerja IC",
        title = "Tegangan Syarat Kerja",
        subtitle = "VIN, EN, CLK, RST pada PMIC, CPU, UFS, LCD",
        description = "Pahami tegangan syarat kerja wajib (VCC, VIO, Enable, Clock, Reset) agar PMIC, CPU, Charger, UFS, LCD, Touch, Sinyal & Kamera bekerja normal.",
        actionLabel = "Buka Syarat Kerja Tegangan",
        icon = Icons.Default.PowerSettingsNew,
        accent = EmeraldPass,
        testTagKey = "working_voltage",
    ),
    BLOCK_DIAGRAM_AND_IC(
        tierBadge = "TAHAP 7 • BLOK & KAKI IC",
        dropdownLabel = "Tahap 7 • Block Diagram & Skema Kaki IC",
        title = "Block Diagram & Skema Jalur Kaki IC",
        subtitle = "14 blok, jalur komponen detail & pinout kaki IC",
        description = "Peta 14 blok fungsional HP Android lengkap dengan jalur komponen dari awalan hingga akhir fungsi serta diagram alur perkaki IC per blok.",
        actionLabel = "Buka Block Diagram & Kaki IC",
        icon = Icons.Default.AccountTree,
        accent = SolderAmber,
        testTagKey = "block_diagram",
    ),
}

private val dasar1ToolAndComponentOptions = listOf(
    HardwareBasicMaterialOption.BASIC_TOOLS,
    HardwareBasicMaterialOption.COMPONENTS_AND_FUNCTIONS,
    HardwareBasicMaterialOption.SCHEMATIC_AND_PCB_DICTIONARY,
    HardwareBasicMaterialOption.SCHEMATIC_READING,
)

private val dasar2DiagnosisAndAnalysisOptions = listOf(
    HardwareBasicMaterialOption.COMPONENT_MEASUREMENT,
    HardwareBasicMaterialOption.WORKING_VOLTAGE,
    HardwareBasicMaterialOption.BLOCK_DIAGRAM_AND_IC,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HardwareMenuScreen(
    modules: List<LearningModule>,
    completedModuleIds: Set<String>,
    downloadedModuleIds: Set<String>,
    onBack: () -> Unit,
    onModuleClick: (String) -> Unit,
    onToggleDownload: (String) -> Unit,
    onOpenBasicTools: () -> Unit,
    onOpenBasicElectronics: () -> Unit,
    onOpenSchematicDictionary: () -> Unit,
    onOpenSchematicReading: () -> Unit,
    onOpenComponentMeasurement: () -> Unit,
    onOpenWorkingVoltage: () -> Unit,
    onOpenBlockDiagram: () -> Unit,
) {
    var selectedDasar1 by remember { mutableStateOf(dasar1ToolAndComponentOptions.first()) }
    var selectedDasar2 by remember { mutableStateOf(dasar2DiagnosisAndAnalysisOptions.first()) }
    var selectedDifficulty by remember { mutableStateOf<ModuleDifficulty?>(null) }

    val filteredModules = remember(modules, selectedDifficulty) {
        if (selectedDifficulty == null) modules
        else modules.filter { it.difficulty == selectedDifficulty }
    }

    fun openMaterial(option: HardwareBasicMaterialOption) {
        when (option) {
            HardwareBasicMaterialOption.BASIC_TOOLS -> onOpenBasicTools()
            HardwareBasicMaterialOption.COMPONENTS_AND_FUNCTIONS -> onOpenBasicElectronics()
            HardwareBasicMaterialOption.SCHEMATIC_AND_PCB_DICTIONARY -> onOpenSchematicDictionary()
            HardwareBasicMaterialOption.SCHEMATIC_READING -> onOpenSchematicReading()
            HardwareBasicMaterialOption.COMPONENT_MEASUREMENT -> onOpenComponentMeasurement()
            HardwareBasicMaterialOption.WORKING_VOLTAGE -> onOpenWorkingVoltage()
            HardwareBasicMaterialOption.BLOCK_DIAGRAM_AND_IC -> onOpenBlockDiagram()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Menu Hardware",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hardware_menu_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke Beranda",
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header Form Hardware
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            ElectricCyan.copy(alpha = 0.14f),
                                            Color.Transparent,
                                            SolderAmber.copy(alpha = 0.08f),
                                        ),
                                    ),
                                )
                                .padding(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(ElectricCyan.copy(alpha = 0.18f))
                                        .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Memory,
                                        contentDescription = "Ikon Menu Hardware",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "LABORATORIUM HARDWARE HP ANDROID",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Dasar 1, Dasar 2 & Kurikulum Bertahap",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Pilih materi Dasar 1 (Perkenalan Alat & Komponen), Dasar 2 (Diagnosis & Analisa), serta modul Kategori Tingkat Belajar di bawah.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Dropdown 1: Dasar 1 Perkenalan Alat dan Komponen (Tahap 1–4)
                item {
                    HardwareMaterialDropdownSection(
                        sectionTitle = "Dasar 1: Perkenalan Alat dan Komponen",
                        stageRangeLabel = "Tahap 1 – 4",
                        fieldLabel = "Dasar 1 Perkenalan Alat dan Komponen",
                        options = dasar1ToolAndComponentOptions,
                        selectedOption = selectedDasar1,
                        onSelectOption = { selectedDasar1 = it },
                        onOpenOption = { openMaterial(it) },
                        dropdownTestTag = "hardware_dasar1_dropdown",
                        previewCardTestTag = "hardware_dasar1_selected_card",
                        openButtonTestTag = "hardware_dasar1_open_button",
                    )
                }

                // Dropdown 2: Dasar 2 Diagnosis dan Analisa (Tahap 5–7)
                item {
                    HardwareMaterialDropdownSection(
                        sectionTitle = "Dasar 2: Diagnosis dan Analisa",
                        stageRangeLabel = "Tahap 5 – 7",
                        fieldLabel = "Dasar 2 Diagnosis dan Analisa",
                        options = dasar2DiagnosisAndAnalysisOptions,
                        selectedOption = selectedDasar2,
                        onSelectOption = { selectedDasar2 = it },
                        onOpenOption = { openMaterial(it) },
                        dropdownTestTag = "hardware_dasar2_dropdown",
                        previewCardTestTag = "hardware_dasar2_selected_card",
                        openButtonTestTag = "hardware_dasar2_open_button",
                    )
                }

                // Kategori Tingkat Belajar (Tahap 1 Pemula, Tahap 2 Menengah, Tahap 3 Mahir)
                item {
                    HardwareDifficultyCategoryStrip(
                        modules = modules,
                        completedModuleIds = completedModuleIds,
                        selectedDifficulty = selectedDifficulty,
                        onSelectDifficulty = { selectedDifficulty = it },
                    )
                }

                // Daftar Modul per Tahap 1, Tahap 2, Tahap 3
                if (selectedDifficulty == null) {
                    ModuleDifficulty.entries.forEach { diff ->
                        val tierModules = modules.filter { it.difficulty == diff }
                        if (tierModules.isNotEmpty()) {
                            item(key = "hw_header_${diff.name}") {
                                HardwareDifficultySectionHeader(
                                    difficulty = diff,
                                    completedCount = tierModules.count { completedModuleIds.contains(it.id) },
                                    totalCount = tierModules.size,
                                )
                            }
                            items(tierModules, key = { it.id }) { module ->
                                HardwareModuleCard(
                                    module = module,
                                    isCompleted = completedModuleIds.contains(module.id),
                                    isDownloaded = downloadedModuleIds.contains(module.id),
                                    onClick = { onModuleClick(module.id) },
                                    onToggleDownload = { onToggleDownload(module.id) },
                                )
                            }
                        }
                    }
                } else {
                    val activeDiff = selectedDifficulty!!
                    item(key = "hw_header_selected_${activeDiff.name}") {
                        HardwareDifficultySectionHeader(
                            difficulty = activeDiff,
                            completedCount = filteredModules.count { completedModuleIds.contains(it.id) },
                            totalCount = filteredModules.size,
                        )
                    }
                    items(filteredModules, key = { it.id }) { module ->
                        HardwareModuleCard(
                            module = module,
                            isCompleted = completedModuleIds.contains(module.id),
                            isDownloaded = downloadedModuleIds.contains(module.id),
                            onClick = { onModuleClick(module.id) },
                            onToggleDownload = { onToggleDownload(module.id) },
                        )
                    }
                }

                item { Spacer(modifier = Modifier.padding(bottom = 8.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HardwareMaterialDropdownSection(
    sectionTitle: String,
    stageRangeLabel: String,
    fieldLabel: String,
    options: List<HardwareBasicMaterialOption>,
    selectedOption: HardwareBasicMaterialOption,
    onSelectOption: (HardwareBasicMaterialOption) -> Unit,
    onOpenOption: (HardwareBasicMaterialOption) -> Unit,
    dropdownTestTag: String,
    previewCardTestTag: String,
    openButtonTestTag: String,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stageRangeLabel,
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = selectedOption.accent,
            )
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = selectedOption.dropdownLabel,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = { Text(fieldLabel) },
                leadingIcon = {
                    Icon(
                        imageVector = selectedOption.icon,
                        contentDescription = null,
                        tint = selectedOption.accent,
                    )
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedOption.accent,
                    unfocusedBorderColor = selectedOption.accent.copy(alpha = 0.55f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    .testTag(dropdownTestTag),
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                options.forEachIndexed { idx, option ->
                    if (idx > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    val isSelected = option == selectedOption
                    DropdownMenuItem(
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(vertical = 4.dp),
                            ) {
                                Surface(
                                    color = option.accent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(5.dp),
                                ) {
                                    Text(
                                        text = option.tierBadge,
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = option.accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = option.accent,
                            )
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Terpilih",
                                    tint = option.accent,
                                )
                            }
                        } else {
                            null
                        },
                        onClick = {
                            onSelectOption(option)
                            expanded = false
                        },
                        modifier = Modifier.testTag("hardware_dropdown_${option.testTagKey}"),
                    )
                }
            }
        }

        HardwareSelectedMaterialCard(
            option = selectedOption,
            cardTestTag = previewCardTestTag,
            buttonTestTag = openButtonTestTag,
            onOpen = { onOpenOption(selectedOption) },
        )
    }
}

@Composable
private fun HardwareSelectedMaterialCard(
    option: HardwareBasicMaterialOption,
    cardTestTag: String,
    buttonTestTag: String,
    onOpen: () -> Unit,
) {
    Card(
        onClick = onOpen,
        colors = CardDefaults.cardColors(
            containerColor = option.accent.copy(alpha = 0.11f),
        ),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, option.accent.copy(alpha = 0.52f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(option.accent.copy(alpha = 0.18f))
                        .border(1.dp, option.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = option.title,
                        tint = option.accent,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Surface(
                        color = option.accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = option.tierBadge,
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = option.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Text(
                text = option.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onOpen,
                colors = ButtonDefaults.buttonColors(
                    containerColor = option.accent,
                    contentColor = Color(0xFF06101D),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(buttonTestTag),
            ) {
                Text(
                    text = option.actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
