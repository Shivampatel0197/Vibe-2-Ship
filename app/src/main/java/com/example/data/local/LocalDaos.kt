package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE uid = :uid")
    fun getUserByIdFlow(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE locationState = :state AND locationDistrict = :district AND locationTehsil = :tehsil AND locationVillage = :village AND role = 'CITIZEN'")
    fun getCitizensByLocationFlow(state: String, district: String, tehsil: String, village: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'CITIZEN'")
    fun getAllCitizensFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun getAllReportsFlow(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE locationState = :state AND locationDistrict = :district AND locationTehsil = :tehsil AND locationVillage = :village ORDER BY createdAt DESC")
    fun getReportsByLocationFlow(
        state: String,
        district: String,
        tehsil: String,
        village: String
    ): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE reportId = :reportId")
    suspend fun getReportById(reportId: String): ReportEntity?

    @Query("SELECT * FROM reports WHERE reportId = :reportId")
    fun getReportByIdFlow(reportId: String): Flow<ReportEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("DELETE FROM reports WHERE reportId = :reportId")
    suspend fun deleteReportById(reportId: String)
}

@Dao
interface VoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVote(vote: VoteEntity)

    @Query("SELECT * FROM votes WHERE reportId = :reportId")
    suspend fun getVotesForReport(reportId: String): List<VoteEntity>

    @Query("SELECT * FROM votes WHERE reportId = :reportId AND userId = :userId LIMIT 1")
    suspend fun getVoteForReportByUser(reportId: String, userId: String): VoteEntity?
}

@Dao
interface MetricsDao {
    @Query("SELECT * FROM metrics WHERE locationKey = :locationKey")
    suspend fun getMetricsForLocation(locationKey: String): MetricsEntity?

    @Query("SELECT * FROM metrics WHERE locationKey = :locationKey")
    fun getMetricsForLocationFlow(locationKey: String): Flow<MetricsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetrics(metrics: MetricsEntity)
}

@Dao
interface LocationDao {
    @Query("SELECT DISTINCT state FROM locations ORDER BY state ASC")
    suspend fun getAllStates(): List<String>

    @Query("SELECT DISTINCT district FROM locations WHERE state = :state ORDER BY district ASC")
    suspend fun getDistrictsForState(state: String): List<String>

    @Query("SELECT DISTINCT tehsil FROM locations WHERE state = :state AND district = :district ORDER BY tehsil ASC")
    suspend fun getTehsilsForDistrict(state: String, district: String): List<String>

    @Query("SELECT DISTINCT village FROM locations WHERE state = :state AND district = :district AND tehsil = :tehsil ORDER BY village ASC")
    suspend fun getVillagesForTehsil(state: String, district: String, tehsil: String): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLocations(locations: List<LocationEntity>)

    @Query("SELECT COUNT(*) FROM locations")
    suspend fun getLocationCount(): Int
}

@Dao
interface TenantDao {
    @Query("SELECT * FROM tenants WHERE tenantId = :tenantId")
    suspend fun getTenantById(tenantId: String): TenantEntity?

    @Query("SELECT * FROM tenants")
    fun getAllTenantsFlow(): Flow<List<TenantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTenant(tenant: TenantEntity)

    @Query("SELECT COUNT(*) FROM tenants")
    suspend fun getTenantCount(): Int
}

@Dao
interface AuthorityInvitationDao {
    @Query("SELECT * FROM authority_invitations WHERE invitationCode = :code")
    suspend fun getInvitationByCode(code: String): AuthorityInvitationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvitation(invitation: AuthorityInvitationEntity)

    @Update
    suspend fun updateInvitation(invitation: AuthorityInvitationEntity)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' OR status = 'FAILED' ORDER BY createdAt ASC")
    suspend fun getPendingSyncItems(): List<SyncQueueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncItem(item: SyncQueueEntity)

    @Update
    suspend fun updateSyncItem(item: SyncQueueEntity)

    @Delete
    suspend fun deleteSyncItem(item: SyncQueueEntity)

    @Query("DELETE FROM sync_queue WHERE status = 'SYNCED'")
    suspend fun clearSyncedItems()
}

@Dao
interface AuditLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogsFlow(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAuditLogsForUser(userId: String): Flow<List<AuditLogEntity>>

    @Query("DELETE FROM audit_logs")
    suspend fun clearAllAuditLogs()
}

