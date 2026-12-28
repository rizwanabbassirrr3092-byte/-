package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MemberEntity::class,
        CommitteeSlotEntity::class,
        PaymentEntity::class,
        WithdrawalEntity::class,
        RuleEntity::class,
        AuditLogEntity::class,
        AppConfigEntity::class,
        ApiCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CommitteeDatabase : RoomDatabase() {
    abstract fun committeeDao(): CommitteeDao

    companion object {
        @Volatile
        private var INSTANCE: CommitteeDatabase? = null

        fun getInstance(context: Context): CommitteeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CommitteeDatabase::class.java,
                    "lakhon_ki_committee.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
