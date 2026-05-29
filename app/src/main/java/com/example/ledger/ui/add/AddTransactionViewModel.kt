package com.example.ledger.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.domain.model.Budget
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.model.TransactionSource
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.domain.repository.BudgetRepository
import com.example.ledger.domain.repository.CategoryRepository
import com.example.ledger.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val categoryRepo: CategoryRepository,
    private val budgetRepo: BudgetRepository
) : ViewModel() {

    private val _type = MutableStateFlow(TransactionType.EXPENSE)
    val type: StateFlow<TransactionType> = _type.asStateFlow()

    val expenseCategories: StateFlow<List<Category>> = categoryRepo.getByType(TransactionType.EXPENSE)
        .let { flow ->
            val state = MutableStateFlow(emptyList<Category>())
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    val incomeCategories: StateFlow<List<Category>> = categoryRepo.getByType(TransactionType.INCOME)
        .let { flow ->
            val state = MutableStateFlow(emptyList<Category>())
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun setType(t: TransactionType) { _type.value = t }

    fun resetSavedState() { _saved.value = false }

    data class QueryResult(
        val totalAmount: BigDecimal,
        val categoryName: String?,
        val timeLabel: String
    )

    private val _queryResult = MutableStateFlow<QueryResult?>(null)
    val queryResult: StateFlow<QueryResult?> = _queryResult.asStateFlow()

    private val _budgetSet = MutableStateFlow<String?>(null)
    val budgetSet: StateFlow<String?> = _budgetSet.asStateFlow()

    fun queryExpense(timeRange: com.example.ledger.voice.QueryTimeRange, category: String?) {
        viewModelScope.launch {
            val now = LocalDate.now()
            val zone = java.time.ZoneId.systemDefault()
            val startOfToday = now.atStartOfDay(zone).toInstant().toEpochMilli()
            val endOfToday = now.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

            val (startMs, endMs, timeLabel) = when (timeRange) {
                com.example.ledger.voice.QueryTimeRange.TODAY -> {
                    Triple(startOfToday, endOfToday, "今天")
                }
                com.example.ledger.voice.QueryTimeRange.THIS_WEEK -> {
                    val startOfWeek = now.with(java.time.DayOfWeek.MONDAY)
                    Triple(
                        startOfWeek.atStartOfDay(zone).toInstant().toEpochMilli(),
                        endOfToday,
                        "本周"
                    )
                }
                com.example.ledger.voice.QueryTimeRange.THIS_MONTH -> {
                    val startOfMonth = now.withDayOfMonth(1)
                    Triple(
                        startOfMonth.atStartOfDay(zone).toInstant().toEpochMilli(),
                        endOfToday,
                        "本月"
                    )
                }
            }

            val total = if (category != null) {
                val cat = categoryRepo.getByType(TransactionType.EXPENSE).first()
                    .firstOrNull { it.name == category }
                if (cat != null) {
                    transactionRepo.getCategoryExpenseTotal(startMs, endMs, cat.id)
                } else {
                    transactionRepo.getMonthlyExpenseTotal(startMs, endMs)
                }
            } else {
                transactionRepo.getMonthlyExpenseTotal(startMs, endMs)
            }

            _queryResult.value = QueryResult(total, category, timeLabel)
        }
    }

    fun setBudget(category: String, amount: BigDecimal) {
        viewModelScope.launch {
            val cat = categoryRepo.getByType(TransactionType.EXPENSE).first()
                .firstOrNull { it.name == category }
            if (cat != null) {
                val now = LocalDate.now()
                budgetRepo.saveBudget(
                    Budget(
                        categoryId = cat.id,
                        amount = amount,
                        month = now.monthValue,
                        year = now.year
                    )
                )
            }
            _budgetSet.value = category
        }
    }

    fun clearQueryResult() { _queryResult.value = null }
    fun clearBudgetSet() { _budgetSet.value = null }

    fun save(amount: String, category: Category, note: String, date: Long) {
        val parsedAmount = try {
            BigDecimal(amount)
        } catch (_: NumberFormatException) { return }

        viewModelScope.launch {
            transactionRepo.addTransaction(
                Transaction(
                    amount = parsedAmount,
                    type = _type.value,
                    description = category.name,
                    date = date,
                    source = TransactionSource.MANUAL,
                    categoryId = category.id,
                    note = note.ifBlank { null }
                )
            )
            _saved.value = true
        }
    }
}
