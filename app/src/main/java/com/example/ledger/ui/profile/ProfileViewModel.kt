package com.example.ledger.ui.profile

import androidx.lifecycle.ViewModel
import com.example.ledger.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val budgetRepo: BudgetRepository
) : ViewModel() {

    suspend fun saveBudget(amount: String) {
        val value = try {
            BigDecimal(amount)
        } catch (_: Exception) { return }

        val cal = Calendar.getInstance()
        budgetRepo.saveBudget(
            com.example.ledger.domain.model.Budget(
                amount = value,
                month = cal.get(Calendar.MONTH) + 1,
                year = cal.get(Calendar.YEAR)
            )
        )
    }
}
