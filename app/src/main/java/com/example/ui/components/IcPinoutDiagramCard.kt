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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DetailedIcPinoutSpec
import com.example.model.IcPinRole
import com.example.model.IcPinSide
import com.example.model.IcPinSpec
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IcPinoutDiagramCard(
    blockId: String,
    pinouts: List<DetailedIcPinoutSpec>,
    selectedChipDesignator: String,
    onSelectChipDesignator: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (pinouts.isEmpty()) return

    val activeChip = pinouts.firstOrNull { it.chipDesignator == selectedChipDesignator } ?: pinouts.first()
    var selectedPinCode by remember(blockId, activeChip.chipDesignator) {
        mutableStateOf(activeChip.pins.first().pinCode)
    }
    val selectedPin = activeChip.pins.firstOrNull { it.pinCode == selectedPinCode } ?: activeChip.pins.first()

    val leftPins = activeChip.pins.filter { it.side == IcPinSide.LEFT }
    val rightPins = activeChip.pins.filter { it.side == IcPinSide.RIGHT }
    val rowCount = maxOf(leftPins.size, rightPins.size).coerceAtLeast(1)

    val rowHeightDp = 48.dp
    val verticalPadDp = 12.dp
    val diagramHeightDp = verticalPadDp * 2 + rowHeightDp * rowCount

    Surface(
        color = Color(0xFF060E1C),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .testTag("ic_pinout_diagram_card"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GAMBAR ALUR PERKAKI IC • ${activeChip.chipDesignator}",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = activeChip.chipTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }

            Text(
                text = "${activeChip.summaryNote} Ketuk setiap kaki/pin IC di kiri atau kanan untuk cek jalur & nilai ukurnya.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8),
            )

            // Chip Selector if block has multiple major ICs (e.g. U_CHG / U_OVP, U_BL / U_BIAS, U_WTR / U_PA)
            if (pinouts.size > 1) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pinouts.forEach { chip ->
                        FilterChip(
                            selected = chip.chipDesignator == activeChip.chipDesignator,
                            onClick = { onSelectChipDesignator(chip.chipDesignator) },
                            label = { Text("IC ${chip.chipDesignator} (${chip.pins.size} Pin)") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ic_pinout_chip_tab_${chip.chipDesignator}"),
                        )
                    }
                }
            }

            // Role color legend
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IcPinRole.entries.forEach { role ->
                    SchematicLegendPill(color = pinRoleColor(role), text = role.label)
                }
            }

            // IC Package + Pin Trace Canvas & Interactive Pins
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(diagramHeightDp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF040914))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val vPadPx = verticalPadDp.toPx()
                    val rowHPx = rowHeightDp.toPx()

                    // Subtle PCB grid
                    val gridColor = Color(0xFF0F1D32)
                    var gx = 0f
                    while (gx < w) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                        gx += 24f
                    }
                    var gy = 0f
                    while (gy < h) {
                        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                        gy += 24f
                    }

                    // Central IC Package Rectangle
                    val chipLeft = w * 0.37f
                    val chipRight = w * 0.63f
                    val chipTop = 10.dp.toPx()
                    val chipBottom = h - 10.dp.toPx()
                    val chipWidth = chipRight - chipLeft
                    val chipHeight = chipBottom - chipTop

                    drawRoundRect(
                        color = Color(0xFF0D1B2E),
                        topLeft = Offset(chipLeft, chipTop),
                        size = Size(chipWidth, chipHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                    drawRoundRect(
                        color = ElectricCyan.copy(alpha = 0.72f),
                        topLeft = Offset(chipLeft, chipTop),
                        size = Size(chipWidth, chipHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        style = Stroke(width = 2.2.dp.toPx()),
                    )

                    // Pin-1 Orientation Dot (top-left of IC body)
                    drawCircle(
                        color = SolderAmber,
                        radius = 4.dp.toPx(),
                        center = Offset(chipLeft + 10.dp.toPx(), chipTop + 10.dp.toPx()),
                    )

                    // Pin Wire Traces & Pads
                    val leftPillEnd = w * 0.315f
                    val rightPillStart = w * 0.685f

                    for (r in 0 until rowCount) {
                        val cy = vPadPx + rowHPx * r + rowHPx / 2f

                        leftPins.getOrNull(r)?.let { pin ->
                            val selected = pin.pinCode == selectedPin.pinCode
                            val c = pinRoleColor(pin.role)
                            val lineC = if (selected) c else c.copy(alpha = 0.65f)
                            val strokeW = if (selected) 3.6.dp.toPx() else 2.2.dp.toPx()

                            drawLine(
                                color = lineC,
                                start = Offset(leftPillEnd, cy),
                                end = Offset(chipLeft, cy),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round,
                            )
                            // IC solder pad
                            drawCircle(color = lineC, radius = 4.2.dp.toPx(), center = Offset(chipLeft, cy))
                            // Arrow pointing into IC (except GND)
                            if (pin.role != IcPinRole.GROUND) {
                                val midX = (leftPillEnd + chipLeft) / 2f
                                val arrow = Path().apply {
                                    moveTo(midX + 4.dp.toPx(), cy)
                                    lineTo(midX - 3.dp.toPx(), cy - 3.5.dp.toPx())
                                    lineTo(midX - 3.dp.toPx(), cy + 3.5.dp.toPx())
                                    close()
                                }
                                drawPath(arrow, color = lineC)
                            }
                        }

                        rightPins.getOrNull(r)?.let { pin ->
                            val selected = pin.pinCode == selectedPin.pinCode
                            val c = pinRoleColor(pin.role)
                            val lineC = if (selected) c else c.copy(alpha = 0.65f)
                            val strokeW = if (selected) 3.6.dp.toPx() else 2.2.dp.toPx()

                            drawLine(
                                color = lineC,
                                start = Offset(chipRight, cy),
                                end = Offset(rightPillStart, cy),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round,
                            )
                            drawCircle(color = lineC, radius = 4.2.dp.toPx(), center = Offset(chipRight, cy))
                            val midX = (chipRight + rightPillStart) / 2f
                            val arrow = Path().apply {
                                moveTo(midX + 4.dp.toPx(), cy)
                                lineTo(midX - 3.dp.toPx(), cy - 3.5.dp.toPx())
                                lineTo(midX - 3.dp.toPx(), cy + 3.5.dp.toPx())
                                close()
                            }
                            drawPath(arrow, color = lineC)
                        }
                    }
                }

                // Foreground Pin Rows aligned pixel-by-pixel with Canvas traces
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = verticalPadDp),
                ) {
                    for (r in 0 until rowCount) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeightDp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val lPin = leftPins.getOrNull(r)
                            if (lPin != null) {
                                IcPinPill(
                                    pin = lPin,
                                    isSelected = lPin.pinCode == selectedPin.pinCode,
                                    onClick = { selectedPinCode = lPin.pinCode },
                                    modifier = Modifier.weight(0.31f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(0.31f))
                            }

                            Spacer(modifier = Modifier.weight(0.38f))

                            val rPin = rightPins.getOrNull(r)
                            if (rPin != null) {
                                IcPinPill(
                                    pin = rPin,
                                    isSelected = rPin.pinCode == selectedPin.pinCode,
                                    onClick = { selectedPinCode = rPin.pinCode },
                                    modifier = Modifier.weight(0.31f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(0.31f))
                            }
                        }
                    }
                }

                // Center Chip Designator Label inside IC package
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = activeChip.chipDesignator,
                        fontFamily = TechMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "${activeChip.pins.size} KAKI",
                        fontFamily = TechMonoFontFamily,
                        fontSize = 8.sp,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Selected Pin Detail Panel
            SelectedIcPinDetailBox(pin = selectedPin)
        }
    }
}

