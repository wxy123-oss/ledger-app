package com.example.ledger.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.model.TransactionSource
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.ui.theme.BudgetSafe
import com.example.ledger.ui.theme.parseCategoryColor
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
fun TransactionItem(
    transaction: Transaction,
    categoryIcon: String?,
    categoryColor: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)
    val primaryColor = MaterialTheme.colorScheme.primary
    val catColor = remember(categoryColor, primaryColor) { parseCategoryColor(categoryColor, primaryColor) }

    // 带星期的时间格式
    val instant = Instant.ofEpochMilli(transaction.date)
    val local = instant.atZone(ZoneId.systemDefault())
    val timeStr = local.format(DateTimeFormatter.ofPattern("HH:mm"))
    val weekdayStr = local.format(DateTimeFormatter.ofPattern("EEEE"))

    val isExpense = transaction.type == TransactionType.EXPENSE
    val amountColor = if (isExpense) MaterialTheme.colorScheme.error else BudgetSafe
    val amountPrefix = if (isExpense) "-" else "+"

    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 分类彩色图标背景
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = catColor.copy(alpha = 0.15f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconMap[categoryIcon ?: ""] ?: Icons.Filled.MoreHoriz,
                        contentDescription = null,
                        tint = catColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "$timeStr  $weekdayStr  ${sourceLabel(transaction.source)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "$amountPrefix${fmt.format(transaction.amount)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = amountColor
            )
        }
    }
}

private fun sourceLabel(source: TransactionSource): String = when (source) {
    TransactionSource.WECHAT -> "微信"
    TransactionSource.ALIPAY -> "支付宝"
    TransactionSource.BANK_CARD -> "银行卡"
    TransactionSource.MANUAL -> "手动"
    TransactionSource.VOICE -> "语音"
}
