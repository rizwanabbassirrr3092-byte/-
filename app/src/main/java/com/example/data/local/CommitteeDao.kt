package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CommitteeDao {
    // Members
    @Query("SELECT * FROM members ORDER BY isAdmin DESC, createdAt ASC")
    fun observeMembers(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE isActive = 1 ORDER BY isAdmin DESC, createdAt ASC")
    suspend fun getActiveMembers(): List<MemberEntity>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: Long): MemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MemberEntity): Long

    @Update
    suspend fun updateMember(member: MemberEntity)

    @Delete
    suspend fun deleteMember(member: MemberEntity)

    // Committee Slots
    @Query("SELECT * FROM committee_slots ORDER BY slotNumber ASC")
    fun observeSlots(): Flow<List<CommitteeSlotEntity>>

    @Query("SELECT * FROM committee_slots ORDER BY slotNumber ASC")
    suspend fun getAllSlots(): List<CommitteeSlotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: CommitteeSlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<CommitteeSlotEntity>)

    @Update
    suspend fun updateSlot(slot: CommitteeSlotEntity)

    @Query("DELETE FROM committee_slots WHERE slotNumber > :maxSlot")
    suspend fun deleteSlotsAbove(maxSlot: Int)

    @Query("SELECT * FROM committee_slots WHERE slotNumber = :slotNumber LIMIT 1")
    suspend fun getSlotByNumber(slotNumber: Int): CommitteeSlotEntity?

    @Query("DELETE FROM committee_slots")
    suspend fun clearSlots()

    // Payments
    @Query("SELECT * FROM payments ORDER BY year DESC, month DESC, slotNumber ASC")
    fun observePayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE month = :month AND year = :year ORDER BY slotNumber ASC")
    fun observePaymentsForMonth(month: Int, year: Int): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE memberId = :memberId")
    suspend fun getPaymentsForMember(memberId: Long): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE memberId = :memberId AND slotNumber = :slotNumber")
    suspend fun getPaymentsForMemberSlot(memberId: Long, slotNumber: Int): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE slotNumber = :slotNumber AND month = :month AND year = :year LIMIT 1")
    suspend fun findPayment(slotNumber: Int, month: Int, year: Int): PaymentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentEntity)

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    // Withdrawals
    @Query("SELECT * FROM withdrawals ORDER BY createdAt DESC")
    fun observeWithdrawals(): Flow<List<WithdrawalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawal(withdrawal: WithdrawalEntity): Long

    @Update
    suspend fun updateWithdrawal(withdrawal: WithdrawalEntity)

    // Rules
    @Query("SELECT * FROM rules ORDER BY ruleOrder ASC")
    fun observeRules(): Flow<List<RuleEntity>>

    @Query("SELECT COUNT(*) FROM rules")
    suspend fun getRulesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: RuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<RuleEntity>)

    @Update
    suspend fun updateRule(rule: RuleEntity)

    @Delete
    suspend fun deleteRule(rule: RuleEntity)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    // App Config
    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AppConfigEntity)

    // API Cache
    @Query("SELECT * FROM api_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getCache(key: String): ApiCacheEntity?

    @Query("SELECT * FROM api_cache")
    fun observeAllCache(): Flow<List<ApiCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCache(entry: ApiCacheEntity)
}
