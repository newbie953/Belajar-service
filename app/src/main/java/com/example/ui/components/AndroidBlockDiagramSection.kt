package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.data.BlockDiagramCatalog
import com.example.data.DetailedBlockSchematicsCatalog
import com.example.model.BlockDiagramDomain
import com.example.model.BlockDiagramNodeSpec
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily
import kotlinx.coroutines.delay

private data class NodePosition(
    val xFrac: Float,
    val yFrac: Float,
)

private val diagramCoordinates: Map<String, NodePosition> = mapOf(
    "blk_usb" to NodePosition(0.18f, 0.10f),
    "blk_charger" to NodePosition(0.50f, 0.10f),
    "blk_battery" to NodePosition(0.82f, 0.10f),
    "blk_pwrkey" to NodePosition(0.20f, 0.30f),
    "blk_pmic" to NodePosition(0.58f, 0.30f),
    "blk_ram" to NodePosition(0.18f, 0.51f),
    "blk_cpu" to NodePosition(0.50f, 0.51f),
    "blk_ufs" to NodePosition(0.82f, 0.51f),
    "blk_display" to NodePosition(0.18f, 0.72f),
    "blk_touch" to NodePosition(0.50f, 0.72f),
    "blk_camera" to NodePosition(0.82f, 0.72f),
    "blk_audio" to NodePosition(0.18f, 0.91f),
    "blk_wifi_bt" to NodePosition(0.50f, 0.91f),
    "blk_rf" to NodePosition(0.82f, 0.91f),
)

private enum class BusKind {
    PRIMARY_POWER,
    PMIC_RAIL,
    DATA_CONTROL,
}

private data class DiagramEdge(
    val fromId: String,
    val toId: String,
    val kind: BusKind,
    val bidirectional: Boolean = false,
)

