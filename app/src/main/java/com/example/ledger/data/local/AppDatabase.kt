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
    abstract fun transactionDao(): com.example.ledger.data.local.dao.TransactionDao
    abstract fun categoryDao(): com.example.ledger.data.local.dao.CategoryDao
    abstract fun budgetDao(): com.example.ledger.data.local.dao.BudgetDao
    abstract fun notificationRuleDao(): com.example.ledger.data.local.dao.NotificationRuleDao
}
