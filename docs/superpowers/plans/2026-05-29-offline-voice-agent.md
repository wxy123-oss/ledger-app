# 离线语音智能体 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将 App 的语音模块从 Google SpeechRecognizer 替换为 Vosk 离线引擎，并加入意图引擎实现语音记账/查账/预算三大功能。

**Architecture:** Vosk 本地模型进行离线语音识别 → IntentEngine 规则引擎（正则+关键词）解析意图 → ViewModel 执行操作 → Android TTS 语音播报结果。全程无需网络。

**Tech Stack:** Vosk Android SDK 0.3.47, AudioRecord, Android TextToSpeech, 正则引擎

---

### Task 1: 添加 Vosk 依赖和模型

**Files:**
- Modify: `app/build.gradle.kts`
- Create: `app/src/main/assets/vosk-model-small-cn-0.22.zip`（手动下载）

- [ ] **Step 1: 添加 Vosk 依赖**

在 `app/build.gradle.kts` 的 `dependencies` 块末尾新增：

```kotlin
    // Vosk 离线语音识别
    implementation("com.alphacephei:vosk-android:0.3.47@aar")
    implementation("net.java.dev.jna:jna:5.13.0@aar")
    implementation("org.apache.commons:commons-compress:1.21")
```

- [ ] **Step 2: 禁用 release 混淆（Vosk JNI 需要）**

修改 `app/build.gradle.kts` 中的 `buildTypes.release` 块，添加 ProGuard 规则路径：

```kotlin
    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
```

- [ ] **Step 3: 创建 ProGuard 规则文件**

创建 `app/proguard-rules.pro`：
```
-keep class org.vosk.** { *; }
-keep class com.sun.jna.** { *; }
-dontwarn org.vosk.**
-dontwarn com.sun.jna.**
```

- [ ] **Step 4: 下载 Vosk 中文小模型**

在项目根目录执行：
```bash
cd D:/claude/5.jizhang
mkdir -p app/src/main/assets
```

手动下载模型并放置：
- URL: `https://alphacephei.com/vosk/models/vosk-model-small-cn-0.22.zip`
- 下载后，将 `vosk-model-small-cn-0.22.zip`（不用解压）放到 `app/src/main/assets/` 目录下

> 如果下载慢，可用国内镜像：将 zip 下载后直接复制到 assets 目录。

- [ ] **Step 5: 验证依赖拉取成功**

```bash
"$USERPROFILE/.gradle/wrapper/dists/gradle-9.3.1-bin/e6fpmcitnr2cbhj7h6pdk7btv/gradle-9.3.1/bin/gradle.bat" -p "D:/claude/5.jizhang" dependencies --configuration debugRuntimeClasspath 2>&1 | grep vosk
```
期望：看到 `com.alphacephei:vosk-android:0.3.47` 输出。

---

### Task 2: 创建意图结果数据类

**Files:**
- Create: `app/src/main/java/com/example/ledger/voice/IntentResult.kt`

- [ ] **Step 1: 创建 IntentResult 密封类**

```kotlin
package com.example.ledger.voice

import java.math.BigDecimal

enum class QueryTimeRange { TODAY, THIS_WEEK, THIS_MONTH }

sealed class IntentResult {
    data class AddTransaction(
        val amount: BigDecimal?,
        val category: String?,
        val description: String?
    ) : IntentResult()

    data class Query(
        val timeRange: QueryTimeRange,
        val category: String?
    ) : IntentResult()

    data class SetBudget(
        val category: String,
        val amount: BigDecimal
    ) : IntentResult()

    object Unknown : IntentResult()
}
```

- [ ] **Step 2: 编译验证**

```bash
"$USERPROFILE/.gradle/wrapper/dists/gradle-9.3.1-bin/e6fpmcitnr2cbhj7h6pdk7btv/gradle-9.3.1/bin/gradle.bat" -p "D:/claude/5.jizhang" compileDebugKotlin 2>&1 | tail -5
```
期望：BUILD SUCCESSFUL

- [ ] **Step 3: 提交**

