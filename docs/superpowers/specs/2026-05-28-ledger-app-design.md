# 记账App 设计文档

日期: 2026-05-28  
状态: 设计完成，待评审

---

## 1. 概述

一款极简风格的 Android 记账应用，参考"一本记账"的设计理念。核心功能是通过通知栏监听自动记录微信、支付宝、银行App的消费，同时支持手动快速记账和语音记账。

### 目标用户

初期：个人 + 亲友使用  
后期：上架应用市场，面向公众

---

## 2. 技术栈

| 类别 | 技术选型 |
|------|---------|
| 语言 | Kotlin |
| UI | Jetpack Compose + Material Design 3 |
| 导航 | Navigation Compose |
| 数据库 | Room (SQLite) |
| 依赖注入 | Hilt |
| 图表 | Vico (Compose 原生图表) |
| 语音识别 | Android SpeechRecognizer (离线+在线) |
| 最低版本 | minSdk 26 (Android 8.0) |

---

## 3. 架构

采用 MVVM + Repository 三层架构：

```
┌─────────────────────────────────────────┐
│  UI Layer: Compose Screens + ViewModels  │
├─────────────────────────────────────────┤
│  Domain Layer: Repository Interfaces     │
├─────────────────────────────────────────┤
│  Data Layer: Room DAO + Notification     │
│              Parser + SpeechRecognizer   │
└─────────────────────────────────────────┘
```

- **UI Layer**: Jetpack Compose 声明式 UI，ViewModel 管理 StateFlow 状态
- **Domain Layer**: 纯 Kotlin 的 Repository 接口和 Use Case，不依赖 Android 框架
- **Data Layer**: Room 持久化存储 + NotificationListenerService 后台监听 + SpeechRecognizer 语音输入

---

## 4. 数据模型

### 4.1 核心实体

**Transaction（交易记录）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK) | 自增主键 |
| amount | BigDecimal | 金额，避免浮点精度问题 |
| type | TransactionType | EXPENSE / INCOME |
| description | String | 交易描述 |
| date | Long | 交易时间戳 (epoch millis) |
| source | TransactionSource | WECHAT / ALIPAY / BANK_CARD / MANUAL / VOICE |
| sourceApp | String? | 来源 App 包名 |
| categoryId | Long? | 分类 ID，可为空待分类 |
| note | String? | 用户备注 |
| createdAt | Long | 创建时间戳 |

**Category（分类）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK) | 自增主键 |
| name | String | 分类名称 |
| icon | String | 图标标识 |
| color | String | 颜色代码 |
| type | TransactionType | 支出/收入分类 |
| parentId | Long? | 父分类 ID，支持两级嵌套 |

预设分类：餐饮、交通、购物、娱乐、住房、医疗、教育、收入、其他

**Budget（预算）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK) | 自增主键 |
| categoryId | Long? | null = 总预算，非null = 分类预算 |
| amount | BigDecimal | 预算金额 |
| period | BudgetPeriod | MONTHLY / YEARLY |
| month | Int | 月份 |
| year | Int | 年份 |
| alertPercent | Int | 提醒阈值百分比，默认 80 |

**NotificationRule（通知解析规则）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK) | 自增主键 |
| appPackage | String | 目标 App 包名 |
| appName | String | App 显示名 |
| matchPattern | String | 正则表达式 |
| amountGroup | Int | 金额在正则中的捕获组索引 |
| categoryId | Long? | 默认分类 |
| typeGroup | Int? | 收支类型捕获组索引 |
| priority | Int | 优先级，高优先先匹配 |
| isEnabled | Boolean | 是否启用 |

**Tag（标签）**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK) | 自增主键 |
| name | String | 标签名 |

**TransactionTag（交易-标签关联）**
| 字段 | 类型 | 说明 |
|------|------|------|
| transactionId | Long | 交易 ID |
| tagId | Long | 标签 ID |

---

## 5. 通知解析引擎

### 5.1 处理流程

```
系统通知栏 → NotificationListenerService (后台监听)
  → onNotificationPosted() 提取 appPackage, title, text
  → NotificationClassifier 按包名快速筛选（仅处理已注册的支付/银行App）
  → RuleEngine 逐条正则匹配，提取金额、类型、描述
  → TransactionCreator 去重检查（同App+同金额+5秒内 → 丢弃）
  → 写入 Room 数据库
  → 可选：发送本地通知 "已记录 ¥XX.XX"
```

