package com.example.ledger.ui.profile

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import kotlinx.coroutines.launch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.ui.stats.StatsSection

@Composable
fun ProfileScreen() {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item { StatsSection() }

        item {
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("设置", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }

        item {
            ListItem(
                headlineContent = { Text("通知监听权限") },
                supportingContent = { Text("开启后可自动记录微信/支付宝/银行消费") },
                leadingContent = { Icon(Icons.Filled.Notifications, contentDescription = null) },
                modifier = Modifier.clickable {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
            )
        }

        item {
            var showBudgetSheet by remember { mutableStateOf(false) }
            ListItem(
                headlineContent = { Text("设置月度预算") },
                supportingContent = { Text("设定每月消费预算上限") },
                leadingContent = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null) },
                modifier = Modifier.clickable { showBudgetSheet = true }
            )
            if (showBudgetSheet) {
                BudgetSettingSheet(onDismiss = { showBudgetSheet = false })
            }
        }

        item { HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

        item {
            ListItem(
                headlineContent = { Text("数据导出") },
                supportingContent = { Text("导出交易记录为 CSV 文件") },
                leadingContent = { Icon(Icons.Filled.FileDownload, contentDescription = null) },
                modifier = Modifier.clickable {
                    Toast.makeText(context, "数据导出功能开发中", Toast.LENGTH_SHORT).show()
                }
            )
        }

        item {
            ListItem(
                headlineContent = { Text("关于") },
                supportingContent = { Text("记账 v1.0.0\n一款极简的自动记账应用") },
                leadingContent = { Icon(Icons.Filled.Info, contentDescription = null) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetSettingSheet(
    onDismiss: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    var amount by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("预算已设置") },
            text = { Text("月度预算已更新") },
            confirmButton = { TextButton(onDismiss) { Text("好的") } }
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp)
    ) {
        Text("设置月度预算", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("预算金额") },
            prefix = { Text("¥ ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("设定你每月的消费预算上限，超过 80% 时会提醒你",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp))

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (amount.isNotBlank()) {
                    scope.launch {
                        viewModel.saveBudget(amount)
                        showSuccess = true
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = amount.isNotBlank()
        ) {
            Text("确认设置")
        }
    }
}