```bash
git -C "D:/claude/5.jizhang" add "app/src/main/java/com/example/ledger/voice/IntentResult.kt"
git -C "D:/claude/5.jizhang" commit -m "feat: add IntentResult sealed class for voice intent types"
```

---

### Task 3: 创建意图引擎 IntentEngine

**Files:**
- Create: `app/src/main/java/com/example/ledger/voice/IntentEngine.kt`
- Delete: `app/src/main/java/com/example/ledger/voice/VoiceInputParser.kt`

- [ ] **Step 1: 创建 IntentEngine**

```kotlin
package com.example.ledger.voice

import java.math.BigDecimal

object IntentEngine {

    private val chineseDigits = mapOf(
        "零" to 0, "一" to 1, "二" to 2, "两" to 2, "三" to 3, "四" to 4,
        "五" to 5, "六" to 6, "七" to 7, "八" to 8, "九" to 9, "十" to 10
    )

    private val categoryKeywords = mapOf(
        "饭|餐|外卖|餐厅|面|粉|火锅|烧烤|奶茶|咖啡|吃|早饭|午饭|晚饭|早餐|午餐|晚餐|食品|菜" to "餐饮",
        "打车|滴滴|地铁|公交|高铁|机票|加油|车费|出行|交通|开车|停车|过路费" to "交通",
        "超市|淘宝|京东|拼多多|买|购|商城|购物|衣服|鞋|裤子|电器|日用品" to "购物",
        "电影|KTV|游戏|旅游|景点|唱|娱乐|玩|门票|酒店|民宿" to "娱乐",
        "房租|水电|物业|网费|交费|住房|煤气|暖气" to "住房",
        "工资|奖金|兼职|报销|理财|分红|红包|收入|赚|发钱" to "收入"
    )

    fun parse(text: String): IntentResult {
        val clean = text.trim()
        if (clean.isEmpty()) return IntentResult.Unknown

        // 优先级: 预算 > 查账 > 记账

        // 1. 预算意图
        parseBudget(clean)?.let { return it }

        // 2. 查账意图
        parseQuery(clean)?.let { return it }

        // 3. 记账意图
        parseAddTransaction(clean)?.let { return it }

        return IntentResult.Unknown
    }

    private fun parseBudget(text: String): IntentResult? {
        val budgetPattern = Regex("""(?:设置|修改|定|调整)\s*(\S{1,4})\s*预算\s*(\d+\.?\d*)\s*[块元]?""")
        val match = budgetPattern.find(text) ?: run {
            val alt = Regex("""(\S{1,4})\s*预算\s*(?:设为|改成|设置|定为)\s*(\d+\.?\d*)\s*[块元]?""").find(text)
            alt
        } ?: return null
        val cat = match.groupValues[1]
        val amount = match.groupValues[2].toBigDecimalOrNull() ?: return null
        val mappedCategory = mapCategory(cat) ?: cat
        return IntentResult.SetBudget(mappedCategory, amount)
    }

    private fun parseQuery(text: String): IntentResult? {
        val queryKeywords = Regex("""(?:花了多少|用了多少|支出多少|消费多少|汇[总總]|统[计計]|还剩|查|看看|[多几]少[钱費]?)""")
        if (!queryKeywords.containsMatchIn(text)) return null

        val timeRange = when {
            Regex("""今[天日]""").containsMatchIn(text) -> QueryTimeRange.TODAY
            Regex("""[这這]周|本周""").containsMatchIn(text) -> QueryTimeRange.THIS_WEEK
            else -> QueryTimeRange.THIS_MONTH
        }

        val category = categoryKeywords.entries.firstOrNull { (pattern, _) ->
            Regex(pattern).containsMatchIn(text)
        }?.value

        return IntentResult.Query(timeRange, category)
    }

    private fun parseAddTransaction(text: String): IntentResult? {
        val recordKeywords = Regex("""(?:花了|买[了]?|花掉|用了|付了|消费|记[一]?[笔筆]?)""")
        val hasAmount = extractAmount(text) != null

        if (!recordKeywords.containsMatchIn(text) && !hasAmount) return null

        val amount = extractAmount(text)
        val category = categoryKeywords.entries.firstOrNull { (pattern, _) ->
            Regex(pattern).containsMatchIn(text)
        }?.value
        val desc = text.let { t ->
            var d = t
            Regex("""[\d.]+\s*[块元]?""").find(d)?.let { d = d.replace(it.value, "") }
            Regex("""[一二两三四五六七八九十百千万亿]+[块元]?""").find(d)?.let { d = d.replace(it.value, "") }
            d.replace(Regex("""花了|买了|花掉|用了|付了|消费|记一笔|记"""), "").trim().ifBlank { null }
        }

        if (amount == null && category == null && desc == null) return null
        return IntentResult.AddTransaction(amount, category, desc)
    }

    private fun extractAmount(text: String): BigDecimal? {
        val arabic = Regex("""(\d+\.?\d*)\s*[块元]""").find(text)
        if (arabic != null) {
            return arabic.groupValues[1].toBigDecimalOrNull()
        }
        return parseChineseAmount(text)
    }

    private fun parseChineseAmount(text: String): BigDecimal? {
        val match = Regex("""((?:[一二两三四五六七八九十百千万亿]+)[块元]?)""").find(text) ?: return null
        val numStr = match.groupValues[1].replace("块", "").replace("元", "")
        var result = 0.0
        var current = 0
        for (ch in numStr) {
            when {
                ch == '十' -> { result += if (current == 0) 10.0 else current * 10.0; current = 0 }
                ch == '百' -> { result += if (current == 0) 100.0 else current * 100.0; current = 0 }
                ch == '千' -> { result += if (current == 0) 1000.0 else current * 1000.0; current = 0 }
                ch == '万' -> { result = (result + current) * 10000.0; current = 0 }
                ch.toString() in chineseDigits -> current = chineseDigits[ch.toString()]!!
            }
        }
        result += current
        return if (result > 0) BigDecimal.valueOf(result) else null
    }

    private fun mapCategory(keyword: String): String? {
        return categoryKeywords.entries.firstOrNull { (pattern, _) ->
            Regex(pattern).containsMatchIn(keyword)
        }?.value
    }
}
```

