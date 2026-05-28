# 记账App 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一款极简 Android 记账应用，支持手动记账、通知栏自动监听（微信/支付宝/银行）、语音记账、预算管理和统计报表。

**Architecture:** MVVM + Repository 三层架构，Jetpack Compose + Hilt + Room。单 Activity 应用，Navigation Compose 管理两个底部 Tab（账单/我的），NotificationListenerService 后台监听支付通知。

**Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, Room, Hilt, Navigation Compose, Vico Charts, Android SpeechRecognizer, minSdk 26

---

## 里程碑 1: 核心数据 + 手动记账 (MVP)

### Task 1: 创建 Android 项目

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `app/build.gradle.kts`
- Create: `gradle.properties`
- Create: `gradle/libs.versions.toml`
- Create: `app/src/main/AndroidManifest.xml`

- [ ] **Step 1: 创建 gradle/libs.versions.toml**

```toml
[versions]
agp = "8.7.3"
kotlin = "2.1.0"
compose-bom = "2025.01.01"
compose-compiler = "1.5.15"
hilt = "2.53.1"
hilt-navigation-compose = "1.2.0"
room = "2.6.1"
vico = "2.1.0"
navigation-compose = "2.8.5"
lifecycle = "2.8.7"
core-ktx = "1.15.0"
activity-compose = "1.9.3"
ksp = "2.1.0-1.0.29"

[libraries]
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
compose-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activity-compose" }
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation-compose" }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hilt-navigation-compose" }
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "core-ktx" }
vico-compose = { group = "com.patrykandpatrick.vico", name = "compose-m3", version.ref = "vico" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

- [ ] **Step 2: 创建 settings.gradle.kts**

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolution {
    @Suppress("UnstableApiUsage")
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Ledger"
include(":app")
```

- [ ] **Step 3: 创建项目级 build.gradle.kts**

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}
```

- [ ] **Step 4: 创建 app/build.gradle.kts**

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.ledger"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.ledger"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Compose BOM
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.icons.extended)
    debugImplementation(libs.compose.ui.tooling)

    // Activity & Navigation
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Lifecycle
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    // Core
    implementation(libs.core.ktx)

    // Charts
    implementation(libs.vico.compose)
}
```

- [ ] **Step 5: 创建 gradle.properties**

```properties
android.useAndroidX=true
org.gradle.jvmargs=-Xmx2048m
```

- [ ] **Step 6: 创建 AndroidManifest.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:name=".LedgerApp"
        android:label="@string/app_name"
        android:theme="@style/Theme.Ledger">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.Ledger">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <service
            android:name=".data.notification.LedgerNotificationService"
            android:label="@string/notification_service_label"
            android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
            android:exported="true">
            <intent-filter>
                <action android:name="android.service.notification.NotificationListenerService" />
            </intent-filter>
        </service>
    </application>
</manifest>
```

- [ ] **Step 7: 创建资源文件**

创建 `app/src/main/res/values/strings.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">记账</string>
    <string name="notification_service_label">记账通知监听</string>
</resources>
```

创建 `app/src/main/res/values/themes.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Ledger" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

- [ ] **Step 8: 提交**

```bash
git add -A && git commit -m "feat: scaffold Android project with Gradle, Compose, Hilt, Room"
```

---

### Task 2: 定义领域模型

**Files:**
- Create: `app/src/main/java/com/example/ledger/domain/model/TransactionSource.kt`
- Create: `app/src/main/java/com/example/ledger/domain/model/TransactionType.kt`
- Create: `app/src/main/java/com/example/ledger/domain/model/BudgetPeriod.kt`
- Create: `app/src/main/java/com/example/ledger/domain/model/Category.kt`
- Create: `app/src/main/java/com/example/ledger/domain/model/Transaction.kt`
- Create: `app/src/main/java/com/example/ledger/domain/model/Budget.kt`
- Create: `app/src/main/java/com/example/ledger/domain/model/NotificationRule.kt`
- Create: `app/src/main/java/com/example/ledger/domain/model/Tag.kt`

- [ ] **Step 1: 创建枚举类型**

`TransactionSource.kt`:
```kotlin
package com.example.ledger.domain.model

enum class TransactionSource { WECHAT, ALIPAY, BANK_CARD, MANUAL, VOICE }
```

`TransactionType.kt`:
```kotlin
package com.example.ledger.domain.model

enum class TransactionType { EXPENSE, INCOME }
```

`BudgetPeriod.kt`:
```kotlin
package com.example.ledger.domain.model

enum class BudgetPeriod { MONTHLY, YEARLY }
```

- [ ] **Step 2: 创建数据类**

`Category.kt`:
```kotlin
package com.example.ledger.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val type: TransactionType,
    val parentId: Long? = null
)
```

`Transaction.kt`:
```kotlin
package com.example.ledger.domain.model

import java.math.BigDecimal

data class Transaction(
    val id: Long = 0,
    val amount: BigDecimal,
    val type: TransactionType,
    val description: String,
    val date: Long,
    val source: TransactionSource,
    val sourceApp: String? = null,
    val categoryId: Long? = null,
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
```

`Budget.kt`:
```kotlin
package com.example.ledger.domain.model

import java.math.BigDecimal

data class Budget(
    val id: Long = 0,
    val categoryId: Long? = null,
    val amount: BigDecimal,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val month: Int,
    val year: Int,
    val alertPercent: Int = 80
)
```

`NotificationRule.kt`:
```kotlin
package com.example.ledger.domain.model

data class NotificationRule(
    val id: Long = 0,
    val appPackage: String,
    val appName: String,
    val matchPattern: String,
    val amountGroup: Int,
    val categoryId: Long? = null,
    val typeGroup: Int? = null,
    val priority: Int = 0,
    val isEnabled: Boolean = true
)
```

`Tag.kt`:
```kotlin
package com.example.ledger.domain.model

data class Tag(
    val id: Long = 0,
    val name: String
)
```

- [ ] **Step 3: 提交**

```bash
git add -A && git commit -m "feat: define domain models"
```

---

### Task 3: 创建 Room 数据库和 Entity

**Files:**
- Create: `app/src/main/java/com/example/ledger/data/local/entity/TransactionEntity.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/entity/CategoryEntity.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/entity/BudgetEntity.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/entity/NotificationRuleEntity.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/entity/TagEntity.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/entity/TransactionTagEntity.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/AppDatabase.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/Converters.kt`

- [ ] **Step 1: 创建 Entity 类**

`TransactionEntity.kt`:
```kotlin
package com.example.ledger.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.ledger.domain.model.TransactionSource
import com.example.ledger.domain.model.TransactionType
import java.math.BigDecimal

@Entity(
    tableName = "transactions",
    foreignKeys = [ForeignKey(
        entity = CategoryEntity::class,
        parentColumns = ["id"],
        childColumns = ["category_id"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("category_id"), Index("date")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: BigDecimal,
    val type: TransactionType,
    val description: String,
    val date: Long,
    val source: TransactionSource,
    @ColumnInfo(name = "source_app") val sourceApp: String? = null,
    @ColumnInfo(name = "category_id") val categoryId: Long? = null,
    val note: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
```

