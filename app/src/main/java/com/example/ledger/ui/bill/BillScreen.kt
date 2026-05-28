package com.example.ledger.ui.bill

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.ui.add.AddTransactionSheet
import com.example.ledger.ui.components.BudgetRing
import com.example.ledger.ui.components.TransactionItem
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillScreen(viewModel: BillViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val categoryMap by viewModel.categoryMap.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("记账") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // 预算环
            item {
                val budgetAmount = viewModel.budget.collectAsState().value ?: BigDecimal.ZERO
                BudgetRing(
                    spent = uiState.monthlyExpense,
                    budget = budgetAmount,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            if (uiState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (uiState.transactionsByDate.isEmpty()) {
                // 空状态
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Outlined.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outlineVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("还没有账单", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("点击下方按钮开始记账", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                uiState.transactionsByDate.forEach { (dateStr, transactions) ->
                    // 格式化日期显示
                    val formattedDate = try {
                        val parts = dateStr.split("-")
                        val cal = Calendar.getInstance()
                        cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                        val instant = Instant.ofEpochMilli(cal.timeInMillis)
                        val local = instant.atZone(ZoneId.systemDefault())
                        val md = local.format(DateTimeFormatter.ofPattern("M月d日"))
                        val wd = local.format(DateTimeFormatter.ofPattern("EEEE"))
                        "$md  $wd"
                    } catch (_: Exception) { dateStr }

                    item {
                        Text(
                            formattedDate,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(transactions, key = { it.id }) { transaction ->
                        val cat = transaction.categoryId?.let { categoryMap[it] }
                        TransactionItem(
                            transaction = transaction,
                            categoryIcon = cat?.icon,
                            categoryColor = cat?.color,
                            onClick = { }
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            shape = MaterialTheme.shapes.large,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            AddTransactionSheet(onDismiss = {
                showAddSheet = false
                viewModel.loadCurrentMonth()
            })
        }
    }
}