### 5.2 规则示例

| App | 通知示例 | 正则 |
|-----|---------|------|
| 微信支付 | "微信支付 - ¥36.50 商户：美团外卖" | `微信支付.*[¥￥]\s*([\d,]+\.?\d*)` |
| 支付宝 | "你已成功支付 128.00 元 收款方：星巴克" | `支付\s*([\d,]+\.?\d*)\s*元` |
| 银行App | "您尾号6688卡消费 299.00元 摘要：京东商城" | `消费\s*[¥￥]?\s*([\d,]+\.?\d*)\s*元?` |

### 5.3 容错设计

- **去重**: 同 App + 同金额 + 5秒内重复通知 → 丢弃
- **待处理**: 无法匹配的通知存入 pending_transactions 表，用户手动确认
- **规则开关**: 每条规则可独立启用/禁用
- **自定义规则**: 用户可添加自己的解析规则

---

## 6. 语音记账

### 6.1 流程

```
语音输入 (SpeechRecognizer, 离线优先)
  → 识别文本，如 "午饭花了三十六块五"
  → NLP 解析:
      - 金额提取: 中文数字 + 阿拉伯数字正则 ("三十六块五" → 36.5)
      - 分类推断: 关键字映射 ("午饭" → 餐饮, "打车" → 交通)
      - 描述提取: 取剩余文本
  → BottomSheet 确认界面，用户修改后确认
  → 写入数据库
```

### 6.2 关键字映射表

| 关键字 | 推断分类 |
|--------|---------|
| 饭/餐/外卖/餐厅/面/粉/火锅/烧烤/奶茶/咖啡 | 餐饮 |
| 打车/滴滴/地铁/公交/高铁/机票/加油 | 交通 |
| 超市/淘宝/京东/拼多多/买 | 购物 |
| 电影/KTV/游戏/旅游/景点 | 娱乐 |
| 房租/水电/物业/网费 | 住房 |

---

## 7. 界面设计

### 7.1 导航结构

2 个底部 Tab：

**Tab 1: 账单（首页）**
- 顶部：预算环形进度（总预算 + 本月已花）
- 中上：快捷记账栏（手动记账 + 语音记账入口）
- 主体：按日期分组的时间线交易列表

**Tab 2: 我的**
- 统计报表区（分类饼图 + 月度趋势图，可点击钻取）
- 通知监听状态 & 授权引导
- 解析规则管理
- 分类管理
- 语音记账设置
- 数据备份
- 关于

### 7.2 设计风格（一本记账风格）

- **极简配色**: 白底为主，少量品牌色点缀，分类图标用柔和色彩区分
- **预算环**: 环形进度指示器，绿色→橙色→红色渐变
- **快速记账**: 输入金额 → 选分类 → 确认，3秒完成
- **时间线列表**: 按日期分组，简洁的左侧图标+金额，右对齐显示
- **手势操作**: 左滑删除，长按编辑

### 7.3 手动记账流程

1. 点击"记一笔"区域，键盘自动弹出
2. 输入金额（默认聚焦金额输入框）
3. 选择分类图标
4. 可选：备注、修改日期
5. 点击确认 → 写入数据库

### 7.4 语音记账流程

1. FAB 展开 → 点击语音记账
2. 弹出语音识别界面，显示"正在听..."
3. 用户说出消费信息
4. 语音转文字 → NLP 提取金额/分类/描述
5. BottomSheet 展示解析结果，用户可修改
6. 确认 → 写入数据库

---

## 8. 数据存储策略

- **主存储**: Room (SQLite)，数据仅存本地，完全离线可用
- **预留云同步接口**: Repository 层为接口，后期可切换为 Firebase Firestore 或自建后端
- **备份**: 手动导出 SQLite 文件或 JSON，后期加自动备份到 Google Drive

---

## 9. 权限需求

| 权限 | 用途 | 授权方式 |
|------|------|---------|
| Notification Listener | 监听支付通知 | 系统设置手动开启 |
| RECORD_AUDIO | 语音记账 | 运行时弹窗授权 |
| INTERNET | 预留云同步 | 默认授予 |

---

## 10. 项目结构

