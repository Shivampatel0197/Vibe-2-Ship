package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ReportEntity::class,
        VoteEntity::class,
        MetricsEntity::class,
        LocationEntity::class,
        TenantEntity::class,
        AuthorityInvitationEntity::class,
        SyncQueueEntity::class,
        AuditLogEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class CommunityDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun reportDao(): ReportDao
    abstract fun voteDao(): VoteDao
    abstract fun metricsDao(): MetricsDao
    abstract fun locationDao(): LocationDao
    abstract fun tenantDao(): TenantDao
    abstract fun authorityInvitationDao(): AuthorityInvitationDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: CommunityDatabase? = null

        fun getDatabase(context: Context): CommunityDatabase {
            return INSTANCE ?: synchronized(this) {
                // Retrieve or generate secure passphrase backed by Android Keystore
                val passphrase = com.example.data.security.DatabaseKeyManager.getOrCreatePassphrase(context)
                val factory = net.sqlcipher.database.SupportFactory(passphrase)

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CommunityDatabase::class.java,
                    "community_hero_database"
                )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
