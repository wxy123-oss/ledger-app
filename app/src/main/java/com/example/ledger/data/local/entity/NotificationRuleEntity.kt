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