- [ ] **Step 2: 删除旧的 VoiceInputParser**

```bash
rm "D:/claude/5.jizhang/app/src/main/java/com/example/ledger/voice/VoiceInputParser.kt"
```

- [ ] **Step 3: 编译验证**

```bash
"$USERPROFILE/.gradle/wrapper/dists/gradle-9.3.1-bin/e6fpmcitnr2cbhj7h6pdk7btv/gradle-9.3.1/bin/gradle.bat" -p "D:/claude/5.jizhang" compileDebugKotlin 2>&1 | tail -5
```
期望：BUILD SUCCESSFUL

- [ ] **Step 4: 提交**

```bash
git -C "D:/claude/5.jizhang" add "app/src/main/java/com/example/ledger/voice/IntentEngine.kt"
git -C "D:/claude/5.jizhang" rm "app/src/main/java/com/example/ledger/voice/VoiceInputParser.kt"
git -C "D:/claude/5.jizhang" commit -m "feat: add IntentEngine with 3 intents, replace VoiceInputParser"
```

---

### Task 4: 用 Vosk 重写语音识别模块

**Files:**
- Rewrite: `app/src/main/java/com/example/ledger/voice/SpeechRecognizerManager.kt`

- [ ] **Step 1: 重写 SpeechRecognizerManager**

