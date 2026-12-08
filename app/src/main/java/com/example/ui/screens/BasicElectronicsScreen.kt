package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasicElectronicsCatalog
import com.example.model.ComponentFunctionSpec
import com.example.model.ElectricalQuantitySpec
import com.example.model.SchematicSymbolType
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily
import java.util.Locale

private enum class ElectronicsSectionFilter(val label: String) {
    ALL("Semua Materi"),
    QUANTITIES("Arus, Tegangan & Resistansi"),
    COMPONENTS("Komponen & IC SMD"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BasicElectronicsScreen(
    onBack: () -> Unit,
    onOpenSimulator: () -> Unit,
    onOpenMeasurement: () -> Unit,
) {
    var activeFilter by remember { mutableStateOf(ElectronicsSectionFilter.ALL) }
    val quantities = BasicElectronicsCatalog.electricalQuantities
    val components = BasicElectronicsCatalog.componentFunctions

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Listrik & Komponen Dasar",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("basic_electronics_back_button"),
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
                // Header Summary + Section Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
                                    RoundedCornerShape(18.dp),
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ElectricBolt,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Fondasi Wajib Teknisi Handphone",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Pahami hubungan Arus, Tegangan, dan Resistansi serta fungsi kerja Kapasitor, Resistor, Dioda, dan Transistor di papan PCB sebelum mengganti komponen.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ElectronicsSectionFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = activeFilter == filter,
                                    onClick = { activeFilter = filter },
                                    label = { Text(filter.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    modifier = Modifier.testTag("electronics_filter_${filter.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                // Section 1: Besaran Listrik & Kalkulator Hukum Ohm
                if (activeFilter == ElectronicsSectionFilter.ALL || activeFilter == ElectronicsSectionFilter.QUANTITIES) {
                    item {
                        OhmsLawInteractiveCard()
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Materi 1: Arus, Tegangan & Resistansi",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Tiga besaran dasar yang selalu diukur teknisi dengan Multimeter dan DC Power Supply.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    items(quantities, key = { it.id }) { qty ->
                        ElectricalQuantityCard(spec = qty)
                    }
                }

                // Section 2: Fungsi Kapasitor, Resistor, Dioda & Transistor
                if (activeFilter == ElectronicsSectionFilter.ALL || activeFilter == ElectronicsSectionFilter.COMPONENTS) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Materi 2: Fungsi Komponen & IC SMD",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Mengenal bentuk fisik nyata dan fungsi Kapasitor, Resistor, Dioda, Transistor, IC, Induktor/Koil, Sekring, Kristal, serta Konektor di mesin HP.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    items(components, key = { it.id }) { comp ->
                        ComponentFunctionCard(spec = comp)
                    }
                }

                // CTA to Measurement Guide & Simulator
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenMeasurement,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("electronics_open_measurement_button"),
                        ) {
                            Icon(imageVector = Icons.Default.Speed, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cara Ukur & Nilai Resistansi Normal (Ω)",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenSimulator,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("electronics_open_simulator_button"),
                        ) {
                            Icon(imageVector = Icons.Default.Build, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Uji Pengukuran di Simulasi Lab",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OhmsLawInteractiveCard() {
    var voltage by remember { mutableFloatStateOf(4.0f) }
    var resistance by remember { mutableFloatStateOf(10f) }
    var activeNote by remember {
        mutableStateOf(BasicElectronicsCatalog.ohmsLawPresets.first().note)
    }

    val currentAmps = BasicElectronicsCatalog.calculateCurrentAmps(voltage, resistance)
    val currentMa = (currentAmps * 1000f).toInt()
    val statusColor = when {
        currentAmps >= 1.5f -> CrimsonShort
        currentAmps >= 0.6f -> SolderAmber
        else -> EmeraldPass
    }
    val statusLabel = when {
        currentAmps >= 1.5f -> "ARUS TINGGI / INDIKASI SHORT"
        currentAmps >= 0.6f -> "BEBAN TINGGI (BOOTING / CHARGING)"
        else -> "ARUS NORMAL / AMAN"
    }

    Surface(
        color = Color(0xFF071120),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ElectricCyan.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
            .testTag("ohms_law_interactive_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SIMULASI HUKUM OHM: I = V / R",
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                )
                Surface(
                    color = statusColor.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = statusLabel,
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // Live 3-Metric Telemetry Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricTile(
                    label = "TEGANGAN (V)",
                    value = String.format(Locale.US, "%.1f V", voltage),
                    color = ElectricCyan,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "RESISTANSI (R)",
                    value = String.format(Locale.US, "%.1f Ω", resistance),
                    color = SolderAmber,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "ARUS (I)",
                    value = String.format(Locale.US, "%.2f A", currentAmps),
                    subValue = "$currentMa mA",
                    color = statusColor,
                    modifier = Modifier.weight(1f),
                )
            }

            // Presets
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BasicElectronicsCatalog.ohmsLawPresets.forEach { preset ->
                    Surface(
                        onClick = {
                            voltage = preset.voltage
                            resistance = preset.resistance
                            activeNote = preset.note
                        },
                        color = Color(0xFF102038),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ohm_preset_${preset.id}"),
                    ) {
                        Text(
                            text = preset.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Sliders
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Atur Tegangan (V)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFE2E8F0),
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f V", voltage),
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                }
                Slider(
                    value = voltage,
                    onValueChange = {
                        voltage = it
                        activeNote = "Jika tegangan dinaikkan sementara hambatan tetap, arus ikut membesar."
                    },
                    valueRange = 0.5f..12.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyan,
                        activeTrackColor = ElectricCyan,
                    ),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Atur Hambatan / Resistansi (R)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFE2E8F0),
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f Ω", resistance),
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = SolderAmber,
                    )
                }
                Slider(
                    value = resistance,
                    onValueChange = {
                        resistance = it
                        activeNote = if (it <= 3.0f) {
                            "Resistansi mendekati 0Ω membuat arus melonjak drastis — inilah penyebab komponen panas saat short!"
                        } else {
                            "Semakin besar hambatan jalur, semakin kecil arus yang mengalir."
                        }
                    },
                    valueRange = 1f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = SolderAmber,
                        activeTrackColor = SolderAmber,
                    ),
                )
            }

            Text(
                text = activeNote,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    subValue: String? = null,
) {
    Surface(
        color = Color(0xFF0D1D33),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
            )
            Text(
                text = value,
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold,
            )
            if (subValue != null) {
                Text(
                    text = subValue,
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = color.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun ElectricalQuantityCard(
    spec: ElectricalQuantitySpec,
) {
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
            )
            .testTag("electrical_qty_${spec.id}"),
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
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "SIMBOL: ${spec.symbol}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "Satuan: ${spec.unit}",
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = SolderAmber,
                )
            }

            Text(
                text = spec.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = spec.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = SolderAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Analogi: ${spec.analogy}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Contoh Nilai di HP Android: ${spec.phoneExamples}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = EmeraldPass,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cara Ukur: ${spec.howToMeasure}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = CrimsonShort,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Gejala Kerusakan: ${spec.faultClue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun ComponentFunctionCard(
    spec: ComponentFunctionSpec,
) {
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
            )
            .testTag("component_func_${spec.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 120.dp, height = 90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.5.dp,
                            color = SolderAmber.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .testTag("component_real_image_${spec.id}"),
                ) {
                    Image(
                        painter = painterResource(id = realComponentPhotoRes(spec.symbolType)),
                        contentDescription = "Gambar nyata komponen ${spec.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "GAMBAR NYATA KOMPONEN",
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Satuan/Parameter: ${spec.unitOfValue}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = SolderAmber,
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Fungsi Utama:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = spec.mainFunction,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Text(
                text = "Bentuk di PCB HP: ${spec.variantsInPhone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = EmeraldPass,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cara Uji Multimeter: ${spec.howToTest}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = CrimsonShort,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kasus Kerusakan di HP: ${spec.commonPhoneFault}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@DrawableRes
private fun realComponentPhotoRes(symbolType: SchematicSymbolType): Int {
    return when (symbolType) {
        SchematicSymbolType.CAPACITOR -> R.drawable.smd_capacitor_clean_1796706849683
        SchematicSymbolType.RESISTOR -> R.drawable.smd_resistor_clean_1796706850308
        SchematicSymbolType.DIODE -> R.drawable.smd_diode_clean_1796706850180
        SchematicSymbolType.TRANSISTOR -> R.drawable.smd_transistor_clean_1796706850125
        SchematicSymbolType.IC_CHIP -> R.drawable.smd_ic_chip_1796727236758
        SchematicSymbolType.INDUCTOR -> R.drawable.smd_inductor_coil_1796727237060
        SchematicSymbolType.FUSE -> R.drawable.smd_fuse_part_1796727238572
        SchematicSymbolType.CRYSTAL -> R.drawable.smd_crystal_xtal_1796727238451
        SchematicSymbolType.CONNECTOR -> R.drawable.smd_fpc_connector_1796727239816
        SchematicSymbolType.TEST_POINT -> R.drawable.smd_fpc_connector_1796727239816
    }
}
