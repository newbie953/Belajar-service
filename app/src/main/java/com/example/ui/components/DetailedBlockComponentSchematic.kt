package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DetailedBlockSchematicsCatalog
import com.example.model.CircuitTopology
import com.example.model.DetailedBlockComponentNode
import com.example.model.SchematicPartKind
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailedBlockComponentSchematic(
    selectedBlockId: String,
    onSelectBlockId: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val schematics = DetailedBlockSchematicsCatalog.schematics
    val spec = DetailedBlockSchematicsCatalog.findByBlockId(selectedBlockId) ?: schematics.first()
    var selectedCompIndex by remember(spec.blockId) { mutableIntStateOf(0) }
    val activeComp = spec.components[selectedCompIndex.coerceIn(0, spec.components.lastIndex)]
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    val cardW = 116.dp
    val gapW = 24.dp
    val sidePad = 16.dp
    val strideDp = cardW + gapW

    LaunchedEffect(spec.blockId, selectedCompIndex) {
        val targetPx = with(density) {
            ((strideDp * selectedCompIndex) - 60.dp).coerceAtLeast(0.dp).roundToPx()
        }
        scrollState.animateScrollTo(targetPx)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Block Selector Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            schematics.forEach { item ->
                FilterChip(
                    selected = item.blockId == spec.blockId,
                    onClick = { onSelectBlockId(item.blockId) },
                    label = { Text("${item.shortTabLabel} (${item.components.size})") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("detailed_schematic_tab_${item.blockId}"),
                )
            }
        }

        // Main Schematic Canvas Card
        Surface(
            color = Color(0xFF060E1C),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SolderAmber.copy(alpha = 0.48f), RoundedCornerShape(18.dp))
                .testTag("detailed_schematic_canvas_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "SKEMA JALUR KOMPONEN DETAIL (${spec.components.size} TITIK)",
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = SolderAmber,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = spec.routeSummary,
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                )
                Text(
                    text = "${spec.overviewNote} Geser jalur ke kanan atau ketuk komponen untuk cek detail pin & cara ukur.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                )

                // Legend for Serial vs Parallel-to-GND vs Auxiliary
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SchematicLegendPill(color = SolderAmber, text = "Seri di Jalur Utama (In-Line)")
                    SchematicLegendPill(color = ElectricCyan, text = "Paralel ke Ground (Shunt ⏚)")
                    SchematicLegendPill(color = EmeraldPass, text = "Pendukung IC (Boot/XTAL)")
                }

                // Horizontal Scrollable Schematic Strip
                val totalWidthDp = sidePad * 2 + strideDp * spec.components.size - gapW
                val canvasHeightDp = 226.dp

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF040914))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
                        .horizontalScroll(scrollState),
                ) {
                    Box(
                        modifier = Modifier
                            .width(totalWidthDp)
                            .height(canvasHeightDp),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val mainY = 60.dp.toPx()
                            val gndY = 200.dp.toPx()
                            val sidePx = sidePad.toPx()
                            val cardWPx = cardW.toPx()
                            val stridePx = strideDp.toPx()

                            // Blueprint grid
                            val gridColor = Color(0xFF0F1D32)
                            var gx = 0f
                            while (gx < w) {
                                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                                gx += 26f
                            }
                            var gy = 0f
                            while (gy < h) {
                                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                                gy += 26f
                            }

                            // Main Power/Signal Horizontal Bus from first slot center to last slot center
                            val firstCenterX = sidePx + cardWPx / 2f
                            val lastCenterX = sidePx + stridePx * (spec.components.size - 1) + cardWPx / 2f
                            drawLine(
                                color = SolderAmber.copy(alpha = 0.78f),
                                start = Offset(firstCenterX, mainY),
                                end = Offset(lastCenterX, mainY),
                                strokeWidth = 3.5f,
                                cap = StrokeCap.Round,
                            )

                            // Directional arrowheads in gaps along main rail
                            for (i in 0 until spec.components.lastIndex) {
                                val gapMidX = sidePx + i * stridePx + cardWPx + gapW.toPx() / 2f
                                val arrow = Path().apply {
                                    moveTo(gapMidX + 6f, mainY)
                                    lineTo(gapMidX - 5f, mainY - 5f)
                                    lineTo(gapMidX - 5f, mainY + 5f)
                                    close()
                                }
                                drawPath(arrow, color = SolderAmber)
                            }

                            // Common Ground Bus at bottom
                            drawLine(
                                color = Color(0xFF475569),
                                start = Offset(sidePx, gndY),
                                end = Offset(w - sidePx, gndY),
                                strokeWidth = 2.5f,
                                cap = StrokeCap.Round,
                            )

                            // Taps for Shunt-to-GND & IC Auxiliary parts
                            spec.components.forEachIndexed { idx, comp ->
                                val cx = sidePx + idx * stridePx + cardWPx / 2f
                                val isSelected = idx == selectedCompIndex
                                when (comp.topology) {
                                    CircuitTopology.IN_LINE -> Unit
                                    CircuitTopology.SHUNT_TO_GND -> {
                                        val branchColor = if (isSelected) ElectricCyan else ElectricCyan.copy(alpha = 0.65f)
                                        // Junction dot on main rail
                                        drawCircle(color = branchColor, radius = 5f, center = Offset(cx, mainY))
                                        // Vertical drop from main rail to shunt card top (86.dp) and bottom (172.dp) to GND
                                        drawLine(branchColor, Offset(cx, mainY), Offset(cx, 86.dp.toPx()), strokeWidth = 2.6f)
                                        drawLine(branchColor, Offset(cx, 172.dp.toPx()), Offset(cx, gndY), strokeWidth = 2.6f)
                                        // GND 3-bar symbol below gndY
                                        val symTop = gndY + 4.dp.toPx()
                                        drawLine(Color(0xFF94A3B8), Offset(cx - 10f, symTop), Offset(cx + 10f, symTop), strokeWidth = 2f)
                                        drawLine(Color(0xFF94A3B8), Offset(cx - 6f, symTop + 4.dp.toPx()), Offset(cx + 6f, symTop + 4.dp.toPx()), strokeWidth = 2f)
                                        drawLine(Color(0xFF94A3B8), Offset(cx - 2.5f, symTop + 8.dp.toPx()), Offset(cx + 2.5f, symTop + 8.dp.toPx()), strokeWidth = 2f)
                                    }

                                    CircuitTopology.IC_AUXILIARY -> {
                                        val auxColor = if (isSelected) EmeraldPass else EmeraldPass.copy(alpha = 0.65f)
                                        drawCircle(color = auxColor, radius = 4.5f, center = Offset(cx, mainY))
                                        drawLine(
                                            color = auxColor,
                                            start = Offset(cx, mainY),
                                            end = Offset(cx, 92.dp.toPx()),
                                            strokeWidth = 2.4f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f),
                                        )
                                    }
                                }
                            }
                        }

                        // GND label on left end of bottom rail
                        Text(
                            text = "GND (⏚)",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 8.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .offset(x = 12.dp, y = 204.dp),
                        )

                        // Component Cards
                        spec.components.forEachIndexed { idx, comp ->
                            val isSelected = idx == selectedCompIndex
                            val xOffset = sidePad + strideDp * idx
                            val yOffset = when (comp.topology) {
                                CircuitTopology.IN_LINE -> 16.dp
                                CircuitTopology.SHUNT_TO_GND -> 86.dp
                                CircuitTopology.IC_AUXILIARY -> 92.dp
                            }
                            val cardHeight = 86.dp
                            val accent = topologyAccent(comp.topology)

                            Surface(
                                color = if (isSelected) Color(0xFF102542) else Color(0xFF0A1527),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) accent else Color(0xFF284060),
                                ),
                                modifier = Modifier
                                    .offset(x = xOffset, y = yOffset)
                                    .size(width = cardW, height = cardHeight)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedCompIndex = idx }
                                    .testTag("detailed_comp_node_${comp.id}"),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 6.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${comp.designator}",
                                            fontFamily = TechMonoFontFamily,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }

                                    SchematicSymbolGlyph(
                                        partKind = comp.partKind,
                                        tint = if (isSelected) Color.White else accent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(26.dp),
                                    )

                                    Text(
                                        text = comp.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Step-by-step trace controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = {
                            if (selectedCompIndex > 0) selectedCompIndex -= 1
                        },
                        enabled = selectedCompIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detailed_comp_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mundur", maxLines = 1)
                    }
                    Text(
                        text = "${selectedCompIndex + 1} / ${spec.components.size}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Button(
                        onClick = {
                            if (selectedCompIndex < spec.components.lastIndex) selectedCompIndex += 1
                        },
                        enabled = selectedCompIndex < spec.components.lastIndex,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detailed_comp_next_button"),
                    ) {
                        Text("Lanjut", maxLines = 1)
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

        // Selected Component Inspector Card
        DetailedComponentInspectorCard(
            index = selectedCompIndex + 1,
            component = activeComp,
        )
    }
}

private fun topologyAccent(topology: CircuitTopology): Color = when (topology) {
    CircuitTopology.IN_LINE -> SolderAmber
    CircuitTopology.SHUNT_TO_GND -> ElectricCyan
    CircuitTopology.IC_AUXILIARY -> EmeraldPass
}

@Composable
private fun SchematicLegendPill(color: Color, text: String) {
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
private fun SchematicSymbolGlyph(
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
private fun DetailedComponentInspectorCard(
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