```kotlin
package com.example.ledger.voice

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.StorageService
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume

class SpeechRecognizerManager(private val context: Context) {

    companion object {
        private const val SAMPLE_RATE = 16000f
        private const val MAX_RECORD_SECONDS = 5
        private const val SILENCE_THRESHOLD = 500  // 静音阈值 RMS
        private const val SILENCE_DURATION_MS = 800 // 连续静音多久停止
    }

    private var model: Model? = null
    private var recognizer: Recognizer? = null

    fun isAvailable(): Boolean {
        return try {
            getModel() != null
        } catch (_: Exception) {
            false
        }
    }

    private fun getModel(): Model? {
        if (model != null) return model
        val modelDir = File(context.filesDir, "vosk-model-small-cn-0.22")
        if (!modelDir.exists() || modelDir.listFiles().isNullOrEmpty()) {
            // 从 assets 解压模型
            try {
                StorageService.unpack(context, "vosk-model-small-cn-0.22.zip", modelDir.absolutePath)
            } catch (e: Exception) {
                return null
            }
        }
        model = Model(modelDir.absolutePath)
        return model
    }

    suspend fun listen(): String? = withContext(Dispatchers.IO) {
        val voskModel = getModel() ?: return@withContext null
        recognizer = Recognizer(voskModel, SAMPLE_RATE)

        val bufferSize = AudioRecord.getMinBufferSize(
            SAMPLE_RATE.toInt(),
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        var recorder: AudioRecord? = null
        try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SAMPLE_RATE.toInt(),
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize * 2
            )

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recognizer?.close()
                return@withContext null
            }

            val buffer = ShortArray(bufferSize)
            recorder.startRecording()

            val startTime = System.currentTimeMillis()
            var lastSoundTime = startTime
            var finalResult: String? = null

            while (System.currentTimeMillis() - startTime < MAX_RECORD_SECONDS * 1000) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    val rms = rms(buffer, read)
                    if (rms > SILENCE_THRESHOLD) {
                        lastSoundTime = System.currentTimeMillis()
                    }

                    if (recognizer?.acceptWaveForm(buffer, read) == true) {
                        // 最终结果已产生
                        val json = recognizer?.finalResult ?: ""
                        finalResult = parseVoskResult(json)
                        break
                    }

                    // 连续静音超时 → 停止并用 partialResult
                    if (System.currentTimeMillis() - lastSoundTime > SILENCE_DURATION_MS) {
                        val partialJson = recognizer?.finalResult ?: ""
                        finalResult = parseVoskResult(partialJson)
                        if (finalResult.isNullOrEmpty()) {
                            val pj = recognizer?.partialResult ?: ""
                            finalResult = parseVoskPartial(pj)
                        }
                        break
                    }
                }
            }

            if (finalResult.isNullOrEmpty()) {
                val json = recognizer?.finalResult ?: ""
                finalResult = parseVoskResult(json)
                if (finalResult.isNullOrEmpty()) {
                    finalResult = parseVoskPartial(recognizer?.partialResult ?: "")
                }
            }

            finalResult
        } catch (e: Exception) {
            null
        } finally {
            recorder?.apply {
                stop()
                release()
            }
            recognizer?.close()
            recognizer = null
        }
    }

    fun releaseModel() {
        recognizer?.close()
        recognizer = null
        model?.close()
        model = null
    }

    private fun rms(buffer: ShortArray, length: Int): Double {
        var sum = 0.0
        for (i in 0 until length) {
            sum += (buffer[i] * buffer[i]).toDouble()
        }
        return Math.sqrt(sum / length)
    }

    private fun parseVoskResult(json: String): String? {
        if (json.isBlank()) return null
        // Vosk final result JSON: {"text" : "识别结果"}
        val textRegex = Regex(""""text"\s*:\s*"(.*?)""")
        val match = textRegex.find(json) ?: return null
        val text = match.groupValues[1].replace("\\\"", "\"").replace("\\n", "\n")
        return text.trim().ifBlank { null }
    }

    private fun parseVoskPartial(json: String): String? {
        if (json.isBlank()) return null
        // Vosk partial result JSON: {"partial" : "部分结果"}
        val partialRegex = Regex(""""partial"\s*:\s*"(.*?)""")
        val match = partialRegex.find(json) ?: return null
        val text = match.groupValues[1].replace("\\\"", "\"").replace("\\n", "\n")
        return text.trim().ifBlank { null }
    }
}
```

- [ ] **Step 2: 编译验证**

