package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SimulatorCatalog
import com.example.model.ModuleDifficulty
import com.example.model.RepairTool
import com.example.model.TestPoint
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorScreen(
    completedSimIds: Set<String>,
    onCompleteSimulation: (scenarioId: String, xpReward: Int) -> Unit,
) {
    val scenarios = SimulatorCatalog.scenarios
    var selectedDifficulty by remember { mutableStateOf<ModuleDifficulty?>(null) }
    val filteredScenarios = remember(scenarios, selectedDifficulty) {
        if (selectedDifficulty == null) scenarios
        else scenarios.filter { it.difficulty == selectedDifficulty }
    }
    var selectedScenarioId by remember { mutableStateOf(scenarios.first().id) }
    val scenario = filteredScenarios.firstOrNull { it.id == selectedScenarioId }
        ?: filteredScenarios.firstOrNull()
        ?: scenarios.first()

    var selectedTool by remember(scenario.id) { mutableStateOf(RepairTool.MULTIMETER_DIODE) }
    var inspectedPoint by remember(scenario.id) { mutableStateOf<TestPoint?>(null) }
    var faultyTargetFound by remember(scenario.id) { mutableStateOf(false) }
    var isCleaned by remember(scenario.id) { mutableStateOf(scenario.requiredCleanOrPrepTool == null) }
    var isRepaired by remember(scenario.id) { mutableStateOf(false) }
    var isVerifiedBoot by remember(scenario.id) { mutableStateOf(false) }
    var labStatusMessage by remember(scenario.id) {
        mutableStateOf("Langkah 1: Pilih Multimeter yang tepat lalu sentuh titik uji (TP) di papan mesin.")
    }

    val pulseAnim = rememberInfiniteTransition(label = "sim_pulse")
    val ringRadius by pulseAnim.animateFloat(
        initialValue = 16f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ring",
    )

    val meterDisplayText = when {
        isVerifiedBoot -> scenario.successMeterReading
        inspectedPoint == null -> "---.--  SIAP UKUR"
        selectedTool == RepairTool.MULTIMETER_DC -> {
            if (isRepaired) inspectedPoint!!.dcVoltageFixed else inspectedPoint!!.dcVoltageFaulty
        }
        selectedTool == RepairTool.MULTIMETER_DIODE -> {
            if (isRepaired) inspectedPoint!!.diodeFixed else inspectedPoint!!.diodeFaulty
        }
        selectedTool == RepairTool.POWER_SUPPLY -> {
            if (isRepaired) "4.00 V • 0.62 A (Normal Boot)" else "4.00 V • Proteksi Short!"
        }
        else -> "${selectedTool.label} aktif pada ${inspectedPoint!!.code}"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Simulasi Lab Perbaikan Virtual",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Diagnosa kerusakan hardware dengan multimeter & perbaiki komponen secara interaktif.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Difficulty Category Filter Chips (Pemula, Menengah, Mahir)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedDifficulty == null,
                            onClick = { selectedDifficulty = null },
                            label = { Text("Semua (${scenarios.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.testTag("sim_filter_all"),
                        )
                    }
                    items(ModuleDifficulty.entries) { diff ->
                        val count = scenarios.count { it.difficulty == diff }
                        val diffColor = when (diff) {
                            ModuleDifficulty.PEMULA -> EmeraldPass
                            ModuleDifficulty.MENENGAH -> ElectricCyan
                            ModuleDifficulty.MAHIR -> SolderAmber
                        }
                        FilterChip(
                            selected = selectedDifficulty == diff,
                            onClick = {
                                val next = if (selectedDifficulty == diff) null else diff
                                selectedDifficulty = next
                                val firstMatch = if (next == null) scenarios.firstOrNull()
                                else scenarios.firstOrNull { it.difficulty == next }
                                if (firstMatch != null) {
                                    selectedScenarioId = firstMatch.id
                                }
                            },
                            label = { Text("${diff.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = diffColor.copy(alpha = 0.2f),
                                selectedLabelColor = diffColor,
                            ),
                            modifier = Modifier.testTag("sim_filter_${diff.name.lowercase()}"),
                        )
                    }
                }
            }

            // Scenario Picker
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredScenarios, key = { it.id }) { item ->
                        val selected = item.id == scenario.id
                        val done = completedSimIds.contains(item.id)
                        val diffColor = when (item.difficulty) {
                            ModuleDifficulty.PEMULA -> EmeraldPass
                            ModuleDifficulty.MENENGAH -> ElectricCyan
                            ModuleDifficulty.MAHIR -> SolderAmber
                        }
                        Card(
                            onClick = { selectedScenarioId = item.id },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                            ),
                            border = BorderStroke(
                                1.5.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("sim_scenario_${item.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (done) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selesai",
                                        tint = EmeraldPass,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            color = diffColor.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = item.difficulty.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = diffColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                        Text(
                                            text = item.deviceName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Case Briefing + Step Status
            item {
                val scenarioDiffColor = when (scenario.difficulty) {
                    ModuleDifficulty.PEMULA -> EmeraldPass
                    ModuleDifficulty.MENENGAH -> ElectricCyan
                    ModuleDifficulty.MAHIR -> SolderAmber
                }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    shape = RoundedCornerShape(16.dp),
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
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = scenarioDiffColor.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = scenario.difficulty.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scenarioDiffColor,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    )
                                }
                                Text(
                                    text = "Keluhan: ${scenario.deviceName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SolderAmber,
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = "+${scenario.xpReward} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = scenario.symptom,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = scenario.briefing,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Digital Multimeter LCD Readout
            item {
                Surface(
                    color = Color(0xFF06111E),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "BENCH METER • ${selectedTool.label.uppercase()}",
                                fontFamily = TechMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan.copy(alpha = 0.8f),
                            )
                            Text(
                                text = if (isVerifiedBoot) "PASS" else if (isRepaired) "FIXED" else "DIAGNOSE",
                                fontFamily = TechMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isVerifiedBoot || isRepaired) EmeraldPass else SolderAmber,
                            )
                        }
                        Text(
                            text = meterDisplayText,
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.headlineSmall,
                            color = when {
                                isVerifiedBoot || isRepaired -> EmeraldPass
                                meterDisplayText.contains("BEEP") || meterDisplayText.contains("OL") || meterDisplayText.contains("Short") -> CrimsonShort
                                else -> ElectricCyan
                            },
                            modifier = Modifier.testTag("simulator_meter_readout"),
                        )
                        Text(
                            text = labStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                        )
                    }
                }
            }

            // Interactive Motherboard Blueprint
            item {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
                ) {
                    val widthPx = constraints.maxWidth.toFloat()
                    val heightPx = constraints.maxHeight.toFloat()

                    Image(
                        painter = painterResource(id = R.drawable.img_motherboard_blueprint),
                        contentDescription = "Papan Mesin Simulasi Virtual",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.22f))
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        scenario.testPoints.forEach { tp ->
                            val cx = size.width * tp.xFraction
                            val cy = size.height * tp.yFraction
                            val isSelected = inspectedPoint?.id == tp.id
                            val pointColor = when {
                                isRepaired && tp.isFaultyTarget -> EmeraldPass
                                isSelected && tp.isFaultyTarget -> CrimsonShort
                                isSelected -> SolderAmber
                                else -> ElectricCyan
                            }
                            drawCircle(
                                color = pointColor.copy(alpha = 0.35f),
                                radius = ringRadius,
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = pointColor,
                                radius = 12f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 3.5f),
                            )
                        }
                    }

                    // Interactive clickable test point pins
                    scenario.testPoints.forEach { tp ->
                        val offsetX = (widthPx * tp.xFraction).roundToInt() - 42
                        val offsetY = (heightPx * tp.yFraction).roundToInt() - 42
                        val isSelected = inspectedPoint?.id == tp.id
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(offsetX.coerceAtLeast(0), offsetY.coerceAtLeast(0)) }
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    inspectedPoint = tp
                                    if (selectedTool == RepairTool.MULTIMETER_DC || selectedTool == RepairTool.MULTIMETER_DIODE) {
                                        if (tp.isFaultyTarget && selectedTool == scenario.requiredInspectTool) {
                                            faultyTargetFound = true
                                            labStatusMessage = tp.diagnosisHint
                                        } else if (tp.isFaultyTarget) {
                                            labStatusMessage = "Titik ${tp.code} mencurigakan! Gunakan ${scenario.requiredInspectTool.label} untuk memastikan."
                                        } else {
                                            labStatusMessage = tp.diagnosisHint
                                        }
                                    } else {
                                        labStatusMessage = "Pilih Multimeter terlebih dahulu untuk mengukur ${tp.name}."
                                    }
                                }
                                .testTag("sim_tp_${tp.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = if (isSelected) SolderAmber else Color(0xFF0F172A).copy(alpha = 0.85f),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = tp.code.substringBefore(" "),
                                    fontFamily = TechMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.Black else ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Tool Bench Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pilih Alat Meja Servis",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RepairTool.entries.forEach { tool ->
                            val selected = selectedTool == tool
                            val icon = when (tool) {
                                RepairTool.MULTIMETER_DC, RepairTool.MULTIMETER_DIODE -> Icons.Default.ElectricBolt
                                RepairTool.IPA_CLEANER -> Icons.Default.CleaningServices
                                RepairTool.HOT_AIR_BLOWER -> Icons.Default.LocalFireDepartment
                                RepairTool.MICRO_SOLDER -> Icons.Default.Build
                                RepairTool.POWER_SUPPLY -> Icons.Default.Memory
                            }
                            Surface(
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedTool = tool }
                                    .testTag("sim_tool_${tool.name}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tool.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Repair Action Panel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (scenario.requiredCleanOrPrepTool != null && !isCleaned) {
                        Button(
                            onClick = {
                                if (!faultyTargetFound) {
                                    labStatusMessage = "Temukan komponen rusak dulu dengan ${scenario.requiredInspectTool.label}!"
                                } else if (selectedTool != scenario.requiredCleanOrPrepTool) {
                                    labStatusMessage = "Pilih ${scenario.requiredCleanOrPrepTool.label} untuk membersihkan korosi terlebih dahulu."
                                } else {
                                    isCleaned = true
                                    labStatusMessage = "Korosi dibersihkan dengan IPA 99%! Sekarang pilih ${scenario.requiredRepairTool.label} untuk mengganti komponen."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = SolderAmber,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sim_clean_button"),
                        ) {
                            Text("Bersihkan Korosi Komponen Target")
                        }
                    }

                    Button(
                        onClick = {
                            when {
                                !faultyTargetFound -> {
                                    labStatusMessage = "Belum menemukan komponen rusak! Ukur semua titik uji dengan ${scenario.requiredInspectTool.label}."
                                }
                                !isCleaned -> {
                                    labStatusMessage = "Bersihkan korosi area komponen dengan Cairan IPA terlebih dahulu!"
                                }
                                selectedTool != scenario.requiredRepairTool -> {
                                    labStatusMessage = "Alat salah! Gunakan ${scenario.requiredRepairTool.label} untuk memperbaiki komponen ini."
                                }
                                else -> {
                                    isRepaired = true
                                    labStatusMessage = "Komponen berhasil diganti! Pilih DC Power Supply Uji lalu tekan 'Uji Nyala & Selesaikan'."
                                }
                            }
                        },
                        enabled = !isRepaired,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sim_execute_repair_button"),
                    ) {
                        Text(
                            text = if (isRepaired) "Komponen Sudah Diperbaiki" else "Eksekusi Perbaikan Komponen",
                        )
                    }

                    AnimatedVisibility(visible = isRepaired) {
                        Button(
                            onClick = {
                                if (!isVerifiedBoot) {
                                    isVerifiedBoot = true
                                    labStatusMessage = "SUKSES! Perangkat normal kembali (${scenario.successMeterReading})."
                                    onCompleteSimulation(scenario.id, scenario.xpReward)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPass,
                                contentColor = Color.Black,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("sim_verify_boot_button"),
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isVerifiedBoot) "Kasus Selesai (+${scenario.xpReward} XP)" else "Uji Nyala & Selesaikan Kasus",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            inspectedPoint = null
                            faultyTargetFound = false
                            isCleaned = scenario.requiredCleanOrPrepTool == null
                            isRepaired = false
                            isVerifiedBoot = false
                            selectedTool = RepairTool.MULTIMETER_DIODE
                            labStatusMessage = "Simulasi direset. Silakan mulai pengukuran ulang."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sim_reset_button"),
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Meja Simulasi")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