private val diagramEdges: List<DiagramEdge> = listOf(
    DiagramEdge("blk_usb", "blk_charger", BusKind.PRIMARY_POWER),
    DiagramEdge("blk_battery", "blk_charger", BusKind.PRIMARY_POWER, bidirectional = true),
    DiagramEdge("blk_charger", "blk_pmic", BusKind.PRIMARY_POWER),
    DiagramEdge("blk_pwrkey", "blk_pmic", BusKind.PMIC_RAIL),
    DiagramEdge("blk_pmic", "blk_cpu", BusKind.PMIC_RAIL, bidirectional = true),
    DiagramEdge("blk_pmic", "blk_ram", BusKind.PMIC_RAIL),
    DiagramEdge("blk_pmic", "blk_ufs", BusKind.PMIC_RAIL),
    DiagramEdge("blk_cpu", "blk_ram", BusKind.DATA_CONTROL, bidirectional = true),
    DiagramEdge("blk_cpu", "blk_ufs", BusKind.DATA_CONTROL, bidirectional = true),
    DiagramEdge("blk_cpu", "blk_display", BusKind.DATA_CONTROL),
    DiagramEdge("blk_cpu", "blk_touch", BusKind.DATA_CONTROL, bidirectional = true),
    DiagramEdge("blk_cpu", "blk_camera", BusKind.DATA_CONTROL, bidirectional = true),
    DiagramEdge("blk_cpu", "blk_audio", BusKind.DATA_CONTROL, bidirectional = true),
    DiagramEdge("blk_cpu", "blk_wifi_bt", BusKind.DATA_CONTROL, bidirectional = true),
    DiagramEdge("blk_cpu", "blk_rf", BusKind.DATA_CONTROL, bidirectional = true),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AndroidBlockDiagramSection(
    modifier: Modifier = Modifier,
    onOpenDetailedSchematic: ((String) -> Unit)? = null,
) {
    val nodes = BlockDiagramCatalog.nodes
    val steps = BlockDiagramCatalog.flowSteps
    var activeStepIdx by remember { mutableIntStateOf(0) }
    var selectedNodeId by remember { mutableStateOf("blk_charger") }
    var isAutoPlaying by remember { mutableStateOf(false) }

    val activeStep = steps[activeStepIdx.coerceIn(0, steps.lastIndex)]
    val selectedNode = BlockDiagramCatalog.findNode(selectedNodeId) ?: nodes.first()

    LaunchedEffect(isAutoPlaying, steps.size) {
        if (!isAutoPlaying) return@LaunchedEffect
        while (isAutoPlaying) {
            delay(2500L)
            if (activeStepIdx < steps.lastIndex) {
                activeStepIdx += 1
                selectedNodeId = steps[activeStepIdx].highlightedNodeIds.firstOrNull() ?: selectedNodeId
            } else {
                isAutoPlaying = false
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "block_diagram_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Main Visual Block Diagram Container
        Surface(
            color = Color(0xFF060E1C),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElectricCyan.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
                .testTag("block_diagram_visual_canvas"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GAMBAR BLOCK DIAGRAM HP ANDROID NORMAL",
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Ketuk blok komponen pada diagram untuk inspeksi detail jalur.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = {
                                if (!isAutoPlaying && activeStepIdx >= steps.lastIndex) {
                                    activeStepIdx = 0
                                }
                                isAutoPlaying = !isAutoPlaying
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAutoPlaying) SolderAmber else ElectricCyan,
                                contentColor = Color.Black,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("block_diagram_autoplay_button"),
                        ) {
                            Icon(
                                imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isAutoPlaying) "Jeda Alur Diagram" else "Putar Alur Diagram",
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAutoPlaying) "Jeda" else "Putar",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IconButton(
                            onClick = {
                                isAutoPlaying = false
                                activeStepIdx = 0
                                selectedNodeId = "blk_charger"
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("block_diagram_reset_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Alur Diagram",
                                tint = ElectricCyan,
                            )
                        }
                    }
                }

                // Bus Legend Pills
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LegendDotChip(color = SolderAmber, label = "Daya Primer (VBUS/VBAT/VPH_PWR)")
                    LegendDotChip(color = ElectricCyan, label = "PMIC Buck/LDO & Clock")
                    LegendDotChip(color = EmeraldPass, label = "Data MIPI/I2C/UFS & RF")
                }

                // Interactive Schematic Architecture Canvas + Clickable Nodes
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(480.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF040A15))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp)),
                ) {
                    val containerW = maxWidth
                    val containerH = maxHeight
                    val cardW = min(containerW * 0.28f, 130.dp)
                    val cardH = 54.dp

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val cardHalfW = cardW.toPx() / 2f

                        // Subtle schematic blueprint grid
                        val gridColor = Color(0xFF0F1D32)
                        val stepPx = 28f
                        var gx = 0f
                        while (gx < w) {
                            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                            gx += stepPx
                        }
                        var gy = 0f
                        while (gy < h) {
                            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                            gy += stepPx
                        }

                        // VPH_PWR Outer Primary Distribution Bus Trunk (Charger -> PMIC, Display, Audio, RF)
                        val chargerPt = Offset(w * 0.50f, h * 0.10f)
                        val vphBusY = h * 0.205f
                        val leftTrunkX = w * 0.02f
                        val rightTrunkX = w * 0.98f
                        val vphLit = activeStep.highlightedNodeIds.contains("blk_charger") &&
                            activeStep.highlightedNodeIds.size > 2
                        val vphColor = if (vphLit) SolderAmber.copy(alpha = pulseAlpha) else SolderAmber.copy(alpha = 0.45f)
                        val vphWidth = if (vphLit) 4.2f else 2.5f

                        // Charger down to VPH_PWR bus
                        drawLine(vphColor, Offset(chargerPt.x, chargerPt.y + 24f), Offset(chargerPt.x, vphBusY), strokeWidth = vphWidth)
                        // Horizontal primary bus bar
                        drawLine(vphColor, Offset(leftTrunkX, vphBusY), Offset(rightTrunkX, vphBusY), strokeWidth = vphWidth)
                        // Left trunk down to Display & Audio PA
                        val dispPt = Offset(w * 0.18f, h * 0.72f)
                        val audioPt = Offset(w * 0.18f, h * 0.91f)
                        drawLine(vphColor, Offset(leftTrunkX, vphBusY), Offset(leftTrunkX, audioPt.y), strokeWidth = vphWidth)
                        drawArrowLine(vphColor, Offset(leftTrunkX, dispPt.y), Offset(dispPt.x - cardHalfW, dispPt.y), vphWidth)
                        drawArrowLine(vphColor, Offset(leftTrunkX, audioPt.y), Offset(audioPt.x - cardHalfW, audioPt.y), vphWidth)
                        // Right trunk down to RF PA
                        val rfPt = Offset(w * 0.82f, h * 0.91f)
                        drawLine(vphColor, Offset(rightTrunkX, vphBusY), Offset(rightTrunkX, rfPt.y), strokeWidth = vphWidth)
                        drawArrowLine(vphColor, Offset(rightTrunkX, rfPt.y), Offset(rfPt.x + cardHalfW, rfPt.y), vphWidth)

                        // Node-to-Node Connections
                        diagramEdges.forEach { edge ->
                            val p1 = diagramCoordinates[edge.fromId] ?: return@forEach
                            val p2 = diagramCoordinates[edge.toId] ?: return@forEach
                            val start = Offset(w * p1.xFrac, h * p1.yFrac)
                            val end = Offset(w * p2.xFrac, h * p2.yFrac)

                            val isHighlighted =
                                (edge.fromId in activeStep.highlightedNodeIds && edge.toId in activeStep.highlightedNodeIds) ||
                                    edge.fromId == selectedNodeId || edge.toId == selectedNodeId

                            val baseColor = when (edge.kind) {
                                BusKind.PRIMARY_POWER -> SolderAmber
                                BusKind.PMIC_RAIL -> ElectricCyan
                                BusKind.DATA_CONTROL -> EmeraldPass
                            }
                            val lineColor = if (isHighlighted) baseColor.copy(alpha = pulseAlpha) else baseColor.copy(alpha = 0.35f)
                            val lineWidth = if (isHighlighted) 4.0f else 2.2f
                            val dashEffect = if (edge.kind == BusKind.DATA_CONTROL && !isHighlighted) {
                                PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            } else {
                                null
                            }

                            drawArrowLine(
                                color = lineColor,
                                start = start,
                                end = end,
                                strokeWidth = lineWidth,
                                pathEffect = dashEffect,
                                bidirectional = edge.bidirectional,
                            )
                        }
                    }

                    // Crisp Bus Tag Overlay for VPH_PWR
                    Surface(
                        color = Color(0xFF1F160A),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, SolderAmber.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .offset(x = containerW * 0.30f - 44.dp, y = containerH * 0.205f - 10.dp),
                    ) {
                        Text(
                            text = "VPH_PWR / VSYS",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 8.sp,
                            color = SolderAmber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }

                    // Render Clickable Hardware Blocks
                    nodes.forEach { node ->
                        val pos = diagramCoordinates[node.id] ?: return@forEach
                        val isSelected = node.id == selectedNodeId
                        val isStepActive = node.id in activeStep.highlightedNodeIds
                        val accent = domainColor(node.domain)

                        val boxX = (containerW * pos.xFrac) - (cardW / 2)
                        val boxY = (containerH * pos.yFrac) - (cardH / 2)

                        Surface(
                            color = when {
                                isSelected -> Color(0xFF10243E)
                                isStepActive -> Color(0xFF0C1D33)
                                else -> Color(0xFF091324)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else if (isStepActive) 1.4.dp else 1.dp,
                                color = when {
                                    isSelected -> ElectricCyan
                                    isStepActive -> accent.copy(alpha = 0.85f)
                                    else -> Color(0xFF23354F)
                                },
                            ),
                            modifier = Modifier
                                .offset(x = boxX, y = boxY)
                                .size(width = cardW, height = cardH)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    isAutoPlaying = false
                                    selectedNodeId = node.id
                                }
                                .testTag("diagram_node_${node.id}"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = node.shortTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected || isStepActive) Color.White else Color(0xFFCBD5E1),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = node.subtitle,
                                    fontFamily = TechMonoFontFamily,
                                    fontSize = 8.sp,
                                    lineHeight = 10.sp,
                                    color = accent,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Active Flow Step Indicator + Prev/Next Buttons
                Surface(
                    color = Color(0xFF0B182C),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = activeStep.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                        )
                        Text(
                            text = activeStep.pathSummary,
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = SolderAmber,
                        )
                        Text(
                            text = activeStep.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0),
                        )
                    }
                }

                // Step Chips (1..7)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    steps.forEachIndexed { idx, step ->
                        val active = idx == activeStepIdx
                        Surface(
                            color = if (active) ElectricCyan else Color(0xFF0E1D34),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (active) ElectricCyan else Color(0xFF284266),
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    isAutoPlaying = false
                                    activeStepIdx = idx
                                    selectedNodeId = step.highlightedNodeIds.firstOrNull() ?: selectedNodeId
                                }
                                .testTag("diagram_step_chip_${step.stepNumber}"),
                        ) {
                            Text(
                                text = "Alur ${step.stepNumber}",
                                fontFamily = TechMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.Black else Color(0xFFCBD5E1),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            isAutoPlaying = false
                            if (activeStepIdx > 0) {
                                activeStepIdx -= 1
                                selectedNodeId = steps[activeStepIdx].highlightedNodeIds.firstOrNull() ?: selectedNodeId
                            }
                        },
                        enabled = activeStepIdx > 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("diagram_prev_step_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sebelumnya", maxLines = 1)
                    }
                    Button(
                        onClick = {
                            isAutoPlaying = false
                            if (activeStepIdx < steps.lastIndex) {
                                activeStepIdx += 1
                                selectedNodeId = steps[activeStepIdx].highlightedNodeIds.firstOrNull() ?: selectedNodeId
                            }
                        },
                        enabled = activeStepIdx < steps.lastIndex,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("diagram_next_step_button"),
                    ) {
                        Text("Berikutnya", maxLines = 1)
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

        // Selected Block Node Inspector Card
        BlockDetailExplanationCard(
            node = selectedNode,
            badgePrefix = "INSPEKSI BLOK",
            onOpenDetailedSchematic = onOpenDetailedSchematic,
            modifier = Modifier.testTag("diagram_selected_inspector"),
        )
    }
}