```bash
"$USERPROFILE/.gradle/wrapper/dists/gradle-9.3.1-bin/e6fpmcitnr2cbhj7h6pdk7btv/gradle-9.3.1/bin/gradle.bat" -p "D:/claude/5.jizhang" compileDebugKotlin 2>&1 | tail -5
```
期望：BUILD SUCCESSFUL

- [ ] **Step 3: 提交**

```bash
git -C "D:/claude/5.jizhang" add "app/src/main/java/com/example/ledger/voice/SpeechRecognizerManager.kt"
git -C "D:/claude/5.jizhang" commit -m "feat: rewrite SpeechRecognizerManager with Vosk offline engine"
```

---

### Task 5: 扩展 ViewModel 支持查账和预算

**Files:**
- Modify: `app/src/main/java/com/example/ledger/ui/add/AddTransactionViewModel.kt`

- [ ] **Step 1: 在 ViewModel 中添加 query 和 budget 方法**

在 `AddTransactionViewModel` 类中，`resetSavedState()` 方法之后，新增以下方法：

```kotlin
    data class QueryResult(
        val totalAmount: BigDecimal,
        val categoryName: String?,
        val timeLabel: String
    )

    private val _queryResult = MutableStateFlow<QueryResult?>(null)
    val queryResult: StateFlow<QueryResult?> = _queryResult.asStateFlow()

    private val _budgetSet = MutableStateFlow<String?>(null)
    val budgetSet: StateFlow<String?> = _budgetSet.asStateFlow()

    fun queryExpense(timeRange: com.example.ledger.voice.QueryTimeRange, category: String?) {
        viewModelScope.launch {
            val now = java.time.LocalDate.now()
            val startMs: Long
            val timeLabel: String

            when (timeRange) {
                com.example.ledger.voice.QueryTimeRange.TODAY -> {
                    val start = now.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                    startMs = start
                    timeLabel = "今天"
                }
                com.example.ledger.voice.QueryTimeRange.THIS_WEEK -> {
                    val startOfWeek = now.with(java.time.DayOfWeek.MONDAY)
                    startMs = startOfWeek.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                    timeLabel = "本周"
                }
                com.example.ledger.voice.QueryTimeRange.THIS_MONTH -> {
                    val startOfMonth = now.withDayOfMonth(1)
                    startMs = startOfMonth.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                    timeLabel = "本月"
                }
            }

            val transactions = transactionRepo.getTransactionsByMonth(
                java.time.YearMonth.from(now)
            ).first().filter { it.date >= startMs && it.type == TransactionType.EXPENSE }

            val filtered = if (category != null) {
                val cat = categoryRepo.getByType(TransactionType.EXPENSE).first()
                    .firstOrNull { it.name == category }
                if (cat != null) transactions.filter { it.categoryId == cat.id }
                else transactions
            } else transactions

            val total = filtered.fold(BigDecimal.ZERO) { acc, t -> acc + t.amount }
            _queryResult.value = QueryResult(total, category, timeLabel)
        }
    }

    fun setBudget(category: String, amount: BigDecimal) {
        viewModelScope.launch {
            val cat = categoryRepo.getByType(TransactionType.EXPENSE).first()
                .firstOrNull { it.name == category }
            if (cat != null) {
                transactionRepo.updateBudget(
                    com.example.ledger.domain.model.Budget(
                        categoryId = cat.id,
                        amount = amount,
                        month = java.time.YearMonth.now().toString()
                    )
                )
            }
            _budgetSet.value = category
        }
    }

    fun clearQueryResult() { _queryResult.value = null }
    fun clearBudgetSet() { _budgetSet.value = null }
```

注意：需要确认 `TransactionRepository` 是否有 `updateBudget` 方法。如果没有，我们将在 Task 6 前补充。

- [ ] **Step 2: 添加必要的 import**

确认文件顶部有以下 import（如缺失则添加）：
```kotlin
import com.example.ledger.voice.QueryTimeRange
import java.time.LocalDate
import java.time.YearMonth
```

- [ ] **Step 3: 编译验证**

