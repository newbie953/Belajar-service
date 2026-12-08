package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily

private enum class SchematicFocusElement(
    val chipLabel: String,
    val title: String,
    val detail: String,
    val accent: Color,
) {
    JUNCTION_VS_CROSS(
        chipLabel = "1. Titik Dot vs Silang",
        title = "Junction Dot (●) vs Garis Bersilangan Tanpa Dot (┼)",
        detail = "Lihat titik kuning ● di atas C102: jalur VBUS_5V bercabang ke C102 karena ada titik dot. Sebaliknya, garis biru I2C_SDA memotong jalur VBUS_5V TANPA titik dot — artinya kedua jalur terpisah sama sekali, bukan short!",
        accent = SolderAmber,
    ),
    DESIGNATOR_VALUE(
        chipLabel = "2. Kode & Nilai Part",
        title = "Kode Alamat PCB (F101, C102, L101) vs Nilai Asli",
        detail = "Tulisan C102 adalah alamat komponen di papan PCB, sedangkan '10uF 6.3V 0402' adalah spesifikasi komponennya. F101 & L101 terpasang SERI di jalur utama, sedangkan C102 terpasang PARALEL ke simbol Ground (⏚).",
        accent = ElectricCyan,
    ),
    PIN1_AND_ARROW(
        chipLabel = "3. Pin 1 IC & Panah",
        title = "Tanda Pin 1 (A1 Dot) & Panah Pindah Halaman",
        detail = "Titik di pojok kiri atas kotak U100 menandai Pin 1 (A1) sebagai acuan arah pasang IC. Di sisi kanan L101, tanda panah 'VPH_PWR [Hal.12]' berarti jalur ini berlanjut ke halaman 12 dengan nama net VPH_PWR.",
        accent = EmeraldPass,
    ),
    DNP_EMPTY_PAD(
        chipLabel = "4. Tanda DNP / NC",
        title = "Komponen DNP (Do Not Populate) / NC",
        detail = "Kotak putus-putus C108 bertuliskan DNP artinya pad tembaga di PCB memang sengaja dikosongkan dari pabrik untuk varian HP tertentu — jangan dijumper atau dikira komponen hilang!",
        accent = CrimsonShort,
    ),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SchematicSnippetCanvasCard(
    modifier: Modifier = Modifier,
) {
    var activeFocus by remember { mutableStateOf(SchematicFocusElement.JUNCTION_VS_CROSS) }

    Surface(
        color = Color(0xFF060E1C),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.48f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("schematic_reading_canvas_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "SIMULASI BACA CUPLIKAN SKEMATIK RESMI",
                fontFamily = TechMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Ketuk bagian elemen skema di bawah untuk melihat arti simbol, titik sambungan, dan cara membacanya.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8),
            )

            // Interactive Blueprint Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF040914))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val busY = h * 0.34f
                    val gndY = h * 0.84f

                    // Subtle blueprint grid
                    val gridColor = Color(0xFF0E1B30)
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

                    // Main Horizontal VBUS_5V Wire -> Fuse -> U100 -> L101 -> Off-page VPH_PWR
                    val busColor = SolderAmber
                    drawLine(busColor, Offset(w * 0.05f, busY), Offset(w * 0.16f, busY), strokeWidth = 3f)
                    // Fuse F101 box
                    val fuseColor = if (activeFocus == SchematicFocusElement.DESIGNATOR_VALUE) ElectricCyan else busColor
                    drawRoundRect(
                        color = fuseColor,
                        topLeft = Offset(w * 0.16f, busY - 11.dp.toPx()),
                        size = Size(w * 0.11f, 22.dp.toPx()),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 2.4f),
                    )
                    drawLine(fuseColor, Offset(w * 0.16f, busY), Offset(w * 0.27f, busY), strokeWidth = 2f)

                    // Wire from F101 into U100
                    drawLine(busColor, Offset(w * 0.27f, busY), Offset(w * 0.56f, busY), strokeWidth = 3f)

                    // Vertical branch with Junction Dot to C102 -> GND
                    val dotX = w * 0.34f
                    val dotHighlight = activeFocus == SchematicFocusElement.JUNCTION_VS_CROSS
                    drawCircle(
                        color = if (dotHighlight) SolderAmber else SolderAmber.copy(alpha = 0.85f),
                        radius = if (dotHighlight) 6.5.dp.toPx() else 4.5.dp.toPx(),
                        center = Offset(dotX, busY),
                    )
                    if (dotHighlight) {
                        drawCircle(
                            color = SolderAmber.copy(alpha = 0.35f),
                            radius = 12.dp.toPx(),
                            center = Offset(dotX, busY),
                            style = Stroke(width = 2f),
                        )
                    }
                    val capColor = if (activeFocus == SchematicFocusElement.DESIGNATOR_VALUE) ElectricCyan else Color(0xFF94A3B8)
                    drawLine(capColor, Offset(dotX, busY), Offset(dotX, h * 0.52f), strokeWidth = 2.4f)
                    // Capacitor plates
                    drawLine(capColor, Offset(dotX - 11.dp.toPx(), h * 0.52f), Offset(dotX + 11.dp.toPx(), h * 0.52f), strokeWidth = 3f)
                    drawLine(capColor, Offset(dotX - 11.dp.toPx(), h * 0.59f), Offset(dotX + 11.dp.toPx(), h * 0.59f), strokeWidth = 3f)
                    drawLine(capColor, Offset(dotX, h * 0.59f), Offset(dotX, gndY), strokeWidth = 2.4f)
                    // Ground symbol under C102
                    drawLine(Color(0xFF94A3B8), Offset(dotX - 10.dp.toPx(), gndY), Offset(dotX + 10.dp.toPx(), gndY), strokeWidth = 2.4f)
                    drawLine(Color(0xFF94A3B8), Offset(dotX - 6.dp.toPx(), gndY + 4.dp.toPx()), Offset(dotX + 6.dp.toPx(), gndY + 4.dp.toPx()), strokeWidth = 2f)
                    drawLine(Color(0xFF94A3B8), Offset(dotX - 2.dp.toPx(), gndY + 8.dp.toPx()), Offset(dotX + 2.dp.toPx(), gndY + 8.dp.toPx()), strokeWidth = 2f)

                    // Crossing Wire (I2C_SDA) WITHOUT Junction Dot!
                    val crossX = w * 0.45f
                    drawLine(
                        color = ElectricCyan,
                        start = Offset(crossX, h * 0.14f),
                        end = Offset(crossX, h * 0.72f),
                        strokeWidth = 2.4f,
                    )
                    drawLine(
                        color = ElectricCyan,
                        start = Offset(crossX, h * 0.72f),
                        end = Offset(w * 0.56f, h * 0.72f),
                        strokeWidth = 2.4f,
                    )
                    if (dotHighlight) {
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.45f),
                            radius = 12.dp.toPx(),
                            center = Offset(crossX, busY),
                            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)),
                        )
                    }

                    // Dotted DNP Pad C108 (Do Not Populate)
                    val dnpX = w * 0.22f
                    val dnpColor = if (activeFocus == SchematicFocusElement.DNP_EMPTY_PAD) CrimsonShort else Color(0xFF64748B)
                    drawLine(
                        color = dnpColor,
                        start = Offset(dnpX, h * 0.55f),
                        end = Offset(dnpX, h * 0.84f),
                        strokeWidth = 1.8f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f),
                    )
                    drawRoundRect(
                        color = dnpColor,
                        topLeft = Offset(dnpX - 15.dp.toPx(), h * 0.62f),
                        size = Size(30.dp.toPx(), 18.dp.toPx()),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)),
                    )

                    // IC Body U100
                    val icLeft = w * 0.56f
                    val icTop = h * 0.22f
                    val icW = w * 0.17f
                    val icH = h * 0.58f
                    val icColor = if (activeFocus == SchematicFocusElement.PIN1_AND_ARROW) EmeraldPass else Color(0xFF38BDF8)
                    drawRoundRect(
                        color = Color(0xFF0D1D36),
                        topLeft = Offset(icLeft, icTop),
                        size = Size(icW, icH),
                        cornerRadius = CornerRadius(10f, 10f),
                    )
                    drawRoundRect(
                        color = icColor,
                        topLeft = Offset(icLeft, icTop),
                        size = Size(icW, icH),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2.6f),
                    )
                    // Pin-1 Dot inside U100 top-left
                    drawCircle(
                        color = if (activeFocus == SchematicFocusElement.PIN1_AND_ARROW) EmeraldPass else SolderAmber,
                        radius = 4.5.dp.toPx(),
                        center = Offset(icLeft + 10.dp.toPx(), icTop + 10.dp.toPx()),
                    )

                    // Output SW -> Inductor L101 -> Off-page Arrow VPH_PWR
                    val outY = h * 0.46f
                    drawLine(SolderAmber, Offset(icLeft + icW, outY), Offset(w * 0.78f, outY), strokeWidth = 3f)
                    // Coil arcs for L101
                    val coilColor = if (activeFocus == SchematicFocusElement.DESIGNATOR_VALUE) ElectricCyan else SolderAmber
                    val arcW = (w * 0.09f) / 3f
                    for (i in 0 until 3) {
                        drawArc(
                            color = coilColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(w * 0.78f + i * arcW, outY - 7.dp.toPx()),
                            size = Size(arcW, 14.dp.toPx()),
                            style = Stroke(width = 2.6f, cap = StrokeCap.Round),
                        )
                    }
                    // Arrow to Off-Page VPH_PWR
                    val arrowColor = if (activeFocus == SchematicFocusElement.PIN1_AND_ARROW) EmeraldPass else SolderAmber
                    drawLine(arrowColor, Offset(w * 0.87f, outY), Offset(w * 0.94f, outY), strokeWidth = 3f)
                    val arrowHead = Path().apply {
                        moveTo(w * 0.96f, outY)
                        lineTo(w * 0.92f, outY - 5.dp.toPx())
                        lineTo(w * 0.92f, outY + 5.dp.toPx())
                        close()
                    }
                    drawPath(arrowHead, color = arrowColor)
                }

                // Crisp schematic text annotations overlaid accurately
                Text(
                    text = "VBUS_5V_IN",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 9.sp,
                    color = SolderAmber,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 10.dp, y = 52.dp),
                )
                Text(
                    text = "F101 2A",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 8.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 56.dp, y = 44.dp),
                )
                Text(
                    text = "DOT (●)",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 8.sp,
                    color = SolderAmber,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 98.dp, y = 50.dp),
                )
                Text(
                    text = "I2C_SDA (Silang)",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 8.sp,
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 122.dp, y = 12.dp),
                )
                Text(
                    text = "C102\n10uF 6.3V",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    color = Color(0xFFCBD5E1),
                    modifier = Modifier.offset(x = 122.dp, y = 112.dp),
                )
                Text(
                    text = "C108 (DNP)",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 8.sp,
                    color = if (activeFocus == SchematicFocusElement.DNP_EMPTY_PAD) CrimsonShort else Color(0xFF94A3B8),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 46.dp, y = 160.dp),
                )
                Text(
                    text = "A1\nU100\nCHG",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 198.dp, y = 70.dp),
                )
                Text(
                    text = "L101 1uH",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 8.sp,
                    color = Color(0xFFCBD5E1),
                    modifier = Modifier.offset(x = 250.dp, y = 74.dp),
                )
                Text(
                    text = "VPH_PWR\n[Hal.12]",
                    fontFamily = TechMonoFontFamily,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    color = EmeraldPass,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 290.dp, y = 112.dp),
                )
            }

            // Interactive Element Selector Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SchematicFocusElement.entries.forEach { element ->
                    val selected = activeFocus == element
                    FilterChip(
                        selected = selected,
                        onClick = { activeFocus = element },
                        label = { Text(element.chipLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = element.accent.copy(alpha = 0.2f),
                            selectedLabelColor = element.accent,
                        ),
                        modifier = Modifier.testTag("schematic_focus_${element.name.lowercase()}"),
                    )
                }
            }

            // Active Element Explanation Box
            Surface(
                color = activeFocus.accent.copy(alpha = 0.11f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, activeFocus.accent.copy(alpha = 0.48f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("schematic_focus_detail_box"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = activeFocus.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = activeFocus.accent,
                    )
                    Text(
                        text = activeFocus.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0),
                    )
                }
            }
        }
    }
}
