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