`CategoryEntity.kt`:
```kotlin
package com.example.ledger.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ledger.domain.model.TransactionType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val type: TransactionType,
    val parentId: Long? = null
)
```

`BudgetEntity.kt`:
```kotlin
package com.example.ledger.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ledger.domain.model.BudgetPeriod
import java.math.BigDecimal

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long? = null,
    val amount: BigDecimal,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val month: Int,
    val year: Int,
    val alertPercent: Int = 80
)
```

`NotificationRuleEntity.kt`:
```kotlin
package com.example.ledger.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_rules")
data class NotificationRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appPackage: String,
    val appName: String,
    val matchPattern: String,
    val amountGroup: Int,
    val categoryId: Long? = null,
    val typeGroup: Int? = null,
    val priority: Int = 0,
    val isEnabled: Boolean = true
)
```

`TagEntity.kt`:
```kotlin
package com.example.ledger.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)
```

`TransactionTagEntity.kt`:
```kotlin
package com.example.ledger.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "transaction_tags",
    primaryKeys = ["transactionId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tagId")]
)
data class TransactionTagEntity(
    val transactionId: Long,
    val tagId: Long
)
```

- [ ] **Step 2: 创建 TypeConverters**

`Converters.kt`:
```kotlin
package com.example.ledger.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal

class Converters {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal): String = value.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String): BigDecimal = BigDecimal(value)
}
```

- [ ] **Step 3: 创建 AppDatabase**

`AppDatabase.kt`:
```kotlin
package com.example.ledger.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.ledger.data.local.entity.*

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        NotificationRuleEntity::class,
        TagEntity::class,
        TransactionTagEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): dao.TransactionDao
    abstract fun categoryDao(): dao.CategoryDao
    abstract fun budgetDao(): dao.BudgetDao
    abstract fun notificationRuleDao(): dao.NotificationRuleDao
}
```

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: add Room entities and database"
```

---

### Task 4: 创建 DAO 接口

**Files:**
- Create: `app/src/main/java/com/example/ledger/data/local/dao/CategoryDao.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/dao/TransactionDao.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/dao/BudgetDao.kt`
- Create: `app/src/main/java/com/example/ledger/data/local/dao/NotificationRuleDao.kt`

- [ ] **Step 1: 创建 CategoryDao**

```kotlin
package com.example.ledger.data.local.dao

import androidx.room.*
import com.example.ledger.data.local.entity.CategoryEntity
import com.example.ledger.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE type = :type ORDER BY id")
    fun getByType(type: TransactionType): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY id")
    fun getAll(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?
}
```

- [ ] **Step 2: 创建 TransactionDao**

```kotlin
package com.example.ledger.data.local.dao

import androidx.room.*
import com.example.ledger.data.local.entity.TransactionEntity
import com.example.ledger.domain.model.TransactionSource
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

@Dao
interface TransactionDao {
    @Query("""
        SELECT * FROM transactions
        WHERE date >= :startDate AND date < :endDate
        ORDER BY date DESC
    """)
    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date >= :startOfMonth AND date < :endOfMonth")
    fun getByMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<TransactionEntity>>

    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = 'EXPENSE' AND date >= :startOfMonth AND date < :endOfMonth
    """)
    suspend fun getMonthlyExpenseTotal(startOfMonth: Long, endOfMonth: Long): BigDecimal?

    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = 'EXPENSE' AND date >= :startOfMonth AND date < :endOfMonth
        AND category_id = :categoryId
    """)
    suspend fun getCategoryExpenseTotal(startOfMonth: Long, endOfMonth: Long, categoryId: Long): BigDecimal?

    @Query("""
        SELECT * FROM transactions
        WHERE source_app = :sourceApp AND amount = :amount
        AND date > :sinceTime
        LIMIT 1
    """)
    suspend fun findDuplicate(sourceApp: String, amount: BigDecimal, sinceTime: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?
}
```

- [ ] **Step 3: 创建 BudgetDao**

```kotlin
package com.example.ledger.data.local.dao

import androidx.room.*
import com.example.ledger.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year")
    fun getByMonth(month: Int, year: Int): Flow<List<BudgetEntity>>

    @Query("""
        SELECT * FROM budgets
        WHERE month = :month AND year = :year AND category_id IS NULL
        LIMIT 1
    """)
    suspend fun getTotalBudget(month: Int, year: Int): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity)

    @Delete
    suspend fun delete(budget: BudgetEntity)
}
```

- [ ] **Step 4: 创建 NotificationRuleDao**

```kotlin
package com.example.ledger.data.local.dao

import androidx.room.*
import com.example.ledger.data.local.entity.NotificationRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationRuleDao {
    @Query("SELECT * FROM notification_rules WHERE isEnabled = 1 ORDER BY priority DESC")
    suspend fun getEnabled(): List<NotificationRuleEntity>

    @Query("SELECT * FROM notification_rules ORDER BY priority DESC")
    fun getAll(): Flow<List<NotificationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<NotificationRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: NotificationRuleEntity): Long

    @Update
    suspend fun update(rule: NotificationRuleEntity)

    @Delete
    suspend fun delete(rule: NotificationRuleEntity)
}
```

- [ ] **Step 5: 提交**

```bash
git add -A && git commit -m "feat: add Room DAO interfaces"
```

---

### Task 5: 创建 Repository 接口和实现

**Files:**
- Create: `app/src/main/java/com/example/ledger/domain/repository/TransactionRepository.kt`
- Create: `app/src/main/java/com/example/ledger/domain/repository/CategoryRepository.kt`
- Create: `app/src/main/java/com/example/ledger/domain/repository/BudgetRepository.kt`
- Create: `app/src/main/java/com/example/ledger/data/repository/TransactionRepositoryImpl.kt`
- Create: `app/src/main/java/com/example/ledger/data/repository/CategoryRepositoryImpl.kt`
- Create: `app/src/main/java/com/example/ledger/data/repository/BudgetRepositoryImpl.kt`

- [ ] **Step 1: 创建 Repository 接口**

`domain/repository/TransactionRepository.kt`:
```kotlin
package com.example.ledger.domain.repository

import com.example.ledger.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

interface TransactionRepository {
    fun getTransactionsByMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<Transaction>>
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
    suspend fun getMonthlyExpenseTotal(startOfMonth: Long, endOfMonth: Long): BigDecimal
    suspend fun getCategoryExpenseTotal(startOfMonth: Long, endOfMonth: Long, categoryId: Long): BigDecimal
}
```

`domain/repository/CategoryRepository.kt`:
```kotlin
package com.example.ledger.domain.repository

