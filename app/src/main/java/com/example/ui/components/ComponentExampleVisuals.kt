package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.SchematicComponentSpec
import com.example.model.SchematicSymbolType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

@Composable
fun PhysicalComponentBox(
    symbolType: SchematicSymbolType,
    modifier: Modifier = Modifier,
) {
    val pcbBg = Color(0xFF0A322A)
    val traceColor = Color(0xFF14594B)
    val solderColor = Color(0xFFD1D5DB)
    val goldColor = Color(0xFFF59E0B)
    val bodyDark = Color(0xFF111827)

    Box(
        modifier = modifier
            .size(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(pcbBg)
            .border(1.dp, EmeraldPass.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Subtle PCB background traces
            drawLine(traceColor, Offset(0f, cy), Offset(w, cy), strokeWidth = 3f)
            drawLine(traceColor, Offset(w * 0.12f, h * 0.16f), Offset(w * 0.88f, h * 0.16f), strokeWidth = 1.6f)
            drawLine(traceColor, Offset(w * 0.12f, h * 0.84f), Offset(w * 0.88f, h * 0.84f), strokeWidth = 1.6f)

            when (symbolType) {
                SchematicSymbolType.RESISTOR -> {
                    // Solder pads
                    drawRoundRect(solderColor, Offset(w * 0.10f, h * 0.30f), Size(w * 0.18f, h * 0.40f), CornerRadius(3f, 3f))
                    drawRoundRect(solderColor, Offset(w * 0.72f, h * 0.30f), Size(w * 0.18f, h * 0.40f), CornerRadius(3f, 3f))
                    // Black resistor body
                    drawRoundRect(bodyDark, Offset(w * 0.23f, h * 0.28f), Size(w * 0.54f, h * 0.44f), CornerRadius(2f, 2f))
                }

                SchematicSymbolType.CAPACITOR -> {
                    // Solder pads
                    drawRoundRect(solderColor, Offset(w * 0.10f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(3f, 3f))
                    drawRoundRect(solderColor, Offset(w * 0.72f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(3f, 3f))
                    // Warm brown MLCC ceramic body
                    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.23f, h * 0.26f), Size(w * 0.54f, h * 0.48f), CornerRadius(3f, 3f))
                    drawRoundRect(Color(0xFFB47844), Offset(w * 0.27f, h * 0.30f), Size(w * 0.46f, h * 0.14f), CornerRadius(2f, 2f))
                }

                SchematicSymbolType.INDUCTOR -> {
                    // Bottom copper coil hint
                    drawRoundRect(Color(0xFFB45309), Offset(w * 0.18f, h * 0.68f), Size(w * 0.64f, h * 0.14f), CornerRadius(4f, 4f))
                    // Solder pads
                    drawRoundRect(solderColor, Offset(w * 0.08f, h * 0.32f), Size(w * 0.12f, h * 0.36f), CornerRadius(3f, 3f))
                    drawRoundRect(solderColor, Offset(w * 0.80f, h * 0.32f), Size(w * 0.12f, h * 0.36f), CornerRadius(3f, 3f))
                    // Gray square shielded power coil body
                    drawRoundRect(Color(0xFF475569), Offset(w * 0.16f, h * 0.18f), Size(w * 0.68f, h * 0.58f), CornerRadius(7f, 7f))
                    drawRoundRect(Color(0xFF64748B), Offset(w * 0.20f, h * 0.22f), Size(w * 0.60f, h * 0.48f), CornerRadius(5f, 5f), style = Stroke(width = 1.5f))
                }

                SchematicSymbolType.DIODE -> {
                    // Solder pads
                    drawRoundRect(solderColor, Offset(w * 0.08f, h * 0.32f), Size(w * 0.16f, h * 0.36f), CornerRadius(3f, 3f))
                    drawRoundRect(solderColor, Offset(w * 0.76f, h * 0.32f), Size(w * 0.16f, h * 0.36f), CornerRadius(3f, 3f))
                    // Black diode epoxy body
                    drawRoundRect(bodyDark, Offset(w * 0.18f, h * 0.26f), Size(w * 0.64f, h * 0.48f), CornerRadius(3f, 3f))
                    // White/silver cathode stripe (-)
                    drawRect(Color(0xFFF1F5F9), Offset(w * 0.68f, h * 0.27f), Size(w * 0.09f, h * 0.46f))
                }

                SchematicSymbolType.IC_CHIP -> {
                    val left = w * 0.20f
                    val top = h * 0.20f
                    val box = w * 0.60f
                    // QFN legs around package
                    listOf(0.28f, 0.43f, 0.57f, 0.72f).forEach { f ->
                        drawRect(solderColor, Offset(w * f - 2.5f, h * 0.10f), Size(5f, h * 0.12f))
                        drawRect(solderColor, Offset(w * f - 2.5f, h * 0.78f), Size(5f, h * 0.12f))
                        drawRect(solderColor, Offset(w * 0.10f, h * f - 2.5f), Size(w * 0.12f, 5f))
                        drawRect(solderColor, Offset(w * 0.78f, h * f - 2.5f), Size(w * 0.12f, 5f))
                    }
                    // Matte black IC body
                    drawRoundRect(bodyDark, Offset(left, top), Size(box, box), CornerRadius(4f, 4f))
                    drawRoundRect(Color(0xFF334155), Offset(left, top), Size(box, box), CornerRadius(4f, 4f), style = Stroke(width = 1.5f))
                    // Pin 1 marker dot
                    drawCircle(Color(0xFF94A3B8), radius = 3.5f, center = Offset(left + box * 0.22f, top + box * 0.22f))
                }

                SchematicSymbolType.TRANSISTOR -> {
                    // 3 SOT-23 gold/silver pads & pins
                    drawRoundRect(goldColor, Offset(w * 0.42f, h * 0.10f), Size(w * 0.16f, h * 0.18f), CornerRadius(2f, 2f))
                    drawRoundRect(goldColor, Offset(w * 0.22f, h * 0.72f), Size(w * 0.16f, h * 0.18f), CornerRadius(2f, 2f))
                    drawRoundRect(goldColor, Offset(w * 0.62f, h * 0.72f), Size(w * 0.16f, h * 0.18f), CornerRadius(2f, 2f))
                    // Tin leads
                    drawRect(solderColor, Offset(w * 0.45f, h * 0.18f), Size(w * 0.10f, h * 0.15f))
                    drawRect(solderColor, Offset(w * 0.25f, h * 0.67f), Size(w * 0.10f, h * 0.15f))
                    drawRect(solderColor, Offset(w * 0.65f, h * 0.67f), Size(w * 0.10f, h * 0.15f))
                    // SOT-23 black package
                    drawRoundRect(bodyDark, Offset(w * 0.16f, h * 0.31f), Size(w * 0.68f, h * 0.38f), CornerRadius(4f, 4f))
                }

                SchematicSymbolType.FUSE -> {
                    // Solder pads
                    drawRoundRect(solderColor, Offset(w * 0.10f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(3f, 3f))
                    drawRoundRect(solderColor, Offset(w * 0.72f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(3f, 3f))
                    // Bright white SMD fuse body
                    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.23f, h * 0.28f), Size(w * 0.54f, h * 0.44f), CornerRadius(3f, 3f))
                }

                SchematicSymbolType.CONNECTOR -> {
                    // Black FPC socket frame
                    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.08f, h * 0.22f), Size(w * 0.84f, h * 0.56f), CornerRadius(5f, 5f))
                    drawRoundRect(Color(0xFF0F172A), Offset(w * 0.16f, h * 0.30f), Size(w * 0.68f, h * 0.40f), CornerRadius(3f, 3f))
                    // 2 rows of gold pins
                    listOf(0.22f, 0.34f, 0.46f, 0.58f, 0.70f, 0.78f).forEach { fx ->
                        drawRect(goldColor, Offset(w * fx - 2f, h * 0.24f), Size(4f, h * 0.16f))
                        drawRect(goldColor, Offset(w * fx - 2f, h * 0.60f), Size(4f, h * 0.16f))
                    }
                }

                SchematicSymbolType.CRYSTAL -> {
                    // 4 corner solder pads
                    drawRoundRect(solderColor, Offset(w * 0.10f, h * 0.20f), Size(w * 0.18f, h * 0.18f), CornerRadius(2f, 2f))
                    drawRoundRect(solderColor, Offset(w * 0.72f, h * 0.20f), Size(w * 0.18f, h * 0.18f), CornerRadius(2f, 2f))
                    drawRoundRect(solderColor, Offset(w * 0.10f, h * 0.62f), Size(w * 0.18f, h * 0.18f), CornerRadius(2f, 2f))
                    drawRoundRect(solderColor, Offset(w * 0.72f, h * 0.62f), Size(w * 0.18f, h * 0.18f), CornerRadius(2f, 2f))
                    // Metallic silver crystal lid
                    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.16f, h * 0.23f), Size(w * 0.68f, h * 0.54f), CornerRadius(6f, 6f))
                    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.22f, h * 0.29f), Size(w * 0.56f, h * 0.42f), CornerRadius(4f, 4f), style = Stroke(width = 1.5f))
                }

                SchematicSymbolType.TEST_POINT -> {
                    // Copper trace coming into pad
                    drawLine(Color(0xFF22C55E), Offset(0f, cy), Offset(cx, cy), strokeWidth = 4f)
                    // Outer soldermask ring
                    drawCircle(Color(0xFF064E3B), radius = w * 0.30f, center = Offset(cx, cy))
                    // Bright gold test point pad
                    drawCircle(goldColor, radius = w * 0.24f, center = Offset(cx, cy))
                    drawCircle(Color(0xFFFDE68A), radius = w * 0.14f, center = Offset(cx - 2f, cy - 2f))
                }
            }
        }

        // Crisp SMD silkscreen markings overlay for recognizable real-world labels
        when (symbolType) {
            SchematicSymbolType.RESISTOR -> Text(
                text = "103",
                fontFamily = TechMonoFontFamily,
                fontSize = 8.sp,
                color = Color(0xFFE2E8F0),
                fontWeight = FontWeight.Bold,
            )
            SchematicSymbolType.INDUCTOR -> Text(
                text = "3R3",
                fontFamily = TechMonoFontFamily,
                fontSize = 9.sp,
                color = Color(0xFFE2E8F0),
                fontWeight = FontWeight.Bold,
            )
            SchematicSymbolType.FUSE -> Text(
                text = "P",
                fontFamily = TechMonoFontFamily,
                fontSize = 9.sp,
                color = Color(0xFF0F172A),
                fontWeight = FontWeight.Bold,
            )
            SchematicSymbolType.CRYSTAL -> Text(
                text = "19.2M",
                fontFamily = TechMonoFontFamily,
                fontSize = 7.sp,
                color = Color(0xFF1E293B),
                fontWeight = FontWeight.Bold,
            )
            SchematicSymbolType.TRANSISTOR -> Text(
                text = "702",
                fontFamily = TechMonoFontFamily,
                fontSize = 7.sp,
                color = Color(0xFFCBD5E1),
                fontWeight = FontWeight.Bold,
            )
            else -> Unit
        }
    }
}

