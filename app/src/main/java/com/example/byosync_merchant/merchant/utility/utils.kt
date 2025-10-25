package com.example.byosync_merchant.merchant.utility

import android.Manifest
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.byosync_merchant.merchant.ViewModels.LoginViewModel
import com.example.byosync_merchant.merchant.ViewModels.MerchantRegisterViewModel
import com.example.byosync_merchant.merchant.ViewModels.PhoneOtpViewModel
import com.example.byosync_merchant.merchant.presentation.CameraLoginScreen
import com.example.byosync_merchant.merchant.presentation.RegisterForm
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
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
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .height(40.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

data class ChartData(
    val label: String,
    val value: Float,
    val currency: String
)

@Composable
fun LineChart(data: List<ChartData>) {
    val transitionProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        transitionProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val primaryBlue = Color(0xFF4B548D)
    val surfaceColor = Color.White

    Column {
        val totalAmount = data.sumOf { it.value.toDouble() }.toFloat()
        Text(
            text = stringResource(R.string.chart_currency_symbol) + "%.2f".format(totalAmount),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = primaryBlue
        )
        Text(
            text = stringResource(R.string.chart_total_earnings_label),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF6B7280)
        )

        Spacer(modifier = Modifier.height(24.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val path = Path()
            val fillPath = Path()
            val strokeWidth = 6f
            val pointRadius = 8f
            val maxValue = data.maxOfOrNull { it.value } ?: 0f

            data.forEachIndexed { index, chartData ->
                val x = size.width * (index.toFloat() / (data.size - 1))
                val y = size.height - (size.height * (chartData.value / maxValue) * transitionProgress.value)

                if (index == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    val prevX = size.width * ((index - 1).toFloat() / (data.size - 1))
                    val prevY = size.height - (size.height * (data[index - 1].value / maxValue) * transitionProgress.value)
                    val controlPoint1 = Offset(prevX + (x - prevX) / 2, prevY)
                    val controlPoint2 = Offset(prevX + (x - prevX) / 2, y)
                    path.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, x, y)
                    fillPath.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, x, y)
                }
            }

            fillPath.lineTo(size.width, size.height)
            fillPath.close()
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryBlue.copy(alpha = 0.15f), Color.Transparent)
                )
            )

            drawPath(
                path = path,
                color = primaryBlue,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            data.forEachIndexed { index, chartData ->
                val x = size.width * (index.toFloat() / (data.size - 1))
                val y = size.height - (size.height * (chartData.value / maxValue) * transitionProgress.value)
                drawCircle(color = primaryBlue, radius = pointRadius * transitionProgress.value, center = Offset(x, y))
                drawCircle(color = surfaceColor, radius = (pointRadius * 0.6f) * transitionProgress.value, center = Offset(x, y))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach {
                Text(
                    text = it.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}

@Composable
fun SampleLineChart() {
    val data = listOf(
        ChartData(stringResource(R.string.chart_day_mon), 1220f, stringResource(R.string.chart_currency_symbol)),
        ChartData(stringResource(R.string.chart_day_tue), 1580f, stringResource(R.string.chart_currency_symbol)),
        ChartData(stringResource(R.string.chart_day_wed), 1350f, stringResource(R.string.chart_currency_symbol)),
        ChartData(stringResource(R.string.chart_day_thu), 2150f, stringResource(R.string.chart_currency_symbol)),
        ChartData(stringResource(R.string.chart_day_fri), 1880f, stringResource(R.string.chart_currency_symbol)),
        ChartData(stringResource(R.string.chart_day_sat), 2300f, stringResource(R.string.chart_currency_symbol)),
        ChartData(stringResource(R.string.chart_day_sun), 1750f, stringResource(R.string.chart_currency_symbol))
    )
    LineChart(data = data)
}






