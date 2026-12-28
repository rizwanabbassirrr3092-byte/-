package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object PaymentStatus {
    const val PAID = "PAID"
    const val PENDING = "PENDING"
    const val LATE = "LATE"

    fun toUrdu(status: String): String = when (status) {
        PAID -> "ادا شدہ"
        LATE -> "تاخیر"
        else -> "باقی"
    }
}

object SlotStatus {
    const val ACTIVE = "ACTIVE"
    const val COMPLETED = "COMPLETED"
    const val VACANT = "VACANT"
    const val BROKEN = "BROKEN"

    fun toUrdu(status: String): String = when (status) {
        COMPLETED -> "مکمل"
        VACANT -> "خالی"
        BROKEN -> "کمیٹی ٹوٹی"
        else -> "فعال"
    }
}

object RefundStatus {
    const val PENDING_END = "PENDING_END"
    const val REFUNDED = "REFUNDED"

    fun toUrdu(status: String): String = when (status) {
        REFUNDED -> "واپس کر دی گئی"
        else -> "اختتام پر واپسی باقی"
    }
}

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val business: String = "",
    val photoUri: String = "",
    val isAdmin: Boolean = false,
    val slotCount: Int = 1,
    val joinedDate: String = "",
    val isActive: Boolean = true,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "committee_slots")
data class CommitteeSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val slotNumber: Int,
    val memberId: Long? = null,
    val memberName: String = "",
    val scheduledMonth: Int,
    val scheduledYear: Int,
    val payoutDate: String = "",
    val location: String = "",
    val status: String = SlotStatus.ACTIVE,
    val isAdminSlot: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val memberName: String,
    val slotNumber: Int,
    val month: Int,
    val year: Int,
    val amount: Long,
    val status: String = PaymentStatus.PENDING,
    val paymentDate: String = "",
    val receiptNumber: String = "",
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawals")
data class WithdrawalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val memberName: String,
    val slotNumber: Int,
    val totalDeposited: Long,
    val withdrawalDate: String,
    val refundStatus: String = RefundStatus.PENDING_END,
    val refundDate: String = "",
    val reason: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "rules")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleOrder: Int,
    val title: String,
    val description: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorName: String,
    val actionTitle: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = 1,
    val monthlyAmount: Long = 60_000L,
    val adminName: String = "محمد رضوان",
    val adminPasswordHash: String = "",
    val adminSalt: String = "",
    val committeeStartMonth: Int = 1,
    val committeeStartYear: Int = 2027,
    val nextMeetingLocation: String = "",
    val nextMeetingDate: String = "",
    val collectionDay: Int = 5,
    val payoutDay: Int = 10,
    val remindersEnabled: Boolean = true,
    val lateFineAmount: Long = 0L,
    val penaltyNote: String = "تاخیر کی صورت میں ایڈمن کا فیصلہ حتمی ہوگا"
)

@Entity(tableName = "api_cache")
data class ApiCacheEntity(
    @PrimaryKey val cacheKey: String,
    val jsonPayload: String,
    val source: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
