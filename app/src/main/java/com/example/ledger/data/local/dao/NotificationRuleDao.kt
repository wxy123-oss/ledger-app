package com.example.ledger.data.local.dao

import androidx.room.*
import com.example.ledger.data.local.entity.NotificationRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationRuleDao {
    @Query("SELECT * FROM notification_rules WHERE isEnabled = 1 ORDER BY priority DESC")
    suspend fun getEnabled(): List<NotificationRuleEntity>

    @Query("SELECT * FROM notification_rules ORDER BY priority DESC")
    fun getAll(): Flow<List<NotificationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<NotificationRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: NotificationRuleEntity): Long

    @Update
    suspend fun update(rule: NotificationRuleEntity)

    @Delete
    suspend fun delete(rule: NotificationRuleEntity)
}
