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
