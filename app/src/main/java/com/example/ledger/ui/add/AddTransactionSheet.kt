package com.example.ledger.ui.add

import android.Manifest
import android.content.pm.PackageManager
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.ui.components.CategoryGrid
import com.example.ledger.voice.SpeechRecognizerManager
import com.example.ledger.voice.IntentEngine
import com.example.ledger.voice.IntentResult
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    onDismiss: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var ttsInstance: TextToSpeech? = null
    val tts = remember {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsInstance?.language = Locale.CHINESE
            }
        }.also { ttsInstance = it }
    }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    fun speak(text: String) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            @Suppress("DEPRECATION")
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null)
        }
    }

    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var voiceText by remember { mutableStateOf<String?>(null) }

    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val incomeCategories by viewModel.incomeCategories.collectAsState()
    val currentType by viewModel.type.collectAsState()
    val saved by viewModel.saved.collectAsState()
    val queryResult by viewModel.queryResult.collectAsState()
    val budgetSet by viewModel.budgetSet.collectAsState()

    val categories = if (currentType == TransactionType.EXPENSE) expenseCategories else incomeCategories

    // 语音识别
    fun startVoiceRecognition() {
        val manager = SpeechRecognizerManager(context)
        if (!manager.isAvailable()) {
            Toast.makeText(context, "语音模型未就绪，请检查模型文件", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            isListening = true
            val text = manager.listen()
            isListening = false

            if (text.isNullOrBlank()) {
                Toast.makeText(context, "未识别到语音内容", Toast.LENGTH_SHORT).show()
                return@launch
            }

            voiceText = text

            when (val intent = IntentEngine.parse(text!!)) {
                is IntentResult.AddTransaction -> {
                    var shouldAutoSave = false
                    intent.amount?.let { amount = it.toPlainString() }
                    intent.category?.let { cat ->
                        selectedCategory = categories.firstOrNull { it.name == cat }
                    }
                    intent.description?.let { note = it }

                    if (intent.amount != null && selectedCategory != null && amount.isNotBlank()) {
                        shouldAutoSave = true
                    }

                    if (shouldAutoSave) {
                        viewModel.save(amount.trim(), selectedCategory!!, note.trim(), selectedDate)
                    } else if (intent.amount == null && intent.category == null) {
                        Toast.makeText(context, "请手动填写金额和分类", Toast.LENGTH_SHORT).show()
                    }
                }
                is IntentResult.Query -> {
                    viewModel.queryExpense(intent.timeRange, intent.category)
                    viewModel.queryResult.first { it != null }?.let { result ->
                        val msg = if (result.categoryName != null) {
                            "${result.timeLabel}${result.categoryName}支出 ¥${result.totalAmount}"
                        } else {
                            "${result.timeLabel}共支出 ¥${result.totalAmount}"
                        }
                        speak(msg)
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        viewModel.clearQueryResult()
                    }
                }
                is IntentResult.SetBudget -> {
                    viewModel.setBudget(intent.category, intent.amount)
                    val msg = "${intent.category}预算已设为 ¥${intent.amount}"
                    speak(msg)
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
                is IntentResult.Unknown -> {
                    note = text
                    Toast.makeText(context, "请手动填写金额和分类", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecognition()
    }

    LaunchedEffect(Unit) { viewModel.resetSavedState() }
    LaunchedEffect(saved) {
        if (saved) {
            val catName = selectedCategory?.name ?: ""
            val amt = amount
            if (catName.isNotEmpty() && amt.isNotBlank()) {
                speak("已记${catName} ${amt}元")
            }
            onDismiss()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // 标题行 + 语音按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("记一笔", style = MaterialTheme.typography.headlineMedium)

            if (isListening) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp)
            }

            IconButton(onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    startVoiceRecognition()
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }) {
                Icon(
                    Icons.Filled.Mic,
                    contentDescription = "语音记账",
                    tint = if (isListening) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 语音识别结果提示
        voiceText?.let { txt ->
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.extraSmall,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "识别: \"$txt\"",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(8.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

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

        // 金额输入
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it; voiceText = null },
            placeholder = { Text("0.00", style = MaterialTheme.typography.headlineMedium) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            prefix = { Text("¥ ", style = MaterialTheme.typography.headlineMedium) },
            textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 日期
        val dateStr = Instant.ofEpochMilli(selectedDate).atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("M月d日 EEEE"))
        TextButton(
            onClick = { showDatePicker = true },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
        ) {
            Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(dateStr, style = MaterialTheme.typography.bodySmall)
        }

        if (showDatePicker) {
            val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { selectedDate = it }
                        showDatePicker = false
                    }) { Text("确定") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("取消") }
                }
            ) { DatePicker(state = state) }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("选择分类", style = MaterialTheme.typography.titleSmall)

        CategoryGrid(
            categories = categories,
            selectedId = selectedCategory?.id,
            onSelect = { selectedCategory = it }
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it; voiceText = null },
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
