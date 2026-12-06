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
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DetailedBlockSchematicsCatalog
import com.example.data.DetailedIcPinoutCatalog
import com.example.model.CircuitTopology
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
    val icPinouts = DetailedIcPinoutCatalog.findByBlockId(spec.blockId)
    var selectedChipDesignator by remember(spec.blockId) {
        mutableStateOf(icPinouts.firstOrNull()?.chipDesignator ?: "")
    }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    val cardW = 116.dp
    val gapW = 24.dp
    val sidePad = 16.dp
    val strideDp = cardW + gapW

    LaunchedEffect(activeComp.id, icPinouts) {
        val matchingChip = icPinouts.firstOrNull { chip ->
            activeComp.designator.contains(chip.chipDesignator, ignoreCase = true)
        }
        if (matchingChip != null) {
            selectedChipDesignator = matchingChip.chipDesignator
        }
    }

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
                val canvasHeightDp = 236.dp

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
                            val mainY = 66.dp.toPx()
                            val gndY = 208.dp.toPx()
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

                            // Main Power/Signal Horizontal Bus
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
                                        drawCircle(color = branchColor, radius = 5f, center = Offset(cx, mainY))
                                        drawLine(branchColor, Offset(cx, mainY), Offset(cx, 94.dp.toPx()), strokeWidth = 2.6f)
                                        drawLine(branchColor, Offset(cx, 180.dp.toPx()), Offset(cx, gndY), strokeWidth = 2.6f)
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
                                            end = Offset(cx, 98.dp.toPx()),
                                            strokeWidth = 2.4f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f),
                                        )
                                    }
                                }
                            }
                        }

                        // Start / End badges above first and last components
                        Surface(
                            color = EmeraldPass.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.offset(x = sidePad + 8.dp, y = 4.dp),
                        ) {
                            Text(
                                text = "AWALAN FUNGSI",
                                fontFamily = TechMonoFontFamily,
                                fontSize = 8.sp,
                                color = EmeraldPass,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }

                        Surface(
                            color = SolderAmber.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.offset(
                                x = sidePad + strideDp * (spec.components.lastIndex) + 10.dp,
                                y = 4.dp,
                            ),
                        ) {
                            Text(
                                text = "AKHIR FUNGSI",
                                fontFamily = TechMonoFontFamily,
                                fontSize = 8.sp,
                                color = SolderAmber,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }

                        // GND label on left end of bottom rail
                        Text(
                            text = "GND (⏚)",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 8.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.offset(x = 12.dp, y = 212.dp),
                        )

                        // Component Cards
                        spec.components.forEachIndexed { idx, comp ->
                            val isSelected = idx == selectedCompIndex
                            val xOffset = sidePad + strideDp * idx
                            val yOffset = when (comp.topology) {
                                CircuitTopology.IN_LINE -> 22.dp
                                CircuitTopology.SHUNT_TO_GND -> 94.dp
                                CircuitTopology.IC_AUXILIARY -> 98.dp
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

        // Interactive IC Pinout Diagram tailored to selected block
        IcPinoutDiagramCard(
            blockId = spec.blockId,
            pinouts = icPinouts,
            selectedChipDesignator = selectedChipDesignator,
            onSelectChipDesignator = { selectedChipDesignator = it },
        )

        // Full Ordered Component Sequence List (1..N)
        DetailedComponentSequenceListCard(
            components = spec.components,
            selectedCompIndex = selectedCompIndex,
            onSelectIndex = { selectedCompIndex = it },
        )
    }
}
