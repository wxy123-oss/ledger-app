package com.example.ledger.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.model.TransactionSource
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionItem(
    transaction: Transaction,
    categoryIcon: String?,
    categoryColor: String?,
    onClick: () -> Unit
) {
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)
    val timeFmt = SimpleDateFormat("HH:mm", Locale.CHINA)

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconMap[categoryIcon ?: ""] ?: Icons.Filled.MoreHoriz,
                        contentDescription = null,
                        tint = try {
                            Color(android.graphics.Color.parseColor(categoryColor))
                        } catch (_: Exception) {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.description, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "${timeFmt.format(Date(transaction.date))} · ${sourceLabel(transaction.source)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (transaction.type.name == "EXPENSE") "-${fmt.format(transaction.amount)}"
                       else "+${fmt.format(transaction.amount)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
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
