package com.example.ledger.data.repository

import com.example.ledger.data.local.dao.BudgetDao
import com.example.ledger.data.local.entity.BudgetEntity
import com.example.ledger.domain.model.Budget
import com.example.ledger.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val dao: BudgetDao
) : BudgetRepository {

    override fun getByMonth(month: Int, year: Int): Flow<List<Budget>> =
        dao.getByMonth(month, year).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTotalBudget(month: Int, year: Int): Budget? =
        dao.getTotalBudget(month, year)?.toDomain()

    override suspend fun saveBudget(budget: Budget): Long =
        dao.insert(budget.toEntity())

    override suspend fun deleteBudget(budget: Budget) =
        dao.delete(budget.toEntity())
}

private fun BudgetEntity.toDomain() = Budget(
    id = id, categoryId = categoryId, amount = amount,
    period = period, month = month, year = year, alertPercent = alertPercent
)

private fun Budget.toEntity() = BudgetEntity(
    id = id, categoryId = categoryId, amount = amount,
    period = period, month = month, year = year, alertPercent = alertPercent
)
