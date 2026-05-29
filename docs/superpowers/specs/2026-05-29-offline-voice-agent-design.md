# 离线语音智能体设计

## 概述

为记账 App 添加全离线语音助手，支持语音记账、查账、预算管理。不依赖 Google 语音服务，无需网络。

## 架构

```
麦克风 → Vosk 离线识别 → 意图引擎 → 动作执行 → TTS 播报
  │           │              │            │
  └──PCM──────┘  text        │      ┌─────┼─────┐
                             │      ↓     ↓     ↓
                          记账/查账/预算  Toast文字反馈
```

## 组件

| 组件 | 技术 | 说明 |
|------|------|------|
| 语音识别 | Vosk Android SDK (vosk-model-small-cn-0.22, ~45MB) | 全离线中文识别 |
| 意图引擎 | 本地规则引擎（正则 + 关键词） | 三大意图，覆盖常见说法 |
| 语音合成 | Android `TextToSpeech` API | 系统内置，离线中文播报 |
| 对话模式 | 单轮语音，一句话一个操作 | 避免复杂多轮状态管理 |

## 交互流程

1. 用户点击弹窗内麦克风按钮
2. 权限检查 → 录音（最长 5 秒，Vad 自动检测结束）
3. Vosk 识别为文字
4. 意图引擎解析意图类型和参数
5. 执行操作（记账保存 / 查询数据库 / 更新预算）
6. TTS 播报结果 + Toast 显示文字

## 意图规则

### 记账意图
匹配关键词：`花了|买了|花掉|用了|支付|付了|消费|记|记一笔`

提取：
- 金额：阿拉伯数字 + 元/块、中文数字
- 分类：关键词映射（饭→餐饮、打车→交通、超市→购物 等）
- 备注：去除金额和分类后的剩余文本

输出：自动保存 Transaction，TTS 播报"已记{分类} ¥{金额}"

### 查账意图
匹配关键词：`花了多少|花了多少钱|用了多少|支出多少|消费多少|汇总|统计|还剩|查|看看|多少`

提取：
- 时间范围：这个月/本月/5月/今天/这周 → 时间区间
- 分类：从分类关键词映射

输出：查询 TransactionRepository，TTS 播报结果，Toast 显示文字

### 预算意图
匹配关键词：`设置.*预算|修改.*预算|预算.*设为|预算.*改成|定.*预算`

提取：
- 分类 + 金额

输出：更新 BudgetEntity，TTS 确认

## 改动文件

| 文件 | 操作 | 说明 |
|------|------|------|
| `app/build.gradle.kts` | 修改 | 添加 Vosk 依赖 |
| `app/src/main/assets/vosk-model-small-cn-0.22/` | 新增 | 中文语音模型文件 |
| `voice/SpeechRecognizerManager.kt` | 重写 | 替换为 Vosk |
| `voice/IntentEngine.kt` | 新增 | 三大意图解析，替代 VoiceInputParser |
| `voice/VoiceInputParser.kt` | 删除 | 被 IntentEngine 替代 |
| `ui/add/AddTransactionSheet.kt` | 修改 | 语音流程改为"识别→意图→执行→播报" |
| `ui/add/AddTransactionViewModel.kt` | 修改 | 新增 query/getBudget/setBudget 方法 |
| `AndroidManifest.xml` | 检查 | 确认 RECORD_AUDIO 权限 |
| `proguard-rules.pro` | 修改 | Vosk 混淆规则 |

## 待定项

- TTS 播报被用户打断时的处理（暂不处理，单轮模式下不太可能）
- 识别置信度阈值：暂定 >0.7 认为有效，<0.7 提示"请再说一遍"