private data class MacroPhotoSpec(
    val title: String,
    val subtitle: String,
    val drawableRes: Int,
    val callouts: List<String>,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PcbMacroPhotoGalleryCard(
    modifier: Modifier = Modifier,
) {
    val photos = remember {
        listOf(
            MacroPhotoSpec(
                title = "Foto PCB Asli: Komponen Pasif & Dioda",
                subtitle = "Kiri ke kanan: Resistor (103), Kapasitor MLCC cokelat, Koil Induktor (3R3), Sekring (putih), dan Dioda.",
                drawableRes = R.drawable.img_smd_passive_macro_1796548204059,
                callouts = listOf("R: Hitam 103", "C: Cokelat MLCC", "L: Koil 3R3", "F: Putih", "D: Strip Katoda"),
            ),
            MacroPhotoSpec(
                title = "Foto PCB Asli: IC, Transistor, Kristal, Soket & TP",
                subtitle = "Kiri: Soket FPC emas • Tengah: IC QFN + titik Pin 1 • Kanan: Transistor SOT-23 & Kristal • Bawah: Test Point (TP).",
                drawableRes = R.drawable.img_smd_active_macro_1796548206133,
                callouts = listOf("J: Soket FPC", "U: IC + Pin 1", "Q: 3 Kaki SOT-23", "Y: Kristal Logam", "TP: Pad Emas"),
            ),
        )
    }
    var zoomedPhoto by remember { mutableStateOf<MacroPhotoSpec?>(null) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldPass.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .testTag("pcb_macro_gallery_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "CONTOH FOTO ASLI KOMPONEN PCB HP",
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPass,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Bentuk Nyata Komponen SMD di Mesin Android",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Ketuk foto di bawah untuk memperbesar dan mencocokkan bentuk fisik komponen dengan simbol skema.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            photos.forEachIndexed { idx, item ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { zoomedPhoto = item }
                        .testTag("pcb_macro_photo_$idx"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f),
                        ) {
                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ZoomIn,
                                        contentDescription = "Perbesar foto",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Perbesar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                item.callouts.forEach { chip ->
                                    Surface(
                                        color = EmeraldPass.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = chip,
                                            fontFamily = TechMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldPass,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    zoomedPhoto?.let { selected ->
        Dialog(
            onDismissRequest = { zoomedPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
                            text = selected.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { zoomedPhoto = null },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup pratinjau foto",
                            )
                        }
                    }
                    Image(
                        painter = painterResource(id = selected.drawableRes),
                        contentDescription = selected.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    Text(
                        text = selected.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun SchematicComponentCard(
    component: SchematicComponentSpec,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(16.dp),
            )
            .testTag("schematic_comp_${component.codePrefix}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "KODE: ${component.codePrefix}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = component.exampleCode,
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = SolderAmber,
                )
            }

            Text(
                text = component.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Visual Pair: Contoh Gambar Fisik PCB + Simbol Skema berdampingan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldPass.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PhysicalComponentBox(symbolType = component.symbolType)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Contoh Fisik",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPass,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Tampak di PCB",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SchematicSymbolBox(symbolType = component.symbolType)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Simbol Skema",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Kode: ${component.codePrefix}",
                                fontFamily = TechMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Fisik PCB: ${component.pcbAppearance}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Fungsi & Cek: ${component.functionAndCheck}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