```bash
"$USERPROFILE/.gradle/wrapper/dists/gradle-9.3.1-bin/e6fpmcitnr2cbhj7h6pdk7btv/gradle-9.3.1/bin/gradle.bat" -p "D:/claude/5.jizhang" compileDebugKotlin 2>&1 | tail -10
```

- [ ] **Step 4: 提交**

```bash
git -C "D:/claude/5.jizhang" add "app/src/main/java/com/example/ledger/ui/add/AddTransactionViewModel.kt"
git -C "D:/claude/5.jizhang" commit -m "feat: add query and budget actions to AddTransactionViewModel"
```

---

### Task 6: 重写 AddTransactionSheet 语音交互流程

**Files:**
- Modify: `app/src/main/java/com/example/ledger/ui/add/AddTransactionSheet.kt`

- [ ] **Step 1: 替换 import 和语音回调逻辑**

删除旧的 `VoiceInputParser` import，添加新的 import：
```kotlin
import android.speech.tts.TextToSpeech
import com.example.ledger.voice.IntentEngine
import com.example.ledger.voice.IntentResult
import com.example.ledger.voice.QueryTimeRange
import java.util.Locale
```

- [ ] **Step 2: 添加 TTS 初始化**

在 `AddTransactionSheet` 函数体开头（`val context = LocalContext.current` 之后），添加 TTS：
```kotlin
    val tts = remember {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // TTS 初始化成功，后续直接调用 speak
            }
        }
    }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }
```

- [ ] **Step 3: 替换 startVoiceRecognition 函数**

将旧的 `startVoiceRecognition()` 函数（约第 57-81 行）替换为：
```kotlin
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

            // 显示识别结果
            voiceText = text

            // 意图引擎分析
            when (val intent = IntentEngine.parse(text)) {
                is IntentResult.AddTransaction -> {
                    val amount = intent.amount
                    if (amount != null) {
                        // 有金额 → 自动填充或直接保存
                        intent.category?.let { cat ->
                            selectedCategory = categories.firstOrNull { it.name == cat }
                        }
                        amount = amount.toPlainString()
                        intent.description?.let { note = it }
                        voiceText = text

                        // 如果分类已匹配且金额有效 → 自动保存
                        val cat = selectedCategory
                        if (cat != null && amount.isNotBlank()) {
                            viewModel.save(amount.trim(), cat, note.trim(), selectedDate)
                            // 等待保存完成
                            viewModel.saved.collect { saved ->
                                if (saved) {
                                    speak(tts, "已记${cat.name} ${amount}元")
                                }
                            }
                        } else {
                            speak(tts, "请选择分类")
                        }
                    } else if (intent.category != null) {
                        selectedCategory = categories.firstOrNull { it.name == intent.category }
                        voiceText = text
                    } else {
                        voiceText = text
                    }
                }
                is IntentResult.Query -> {
                    viewModel.queryExpense(intent.timeRange, intent.category)
                    viewModel.queryResult.collect { result ->
                        if (result != null) {
                            val msg = if (result.category != null) {
                                "${result.timeLabel}${result.category}支出 ¥${result.totalAmount}"
                            } else {
                                "${result.timeLabel}共支出 ¥${result.totalAmount}"
                            }
                            speak(tts, msg)
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            viewModel.clearQueryResult()
                        }
                    }
                }
                is IntentResult.SetBudget -> {
                    viewModel.setBudget(intent.category, intent.amount)
                    val msg = "${intent.category}预算已设为 ¥${intent.amount}"
                    speak(tts, msg)
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
                is IntentResult.Unknown -> {
                    // 无法识别意图 → 当作记账填备注
                    note = text
                    Toast.makeText(context, "请手动填写金额和分类", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun speak(tts: TextToSpeech, text: String) {
        tts.setLanguage(Locale.CHINESE)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            @Suppress("DEPRECATION")
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null)
        }
    }
```

注意：需要确认 `AddTransactionViewModel` 中 `saved` 是 `StateFlow<Boolean>` 且保存后会变为 `true`。语音保存时收集 `saved` 的当前值需要改用一次性收集而非 `collect`，否则会阻塞。修正为：

