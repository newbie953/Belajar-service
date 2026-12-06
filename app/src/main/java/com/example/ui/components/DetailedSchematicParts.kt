package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CircuitTopology
import com.example.model.DetailedBlockComponentNode
import com.example.model.SchematicPartKind
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

internal fun topologyAccent(topology: CircuitTopology): Color = when (topology) {
    CircuitTopology.IN_LINE -> SolderAmber
    CircuitTopology.SHUNT_TO_GND -> ElectricCyan
    CircuitTopology.IC_AUXILIARY -> EmeraldPass
}

@Composable
internal fun SchematicLegendPill(color: Color, text: String) {
    Surface(
        color = Color(0xFF0C182B),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
internal fun SchematicSymbolGlyph(
    partKind: SchematicPartKind,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val cx = w / 2f
        val stroke = 2.4f

        // Left & Right lead wires
        drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.08f, cy), Offset(w * 0.32f, cy), strokeWidth = stroke)
        drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.68f, cy), Offset(w * 0.92f, cy), strokeWidth = stroke)

        when (partKind) {
            SchematicPartKind.CAPACITOR -> {
                drawLine(tint, Offset(w * 0.43f, h * 0.16f), Offset(w * 0.43f, h * 0.84f), strokeWidth = 3f)
                drawLine(tint, Offset(w * 0.57f, h * 0.16f), Offset(w * 0.57f, h * 0.84f), strokeWidth = 3f)
            }

            SchematicPartKind.DIODE_TVS_ESD,
            SchematicPartKind.DIODE_SCHOTTKY,
            -> {
                val tri = Path().apply {
                    moveTo(w * 0.35f, h * 0.18f)
                    lineTo(w * 0.60f, cy)
                    lineTo(w * 0.35f, h * 0.82f)
                    close()
                }
                drawPath(tri, color = tint, style = Stroke(width = stroke))
                drawLine(tint, Offset(w * 0.61f, h * 0.18f), Offset(w * 0.61f, h * 0.82f), strokeWidth = 2.6f)
                if (partKind == SchematicPartKind.DIODE_TVS_ESD) {
                    drawLine(tint, Offset(w * 0.61f, h * 0.18f), Offset(w * 0.67f, h * 0.12f), strokeWidth = 2f)
                    drawLine(tint, Offset(w * 0.61f, h * 0.82f), Offset(w * 0.55f, h * 0.88f), strokeWidth = 2f)
                } else {
                    drawLine(tint, Offset(w * 0.61f, h * 0.18f), Offset(w * 0.68f, h * 0.18f), strokeWidth = 2f)
                    drawLine(tint, Offset(w * 0.61f, h * 0.82f), Offset(w * 0.54f, h * 0.82f), strokeWidth = 2f)
                }
            }

            SchematicPartKind.RESISTOR_SENSE -> {
                val zig = Path().apply {
                    moveTo(w * 0.32f, cy)
                    lineTo(w * 0.37f, h * 0.22f)
                    lineTo(w * 0.43f, h * 0.78f)
                    lineTo(w * 0.50f, h * 0.22f)
                    lineTo(w * 0.57f, h * 0.78f)
                    lineTo(w * 0.63f, h * 0.22f)
                    lineTo(w * 0.68f, cy)
                }
                drawPath(zig, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round))
            }

            SchematicPartKind.COIL_INDUCTOR -> {
                val loopW = w * 0.12f
                for (i in 0 until 3) {
                    drawArc(
                        color = tint,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.32f + i * loopW, h * 0.22f),
                        size = Size(loopW, h * 0.56f),
                        style = Stroke(width = stroke),
                    )
                }
            }

            SchematicPartKind.IC_CHIP -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.33f, h * 0.14f),
                    size = Size(w * 0.34f, h * 0.72f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = stroke),
                )
                drawCircle(color = tint, radius = 2.5f, center = Offset(w * 0.40f, h * 0.32f))
            }

            SchematicPartKind.FUSE_EMI -> {
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.32f, h * 0.22f),
                    size = Size(w * 0.36f, h * 0.56f),
                    style = Stroke(width = stroke),
                )
                drawLine(tint, Offset(w * 0.35f, cy), Offset(w * 0.65f, cy), strokeWidth = 2f)
            }

            SchematicPartKind.CRYSTAL_XTAL -> {
                drawLine(tint, Offset(w * 0.36f, h * 0.20f), Offset(w * 0.36f, h * 0.80f), strokeWidth = 2.5f)
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.42f, h * 0.16f),
                    size = Size(w * 0.16f, h * 0.68f),
                    style = Stroke(width = stroke),
                )
                drawLine(tint, Offset(w * 0.64f, h * 0.20f), Offset(w * 0.64f, h * 0.80f), strokeWidth = 2.5f)
            }

            SchematicPartKind.PORT_CONNECTOR -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.31f, h * 0.16f),
                    size = Size(w * 0.38f, h * 0.68f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = stroke),
                )
                for (k in 0..2) {
                    val py = h * (0.30f + k * 0.20f)
                    drawLine(tint, Offset(cx - w * 0.09f, py), Offset(cx + w * 0.09f, py), strokeWidth = 2f)
                }
            }
        }
    }
}

@Composable
internal fun DetailedComponentInspectorCard(
    index: Int,
    component: DetailedBlockComponentNode,
) {
    val accent = topologyAccent(component.topology)
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .testTag("detailed_component_inspector"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TITIK #$index • ${component.partKind.label.uppercase()} • ${component.topology.shortBadge}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${component.designator} — ${component.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = component.railLabel,
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "Posisi Rangkaian: ${component.topology.label}",
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "Fungsi di Jalur Ini: ${component.roleInPath}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                color = SolderAmber.copy(alpha = 0.09f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SolderAmber.copy(alpha = 0.30f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SolderAmber,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "VOLT SYARAT KERJA / NORMAL:",
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SolderAmber,
                        )
                        Text(
                            text = component.workingVoltage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Surface(
                color = EmeraldPass.copy(alpha = 0.09f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldPass.copy(alpha = 0.30f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = EmeraldPass,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "TITIK & CARA PENGETESAN:",
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPass,
                        )
                        Text(
                            text = component.measurementCheck,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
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
                        text = "Dampak Jika Rusak/Short: ${component.faultImpact}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DetailedComponentSequenceListCard(
    components: List<DetailedBlockComponentNode>,
    selectedCompIndex: Int,
    onSelectIndex: (Int) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .testTag("detailed_sequence_list_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Urutan Lengkap Jalur Komponen (${components.size} Titik)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ElectricCyan,
            )
            Text(
                text = "Ketuk titik mana saja di daftar berurutan ini untuk menyorot posisi komponen pada skema di atas:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            components.forEachIndexed { idx, comp ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }
                val isSelected = idx == selectedCompIndex
                val accent = topologyAccent(comp.topology)

                Surface(
                    color = if (isSelected) accent.copy(alpha = 0.14f) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    border = if (isSelected) BorderStroke(1.dp, accent.copy(alpha = 0.55f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectIndex(idx) }
                        .testTag("detailed_seq_row_${comp.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Surface(
                            color = if (isSelected) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "${idx + 1}",
                                fontFamily = TechMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${comp.designator} • ${comp.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = comp.topology.shortBadge,
                                    fontFamily = TechMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                )
                            }
                            Text(
                                text = "Jalur: ${comp.railLabel} — ${comp.roleInPath}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
