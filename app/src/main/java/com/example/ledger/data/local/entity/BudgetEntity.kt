package com.example.ledger.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ledger.domain.model.BudgetPeriod
import java.math.BigDecimal

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "category_id") val categoryId: Long? = null,
    val amount: BigDecimal,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val month: Int,
    val year: Int,
    val alertPercent: Int = 80
)
