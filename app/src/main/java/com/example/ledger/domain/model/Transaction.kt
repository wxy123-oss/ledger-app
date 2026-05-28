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
