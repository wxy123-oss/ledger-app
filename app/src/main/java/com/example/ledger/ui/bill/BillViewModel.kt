package com.example.ledger.ui.bill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.repository.BudgetRepository
import com.example.ledger.domain.repository.CategoryRepository
import com.example.ledger.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject

data class BillUiState(
    val transactionsByDate: Map<String, List<Transaction>> = emptyMap(),
    val monthlyExpense: BigDecimal = BigDecimal.ZERO,
    val isLoading: Boolean = true
)

@HiltViewModel
class BillViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val budgetRepo: BudgetRepository,
    private val categoryRepo: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillUiState())
    val uiState: StateFlow<BillUiState> = _uiState.asStateFlow()

    private val _categoryMap = MutableStateFlow<Map<Long, Category>>(emptyMap())
    val categoryMap: StateFlow<Map<Long, Category>> = _categoryMap.asStateFlow()

    private val _budget = MutableStateFlow<BigDecimal?>(null)
    val budget: StateFlow<BigDecimal?> = _budget.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepo.seedDefaults()
            loadCurrentMonth()
        }
        viewModelScope.launch {
            categoryRepo.getByType(com.example.ledger.domain.model.TransactionType.EXPENSE).collect { cats ->
                _categoryMap.value = cats.associateBy { it.id }
            }
        }
    }

    fun loadCurrentMonth() {
        viewModelScope.launch {
            val (start, end) = currentMonthRange()
            combine(
                transactionRepo.getTransactionsByMonth(start, end),
                flow { emit(transactionRepo.getMonthlyExpenseTotal(start, end)) }
            ) { transactions, total ->
                val grouped = transactions.groupBy {
                    val cal = Calendar.getInstance().apply { timeInMillis = it.date }
                    "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}-${cal.get(Calendar.DAY_OF_MONTH)}"
                }
                BillUiState(transactionsByDate = grouped, monthlyExpense = total, isLoading = false)
            }.collect { state -> _uiState.value = state }
        }
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            val month = cal.get(Calendar.MONTH) + 1
            val year = cal.get(Calendar.YEAR)
            val b = budgetRepo.getTotalBudget(month, year)
            _budget.value = b?.amount
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepo.deleteTransaction(transaction)
            loadCurrentMonth()
        }
    }

    private fun currentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return start to end
    }
}
