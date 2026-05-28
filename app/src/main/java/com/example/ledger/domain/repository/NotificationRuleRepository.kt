package com.example.ledger.domain.repository

import com.example.ledger.domain.model.NotificationRule
import kotlinx.coroutines.flow.Flow

interface NotificationRuleRepository {
    suspend fun getEnabled(): List<NotificationRule>
    fun getAll(): Flow<List<NotificationRule>>
    suspend fun seedDefaults()
    suspend fun insert(rule: NotificationRule): Long
    suspend fun update(rule: NotificationRule)
    suspend fun delete(rule: NotificationRule)
}
