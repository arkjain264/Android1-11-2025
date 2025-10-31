package com.example.byosync_merchant.merchant.utility

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.byosync_merchant.R


@Composable
fun AnimatedCheckmark(
    isPlayed: Boolean,
    size: Int = 100,
    strokeWidth: Float = 10f,
    color: Color = Color(0xFF34D399)
) {
    val animationProgress by animateFloatAsState(
        targetValue = if (isPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "CheckmarkAnimation"
    )

    Canvas(
        modifier = Modifier.size(size.dp)
    ) {
        val center = Offset(this.size.width / 2, this.size.height / 2)
        val radius = this.size.width / 2

        // Draw the circle
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360 * animationProgress,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Draw the checkmark
        if (animationProgress > 0.5f) {
            val checkmarkProgress = (animationProgress - 0.5f) * 2
            val start = Offset(center.x - radius / 2, center.y)
            val mid = Offset(center.x - radius / 6, center.y + radius / 2)
            val end = Offset(center.x + radius / 2, center.y - radius / 3)

            if (checkmarkProgress <= 0.5f) {
                val currentEnd = Offset(
                    x = start.x + (mid.x - start.x) * (checkmarkProgress * 2),
                    y = start.y + (mid.y - start.y) * (checkmarkProgress * 2)
                )
                drawLine(
                    color = color,
                    start = start,
                    end = currentEnd,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            } else {
                val secondPartProgress = (checkmarkProgress - 0.5f) * 2
                drawLine(
                    color = color,
                    start = start,
                    end = mid,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                val currentEnd = Offset(
                    x = mid.x + (end.x - mid.x) * secondPartProgress,
                    y = mid.y + (end.y - mid.y) * secondPartProgress
                )
                drawLine(
                    color = color,
                    start = mid,
                    end = currentEnd,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun FilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isSelected) Color(0xFF4B548D) else Color(0xFFF1F5F9),
        modifier = Modifier
            .height(40.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected) Color.White else Color(0xFF64748B),
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun BarChart(data: List<ChartData>) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(data) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val primaryBlue = Color(0xFF4B548D)
    val maxValue = data.maxOfOrNull { it.value } ?: 1f
    val totalAmount = data.sumOf { it.value.toDouble() }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Total Amount Display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "₹%.2f".format(totalAmount),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "Total Earnings",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Max value indicator
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = primaryBlue.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "Peak: ₹%.0f".format(maxValue),
                    style = MaterialTheme.typography.labelMedium,
                    color = primaryBlue,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bar Chart Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(start = 20.dp)  // ✅ adds space for Y-axis labels
        )
        {
            val barWidth = (size.width / data.size) * 0.6f
            val spacing = (size.width / data.size) * 0.4f
            val chartHeight = size.height - 40.dp.toPx()

            val gridLineCount = 5
            for (i in 0..gridLineCount) {
                val y = chartHeight * (i.toFloat() / gridLineCount)
                val value = maxValue * (1 - i.toFloat() / gridLineCount)

                // Grid line
                drawLine(
                    color = Color(0xFFE2E8F0),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )

                // ✅ Use drawContext directly (no package prefix)
                drawContext.canvas.nativeCanvas.apply {
                    drawText(
                        "₹${value.toInt()}",
                        0f,
                        y + 5.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#94A3B8")
                            textSize = 11.sp.toPx()
                            textAlign = android.graphics.Paint.Align.RIGHT
                        }
                    )
                }
            }

            // Bars
            data.forEachIndexed { index, chartData ->
                val barHeight = (chartData.value / maxValue) * chartHeight * animationProgress.value
                val x = (index * (barWidth + spacing)) + (spacing / 2)
                val y = chartHeight - barHeight

                // Gradient bar
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryBlue, primaryBlue.copy(alpha = 0.7f))
                    ),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )

                // ✅ Again — use drawContext directly
                if (animationProgress.value > 0.8f) {
                    drawContext.canvas.nativeCanvas.apply {
                        drawText(
                            "₹${chartData.value.toInt()}",
                            x + barWidth / 2,
                            y - 8.dp.toPx(),
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.parseColor("#1E293B")
                                textSize = 11.sp.toPx()
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                            }
                        )
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(12.dp))

        // X-axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { chartData ->
                Text(
                    text = chartData.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

data class ChartData(
    val label: String,
    val value: Float,
    val currency: String
)