```
app/
├── src/main/java/com/example/ledger/
│   ├── LedgerApp.kt                    // Application, Hilt 入口
│   ├── MainActivity.kt                 // 单 Activity
│   │
│   ├── ui/
│   │   ├── navigation/
│   │   │   └── AppNavigation.kt        // Navigation Compose 路由
│   │   ├── bill/                        // 账单 Tab
│   │   │   ├── BillScreen.kt
│   │   │   └── BillViewModel.kt
│   │   ├── add/                         // 记账（手动+语音）
│   │   │   ├── AddTransactionSheet.kt
│   │   │   ├── VoiceInputSheet.kt
│   │   │   └── AddTransactionViewModel.kt
│   │   ├── profile/                     // 我的 Tab
│   │   │   ├── ProfileScreen.kt
│   │   │   └── ProfileViewModel.kt
│   │   ├── stats/                       // 统计组件
│   │   │   ├── PieChart.kt
│   │   │   ├── TrendChart.kt
│   │   │   └── StatsViewModel.kt
│   │   └── components/                  // 通用组件
│   │       ├── TransactionItem.kt
│   │       ├── BudgetRing.kt
│   │       └── CategoryIcon.kt
│   │
│   ├── domain/
│   │   ├── model/                       // 领域模型
│   │   │   ├── Transaction.kt
│   │   │   ├── Category.kt
│   │   │   ├── Budget.kt
│   │   │   └── NotificationRule.kt
│   │   ├── repository/                  // Repository 接口
│   │   │   ├── TransactionRepository.kt
│   │   │   ├── CategoryRepository.kt
│   │   │   ├── BudgetRepository.kt
│   │   │   └── NotificationRuleRepository.kt
│   │   └── usecase/                     // 用例
│   │       ├── AddTransactionUseCase.kt
│   │       ├── GetTransactionsUseCase.kt
│   │       └── ParseVoiceInputUseCase.kt
│   │
│   ├── data/
│   │   ├── local/
│   │   │   ├── AppDatabase.kt           // Room 数据库
│   │   │   ├── dao/
│   │   │   │   ├── TransactionDao.kt
│   │   │   │   ├── CategoryDao.kt
│   │   │   │   ├── BudgetDao.kt
│   │   │   │   └── NotificationRuleDao.kt
│   │   │   └── entity/
│   │   │       ├── TransactionEntity.kt
│   │   │       ├── CategoryEntity.kt
│   │   │       ├── BudgetEntity.kt
│   │   │       ├── NotificationRuleEntity.kt
│   │   │       ├── TagEntity.kt
│   │   │       └── TransactionTagEntity.kt
│   │   ├── repository/                  // Repository 实现
│   │   │   ├── TransactionRepositoryImpl.kt
│   │   │   ├── CategoryRepositoryImpl.kt
│   │   │   ├── BudgetRepositoryImpl.kt
│   │   │   └── NotificationRuleRepositoryImpl.kt
│   │   └── notification/
│   │       ├── LedgerNotificationService.kt  // NotificationListenerService
│   │       ├── NotificationClassifier.kt     // 通知分类器
│   │       ├── RuleEngine.kt                 // 规则引擎
│   │       └── TransactionCreator.kt         // 交易创建器
│   │
│   ├── voice/
│   │   ├── SpeechRecognizerManager.kt   // 语音识别管理
│   │   └── VoiceInputParser.kt          // 语音文本解析
│   │
│   └── di/
│       ├── AppModule.kt                 // Hilt 全局模块
│       ├── DatabaseModule.kt            // 数据库模块
│       └── RepositoryModule.kt          // Repository 绑定
```

---

## 11. 里程碑

### M1: 核心数据 + 手动记账 (MVP)
- Room 数据库搭建
- 交易 CRUD
- 手动记账界面 (输入金额 → 选分类 → 确认)
- 交易列表展示

### M2: 自动记账
- NotificationListenerService
- 通知解析规则引擎
- 预置微信/支付宝/银行规则
- 自动记账

### M3: 预算 + 统计
- 预算环形进度
- 分类饼图 + 趋势折线图
- 预算超支提醒

### M4: 语音记账
- SpeechRecognizer 集成
- 语音文本 NLP 解析
- 确认界面

### M5: 完善 + 上架准备
- 分类管理
- 数据备份
- 隐私政策
- 应用市场合规
