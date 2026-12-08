package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.model.SchematicSymbolType
import com.example.ui.components.PcbMacroPhotoGalleryCard
import com.example.ui.components.SchematicComponentCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.TechMonoFontFamily

private enum class DictionaryGroupFilter(val label: String) {
    ALL("Semua (10)"),
    PASSIVE("Pasif (R, C, L, F)"),
    ACTIVE("Aktif (D, U, Q)"),
    INTERFACE("Konektor & Uji (J, Y, TP)"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchematicDictionaryScreen(
    onBack: () -> Unit,
    onOpenMeasurement: () -> Unit,
    onOpenMultimeterModule: () -> Unit,
) {
    val allComponents = remember {
        CurriculumCatalog.findModule("mod_multimeter")?.schematicComponents.orEmpty()
    }
    var selectedGroup by remember { mutableStateOf(DictionaryGroupFilter.ALL) }

    val filteredComponents = remember(allComponents, selectedGroup) {
        when (selectedGroup) {
            DictionaryGroupFilter.ALL -> allComponents
            DictionaryGroupFilter.PASSIVE -> allComponents.filter {
                it.symbolType in setOf(
                    SchematicSymbolType.RESISTOR,
                    SchematicSymbolType.CAPACITOR,
                    SchematicSymbolType.INDUCTOR,
                    SchematicSymbolType.FUSE,
                )
            }
            DictionaryGroupFilter.ACTIVE -> allComponents.filter {
                it.symbolType in setOf(
                    SchematicSymbolType.DIODE,
                    SchematicSymbolType.IC_CHIP,
                    SchematicSymbolType.TRANSISTOR,
                )
            }
            DictionaryGroupFilter.INTERFACE -> allComponents.filter {
                it.symbolType in setOf(
                    SchematicSymbolType.CONNECTOR,
                    SchematicSymbolType.CRYSTAL,
                    SchematicSymbolType.TEST_POINT,
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kamus Komponen & Simbol Skema",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("schematic_dictionary_back_button"),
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
                // Pemula Intro Banner
                item {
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
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = EmeraldPass,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Surface(
                                    color = EmeraldPass.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "KATEGORI PEMULA • TAHAP 3 • KAMUS SIMBOL & PCB",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPass,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Text(
                                    text = "Mengenal Bentuk Fisik, Kode & Simbol Skema PCB",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Sebelum membaca jalur tegangan pada skema HP, kenali terlebih dahulu contoh gambar fisik komponen SMD di mesin, awalan kode hurufnya (R, C, L, D, U, Q, F, J, Y, TP), dan simbol skematiknya.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Real Studio Macro PCB Component Example Photos
                item {
                    PcbMacroPhotoGalleryCard()
                }

                // Category Filter Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Daftar Komponen & Simbol Skema",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(DictionaryGroupFilter.entries) { group ->
                                val selected = selectedGroup == group
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedGroup = group },
                                    label = { Text(group.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = ElectricCyan,
                                    ),
                                    modifier = Modifier.testTag("dict_filter_${group.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                // Component Cards with Physical Example Visual + Schematic Symbol
                items(filteredComponents, key = { it.codePrefix }) { comp ->
                    SchematicComponentCard(component = comp)
                }

                // Action CTAs
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenMeasurement,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("dict_open_measurement_button"),
                        ) {
                            Icon(imageVector = Icons.Default.Speed, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lanjut: Pengukuran & Resistansi Normal",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenMultimeterModule,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dict_open_module_button"),
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buka Modul Dasar Diagnosa & Multimeter")
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
