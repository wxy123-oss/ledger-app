package com.example.ledger.ui.add

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.ui.components.CategoryGrid
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    onDismiss: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val incomeCategories by viewModel.incomeCategories.collectAsState()
    val currentType by viewModel.type.collectAsState()
    val saved by viewModel.saved.collectAsState()

    val categories = if (currentType == TransactionType.EXPENSE) expenseCategories else incomeCategories

    LaunchedEffect(saved) { if (saved) onDismiss() }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // 标题行
        Text("记一笔", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(12.dp))

        // 收支类型切换
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = currentType == TransactionType.EXPENSE,
                onClick = { viewModel.setType(TransactionType.EXPENSE); selectedCategory = null },
                label = { Text("支出") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
            FilterChip(
                selected = currentType == TransactionType.INCOME,
                onClick = { viewModel.setType(TransactionType.INCOME); selectedCategory = null },
                label = { Text("收入") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 金额输入（大字）
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            placeholder = { Text("0.00", style = MaterialTheme.typography.headlineMedium) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            prefix = { Text("¥ ", style = MaterialTheme.typography.headlineMedium) },
            textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 日期选择行
        val dateStr = Instant.ofEpochMilli(selectedDate).atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("M月d日 EEEE"))
        TextButton(
            onClick = { showDatePicker = true },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
        ) {
            Icon(Icons.Filled.CalendarToday, contentDescription = null,
                modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(dateStr, style = MaterialTheme.typography.bodySmall)
        }

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDate = it }
                        showDatePicker = false
                    }) { Text("确定") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("取消") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 分类选择
        Text("选择分类", style = MaterialTheme.typography.titleSmall)

        CategoryGrid(
            categories = categories,
            selectedId = selectedCategory?.id,
            onSelect = { selectedCategory = it }
        )

        // 备注
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            placeholder = { Text("添加备注...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val cat = selectedCategory
                if (cat != null && amount.isNotBlank()) {
                    viewModel.save(amount.trim(), cat, note.trim(), selectedDate)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = selectedCategory != null && amount.isNotBlank(),
            shape = MaterialTheme.shapes.small
        ) {
            Text("确认记录", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