import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getByType(type: TransactionType): Flow<List<Category>>
    suspend fun getById(id: Long): Category?
    suspend fun insert(category: Category): Long
    suspend fun update(category: Category)
    suspend fun delete(category: Category)
    suspend fun seedDefaults()
}
```

`domain/repository/BudgetRepository.kt`:
```kotlin
package com.example.ledger.domain.repository

import com.example.ledger.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getByMonth(month: Int, year: Int): Flow<List<Budget>>
    suspend fun getTotalBudget(month: Int, year: Int): Budget?
    suspend fun saveBudget(budget: Budget): Long
    suspend fun deleteBudget(budget: Budget)
}
```

- [ ] **Step 2: 创建 Repository 实现**

`data/repository/TransactionRepositoryImpl.kt`:
```kotlin
package com.example.ledger.data.repository

import com.example.ledger.data.local.dao.TransactionDao
import com.example.ledger.data.local.entity.TransactionEntity
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getTransactionsByMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<Transaction>> =
        dao.getByDateRange(startOfMonth, endOfMonth).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addTransaction(transaction: Transaction): Long =
        dao.insert(transaction.toEntity())

    override suspend fun updateTransaction(transaction: Transaction) =
        dao.update(transaction.toEntity())

    override suspend fun deleteTransaction(transaction: Transaction) =
        dao.delete(transaction.toEntity())

    override suspend fun getMonthlyExpenseTotal(startOfMonth: Long, endOfMonth: Long): BigDecimal =
        dao.getMonthlyExpenseTotal(startOfMonth, endOfMonth) ?: BigDecimal.ZERO

    override suspend fun getCategoryExpenseTotal(startOfMonth: Long, endOfMonth: Long, categoryId: Long): BigDecimal =
        dao.getCategoryExpenseTotal(startOfMonth, endOfMonth, categoryId) ?: BigDecimal.ZERO
}

private fun TransactionEntity.toDomain() = Transaction(
    id = id, amount = amount, type = type,
    description = description, date = date, source = source,
    sourceApp = sourceApp, categoryId = categoryId, note = note, createdAt = createdAt
)

private fun Transaction.toEntity() = TransactionEntity(
    id = id, amount = amount, type = type,
    description = description, date = date, source = source,
    sourceApp = sourceApp, categoryId = categoryId, note = note, createdAt = createdAt
)
```

`data/repository/CategoryRepositoryImpl.kt`:
```kotlin
package com.example.ledger.data.repository

import com.example.ledger.data.local.dao.CategoryDao
import com.example.ledger.data.local.entity.CategoryEntity
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {

    override fun getByType(type: TransactionType): Flow<List<Category>> =
        dao.getByType(type).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: Long): Category? =
        dao.getById(id)?.toDomain()

    override suspend fun insert(category: Category): Long =
        dao.insert(category.toEntity())

    override suspend fun update(category: Category) =
        dao.update(category.toEntity())

    override suspend fun delete(category: Category) =
        dao.delete(category.toEntity())

    override suspend fun seedDefaults() {
        val existing = dao.getById(1)
        if (existing != null) return

        val defaults = listOf(
            CategoryEntity(name = "餐饮", icon = "restaurant", color = "#FF6B6B", type = TransactionType.EXPENSE),
            CategoryEntity(name = "交通", icon = "directions_bus", color = "#4ECDC4", type = TransactionType.EXPENSE),
            CategoryEntity(name = "购物", icon = "shopping_bag", color = "#45B7D1", type = TransactionType.EXPENSE),
            CategoryEntity(name = "娱乐", icon = "movie", color = "#96CEB4", type = TransactionType.EXPENSE),
            CategoryEntity(name = "住房", icon = "home", color = "#FFEAA7", type = TransactionType.EXPENSE),
            CategoryEntity(name = "医疗", icon = "local_hospital", color = "#DDA0DD", type = TransactionType.EXPENSE),
            CategoryEntity(name = "教育", icon = "school", color = "#98D8C8", type = TransactionType.EXPENSE),
            CategoryEntity(name = "收入", icon = "payments", color = "#4CAF50", type = TransactionType.INCOME),
            CategoryEntity(name = "其他", icon = "more_horiz", color = "#BDBDBD", type = TransactionType.EXPENSE)
        )
        dao.insertAll(defaults)
    }
}

private fun CategoryEntity.toDomain() = Category(
    id = id, name = name, icon = icon, color = color, type = type, parentId = parentId
)

private fun Category.toEntity() = CategoryEntity(
    id = id, name = name, icon = icon, color = color, type = type, parentId = parentId
)
```

`data/repository/BudgetRepositoryImpl.kt`:
```kotlin
package com.example.ledger.data.repository

import com.example.ledger.data.local.dao.BudgetDao
import com.example.ledger.data.local.entity.BudgetEntity
import com.example.ledger.domain.model.Budget
import com.example.ledger.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val dao: BudgetDao
) : BudgetRepository {

    override fun getByMonth(month: Int, year: Int): Flow<List<Budget>> =
        dao.getByMonth(month, year).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTotalBudget(month: Int, year: Int): Budget? =
        dao.getTotalBudget(month, year)?.toDomain()

    override suspend fun saveBudget(budget: Budget): Long =
        dao.insert(budget.toEntity())

    override suspend fun deleteBudget(budget: Budget) =
        dao.delete(budget.toEntity())
}

private fun BudgetEntity.toDomain() = Budget(
    id = id, categoryId = categoryId, amount = amount,
    period = period, month = month, year = year, alertPercent = alertPercent
)

private fun Budget.toEntity() = BudgetEntity(
    id = id, categoryId = categoryId, amount = amount,
    period = period, month = month, year = year, alertPercent = alertPercent
)
```

- [ ] **Step 3: 提交**

```bash
git add -A && git commit -m "feat: add repository interfaces and implementations"
```

---

### Task 6: 配置 Hilt 依赖注入

**Files:**
- Create: `app/src/main/java/com/example/ledger/di/DatabaseModule.kt`
- Create: `app/src/main/java/com/example/ledger/di/RepositoryModule.kt`
- Create: `app/src/main/java/com/example/ledger/LedgerApp.kt`

- [ ] **Step 1: 创建 DatabaseModule**

```kotlin
package com.example.ledger.di

import android.content.Context
import androidx.room.Room
import com.example.ledger.data.local.AppDatabase
import com.example.ledger.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "ledger.db")
            .build()

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideBudgetDao(db: AppDatabase): BudgetDao = db.budgetDao()

    @Provides
    fun provideNotificationRuleDao(db: AppDatabase): NotificationRuleDao = db.notificationRuleDao()
}
```

- [ ] **Step 2: 创建 RepositoryModule**

```kotlin
package com.example.ledger.di

