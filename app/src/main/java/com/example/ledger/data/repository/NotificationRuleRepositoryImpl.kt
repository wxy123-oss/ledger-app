package com.example.ledger.data.repository

import com.example.ledger.data.local.dao.NotificationRuleDao
import com.example.ledger.data.local.entity.NotificationRuleEntity
import com.example.ledger.domain.model.NotificationRule
import com.example.ledger.domain.repository.NotificationRuleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRuleRepositoryImpl @Inject constructor(
    private val dao: NotificationRuleDao
) : NotificationRuleRepository {

    override suspend fun getEnabled(): List<NotificationRule> =
        dao.getEnabled().map { it.toDomain() }

    override fun getAll(): Flow<List<NotificationRule>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun seedDefaults() {
        val existing = dao.getAll()
        if (existing.firstOrNull() != null) return

        val defaults = listOf(
            NotificationRuleEntity(
                appPackage = "com.tencent.mm", appName = "微信",
                matchPattern = """(?:微信支付|收款).*[¥￥]\s*([\d,]+\.?\d*)""",
                amountGroup = 1, priority = 10, isEnabled = true
            ),
            NotificationRuleEntity(
                appPackage = "com.eg.android.AlipayGphone", appName = "支付宝",
                matchPattern = """支付\s*([\d,]+\.?\d*)\s*元""",
                amountGroup = 1, priority = 10, isEnabled = true
            ),
            NotificationRuleEntity(
                appPackage = "", appName = "通用银行",
                matchPattern = """消费\s*[¥￥]?\s*([\d,]+\.?\d*)\s*元?""",
                amountGroup = 1, priority = 5, isEnabled = true
            )
        )
        dao.insertAll(defaults)
    }

    override suspend fun insert(rule: NotificationRule): Long =
        dao.insert(rule.toEntity())

    override suspend fun update(rule: NotificationRule) =
        dao.update(rule.toEntity())

    override suspend fun delete(rule: NotificationRule) =
        dao.delete(rule.toEntity())
}

private fun NotificationRuleEntity.toDomain() = NotificationRule(
    id = id, appPackage = appPackage, appName = appName,
    matchPattern = matchPattern, amountGroup = amountGroup,
    categoryId = categoryId, typeGroup = typeGroup,
    priority = priority, isEnabled = isEnabled
)

private fun NotificationRule.toEntity() = NotificationRuleEntity(
    id = id, appPackage = appPackage, appName = appName,
    matchPattern = matchPattern, amountGroup = amountGroup,
    categoryId = categoryId, typeGroup = typeGroup,
    priority = priority, isEnabled = isEnabled
)
