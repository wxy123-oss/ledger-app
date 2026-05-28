package com.example.ledger.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.Transaction
import com.example.ledger.domain.model.TransactionSource
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.domain.repository.CategoryRepository
import com.example.ledger.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val categoryRepo: CategoryRepository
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