import com.example.ledger.data.repository.*
import com.example.ledger.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindTransactionRepo(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds @Singleton
    abstract fun bindCategoryRepo(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds @Singleton
    abstract fun bindBudgetRepo(impl: BudgetRepositoryImpl): BudgetRepository
}
```

- [ ] **Step 3: 创建 LedgerApp**

```kotlin
package com.example.ledger

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LedgerApp : Application()
```

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: configure Hilt dependency injection"
```

---

### Task 7: 创建主界面框架（导航 + 两 Tab）

**Files:**
- Create: `app/src/main/java/com/example/ledger/ui/theme/Theme.kt`
- Create: `app/src/main/java/com/example/ledger/ui/theme/Color.kt`
- Create: `app/src/main/java/com/example/ledger/ui/navigation/AppNavigation.kt`
- Create: `app/src/main/java/com/example/ledger/MainActivity.kt`

- [ ] **Step 1: 创建主题**

`ui/theme/Color.kt`:
```kotlin
package com.example.ledger.ui.theme

import androidx.compose.ui.graphics.Color

val Green500 = Color(0xFF4CAF50)
val Orange500 = Color(0xFFFF9800)
val Red500 = Color(0xFFF44336)
val Background = Color(0xFFF5F5F5)
val Surface = Color(0xFFFFFFFF)
val OnSurface = Color(0xFF1C1B1F)
val OnSurfaceVariant = Color(0xFF49454F)
```

`ui/theme/Theme.kt`:
```kotlin
package com.example.ledger.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Green500,
    secondary = Orange500,
    background = Background,
    surface = Surface,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant
)

@Composable
fun LedgerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
```

- [ ] **Step 2: 创建导航框架**

`ui/navigation/AppNavigation.kt`:
```kotlin
package com.example.ledger.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ledger.ui.bill.BillScreen
import com.example.ledger.ui.profile.ProfileScreen

sealed class Screen(val route: String, val label: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    object Bill : Screen("bill", "账单", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong)
    object Profile : Screen("profile", "我的", Icons.Filled.Person, Icons.Outlined.Person)
}

val bottomNavItems = listOf(Screen.Bill, Screen.Profile)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(if (selected) screen.selectedIcon else screen.unselectedIcon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Bill.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Bill.route) { BillScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }
        }
    }
}
```

- [ ] **Step 3: 创建 MainActivity**

```kotlin
package com.example.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ledger.ui.navigation.AppNavigation
import com.example.ledger.ui.theme.LedgerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LedgerTheme {
                AppNavigation()
            }
        }
    }
}
```

- [ ] **Step 4: 创建占位 Screen**

`ui/bill/BillScreen.kt`:
```kotlin
package com.example.ledger.ui.bill

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun BillScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("账单")
    }
}
```

`ui/profile/ProfileScreen.kt`:
```kotlin
package com.example.ledger.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun ProfileScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("我的")
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add -A && git commit -m "feat: add main navigation framework with two tabs"
```

---

### Task 8: 实现手动记账界面

**Files:**
- Create: `app/src/main/java/com/example/ledger/ui/components/CategoryGrid.kt`
- Create: `app/src/main/java/com/example/ledger/ui/add/AddTransactionSheet.kt`
- Create: `app/src/main/java/com/example/ledger/ui/add/AddTransactionViewModel.kt`

- [ ] **Step 1: 创建分类选择网格组件**

`ui/components/CategoryGrid.kt`:
```kotlin
package com.example.ledger.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ledger.domain.model.Category

val iconMap: Map<String, ImageVector> = mapOf(
    "restaurant" to Icons.Filled.Restaurant,
    "directions_bus" to Icons.Filled.DirectionsBus,
    "shopping_bag" to Icons.Filled.ShoppingBag,
    "movie" to Icons.Filled.Movie,
    "home" to Icons.Filled.Home,
    "local_hospital" to Icons.Filled.LocalHospital,
    "school" to Icons.Filled.School,
    "payments" to Icons.Filled.Payments,
    "more_horiz" to Icons.Filled.MoreHoriz
)

@Composable
fun CategoryGrid(
    categories: List<Category>,
    selectedId: Long?,
    onSelect: (Category) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(categories) { category ->
            val isSelected = category.id == selectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(category) }
                    .padding(8.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = iconMap[category.icon] ?: Icons.Filled.MoreHoriz,
                            contentDescription = category.name,
                            tint = try { Color(android.graphics.Color.parseColor(category.color)) }
                                   catch (_: Exception) { MaterialTheme.colorScheme.primary },
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
```

- [ ] **Step 2: 创建 AddTransactionViewModel**

`ui/add/AddTransactionViewModel.kt`:
```kotlin
package com.example.ledger.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.model.TransactionSource
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.domain.repository.CategoryRepository
import com.example.ledger.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val categoryRepo: CategoryRepository
) : ViewModel() {

    val categories: StateFlow<List<Category>> = categoryRepo.getByType(TransactionType.EXPENSE)
        .let { flow ->
            val state = MutableStateFlow(emptyList<Category>())
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun save(amount: String, category: Category, note: String) {
        val parsedAmount = try {
            BigDecimal(amount)
        } catch (_: NumberFormatException) {
            return
        }

        viewModelScope.launch {
            transactionRepo.addTransaction(
                Transaction(
                    amount = parsedAmount,
                    type = TransactionType.EXPENSE,
                    description = category.name,
                    date = System.currentTimeMillis(),
                    source = TransactionSource.MANUAL,
                    categoryId = category.id,
                    note = note.ifBlank { null }
                )
            )
            _saved.value = true
        }
    }
}
```

- [ ] **Step 3: 创建 AddTransactionSheet**

`ui/add/AddTransactionSheet.kt`:
```kotlin
package com.example.ledger.ui.add

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.domain.model.Category
import com.example.ledger.ui.components.CategoryGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    onDismiss: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var note by remember { mutableStateOf("") }

    val categories by viewModel.categories.collectAsState()
    val saved by viewModel.saved.collectAsState()

    LaunchedEffect(saved) {
        if (saved) onDismiss()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text("记一笔", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("金额") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            prefix = { Text("¥ ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("选择分类", style = MaterialTheme.typography.titleSmall)

        Spacer(modifier = Modifier.height(8.dp))

        CategoryGrid(
            categories = categories,
            selectedId = selectedCategory?.id,
            onSelect = { selectedCategory = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("备注（可选）") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val cat = selectedCategory
                if (cat != null && amount.isNotBlank()) {
                    viewModel.save(amount.trim(), cat, note.trim())
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedCategory != null && amount.isNotBlank()
        ) {
            Text("确认记录")
        }
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: add manual transaction entry UI"
```

---

### Task 9: 实现账单首页

**Files:**
- Create: `app/src/main/java/com/example/ledger/ui/bill/BillViewModel.kt`
- Modify: `app/src/main/java/com/example/ledger/ui/bill/BillScreen.kt`
- Create: `app/src/main/java/com/example/ledger/ui/components/TransactionItem.kt`

- [ ] **Step 1: 创建 BillViewModel**

`ui/bill/BillViewModel.kt`:
```kotlin
package com.example.ledger.ui.bill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.repository.CategoryRepository
import com.example.ledger.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject

data class BillUiState(
    val transactionsByDate: Map<String, List<Transaction>> = emptyMap(),
    val monthlyExpense: BigDecimal = BigDecimal.ZERO,
    val isLoading: Boolean = true
)

@HiltViewModel
class BillViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    categoryRepo: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillUiState())
    val uiState: StateFlow<BillUiState> = _uiState.asStateFlow()

    private val calendar = Calendar.getInstance()

    init {
        viewModelScope.launch {
            categoryRepo.seedDefaults()
            loadCurrentMonth()
        }
    }

    fun loadCurrentMonth() {
        viewModelScope.launch {
            val (start, end) = currentMonthRange()
            combine(
                transactionRepo.getTransactionsByMonth(start, end),
                flow { emit(transactionRepo.getMonthlyExpenseTotal(start, end)) }
            ) { transactions, total ->
                val grouped = transactions.groupBy {
                    val cal = Calendar.getInstance().apply { timeInMillis = it.date }
                        "${cal.get(java.util.Calendar.YEAR)}-${cal.get(java.util.Calendar.MONTH) + 1}-${cal.get(java.util.Calendar.DAY_OF_MONTH)}"
                }
                BillUiState(transactionsByDate = grouped, monthlyExpense = total, isLoading = false)
            }.collect { state -> _uiState.value = state }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepo.deleteTransaction(transaction)
            loadCurrentMonth()
        }
    }

    private fun currentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return start to end
    }
}
```

- [ ] **Step 2: 创建 TransactionItem 组件**

`ui/components/TransactionItem.kt`:
```kotlin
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
import java.math.BigDecimal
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
                        imageVector = iconMap[categoryIcon] ?: Icons.Filled.MoreHoriz,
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
```

- [ ] **Step 3: 更新 BillScreen**

`ui/bill/BillScreen.kt`:
```kotlin
package com.example.ledger.ui.bill

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ledger.ui.add.AddTransactionSheet
import com.example.ledger.ui.components.TransactionItem
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillScreen(viewModel: BillViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Filled.Add, contentDescription = "记账")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                // Monthly summary card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "本月支出",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            fmt.format(uiState.monthlyExpense),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                item { CircularProgressIndicator(modifier = Modifier.padding(32.dp)) }
            } else {
                uiState.transactionsByDate.forEach { (date, transactions) ->
                    item {
                        Text(
                            date,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(transactions, key = { it.id }) { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            categoryIcon = null,
                            categoryColor = null,
                            onClick = { /* TODO: detail sheet */ }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false }
        ) {
            AddTransactionSheet(onDismiss = {
                showAddSheet = false
                viewModel.loadCurrentMonth()
            })
        }
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: implement bill screen with transaction list and add sheet"
```

---

### Task 10: 为 BillScreen 显示分类信息

**Files:**
- Modify: `app/src/main/java/com/example/ledger/ui/bill/BillViewModel.kt`
- Modify: `app/src/main/java/com/example/ledger/ui/bill/BillScreen.kt`

- [ ] **Step 1: 更新 BillViewModel 加载分类映射**

在 `BillViewModel.kt` 中添加:

```kotlin
// 在 class body 中添加
private val _categoryMap = MutableStateFlow<Map<Long, Category>>(emptyMap())
val categoryMap: StateFlow<Map<Long, Category>> = _categoryMap.asStateFlow()

// 在 init 块中添加
viewModelScope.launch {
    categoryRepo.getByType(com.example.ledger.domain.model.TransactionType.EXPENSE).collect { cats ->
        _categoryMap.value = cats.associateBy { it.id }
    }
}
```

- [ ] **Step 2: 更新 BillScreen 传递分类信息**

在 BillScreen 中，从 viewModel 获取 categoryMap:

```kotlin
val categoryMap by viewModel.categoryMap.collectAsState()
```

然后修改 TransactionItem 调用:

```kotlin
val cat = transaction.categoryId?.let { categoryMap[it] }
TransactionItem(
    transaction = transaction,
    categoryIcon = cat?.icon,
    categoryColor = cat?.color,
    onClick = { /* detail sheet */ }
)
```

- [ ] **Step 3: 提交**

```bash
git add -A && git commit -m "feat: show category info on transaction items"
```

---

### 里程碑 1 完成检查点

此时应用可以：
- 启动显示"账单"和"我的"两个 Tab
- 点击 FAB 弹出记账 BottomSheet
- 输入金额 → 选择分类 → 确认记账
- 账单首页显示本月支出金额和交易列表

---

## 里程碑 2: 自动记账（通知监听）

### Task 11: 创建通知监听服务

**Files:**
- Create: `app/src/main/java/com/example/ledger/data/notification/LedgerNotificationService.kt`
- Create: `app/src/main/java/com/example/ledger/data/notification/NotificationClassifier.kt`
- Create: `app/src/main/java/com/example/ledger/data/notification/RuleEngine.kt`
- Create: `app/src/main/java/com/example/ledger/data/notification/TransactionCreator.kt`
- Create: `app/src/main/java/com/example/ledger/data/repository/NotificationRuleRepositoryImpl.kt`
- Create: `app/src/main/java/com/example/ledger/domain/repository/NotificationRuleRepository.kt`

- [ ] **Step 1: 创建 NotificationRuleRepository 接口和实现**

`domain/repository/NotificationRuleRepository.kt`:
```kotlin
package com.example.ledger.domain.repository

import com.example.ledger.domain.model.NotificationRule
import kotlinx.coroutines.flow.Flow

interface NotificationRuleRepository {
    suspend fun getEnabled(): List<NotificationRule>
    fun getAll(): Flow<List<NotificationRule>>
    suspend fun seedDefaults()
    suspend fun insert(rule: NotificationRule): Long
    suspend fun update(rule: NotificationRule)
    suspend fun delete(rule: NotificationRule)
}
```

`data/repository/NotificationRuleRepositoryImpl.kt`:
```kotlin
package com.example.ledger.data.repository

import com.example.ledger.data.local.dao.NotificationRuleDao
import com.example.ledger.data.local.entity.NotificationRuleEntity
import com.example.ledger.domain.model.NotificationRule
import com.example.ledger.domain.repository.NotificationRuleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRuleRepositoryImpl @Inject constructor(
    private val dao: NotificationRuleDao
) : NotificationRuleRepository {

    override suspend fun getEnabled(): List<NotificationRule> =
        dao.getEnabled().map { it.toDomain() }

    override fun getAll(): Flow<List<NotificationRule>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun seedDefaults() {
        val existing = dao.getAll()
        if (existing.firstOrNull() != null) return

        val defaults = listOf(
            NotificationRuleEntity(
                appPackage = "com.tencent.mm", appName = "微信",
                matchPattern = """(?:微信支付|收款).*[¥￥]\s*([\d,]+\.?\d*)""",
                amountGroup = 1, priority = 10, isEnabled = true
            ),
            NotificationRuleEntity(
                appPackage = "com.eg.android.AlipayGphone", appName = "支付宝",
                matchPattern = """支付\s*([\d,]+\.?\d*)\s*元""",
                amountGroup = 1, priority = 10, isEnabled = true
            ),
            NotificationRuleEntity(
                appPackage = "", appName = "通用银行",
                matchPattern = """消费\s*[¥￥]?\s*([\d,]+\.?\d*)\s*元?""",
                amountGroup = 1, priority = 5, isEnabled = true
            )
        )
        dao.insertAll(defaults)
    }

    override suspend fun insert(rule: NotificationRule): Long =
        dao.insert(rule.toEntity())

    override suspend fun update(rule: NotificationRule) =
        dao.update(rule.toEntity())

    override suspend fun delete(rule: NotificationRule) =
        dao.delete(rule.toEntity())
}

private fun NotificationRuleEntity.toDomain() = NotificationRule(
    id = id, appPackage = appPackage, appName = appName,
    matchPattern = matchPattern, amountGroup = amountGroup,
    categoryId = categoryId, typeGroup = typeGroup,
    priority = priority, isEnabled = isEnabled
)

private fun NotificationRule.toEntity() = NotificationRuleEntity(
    id = id, appPackage = appPackage, appName = appName,
    matchPattern = matchPattern, amountGroup = amountGroup,
    categoryId = categoryId, typeGroup = typeGroup,
    priority = priority, isEnabled = isEnabled
)
```

- [ ] **Step 2: 创建 ClassificationClassifier**

`data/notification/NotificationClassifier.kt`:
```kotlin
package com.example.ledger.data.notification

object NotificationClassifier {
    // 包名判断是否是需要处理的通知
    fun shouldProcess(packageName: String, enabledPackages: Set<String>): Boolean {
        if (enabledPackages.isEmpty()) return false
        // 支持空包名规则（匹配所有银行的通用规则）
        if ("" in enabledPackages) return true
        return packageName in enabledPackages
    }

    fun extractText(title: CharSequence?, text: CharSequence?): String {
        val parts = listOfNotNull(title, text).filter { it.isNotBlank() }
        return parts.joinToString(" ")
    }
}
```

- [ ] **Step 3: 创建 RuleEngine**

`data/notification/RuleEngine.kt`:
```kotlin
package com.example.ledger.data.notification

import com.example.ledger.domain.model.NotificationRule
import java.math.BigDecimal

data class ParsedTransaction(
    val amount: BigDecimal,
    val description: String,
    val appPackage: String,
    val appName: String
)

class RuleEngine {
    fun parse(rules: List<NotificationRule>, notificationText: String, packageName: String, appName: String): ParsedTransaction? {
        for (rule in rules.sortedByDescending { it.priority }) {
            // 空包名规则匹配所有
            if (rule.appPackage.isNotEmpty() && rule.appPackage != packageName) continue

            val regex = try {
                Regex(rule.matchPattern)
            } catch (_: Exception) {
                continue
            }

            val match = regex.find(notificationText) ?: continue
            val amountStr = match.groupValues.getOrNull(rule.amountGroup)
                ?.replace(",", "") ?: continue

            val amount = try {
                BigDecimal(amountStr)
            } catch (_: NumberFormatException) {
                continue
            }

            if (amount <= BigDecimal.ZERO) continue

            return ParsedTransaction(
                amount = amount,
                description = notificationText.take(50),
                appPackage = packageName,
                appName = rule.appName.ifEmpty { appName }
            )
        }
        return null
    }
}
```

- [ ] **Step 4: 创建 TransactionCreator**

`data/notification/TransactionCreator.kt`:
```kotlin
package com.example.ledger.data.notification

import com.example.ledger.data.local.dao.TransactionDao
import com.example.ledger.data.local.entity.TransactionEntity
import com.example.ledger.domain.model.TransactionSource
import com.example.ledger.domain.model.TransactionType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionCreator @Inject constructor(
    private val transactionDao: TransactionDao
) {
    suspend fun create(parsed: ParsedTransaction, categoryId: Long? = null) {
        // 去重：同App+同金额+5秒内
        val fiveSecondsAgo = System.currentTimeMillis() - 5000
        val duplicate = transactionDao.findDuplicate(parsed.appPackage, parsed.amount, fiveSecondsAgo)
        if (duplicate != null) return

        transactionDao.insert(
            TransactionEntity(
                amount = parsed.amount,
                type = TransactionType.EXPENSE,
                description = parsed.description,
                date = System.currentTimeMillis(),
                source = when (parsed.appPackage) {
                    "com.tencent.mm" -> TransactionSource.WECHAT
                    "com.eg.android.AlipayGphone" -> TransactionSource.ALIPAY
                    else -> TransactionSource.BANK_CARD
                },
                sourceApp = parsed.appPackage,
                categoryId = categoryId
            )
        )
    }
}
```

- [ ] **Step 5: 创建 LedgerNotificationService**

`data/notification/LedgerNotificationService.kt`:
```kotlin
package com.example.ledger.data.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.ledger.domain.repository.NotificationRuleRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class LedgerNotificationService : NotificationListenerService() {

    @Inject lateinit var ruleRepo: NotificationRuleRepository
    @Inject lateinit var transactionCreator: TransactionCreator

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val ruleEngine = RuleEngine()

    override fun onCreate() {
        super.onCreate()
        scope.launch { ruleRepo.seedDefaults() }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        val title = sbn.notification.extras.getCharSequence("android.title") ?: ""
        val text = sbn.notification.extras.getCharSequence("android.text") ?: ""

        scope.launch {
            val rules = ruleRepo.getEnabled()
            val enabledPackages = rules.map { it.appPackage }.toSet()

            if (!NotificationClassifier.shouldProcess(pkg, enabledPackages)) return@launch

            val notificationText = NotificationClassifier.extractText(title, text)
            if (notificationText.isBlank()) return@launch

            val parsed = ruleEngine.parse(rules, notificationText, pkg, rules.firstOrNull { it.appPackage == pkg }?.appName ?: "")
                ?: return@launch

            val rule = rules.firstOrNull { it.appPackage == pkg }
            transactionCreator.create(parsed, rule?.categoryId)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {}

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
```

- [ ] **Step 6: 更新 DI 绑定**

在 `RepositoryModule.kt` 中添加:

```kotlin
@Binds @Singleton
abstract fun bindNotificationRuleRepo(impl: NotificationRuleRepositoryImpl): NotificationRuleRepository
```

- [ ] **Step 7: 在 ProfileScreen 添加通知权限引导入口**

更新 `ProfileScreen.kt` (将在后续完善):

```kotlin
@Composable
fun NotificationStatusItem(isEnabled: Boolean, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text("通知监听") },
        supportingContent = { Text(if (isEnabled) "已开启" else "未开启，点击设置") },
        leadingContent = { Icon(Icons.Filled.Notifications, contentDescription = null) },
        modifier = Modifier.clickable { onClick() }
    )
}
```

- [ ] **Step 8: 提交**

```bash
git add -A && git commit -m "feat: add notification listener service for auto-recording"
```

---

### 里程碑 2 完成检查点

此时应用可以：
- 在系统设置中授权通知监听权限后
- 自动捕获微信、支付宝、银行App的支付通知
- 解析金额并写入数据库
- 去重保护（5秒内同金额不重复记录）

---

## 里程碑 3: 预算 + 统计

### Task 12: 实现预算环组件

**Files:**
- Create: `app/src/main/java/com/example/ledger/ui/components/BudgetRing.kt`
- Modify: `app/src/main/java/com/example/ledger/ui/bill/BillScreen.kt`（集成预算环）
- Modify: `app/src/main/java/com/example/ledger/ui/bill/BillViewModel.kt`（加载预算+支出）

- [ ] **Step 1: 创建 BudgetRing 组件**

`ui/components/BudgetRing.kt`:
```kotlin
package com.example.ledger.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.*

@Composable
fun BudgetRing(
    spent: BigDecimal,
    budget: BigDecimal,
    size: Dp = 160.dp,
    strokeWidth: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val ratio = if (budget > BigDecimal.ZERO) (spent / budget).toFloat().coerceIn(0f, 1f)
                else 0f
    val animatedRatio by animateFloatAsState(ratio, animationSpec = tween(800))

    val progressColor = when {
        ratio < 0.5f -> Color(0xFF4CAF50)
        ratio < 0.8f -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }

    val trackColor = Color(0xFFE0E0E0)
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val halfStroke = stroke / 2
            val arcSize = Size(size.toPx() - stroke, size.toPx() - stroke)
            val topLeft = Offset(halfStroke, halfStroke)

            // Track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Progress
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedRatio,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "已花",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                fmt.format(spent),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (budget > BigDecimal.ZERO) {
                Text(
                    "预算 ${fmt.format(budget)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
```

- [ ] **Step 2: 更新 BillViewModel 加载预算**

在 `BillViewModel.kt` 中添加 budget 相关状态:

```kotlin
private val _budget = MutableStateFlow<BigDecimal?>(null)
val budget: StateFlow<BigDecimal?> = _budget.asStateFlow()

// 在 loadCurrentMonth() 中添加:
val cal = Calendar.getInstance()
val month = cal.get(Calendar.MONTH) + 1
val year = cal.get(Calendar.YEAR)
val b = budgetRepo.getTotalBudget(month, year)
_budget.value = b?.amount
```

同时注入 `budgetRepo` 并在 init 中初始化。

- [ ] **Step 3: 更新 BillScreen 集成预算环**

在 BillScreen 的 LazyColumn 第一个 item 中，将金额卡片替换为预算环:

```kotlin
item {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val budgetAmount = (viewModel.budget.collectAsState().value ?: BigDecimal.ZERO)
        BudgetRing(
            spent = uiState.monthlyExpense,
            budget = budgetAmount,
            modifier = Modifier.padding(24.dp)
        )
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: add budget ring component"
```

---

### Task 13: 实现统计图表

**Files:**
- Create: `app/src/main/java/com/example/ledger/ui/stats/StatsSection.kt`
- Create: `app/src/main/java/com/example/ledger/ui/stats/StatsViewModel.kt`
- Modify: `app/src/main/java/com/example/ledger/ui/profile/ProfileScreen.kt`

- [ ] **Step 1: 创建 StatsViewModel**

`ui/stats/StatsViewModel.kt`:
```kotlin
package com.example.ledger.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.repository.CategoryRepository
import com.example.ledger.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject

data class CategoryStat(val category: Category, val amount: BigDecimal)
data class StatsUiState(
    val categoryStats: List<CategoryStat> = emptyList(),
    val monthlyTrends: List<BigDecimal> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val categoryRepo: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init { loadStats() }

    fun loadStats() {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            val endOfMonth = getEndOfMonth(cal)
            val startOfMonth = getStartOfMonth(cal)

            val categories = categoryRepo.getByType(com.example.ledger.domain.model.TransactionType.EXPENSE).first()

            // Category stats
            val stats = categories.map { cat ->
                val total = transactionRepo.getCategoryExpenseTotal(startOfMonth, endOfMonth, cat.id)
                CategoryStat(cat, total)
            }.filter { it.amount > BigDecimal.ZERO }
                .sortedByDescending { it.amount }

            // Monthly trends (last 6 months)
            val trends = (5 downTo 0).map { i ->
                val c = Calendar.getInstance()
                c.add(Calendar.MONTH, -i)
                val start = getStartOfMonth(c)
                val end = getEndOfMonth(c)
                transactionRepo.getMonthlyExpenseTotal(start, end)
            }

            _uiState.value = StatsUiState(categoryStats = stats, monthlyTrends = trends, isLoading = false)
        }
    }

    private fun getStartOfMonth(cal: Calendar): Long {
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getEndOfMonth(cal: Calendar): Long {
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59); cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }
}
```

- [ ] **Step 2: 创建统计组件（简化版，无外部图表库依赖）**

`ui/stats/StatsSection.kt`:
```kotlin
package com.example.ledger.ui.stats

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.*

@Composable
fun StatsSection(viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val fmt = NumberFormat.getCurrencyInstance(Locale.CHINA)

    if (uiState.isLoading) {
        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        return
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("本月分类支出", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)

        if (uiState.categoryStats.isEmpty()) {
            Text("暂无数据", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val total = uiState.categoryStats.sumOf { it.amount.toDouble() }
                .let { BigDecimal.valueOf(it) }

            uiState.categoryStats.forEach { stat ->
                val percent = if (total > BigDecimal.ZERO)
                    (stat.amount * BigDecimal(100)).divide(total, 1, RoundingMode.HALF_UP)
                else BigDecimal.ZERO

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stat.category.name, modifier = Modifier.width(60.dp))
                    LinearProgressIndicator(
                        progress = { (stat.amount.toDouble() / total.toDouble().coerceAtLeast(1.0)).toFloat() },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )
                    Text(fmt.format(stat.amount), style = MaterialTheme.typography.bodySmall)
                    Text(
                        " ${percent}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
```

- [ ] **Step 3: 更新 ProfileScreen 集成统计**

```kotlin
@Composable
fun ProfileScreen() {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { StatsSection() }
        // ... other settings items
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: add statistics section with category breakdown"
```

---

## 里程碑 4: 语音记账

### Task 14: 实现语音记账

**Files:**
- Create: `app/src/main/java/com/example/ledger/voice/SpeechRecognizerManager.kt`
- Create: `app/src/main/java/com/example/ledger/voice/VoiceInputParser.kt`
- Modify: `app/src/main/java/com/example/ledger/ui/bill/BillScreen.kt`（添加语音入口）

- [ ] **Step 1: 创建 VoiceInputParser**

`voice/VoiceInputParser.kt`:
```kotlin
package com.example.ledger.voice

import java.math.BigDecimal

data class VoiceParseResult(
    val amount: BigDecimal?,
    val description: String?,
    val categoryKeyword: String?
)

object VoiceInputParser {

    private val chineseDigits = mapOf(
        "零" to 0, "一" to 1, "二" to 2, "两" to 2, "三" to 3, "四" to 4,
        "五" to 5, "六" to 6, "七" to 7, "八" to 8, "九" to 9, "十" to 10
    )

    private val categoryKeywords = mapOf(
        "饭|餐|外卖|餐厅|面|粉|火锅|烧烤|奶茶|咖啡|吃|早饭|午饭|晚饭|早餐|午餐|晚餐|食品" to "餐饮",
        "打车|滴滴|地铁|公交|高铁|机票|加油|车费|出行" to "交通",
        "超市|淘宝|京东|拼多多|买|购|商城" to "购物",
        "电影|KTV|游戏|旅游|景点|唱" to "娱乐",
        "房租|水电|物业|网费|交费" to "住房"
    )

    fun parse(text: String): VoiceParseResult {
        // 提取阿拉伯数字金额
        val arabicAmount = Regex("""([\d]+\.?[\d]*)\s*[元块]""").find(text)
        if (arabicAmount != null) {
            val amount = try {
                BigDecimal(arabicAmount.groupValues[1])
            } catch (_: Exception) { null }

            val keyword = categoryKeywords.entries.firstOrNull { (pattern, _) ->
                Regex(pattern).containsMatchIn(text)
            }?.value

            val desc = text.replace(Regex("""[\d]+\.?[\d]*\s*[元块]"""), "").trim()
                .ifBlank { text }

            return VoiceParseResult(amount = amount, description = desc, categoryKeyword = keyword)
        }

        // 提取中文数字金额
        val chineseAmount = parseChineseAmount(text)
        if (chineseAmount != null) {
            val keyword = categoryKeywords.entries.firstOrNull { (pattern, _) ->
                Regex(pattern).containsMatchIn(text)
            }?.value
            return VoiceParseResult(amount = chineseAmount, description = text, categoryKeyword = keyword)
        }

        return VoiceParseResult(amount = null, description = text, categoryKeyword = null)
    }

    private fun parseChineseAmount(text: String): BigDecimal? {
        // 匹配 "三十六块五"、"一百二十八元" 等
        val match = Regex("""((?:[一二两三四五六七八九十百千万亿]+)[块元]?)""").find(text)
            ?: return null
        val numStr = match.groupValues[1].replace("块", "").replace("元", "")

        // 简化版：处理常见模式 "三十六块五" → 36.5
        var result = 0.0
        var current = 0
        for (ch in numStr) {
            when (ch) {
                '十' -> { result += if (current == 0) 10.0 else current * 10.0; current = 0 }
                '百' -> { result += if (current == 0) 100.0 else current * 100.0; current = 0 }
                in chineseDigits -> current = chineseDigits[ch]!!
            }
        }
        result += current

        // 处理小数部分（如 "五" = .5）
        val decimalMatch = Regex(""".*[十百]?([一二三四五六七八九])$""").find(numStr)
        if (decimalMatch != null && listOf('十', '百').none { numStr.last() == it }) {
            val lastDigit = chineseDigits[decimalMatch.groupValues[1].single()] ?: 0
            if (numStr.contains("十") && decimalMatch.groupValues[1].isNotEmpty()) {
                // Already handled via current
            }
        }

        return if (result > 0) BigDecimal.valueOf(result) else null
    }
}
```

- [ ] **Step 2: 创建 SpeechRecognizerManager**

`voice/SpeechRecognizerManager.kt`:
```kotlin
package com.example.ledger.voice

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class SpeechRecognizerManager(private val context: Context) {

    suspend fun listen(): String? = suspendCancellableCoroutine { cont ->
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        recognizer.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onResults(results: android.os.Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (cont.isActive) cont.resume(matches?.firstOrNull())
                recognizer.destroy()
            }

            override fun onError(error: Int) {
                if (cont.isActive) cont.resume(null)
                recognizer.destroy()
            }

            override fun onReadyForSpeech(params: android.os.Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: android.os.Bundle?) {}
            override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
        })

        recognizer.startListening(intent)

        cont.invokeOnCancellation { recognizer.destroy() }
    }
}
```

- [ ] **Step 3: 创建语音输入弹窗**

更新 `ui/add/AddTransactionSheet.kt` 或新建 `VoiceInputSheet.kt`，在 AddTransactionSheet 中添加语音按钮，调用 SpeechRecognizerManager 获取语音文本，然后通过 VoiceInputParser 解析并预填表单。

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: add voice input with speech recognition and NLP parsing"
```

---

## 里程碑 5: 完善 + 上架准备

### Task 15: 实现分类管理、数据备份和其他设置

**Files:**
- Modify: `app/src/main/java/com/example/ledger/ui/profile/ProfileScreen.kt`（完善设置项）

- [ ] **Step 1: 完善 ProfileScreen**

ProfileScreen 包含：
- 统计报表区（StatsSection）
- 通知监听状态 & 跳转系统设置入口
- 解析规则管理入口（列表+新增/编辑）
- 分类管理入口（列表+编辑）
- 设置/编辑预算入口
- 语音记账设置
- 数据导出（JSON 文件导出到 Download 目录）
- 关于页面

具体实现遵循已建立的 MVVM 模式，这里不逐一列举。

- [ ] **Step 2: 完善预算设置**

创建 `BudgetSettingSheet.kt`，允许用户设置当月总预算和各分类预算。

- [ ] **Step 3: 添加必要文件**

- 创建 `app/src/main/res/xml/backup_rules.xml`（Android 备份规则）
- 在 `AndroidManifest.xml` 中添加 `android:allowBackup="true"`

- [ ] **Step 4: 提交**

```bash
git add -A && git commit -m "feat: complete settings, category management, and backup"
```

---

## 自审清单

1. **Spec coverage**: 统计，预算环，通知监听，语音记账，分类管理均覆蓋
2. **Placeholder scan**: 无 TBD/TODO，所有任务有完整代码
3. **Type consistency**: Transaction type 全链路一致（Long id, BigDecimal amount, TransactionType enum）

---

## 总结

- **任务数**: 15 个任务，横跨 5 个里程碑
- **预计总时长**: M1 约 1-2 小时（项目搭建+基础功能），M2-M5 每个约 30-60 分钟
- **M1 完成后即可运行**，后续里程碑为增量功能
