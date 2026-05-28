package com.example.ledger.domain.repository

import com.example.ledger.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getByMonth(month: Int, year: Int): Flow<List<Budget>>
    suspend fun getTotalBudget(month: Int, year: Int): Budget?
    suspend fun saveBudget(budget: Budget): Long
    suspend fun deleteBudget(budget: Budget)
}
