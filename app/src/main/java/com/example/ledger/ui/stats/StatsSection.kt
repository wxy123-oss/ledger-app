package com.example.ledger.ui.stats

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.*

@Composable
fun StatsSection(viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("本月分类支出", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.categoryStats.isEmpty()) {
            Text("暂无数据", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val total = uiState.categoryStats.sumOf { it.amount.toDouble() }
                .let { BigDecimal.valueOf(it) }

            uiState.categoryStats.forEach { stat ->
                val percent = if (total > BigDecimal.ZERO)
                    (stat.amount * BigDecimal(100)).divide(total, 1, RoundingMode.HALF_UP)
                else BigDecimal.ZERO

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stat.category.name, modifier = Modifier.width(60.dp), style = MaterialTheme.typography.bodySmall)
                    LinearProgressIndicator(
                        progress = { (stat.amount.toDouble() / total.toDouble().coerceAtLeast(1.0)).toFloat() },
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    )
                    Text(fmt.format(stat.amount), style = MaterialTheme.typography.bodySmall)
                    Text(" ${percent}%", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.monthlyTrends.isNotEmpty()) {
            Text("近6月趋势", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                uiState.monthlyTrends.forEachIndexed { i, amount ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(fmt.format(amount), style = MaterialTheme.typography.bodySmall)
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height((amount.toDouble() / uiState.monthlyTrends.maxOrNull()!!.toDouble().coerceAtLeast(1.0) * 80).dp.coerceAtLeast(4.dp))
                                .padding(top = 4.dp)
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.primary,
                                shape = MaterialTheme.shapes.extraSmall
                            ) {}
                        }
                        Text("${-i + 5}月前", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
