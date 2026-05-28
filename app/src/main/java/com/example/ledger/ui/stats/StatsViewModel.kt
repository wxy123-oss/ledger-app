package com.example.ledger.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.repository.CategoryRepository
import com.example.ledger.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject

data class CategoryStat(val category: Category, val amount: BigDecimal)
data class StatsUiState(
    val categoryStats: List<CategoryStat> = emptyList(),
    val monthlyTrends: List<BigDecimal> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val categoryRepo: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init { loadStats() }

    fun loadStats() {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            val endOfMonth = getEndOfMonth(cal)
            val startOfMonth = getStartOfMonth(cal)

            val categories = categoryRepo.getByType(com.example.ledger.domain.model.TransactionType.EXPENSE).first()

            val stats = categories.map { cat ->
                val total = transactionRepo.getCategoryExpenseTotal(startOfMonth, endOfMonth, cat.id)
                CategoryStat(cat, total)
            }.filter { it.amount > BigDecimal.ZERO }
                .sortedByDescending { it.amount }

            val trends = (5 downTo 0).map { i ->
                val c = Calendar.getInstance()
                c.add(Calendar.MONTH, -i)
                val start = getStartOfMonth(c)
                val end = getEndOfMonth(c)
                transactionRepo.getMonthlyExpenseTotal(start, end)
            }

            _uiState.value = StatsUiState(categoryStats = stats, monthlyTrends = trends, isLoading = false)
        }
    }

    private fun getStartOfMonth(cal: Calendar): Long {
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getEndOfMonth(cal: Calendar): Long {
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59); cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }
}
