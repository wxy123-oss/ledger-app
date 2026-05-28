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
