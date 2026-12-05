package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PowerFlowStage
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AndroidPowerFlowSection(
    stages: List<PowerFlowStage>,
) {
    if (stages.isEmpty()) return
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = stages[selectedIdx.coerceIn(0, stages.lastIndex)]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Alur Sistem Kerja & Suplai Tegangan Android",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Ketuk setiap blok tahap (1–${stages.size}) untuk menelusuri dari mana sumber tegangan berasal hingga sistem Android menyala.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Visual Interactive Block Diagram Canvas
        Surface(
            color = Color(0xFF071120),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElectricCyan.copy(alpha = 0.38f), RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "DIAGRAM BLOK SUPLAI DAYA -> BOOTING ANDROID",
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                )

                // Interactive Flow Nodes (2 rows of 3 nodes connected by power arrows)
                val topRow = stages.take(3)
                val bottomRow = stages.drop(3).take(3)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                ) {
                    val count = stages.size.coerceAtLeast(1)
                    val w = size.width
                    val cy = size.height / 2f
                    val marginX = 24f
                    val usableW = (w - marginX * 2f).coerceAtLeast(1f)
                    val nodeXs = if (count == 1) {
                        listOf(w / 2f)
                    } else {
                        List(count) { idx -> marginX + (usableW * idx / (count - 1)) }
                    }
                    for (i in 0 until nodeXs.lastIndex) {
                        val lit = selectedIdx > i
                        val color = if (lit) EmeraldPass else ElectricCyan.copy(alpha = 0.45f)
                        drawLine(
                            color = color,
                            start = Offset(nodeXs[i] + 13f, cy),
                            end = Offset(nodeXs[i + 1] - 13f, cy),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round,
                        )
                    }
                    nodeXs.forEachIndexed { idx, x ->
                        val isCurrent = selectedIdx == idx
                        val isPassed = selectedIdx > idx
                        val nodeColor = when {
                            isCurrent -> SolderAmber
                            isPassed -> EmeraldPass
                            else -> ElectricCyan
                        }
                        drawRoundRect(
                            color = nodeColor.copy(alpha = if (isCurrent) 0.35f else 0.14f),
                            topLeft = Offset(x - 12f, cy - 10f),
                            size = Size(24f, 20f),
                            cornerRadius = CornerRadius(5f, 5f),
                        )
                        drawRoundRect(
                            color = nodeColor,
                            topLeft = Offset(x - 12f, cy - 10f),
                            size = Size(24f, 20f),
                            cornerRadius = CornerRadius(5f, 5f),
                            style = Stroke(width = if (isCurrent) 3f else 2f),
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    stages.forEachIndexed { idx, stage ->
                        val isSelected = idx == selectedIdx
                        Surface(
                            color = if (isSelected) SolderAmber else Color(0xFF102038),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) SolderAmber else ElectricCyan.copy(alpha = 0.3f),
                            ),
                            modifier = Modifier
                                .clickable { selectedIdx = idx }
                                .testTag("power_flow_stage_${stage.stepNumber}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) Color.Black else ElectricCyan.copy(alpha = 0.2f)
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${stage.stepNumber}",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) SolderAmber else ElectricCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stage.shortTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.Black else Color(0xFFE2E8F0),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                if (topRow.isNotEmpty() && bottomRow.isNotEmpty()) {
                    Text(
                        text = "Urutan Aktif: ${topRow.joinToString(" -> ") { it.shortTitle }} -> ${bottomRow.joinToString(" -> ") { it.shortTitle }}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                    )
                }
            }
        }

        // Active Stage Detail Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    RoundedCornerShape(18.dp),
                ),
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
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "TAHAP ${active.stepNumber} / ${stages.size}",
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = SolderAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = active.voltageOutput,
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPass,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Text(
                    text = active.fullTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Asal Suplai Tegangan:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = active.voltageSource,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = SolderAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Komponen Terlibat: ${active.keyComponents}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = active.workingFlow,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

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
                            text = "Jika Tahap Ini Rusak: ${active.faultSymptom}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { if (selectedIdx > 0) selectedIdx -= 1 },
                        enabled = selectedIdx > 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("power_flow_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sebelumnya")
                    }
                    OutlinedButton(
                        onClick = { if (selectedIdx < stages.lastIndex) selectedIdx += 1 },
                        enabled = selectedIdx < stages.lastIndex,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("power_flow_next_button"),
                    ) {
                        Text("Tahap Berikutnya")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
