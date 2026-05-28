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
