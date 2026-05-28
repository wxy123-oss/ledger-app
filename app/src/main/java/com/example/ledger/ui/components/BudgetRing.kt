package com.example.ledger.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.*

@Composable
fun BudgetRing(
    spent: BigDecimal,
    budget: BigDecimal,
    size: Dp = 160.dp,
    strokeWidth: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val ratio = if (budget > BigDecimal.ZERO) (spent / budget).toFloat().coerceIn(0f, 1f)
                else 0f
    val animatedRatio by animateFloatAsState(ratio, animationSpec = tween(800))

    val progressColor = when {
        ratio < 0.5f -> Color(0xFF4CAF50)
        ratio < 0.8f -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }

    val trackColor = Color(0xFFE0E0E0)
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val halfStroke = stroke / 2
            val arcSize = Size(size.toPx() - stroke, size.toPx() - stroke)
            val topLeft = Offset(halfStroke, halfStroke)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedRatio,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("已花", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(fmt.format(spent), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            if (budget > BigDecimal.ZERO) {
                Text("预算 ${fmt.format(budget)}", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