```kotlin
    // 在 IntentResult.AddTransaction 处理中
    if (cat != null && amount.isNotBlank()) {
        viewModel.save(amount.trim(), cat, note.trim(), selectedDate)
        // 用 LaunchedEffect 监听 saved 变化，而不是在这里 collect
    }
```

实际上利用已有的 `LaunchedEffect(saved)` 机制，语音保存时 `saved` → true 会触发 `onDismiss`。我们需要在语音保存成功时播报，可以在 `LaunchedEffect(saved)` 中加入播报逻辑。

更好的做法：在 `LaunchedEffect(saved)` 中，当 saved=true 时播报。修改已有的 `LaunchedEffect(saved)`：

```kotlin
    LaunchedEffect(saved) {
        if (saved) {
            val catName = selectedCategory?.name ?: ""
            val amt = amount
            if (catName.isNotEmpty() && amt.isNotBlank()) {
                speak(tts, "已记${catName} ${amt}元")
            }
            onDismiss()
        }
    }
```

- [ ] **Step 4: 添加 queryResult 和 budgetSet 的监听**

在 `LaunchedEffect(Unit)` 行附近，新增：

```kotlin
    val queryResult by viewModel.queryResult.collectAsState()
    val budgetSet by viewModel.budgetSet.collectAsState()

    LaunchedEffect(Unit) { viewModel.resetSavedState() }
```

并在文件适当位置（voiceText 显示区域之后）添加 query 和 budget 的结果展示（可选，主要通过 TTS + Toast 反馈）。

- [ ] **Step 5: 编译验证**

```bash
"$USERPROFILE/.gradle/wrapper/dists/gradle-9.3.1-bin/e6fpmcitnr2cbhj7h6pdk7btv/gradle-9.3.1/bin/gradle.bat" -p "D:/claude/5.jizhang" compileDebugKotlin 2>&1 | tail -10
```
期望：BUILD SUCCESSFUL

- [ ] **Step 6: 提交**

```bash
git -C "D:/claude/5.jizhang" add "app/src/main/java/com/example/ledger/ui/add/AddTransactionSheet.kt"
git -C "D:/claude/5.jizhang" commit -m "feat: integrate Vosk + IntentEngine + TTS voice agent flow"
```

---

### Task 7: 检查 Repository 层兼容性

**Files:**
- Check: `app/src/main/java/com/example/ledger/domain/repository/TransactionRepository.kt`
- Check: `app/src/main/java/com/example/ledger/domain/model/Budget.kt`

- [ ] **Step 1: 确认 TransactionRepository 接口**

读取 `TransactionRepository`，确认是否有 `updateBudget` 方法。如果没有，需要添加。

- [ ] **Step 2: 确认 Budget entity/model**

读取 `Budget` 相关的 model/entity 文件，确认字段匹配。

- [ ] **Step 3: 如有缺失则补充并编译验证**

- [ ] **Step 4: 提交（如有修改）**

---

### Task 8: 完整构建验证

- [ ] **Step 1: Clean build**

```bash
"$USERPROFILE/.gradle/wrapper/dists/gradle-9.3.1-bin/e6fpmcitnr2cbhj7h6pdk7btv/gradle-9.3.1/bin/gradle.bat" -p "D:/claude/5.jizhang" clean assembleDebug 2>&1 | tail -10
```
期望：BUILD SUCCESSFUL

- [ ] **Step 2: 验证 APK 生成**

```bash
ls -lh "D:/claude/5.jizhang/app/build/outputs/apk/debug/app-debug.apk"
```
期望：APK 文件存在，大小合理（含模型约 60-80MB）

- [ ] **Step 3: 安装到设备手动测试**

```bash
adb install -r "D:/claude/5.jizhang/app/build/outputs/apk/debug/app-debug.apk"
```

手动测试：
1. 权限授予 → 点击麦克风 → 说"午餐花了30" → 期望自动保存并播报"已记餐饮30元"
2. 说"这个月花了多少" → 期望播报本月总支出
3. 说"设置餐饮预算2000" → 期望播报确认

- [ ] **Step 4: 最终提交（如有 lint 修复等）**
