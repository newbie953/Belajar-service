package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.SchematicSymbolType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SolderAmber

@Composable
fun SchematicSymbolBox(
    symbolType: SchematicSymbolType,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF071120))
            .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(8.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h / 2f
            val cx = w / 2f
            val stroke = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val lineColor = ElectricCyan
            val accentColor = SolderAmber

            when (symbolType) {
                SchematicSymbolType.RESISTOR -> {
                    val path = Path().apply {
                        moveTo(w * 0.05f, cy)
                        lineTo(w * 0.22f, cy)
                        lineTo(w * 0.29f, h * 0.28f)
                        lineTo(w * 0.39f, h * 0.72f)
                        lineTo(w * 0.50f, h * 0.28f)
                        lineTo(w * 0.61f, h * 0.72f)
                        lineTo(w * 0.71f, h * 0.28f)
                        lineTo(w * 0.78f, cy)
                        lineTo(w * 0.95f, cy)
                    }
                    drawPath(path, color = lineColor, style = stroke)
                }

                SchematicSymbolType.CAPACITOR -> {
                    drawLine(lineColor, Offset(w * 0.06f, cy), Offset(w * 0.41f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    drawLine(lineColor, Offset(w * 0.59f, cy), Offset(w * 0.94f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    drawLine(accentColor, Offset(w * 0.41f, h * 0.22f), Offset(w * 0.41f, h * 0.78f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(accentColor, Offset(w * 0.59f, h * 0.22f), Offset(w * 0.59f, h * 0.78f), strokeWidth = 4f, cap = StrokeCap.Round)
                }

                SchematicSymbolType.INDUCTOR -> {
                    drawLine(lineColor, Offset(w * 0.05f, cy), Offset(w * 0.16f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    val loopCount = 4
                    val startX = w * 0.16f
                    val loopW = (w * 0.68f) / loopCount
                    for (i in 0 until loopCount) {
                        drawArc(
                            color = lineColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(startX + i * loopW, cy - loopW * 0.65f),
                            size = Size(loopW, loopW * 1.3f),
                            style = stroke,
                        )
                    }
                    drawLine(lineColor, Offset(w * 0.84f, cy), Offset(w * 0.95f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                }

                SchematicSymbolType.DIODE -> {
                    drawLine(lineColor, Offset(w * 0.06f, cy), Offset(w * 0.34f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    val tri = Path().apply {
                        moveTo(w * 0.34f, h * 0.24f)
                        lineTo(w * 0.34f, h * 0.76f)
                        lineTo(w * 0.66f, cy)
                        close()
                    }
                    drawPath(tri, color = lineColor, style = stroke)
                    drawLine(accentColor, Offset(w * 0.68f, h * 0.24f), Offset(w * 0.68f, h * 0.76f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(lineColor, Offset(w * 0.68f, cy), Offset(w * 0.94f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                }

                SchematicSymbolType.IC_CHIP -> {
                    val left = w * 0.24f
                    val top = h * 0.24f
                    val boxW = w * 0.52f
                    val boxH = h * 0.52f
                    drawRoundRect(
                        color = lineColor,
                        topLeft = Offset(left, top),
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = stroke,
                    )
                    // Pin 1 indicator dot
                    drawCircle(
                        color = accentColor,
                        radius = 3.5f,
                        center = Offset(left + boxW * 0.22f, top + boxH * 0.25f),
                    )
                    val fractions = listOf(0.25f, 0.50f, 0.75f)
                    fractions.forEach { f ->
                        val px = left + boxW * f
                        val py = top + boxH * f
                        drawLine(lineColor, Offset(px, h * 0.08f), Offset(px, top), strokeWidth = 2.6f)
                        drawLine(lineColor, Offset(px, top + boxH), Offset(px, h * 0.92f), strokeWidth = 2.6f)
                        drawLine(lineColor, Offset(w * 0.08f, py), Offset(left, py), strokeWidth = 2.6f)
                        drawLine(lineColor, Offset(left + boxW, py), Offset(w * 0.92f, py), strokeWidth = 2.6f)
                    }
                }

                SchematicSymbolType.TRANSISTOR -> {
                    drawCircle(
                        color = lineColor.copy(alpha = 0.7f),
                        radius = w * 0.34f,
                        center = Offset(cx + w * 0.04f, cy),
                        style = Stroke(width = 2.4f),
                    )
                    // Base / Gate
                    drawLine(lineColor, Offset(w * 0.06f, cy), Offset(w * 0.40f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    drawLine(accentColor, Offset(w * 0.40f, h * 0.28f), Offset(w * 0.40f, h * 0.72f), strokeWidth = 4f, cap = StrokeCap.Round)
                    // Collector / Drain
                    drawLine(lineColor, Offset(w * 0.40f, h * 0.38f), Offset(w * 0.72f, h * 0.16f), strokeWidth = 3f, cap = StrokeCap.Round)
                    // Emitter / Source
                    drawLine(lineColor, Offset(w * 0.40f, h * 0.62f), Offset(w * 0.72f, h * 0.84f), strokeWidth = 3f, cap = StrokeCap.Round)
                }

                SchematicSymbolType.FUSE -> {
                    drawRoundRect(
                        color = lineColor.copy(alpha = 0.5f),
                        topLeft = Offset(w * 0.22f, h * 0.28f),
                        size = Size(w * 0.56f, h * 0.44f),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 2.2f),
                    )
                    val path = Path().apply {
                        moveTo(w * 0.05f, cy)
                        lineTo(w * 0.28f, cy)
                        cubicTo(
                            w * 0.38f, h * 0.28f,
                            w * 0.62f, h * 0.72f,
                            w * 0.72f, cy,
                        )
                        lineTo(w * 0.95f, cy)
                    }
                    drawPath(path, color = accentColor, style = stroke)
                }

                SchematicSymbolType.CONNECTOR -> {
                    drawRoundRect(
                        color = lineColor,
                        topLeft = Offset(w * 0.16f, h * 0.20f),
                        size = Size(w * 0.68f, h * 0.60f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = stroke,
                    )
                    val cols = listOf(0.32f, 0.50f, 0.68f)
                    val rows = listOf(0.38f, 0.62f)
                    rows.forEach { ry ->
                        cols.forEach { rx ->
                            drawCircle(
                                color = accentColor,
                                radius = 3.5f,
                                center = Offset(w * rx, h * ry),
                            )
                        }
                    }
                }

                SchematicSymbolType.CRYSTAL -> {
                    drawLine(lineColor, Offset(w * 0.06f, cy), Offset(w * 0.28f, cy), strokeWidth = 3.2f)
                    drawLine(lineColor, Offset(w * 0.72f, cy), Offset(w * 0.94f, cy), strokeWidth = 3.2f)
                    drawLine(lineColor, Offset(w * 0.28f, h * 0.24f), Offset(w * 0.28f, h * 0.76f), strokeWidth = 3.2f)
                    drawLine(lineColor, Offset(w * 0.72f, h * 0.24f), Offset(w * 0.72f, h * 0.76f), strokeWidth = 3.2f)
                    drawRect(
                        color = accentColor,
                        topLeft = Offset(w * 0.38f, h * 0.22f),
                        size = Size(w * 0.24f, h * 0.56f),
                        style = stroke,
                    )
                }

                SchematicSymbolType.TEST_POINT -> {
                    drawLine(lineColor, Offset(w * 0.08f, cy), Offset(w * 0.42f, cy), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    drawCircle(
                        color = accentColor,
                        radius = w * 0.20f,
                        center = Offset(w * 0.62f, cy),
                        style = stroke,
                    )
                    drawCircle(
                        color = lineColor,
                        radius = w * 0.08f,
                        center = Offset(w * 0.62f, cy),
                    )
                }
            }
        }
    }
}
