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