private fun pinRoleColor(role: IcPinRole): Color = when (role) {
    IcPinRole.POWER_IN -> SolderAmber
    IcPinRole.CONTROL_CLK -> ElectricCyan
    IcPinRole.SIGNAL_OUT -> EmeraldPass
    IcPinRole.GROUND -> Color(0xFF94A3B8)
}

@Composable
private fun IcPinPill(
    pin: IcPinSpec,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = pinRoleColor(pin.role)
    Surface(
        color = if (isSelected) accent.copy(alpha = 0.24f) else Color(0xFF0A1629),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) accent else accent.copy(alpha = 0.45f),
        ),
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(8.dp))
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("ic_pin_pill_${pin.pinCode}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = pin.pinCode,
                fontFamily = TechMonoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else accent,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 10.sp,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SelectedIcPinDetailBox(pin: IcPinSpec) {
    val accent = pinRoleColor(pin.role)
    Surface(
        color = Color(0xFF0B182C),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.50f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ic_pin_detail_inspector"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "KAKI IC: ${pin.pinCode}",
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = pin.role.label,
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = "Terhubung Ke: ${pin.connectedTo}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                fontWeight = FontWeight.Medium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.GpsFixed,
                    contentDescription = null,
                    tint = EmeraldPass,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Nilai Ukur Normal: ${pin.normalReading}",
                    fontFamily = TechMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPass,
                )
            }
            Text(
                text = "Fungsi Kaki: ${pin.functionNote}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
            )
        }
    }
}
