package com.example.ledger.ui.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.ui.theme.parseCategoryColor
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
fun StatsSection(viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("本月分类支出",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium)

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (uiState.categoryStats.isEmpty()) {
                Text("本月暂无支出", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp))
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                val total = uiState.categoryStats.sumOf { it.amount.toDouble() }
                    .let { BigDecimal.valueOf(it) }

                uiState.categoryStats.forEach { stat ->
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val catColor = remember(stat.category.color, primaryColor) {
                        parseCategoryColor(stat.category.color, primaryColor)
                    }
                    val progress = (stat.amount.toDouble() / total.toDouble().coerceAtLeast(1.0)).toFloat()
                    val animatedProgress by animateFloatAsState(progress, animationSpec = tween(600))
                    val percent = if (total > BigDecimal.ZERO)
                        (stat.amount * BigDecimal(100)).divide(total, 1, RoundingMode.HALF_UP)
                    else BigDecimal.ZERO

                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stat.category.name,
                                style = MaterialTheme.typography.bodySmall)
                            Text("${fmt.format(stat.amount)}  ${percent}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = catColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // 近6月趋势
            if (uiState.monthlyTrends.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Text("近6月趋势",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(12.dp))

                val maxAmount = uiState.monthlyTrends.maxOrNull() ?: BigDecimal.ZERO
                val maxValue = maxAmount.toDouble().coerceAtLeast(1.0)
                val now = LocalDate.now()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    uiState.monthlyTrends.forEachIndexed { i, amount ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)) {
                            val barHeight = (amount.toDouble() / maxValue * 80).dp.coerceAtLeast(4.dp)
                            val monthLabel = now.minusMonths((5 - i).toLong())
                                .format(DateTimeFormatter.ofPattern("M月"))

                            Text(fmt.format(amount), style = MaterialTheme.typography.labelSmall,
                                maxLines = 1)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(barHeight),
                                color = if (amount == maxAmount)
                                    MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.extraSmall
                            ) {}
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(monthLabel, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
