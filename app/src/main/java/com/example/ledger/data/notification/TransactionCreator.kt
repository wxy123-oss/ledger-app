package com.example.ledger.data.notification

import com.example.ledger.data.local.dao.TransactionDao
import com.example.ledger.data.local.entity.TransactionEntity
import com.example.ledger.domain.model.TransactionSource
import com.example.ledger.domain.model.TransactionType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionCreator @Inject constructor(
    private val transactionDao: TransactionDao
) {
    suspend fun create(parsed: ParsedTransaction, categoryId: Long? = null) {
        val fiveSecondsAgo = System.currentTimeMillis() - 5000
        val duplicate = transactionDao.findDuplicate(parsed.appPackage, parsed.amount, fiveSecondsAgo)
        if (duplicate != null) return

        transactionDao.insert(
            TransactionEntity(
                amount = parsed.amount,
                type = TransactionType.EXPENSE,
                description = parsed.description,
                date = System.currentTimeMillis(),
                source = when (parsed.appPackage) {
                    "com.tencent.mm" -> TransactionSource.WECHAT
                    "com.eg.android.AlipayGphone" -> TransactionSource.ALIPAY
                    else -> TransactionSource.BANK_CARD
                },
                sourceApp = parsed.appPackage,
                categoryId = categoryId
            )
        )
    }
}
