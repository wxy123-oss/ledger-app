package com.example.ledger.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ledger.ui.theme.BudgetDanger
import com.example.ledger.ui.theme.BudgetSafe
import com.example.ledger.ui.theme.BudgetWarning
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.*

@Composable
fun BudgetRing(
    spent: BigDecimal,
    budget: BigDecimal,
    size: Dp = 150.dp,
    strokeWidth: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val ratio = if (budget > BigDecimal.ZERO)
        (spent / budget).toFloat().coerceIn(0f, 1f) else 0f
    val animatedRatio by animateFloatAsState(ratio, animationSpec = tween(800))

    val progressColor = when {
        ratio < 0.5f -> BudgetSafe
        ratio < 0.8f -> BudgetWarning
        else -> BudgetDanger
    }

    // 超支脉冲动画
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse)
    )

    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)

    val remaining = budget.subtract(spent)
    val percent = if (budget > BigDecimal.ZERO)
        (spent * BigDecimal(100)).divide(budget, 1, RoundingMode.HALF_UP) else BigDecimal.ZERO

    ElevatedCard(
        modifier = modifier
            .scale(if (ratio >= 1f) pulseScale else 1f)
            .fillMaxWidth()
            .padding(horizontal = 40.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier.padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val stroke = strokeWidth.toPx()
                val halfStroke = stroke / 2
                val arcSize = Size(size.toPx() - stroke, size.toPx() - stroke)
                val topLeft = Offset(halfStroke, halfStroke)

                // 背景轨道
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )

                // 进度弧线（渐变色）
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to progressColor.copy(alpha = 0.6f),
                        0.5f to progressColor,
                        1f to progressColor.copy(alpha = 0.8f)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedRatio,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("本月已花",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(fmt.format(spent),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface)
                if (budget > BigDecimal.ZERO) {
                    Text("剩余 ${fmt.format(remaining)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (percent > BigDecimal.ZERO) {
                    Text("已用 ${percent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = progressColor)
                }
            }
        }
    }
}
