package com.example.ledger.data.local.dao

import androidx.room.*
import com.example.ledger.data.local.entity.TransactionEntity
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
