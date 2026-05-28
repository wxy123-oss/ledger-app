package com.example.ledger.ui.profile

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.ui.stats.StatsSection
import com.example.ledger.ui.theme.LocalDarkTheme
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen() {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { StatsSection() }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        // 设置分组卡片
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    Text("设置",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp))

                    SettingsItem(
                        icon = Icons.Filled.Notifications,
                        title = "通知监听权限",
                        subtitle = "开启后可自动记录消费",
                        onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        // 预算 + 导出分组卡片
        item {
            var showBudgetSheet by remember { mutableStateOf(false) }
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    SettingsItem(
                        icon = Icons.Filled.AccountBalanceWallet,
                        title = "设置月度预算",
                        subtitle = "设定每月消费预算上限",
                        onClick = { showBudgetSheet = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsItem(
                        icon = Icons.Filled.FileDownload,
                        title = "数据导出",
                        subtitle = "导出交易记录为 CSV",
                        onClick = { Toast.makeText(context, "数据导出功能开发中", Toast.LENGTH_SHORT).show() }
                    )
                }
            }
            if (showBudgetSheet) {
                BudgetSettingSheet(onDismiss = { showBudgetSheet = false })
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        // 关于卡片
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("记账", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("v1.0.0", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("一款极简的自动记账应用", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = {
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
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
    var sliderValue by remember { mutableStateOf(0f) }

    AnimatedContent(targetState = showSuccess) { success ->
        if (success) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("预算已设置", style = MaterialTheme.typography.titleMedium)
                Text("月度预算已更新", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(20.dp))
                TextButton(onDismiss) { Text("好的") }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text("设置月度预算", style = MaterialTheme.typography.headlineMedium)

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("预算金额") },
                    placeholder = { Text("例如 5000") },
                    prefix = { Text("¥ ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("或拖动滑块快速设定",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it; amount = it.toInt().toString() },
                    valueRange = 0f..20000f,
                    steps = 39,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("¥${sliderValue.toInt()}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(8.dp))

                Text("超过 80% 时会提醒你",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline)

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
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = amount.isNotBlank(),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("确认设置", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