private fun domainColor(domain: BlockDiagramDomain): Color = when (domain) {
    BlockDiagramDomain.POWER_INPUT -> SolderAmber
    BlockDiagramDomain.POWER_MANAGEMENT -> ElectricCyan
    BlockDiagramDomain.CORE_COMPUTING -> EmeraldPass
    BlockDiagramDomain.PERIPHERALS_RF -> Color(0xFFA78BFA)
}

@Composable
private fun LegendDotChip(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0C182B))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = Color(0xFFCBD5E1),
        )
    }
}

@Composable
fun BlockDetailExplanationCard(
    node: BlockDiagramNodeSpec,
    modifier: Modifier = Modifier,
    badgePrefix: String = "PENJELASAN BLOK",
    onOpenDetailedSchematic: ((String) -> Unit)? = null,
) {
    val accent = domainColor(node.domain)
    val detailedSpec = DetailedBlockSchematicsCatalog.findByBlockId(node.id)
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$badgePrefix: ${node.domain.label.uppercase()}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${node.shortTitle} (${node.subtitle})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = SolderAmber,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Masuk: ${node.voltageIn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = "Keluar: ${node.voltageOrSignalOut}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan,
                    )
                    Text(
                        text = "Terhubung Ke: ${node.connectedBlocks}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Volt Syarat Kerja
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
                            text = "VOLT SYARAT KERJA:",
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SolderAmber,
                        )
                        Text(
                            text = node.workingVoltageReq,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Titik Poin Pengetesan (Test Point)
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
                            text = "TITIK POIN PENGETESAN (TEST POINT):",
                            fontFamily = TechMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPass,
                        )
                        Text(
                            text = node.testPointsGuide,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Text(
                text = "Fungsi Normal: ${node.normalRole}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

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
                        text = "Ciri Bermasalah: ${node.faultClue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (detailedSpec != null && onOpenDetailedSchematic != null) {
                OutlinedButton(
                    onClick = { onOpenDetailedSchematic(detailedSpec.blockId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("open_detailed_schematic_${node.id}"),
                ) {
                    Text("Bedah Jalur Komponen Detail (${detailedSpec.components.size} Titik)")
                }
            }
        }
    }
}

private fun DrawScope.drawArrowLine(
    color: Color,
    start: Offset,
    end: Offset,
    strokeWidth: Float,
    pathEffect: PathEffect? = null,
    bidirectional: Boolean = false,
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
        pathEffect = pathEffect,
    )
    // Mid-point directional arrowhead so node cards never cover it
    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val px = -uy
    val py = ux
    val arrowSize = 7f

    val forwardTip = Offset(mid.x + ux * arrowSize, mid.y + uy * arrowSize)
    val forwardPath = Path().apply {
        moveTo(forwardTip.x, forwardTip.y)
        lineTo(mid.x - ux * (arrowSize * 0.6f) + px * (arrowSize * 0.6f), mid.y - uy * (arrowSize * 0.6f) + py * (arrowSize * 0.6f))
        lineTo(mid.x - ux * (arrowSize * 0.6f) - px * (arrowSize * 0.6f), mid.y - uy * (arrowSize * 0.6f) - py * (arrowSize * 0.6f))
        close()
    }
    drawPath(forwardPath, color = color)

    if (bidirectional) {
        val quarter = Offset((start.x + mid.x) / 2f, (start.y + mid.y) / 2f)
        val backTip = Offset(quarter.x - ux * arrowSize, quarter.y - uy * arrowSize)
        val backPath = Path().apply {
            moveTo(backTip.x, backTip.y)
            lineTo(quarter.x + ux * (arrowSize * 0.6f) + px * (arrowSize * 0.6f), quarter.y + uy * (arrowSize * 0.6f) + py * (arrowSize * 0.6f))
            lineTo(quarter.x + ux * (arrowSize * 0.6f) - px * (arrowSize * 0.6f), quarter.y + uy * (arrowSize * 0.6f) - py * (arrowSize * 0.6f))
            close()
        }
        drawPath(backPath, color = color)
    }
}
