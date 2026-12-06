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
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PowerFlowStage
import com.example.ui.theme.CrimsonShort
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.SolderAmber
import com.example.ui.theme.TechMonoFontFamily
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AndroidPowerFlowSection(
    stages: List<PowerFlowStage>,
) {
    if (stages.isEmpty()) return
    var selectedIdx by remember { mutableIntStateOf(0) }
    var isAutoPlaying by remember { mutableStateOf(false) }
    val active = stages[selectedIdx.coerceIn(0, stages.lastIndex)]

    LaunchedEffect(isAutoPlaying, stages.size) {
        if (!isAutoPlaying) return@LaunchedEffect
        while (isAutoPlaying) {
            delay(2300L)
            if (selectedIdx < stages.lastIndex) {
                selectedIdx += 1
            } else {
                isAutoPlaying = false
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Alur Kerja Normal HP Android (Baterai -> Menyala ke Menu)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Telusuri urutan kerja normal dari tahap pemasangan baterai hingga ponsel menyala ke menu utama dan siap digunakan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Visual Interactive Block Diagram & Virtual Phone Boot Preview
        Surface(
            color = Color(0xFF071120),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElectricCyan.copy(alpha = 0.38f), RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SIMULASI NYALA NORMAL (TAHAP 1–${stages.size})",
                        fontFamily = TechMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = {
                                if (!isAutoPlaying && selectedIdx >= stages.lastIndex) {
                                    selectedIdx = 0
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
                                .testTag("power_flow_autoplay_button"),
                        ) {
                            Icon(
                                imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isAutoPlaying) "Jeda Simulasi" else "Putar Simulasi Nyala",
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAutoPlaying) "Jeda" else "Putar Alur",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IconButton(
                            onClick = {
                                isAutoPlaying = false
                                selectedIdx = 0
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("power_flow_reset_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Ulangi dari Pasang Baterai",
                                tint = ElectricCyan,
                            )
                        }
                    }
                }

                // Live Phone Screen + DC Power Supply Telemetry Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VirtualPhoneBootPreview(
                        screenState = active.phoneScreenState,
                        stepNumber = active.stepNumber,
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = Color(0xFF0D1D33),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Speed,
                                        contentDescription = null,
                                        tint = SolderAmber,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "DC POWER SUPPLY / ARUS",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF94A3B8),
                                    )
                                }
                                Text(
                                    text = active.currentDraw.ifBlank { active.voltageOutput },
                                    fontFamily = TechMonoFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (active.stepNumber == stages.size) EmeraldPass else SolderAmber,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Tegangan Jalur: ${active.voltageOutput}",
                                    fontFamily = TechMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFF0D1D33),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldPass.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldPass,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Indikator Normal:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPass,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = active.normalIndicator.ifBlank { active.workingFlow },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE2E8F0),
                                    )
                                }
                            }
                        }
                    }
                }

                // Connected Sequence Progress Chain
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                ) {
                    val count = stages.size.coerceAtLeast(1)
                    val w = size.width
                    val cy = size.height / 2f
                    val marginX = 22f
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
                            start = Offset(nodeXs[i] + 12f, cy),
                            end = Offset(nodeXs[i + 1] - 12f, cy),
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
                            topLeft = Offset(x - 11f, cy - 9f),
                            size = Size(22f, 18f),
                            cornerRadius = CornerRadius(5f, 5f),
                        )
                        drawRoundRect(
                            color = nodeColor,
                            topLeft = Offset(x - 11f, cy - 9f),
                            size = Size(22f, 18f),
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
                        val isPassed = idx < selectedIdx
                        Surface(
                            color = when {
                                isSelected -> SolderAmber
                                isPassed -> EmeraldPass.copy(alpha = 0.16f)
                                else -> Color(0xFF102038)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isSelected -> SolderAmber
                                    isPassed -> EmeraldPass.copy(alpha = 0.55f)
                                    else -> ElectricCyan.copy(alpha = 0.3f)
                                },
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    isAutoPlaying = false
                                    selectedIdx = idx
                                }
                                .testTag("power_flow_stage_${stage.stepNumber}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> Color.Black
                                                isPassed -> EmeraldPass.copy(alpha = 0.25f)
                                                else -> ElectricCyan.copy(alpha = 0.2f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${stage.stepNumber}",
                                        fontFamily = TechMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            isSelected -> SolderAmber
                                            isPassed -> EmeraldPass
                                            else -> ElectricCyan
                                        },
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
                        onClick = {
                            isAutoPlaying = false
                            if (selectedIdx > 0) selectedIdx -= 1
                        },
                        enabled = selectedIdx > 0,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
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
                        onClick = {
                            isAutoPlaying = false
                            if (selectedIdx < stages.lastIndex) selectedIdx += 1
                        },
                        enabled = selectedIdx < stages.lastIndex,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("power_flow_next_button"),
                    ) {
                        Text("Berikutnya")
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

@Composable
private fun VirtualPhoneBootPreview(
    screenState: String,
    stepNumber: Int,
) {
    val pulseTransition = rememberInfiniteTransition(label = "boot_pulse")
    val pulseProgress by pulseTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "boot_alpha",
    )

    // Mini Android Smartphone Chassis
    Box(
        modifier = Modifier
            .width(104.dp)
            .height(194.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0A1424))
            .border(2.dp, Color(0xFF334155), RoundedCornerShape(18.dp))
            .padding(6.dp)
            .testTag("virtual_phone_preview_$stepNumber"),
    ) {
        val screenBrush = when (screenState) {
            "HOME_READY" -> Brush.verticalGradient(
                listOf(Color(0xFF082F49), Color(0xFF0F172A))
            )
            "BOOT_ANIMATION", "BOOT_LOGO" -> Brush.verticalGradient(
                listOf(Color(0xFF050B16), Color(0xFF0B1628))
            )
            else -> Brush.verticalGradient(
                listOf(Color(0xFF030712), Color(0xFF060B15))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(182.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(screenBrush)
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Camera punch-hole notch
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B)),
            )

            when (screenState) {
                "OFF_BATTERY" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.BatteryChargingFull,
                            contentDescription = "Baterai terpasang",
                            tint = EmeraldPass,
                            modifier = Modifier.size(30.dp),
                        )
                        Text(
                            text = "BATERAI\n3.95V OK",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            color = EmeraldPass,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                "IC_CHARGER" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = "IC Charger aktif mengelola daya",
                            tint = SolderAmber.copy(alpha = pulseProgress),
                            modifier = Modifier.size(30.dp),
                        )
                        Text(
                            text = "IC CHARGER\nU_CHG AKTIF",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            color = SolderAmber,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                "OFF_STANDBY" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = "Standby VPH_PWR",
                            tint = ElectricCyan.copy(alpha = pulseProgress),
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "VPH_PWR\nSTANDBY",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            color = ElectricCyan,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                "POWER_TRIGGER" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Tombol Power ditekan",
                            tint = SolderAmber,
                            modifier = Modifier.size(30.dp),
                        )
                        Text(
                            text = "PWR_KEY\nDITEKAN",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            color = SolderAmber,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                "PMIC_RAILS_UP" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = "Tegangan PMIC Buck dan LDO aktif",
                            tint = ElectricCyan,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "PMIC ON\nBUCK/LDO",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            color = ElectricCyan,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                "BOOT_LOGO" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Android,
                            contentDescription = "Logo Boot Android",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = "LOGO BOOT",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                "BOOT_ANIMATION" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "ANDROID",
                            fontFamily = TechMonoFontFamily,
                            fontSize = 11.sp,
                            color = ElectricCyan.copy(alpha = 0.55f + 0.45f * pulseProgress),
                            fontWeight = FontWeight.Bold,
                        )
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = ElectricCyan,
                            trackColor = Color(0xFF1E293B),
                        )
                        Text(
                            text = "Loading OS...",
                            fontSize = 9.sp,
                            color = Color(0xFF94A3B8),
                        )
                    }
                }
                else -> {
                    // HOME_READY
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "17:20",
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = null,
                                    tint = EmeraldPass,
                                    modifier = Modifier.size(10.dp),
                                )
                                Icon(
                                    imageVector = Icons.Default.SignalCellularAlt,
                                    contentDescription = null,
                                    tint = EmeraldPass,
                                    modifier = Modifier.size(10.dp),
                                )
                            }
                        }

                        Surface(
                            color = EmeraldPass.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "SIAP PAKAI",
                                fontFamily = TechMonoFontFamily,
                                fontSize = 8.sp,
                                color = EmeraldPass,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }

                        // Mini 2x2 Launcher Icons
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniAppIcon(Icons.Default.Call, EmeraldPass)
                            MiniAppIcon(Icons.AutoMirrored.Filled.Message, ElectricCyan)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniAppIcon(Icons.Default.CameraAlt, SolderAmber)
                            MiniAppIcon(Icons.Default.Settings, Color(0xFFCBD5E1))
                        }
                    }
                }
            }

            // Bottom gesture pill
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (screenState == "HOME_READY") Color.White.copy(alpha = 0.75f) else Color(0xFF1E293B)),
            )
        }
    }
}

@Composable
private fun MiniAppIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(tint.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
    }
}
