package com.example.data.repository

import com.example.data.api.GeminiClient
import com.example.data.local.*
import com.example.domain.CommunityMetrics
import com.example.domain.CommunityReport
import com.example.domain.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class ReportRepository(
    private val userDao: UserDao,
    private val reportDao: ReportDao,
    private val voteDao: VoteDao,
    private val metricsDao: MetricsDao,
    private val locationDao: LocationDao,
    private val tenantDao: TenantDao,
    private val authorityInvitationDao: AuthorityInvitationDao,
    private val syncQueueDao: SyncQueueDao,
    private val auditLogDao: AuditLogDao
) {
    // --- AUDIT LOGGING SYSTEM ---

    suspend fun insertAuditLog(
        userId: String,
        tenantId: String,
        action: String,
        result: String,
        details: String = ""
    ) = withContext(Dispatchers.IO) {
        val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} (Android ${android.os.Build.VERSION.RELEASE})"
        val log = AuditLogEntity(
            timestamp = System.currentTimeMillis(),
            userId = userId,
            tenantId = tenantId,
            device = deviceName,
            action = action,
            result = result,
            details = details
        )
        auditLogDao.insertAuditLog(log)
    }

    fun getAllAuditLogsFlow(): Flow<List<AuditLogEntity>> {
        return auditLogDao.getAllAuditLogsFlow()
    }

    suspend fun clearAllAuditLogs() = withContext(Dispatchers.IO) {
        auditLogDao.clearAllAuditLogs()
    }
    // --- DYNAMIC DATABASE-BACKED LOCATION SELECTION ---

    suspend fun getAllStates(): List<String> = withContext(Dispatchers.IO) {
        locationDao.getAllStates()
    }

    suspend fun getDistrictsForState(state: String): List<String> = withContext(Dispatchers.IO) {
        locationDao.getDistrictsForState(state)
    }

    suspend fun getTehsilsForDistrict(state: String, district: String): List<String> = withContext(Dispatchers.IO) {
        locationDao.getTehsilsForDistrict(state, district)
    }

    suspend fun getVillagesForTehsil(state: String, district: String, tehsil: String): List<String> = withContext(Dispatchers.IO) {
        locationDao.getVillagesForTehsil(state, district, tehsil)
    }

    suspend fun seedLocationsIfNeeded() = withContext(Dispatchers.IO) {
        if (locationDao.getLocationCount() == 0) {
            val seedData = listOf(
                // Bihar
                LocationEntity(state = "Bihar", district = "Patna", tehsil = "Danapur", village = "Makhdumpur"),
                LocationEntity(state = "Bihar", district = "Patna", tehsil = "Danapur", village = "Gola Road"),
                LocationEntity(state = "Bihar", district = "Patna", tehsil = "Danapur", village = "Khagaul"),
                LocationEntity(state = "Bihar", district = "Patna", tehsil = "Danapur", village = "Nasriganj"),
                LocationEntity(state = "Bihar", district = "Patna", tehsil = "Phulwari Sharif", village = "Haroon Nagar"),
                LocationEntity(state = "Bihar", district = "Patna", tehsil = "Phulwari Sharif", village = "Nohsa"),
                LocationEntity(state = "Bihar", district = "Patna", tehsil = "Phulwari Sharif", village = "Janipur"),
                LocationEntity(state = "Bihar", district = "Gaya", tehsil = "Bodhgaya", village = "Mastipur"),
                LocationEntity(state = "Bihar", district = "Gaya", tehsil = "Bodhgaya", village = "Bakraur"),
                LocationEntity(state = "Bihar", district = "Gaya", tehsil = "Bodhgaya", village = "Sujata Village"),
                LocationEntity(state = "Bihar", district = "Gaya", tehsil = "Sherghati", village = "Gopalpur"),
                LocationEntity(state = "Bihar", district = "Gaya", tehsil = "Sherghati", village = "Hamzapur"),

                // Uttar Pradesh
                LocationEntity(state = "Uttar Pradesh", district = "Varanasi", tehsil = "Pindra", village = "Babatpur"),
                LocationEntity(state = "Uttar Pradesh", district = "Varanasi", tehsil = "Pindra", village = "Khalispur"),
                LocationEntity(state = "Uttar Pradesh", district = "Varanasi", tehsil = "Pindra", village = "Mangari"),
                LocationEntity(state = "Uttar Pradesh", district = "Varanasi", tehsil = "Sadar", village = "Sarnath"),
                LocationEntity(state = "Uttar Pradesh", district = "Varanasi", tehsil = "Sadar", village = "Shivpur"),
                LocationEntity(state = "Uttar Pradesh", district = "Varanasi", tehsil = "Sadar", village = "Ramnagar"),
                LocationEntity(state = "Uttar Pradesh", district = "Lucknow", tehsil = "Bakshi Ka Talab", village = "Itaunja"),
                LocationEntity(state = "Uttar Pradesh", district = "Lucknow", tehsil = "Bakshi Ka Talab", village = "Bargadi"),
                LocationEntity(state = "Uttar Pradesh", district = "Lucknow", tehsil = "Bakshi Ka Talab", village = "Asti"),
                LocationEntity(state = "Uttar Pradesh", district = "Lucknow", tehsil = "Malihabad", village = "Kasmandi"),
                LocationEntity(state = "Uttar Pradesh", district = "Lucknow", tehsil = "Malihabad", village = "Garhi Sanjar"),

                // Maharashtra
                LocationEntity(state = "Maharashtra", district = "Pune", tehsil = "Haveli", village = "Loni Kalbhor"),
                LocationEntity(state = "Maharashtra", district = "Pune", tehsil = "Haveli", village = "Uruli Kanchan"),
                LocationEntity(state = "Maharashtra", district = "Pune", tehsil = "Haveli", village = "Wagholi"),
                LocationEntity(state = "Maharashtra", district = "Pune", tehsil = "Haveli", village = "Manjari"),
                LocationEntity(state = "Maharashtra", district = "Pune", tehsil = "Mulshi", village = "Hinjawadi"),
                LocationEntity(state = "Maharashtra", district = "Pune", tehsil = "Mulshi", village = "Bhugaon"),
                LocationEntity(state = "Maharashtra", district = "Pune", tehsil = "Mulshi", village = "Pirangut"),
                LocationEntity(state = "Maharashtra", district = "Nagpur", tehsil = "Kamptee", village = "Kanhan"),
                LocationEntity(state = "Maharashtra", district = "Nagpur", tehsil = "Kamptee", village = "Yerkheda"),
                LocationEntity(state = "Maharashtra", district = "Nagpur", tehsil = "Kamptee", village = "Ranala"),

                // Karnataka
                LocationEntity(state = "Karnataka", district = "Mysuru", tehsil = "Hunsur", village = "Bilikere"),
                LocationEntity(state = "Karnataka", district = "Mysuru", tehsil = "Hunsur", village = "Dharmapura"),
                LocationEntity(state = "Karnataka", district = "Mysuru", tehsil = "Hunsur", village = "Hanagodu"),
                LocationEntity(state = "Karnataka", district = "Bengaluru Rural", tehsil = "Devanahalli", village = "Vijayapura"),
                LocationEntity(state = "Karnataka", district = "Bengaluru Rural", tehsil = "Devanahalli", village = "Budigere"),
                LocationEntity(state = "Karnataka", district = "Bengaluru Rural", tehsil = "Devanahalli", village = "Channasandra")
            )
            locationDao.insertLocations(seedData)
        }

        // Seed default pre-production tenants if empty
        if (tenantDao.getTenantCount() == 0) {
            val defaultTenant1 = TenantEntity(
                tenantId = "CHAI-BIH-PAT-MAK-9X4F7K",
                tenantName = "Bihar Patna Danapur Makhdumpur Panchayat",
                state = "Bihar",
                district = "Patna",
                tehsil = "Danapur",
                village = "Makhdumpur"
            )
            val defaultTenant2 = TenantEntity(
                tenantId = "CHAI-MAH-PUN-HIN-8A2B3C",
                tenantName = "Maharashtra Pune Mulshi Hinjawadi Ward",
                state = "Maharashtra",
                district = "Pune",
                tehsil = "Mulshi",
                village = "Hinjawadi"
            )
            tenantDao.insertTenant(defaultTenant1)
            tenantDao.insertTenant(defaultTenant2)

            // Seed authority invitations for testing
            authorityInvitationDao.insertInvitation(
                AuthorityInvitationEntity(
                    invitationCode = "CHAI-INV-9X4F7K",
                    tenantId = "CHAI-BIH-PAT-MAK-9X4F7K",
                    role = "AUTHORITY"
                )
            )
            authorityInvitationDao.insertInvitation(
                AuthorityInvitationEntity(
                    invitationCode = "CHAI-INV-8A2B3C",
                    tenantId = "CHAI-MAH-PUN-HIN-8A2B3C",
                    role = "AUTHORITY"
                )
            )
            authorityInvitationDao.insertInvitation(
                AuthorityInvitationEntity(
                    invitationCode = "CHAI-SUPERADMIN-2026",
                    tenantId = "CHAI-BIH-PAT-MAK-9X4F7K",
                    role = "SUPER_ADMIN"
                )
            )
        }
    }

    // --- SECURE TENANT & INVITATION OPERATIONS ---

    suspend fun getTenantById(tenantId: String): TenantEntity? = withContext(Dispatchers.IO) {
        tenantDao.getTenantById(tenantId)
    }

    fun getAllTenants(): Flow<List<TenantEntity>> {
        return tenantDao.getAllTenantsFlow()
    }

    suspend fun getInvitationByCode(code: String): AuthorityInvitationEntity? = withContext(Dispatchers.IO) {
        authorityInvitationDao.getInvitationByCode(code)
    }

    suspend fun createTenant(
        tenantId: String,
        name: String,
        state: String,
        district: String,
        tehsil: String,
        village: String
    ) = withContext(Dispatchers.IO) {
        tenantDao.insertTenant(
            TenantEntity(
                tenantId = tenantId,
                tenantName = name,
                state = state,
                district = district,
                tehsil = tehsil,
                village = village
            )
        )
    }

    suspend fun updateInvitation(invitation: AuthorityInvitationEntity) = withContext(Dispatchers.IO) {
        authorityInvitationDao.updateInvitation(invitation)
    }

    suspend fun createAuthorityInvitation(tenantId: String, role: String): String = withContext(Dispatchers.IO) {
        val secureRandomSuffix = java.util.UUID.randomUUID().toString().take(6).uppercase()
        val code = "CHAI-INV-$secureRandomSuffix"
        authorityInvitationDao.insertInvitation(
            AuthorityInvitationEntity(
                invitationCode = code,
                tenantId = tenantId,
                role = role
            )
        )
        return@withContext code
    }

    fun generateTenantCode(state: String, district: String, village: String): String {
        val statePrefix = state.trim().take(3).uppercase()
        val distPrefix = district.trim().take(3).uppercase()
        val villagePrefix = village.trim().take(3).uppercase()
        val randomSuffix = java.util.UUID.randomUUID().toString().take(6).uppercase()
        return "CHAI-$statePrefix-$distPrefix-$villagePrefix-$randomSuffix"
    }

    // --- USER PROFILE OPERATIONS ---

    fun getUserProfileFlow(uid: String): Flow<UserProfile?> {
        return userDao.getUserByIdFlow(uid).map { it?.toDomain() }
    }

    suspend fun getUserById(uid: String): UserProfile? = withContext(Dispatchers.IO) {
        userDao.getUserById(uid)?.toDomain()
    }

    suspend fun getUserByEmail(email: String): UserProfile? = withContext(Dispatchers.IO) {
        userDao.getUserByEmail(email)?.toDomain()
    }

    fun getCitizensByLocation(state: String, district: String, tehsil: String, village: String): Flow<List<UserProfile>> {
        return userDao.getCitizensByLocationFlow(state, district, tehsil, village).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getAllCitizens(): Flow<List<UserProfile>> {
        return userDao.getAllCitizensFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        userDao.insertUser(UserEntity.fromDomain(profile))
    }

    // --- REPORT OPERATIONS ---

    fun getAllReports(): Flow<List<CommunityReport>> {
        return reportDao.getAllReportsFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getReportsByLocation(
        state: String,
        district: String,
        tehsil: String,
        village: String
    ): Flow<List<CommunityReport>> {
        return reportDao.getReportsByLocationFlow(state, district, tehsil, village).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getReportByIdFlow(reportId: String): Flow<CommunityReport?> {
        return reportDao.getReportByIdFlow(reportId).map { it?.toDomain() }
    }

    /**
     * Submits a report. Evaluates category, severity, and duplicates via Gemini AI.
     * Computes community metrics in the background.
     */
    suspend fun submitReport(
        title: String,
        description: String,
        categoryInput: String,
        state: String,
        district: String,
        tehsil: String,
        village: String,
        reporterId: String,
        reporterName: String,
        mediaUrl: String? = null
    ): CommunityReport = withContext(Dispatchers.IO) {
        // Fetch existing report titles for duplicate detection
        val locationReports = reportDao.getReportsByLocationFlow(state, district, tehsil, village).map { list ->
            list.map { it.title }
        }.firstOrNull() ?: emptyList()

        // Inquire Gemini or Fallback engine for smart triaging
        val triage = GeminiClient.triageReport(title, description, locationReports)

        val reportId = UUID.randomUUID().toString()
        val report = CommunityReport(
            reportId = reportId,
            reporterId = reporterId,
            reporterName = reporterName,
            title = title,
            description = description,
            category = triage.category.ifEmpty { categoryInput },
            status = "PENDING",
            severity = triage.severity,
            locationState = state,
            locationDistrict = district,
            locationTehsil = tehsil,
            locationVillage = village,
            mediaUrl = mediaUrl,
            aiDuplicateChecked = triage.isDuplicate,
            aiImpactEstimate = triage.impactEstimate,
            aiSummary = triage.summary,
            aiConfidence = 0.90f
        )

        // Save report to Room local database
        reportDao.insertReport(ReportEntity.fromDomain(report))

        // Recalculate health metrics and generate insights for this location
        recalculateMetricsForLocation(state, district, tehsil, village)

        return@withContext report
    }

    /**
     * Casts a verification vote on a report and updates its reputation stats.
     */
    suspend fun voteReport(
        reportId: String,
        userId: String,
        isUpvote: Boolean,
        comment: String
    ) = withContext(Dispatchers.IO) {
        val existingVote = voteDao.getVoteForReportByUser(reportId, userId)
        if (existingVote != null) {
            throw IllegalStateException("You have already submitted verification or feedback for this report.")
        }

        val existingReport = reportDao.getReportById(reportId)?.toDomain() ?: return@withContext
        val voteId = UUID.randomUUID().toString()
        
        // Save vote
        voteDao.insertVote(
            VoteEntity(
                voteId = voteId,
                reportId = reportId,
                userId = userId,
                isUpvote = isUpvote,
                comment = comment,
                createdAt = System.currentTimeMillis()
            )
        )

        // Update counts
        val updatedReport = existingReport.copy(
            upvotes = existingReport.upvotes + if (isUpvote) 1 else 0,
            downvotes = existingReport.downvotes + if (!isUpvote) 1 else 0,
            // If report accumulates enough community upvotes, change status from PENDING to VERIFIED
            status = if (existingReport.status == "PENDING" && existingReport.upvotes + (if (isUpvote) 1 else 0) >= 3) {
                "VERIFIED"
            } else {
                existingReport.status
            }
        )

        reportDao.insertReport(ReportEntity.fromDomain(updatedReport))

        // Recalculate metrics
        recalculateMetricsForLocation(
            updatedReport.locationState,
            updatedReport.locationDistrict,
            updatedReport.locationTehsil,
            updatedReport.locationVillage
        )
        
        // Award reputation points to the original reporter for helpful verified posts
        if (isUpvote) {
            val reporterProfile = userDao.getUserById(updatedReport.reporterId)?.toDomain()
            if (reporterProfile != null) {
                userDao.insertUser(UserEntity.fromDomain(reporterProfile.copy(
                    reputationScore = reporterProfile.reputationScore + 2
                )))
            }
        }
    }

    /**
     * Official status update (Authority exclusive).
     */
    suspend fun updateReportStatus(
        reportId: String,
        status: String, // "IN_PROGRESS", "RESOLVED", "REJECTED"
        remarks: String?
    ) = withContext(Dispatchers.IO) {
        val existingReport = reportDao.getReportById(reportId)?.toDomain() ?: return@withContext
        val resolvedAt = if (status == "RESOLVED") System.currentTimeMillis() else null
        
        val updatedReport = existingReport.copy(
            status = status,
            authorityRemarks = remarks,
            resolvedAt = resolvedAt
        )

        reportDao.insertReport(ReportEntity.fromDomain(updatedReport))

        // Recalculate metrics
        recalculateMetricsForLocation(
            updatedReport.locationState,
            updatedReport.locationDistrict,
            updatedReport.locationTehsil,
            updatedReport.locationVillage
        )
    }

    // --- COMMUNITY HEALTH INDEX METRICS ENGINE ---

    fun getCommunityMetrics(
        state: String,
        district: String,
        tehsil: String,
        village: String
    ): Flow<CommunityMetrics?> {
        val key = generateLocationKey(state, district, tehsil, village)
        return metricsDao.getMetricsForLocationFlow(key).map { it?.toDomain() }
    }

    /**
     * Runs our custom Local Intelligence Health Index formula:
     * - Base Score = 100
     * - Subtract points for active unresolved issues based on severity:
     *     - CRITICAL: -20 pts
     *     - HIGH: -12 pts
     *     - MEDIUM: -6 pts
     *     - LOW: -2 pts
     * - Upvotes increase report weight, Downvotes decrease report weight.
     * - Resolved issues add positive recovery credit based on speed.
     */
    suspend fun recalculateMetricsForLocation(
        state: String,
        district: String,
        tehsil: String,
        village: String
    ) = withContext(Dispatchers.IO) {
        val reports = reportDao.getReportsByLocationFlow(state, district, tehsil, village).firstOrNull() ?: emptyList()
        val locationKey = generateLocationKey(state, district, tehsil, village)

        var activeCount = 0
        var resolvedCount = 0
        var totalResolutionDays = 0.0
        var scoreDeductions = 0.0

        reports.forEach { report ->
            if (report.status == "RESOLVED") {
                resolvedCount++
                if (report.resolvedAt != null) {
                    val durationMs = report.resolvedAt - report.createdAt
                    val durationDays = durationMs.toDouble() / (1000 * 60 * 60 * 24)
                    totalResolutionDays += durationDays
                }
            } else if (report.status != "REJECTED") {
                activeCount++
                // Severity weighting factor
                val severityPenalty = when (report.severity) {
                    "CRITICAL" -> 20.0
                    "HIGH" -> 12.0
                    "MEDIUM" -> 6.0
                    else -> 2.0
                }
                
                // Adjust penalty based on community agreement (consensus modifier)
                val totalVotes = report.upvotes + report.downvotes
                val agreementFactor = if (totalVotes > 0) {
                    val ratio = report.upvotes.toDouble() / totalVotes.toDouble()
                    0.5 + ratio // scaled 0.5x to 1.5x based on upvote/downvote ratio
                } else {
                    1.0
                }
                
                scoreDeductions += (severityPenalty * agreementFactor)
            }
        }

        val rawHealthScore = (100.0 - scoreDeductions).coerceIn(10.0, 100.0)
        val avgResolutionDays = if (resolvedCount > 0) totalResolutionDays / resolvedCount else 0.0

        // Pull previous metrics to check for AI insights update
        val previousMetrics = metricsDao.getMetricsForLocation(locationKey)
        
        // Only generate AI summaries if data has changed significantly, to respect token budget
        val insights = if (previousMetrics == null || previousMetrics.activeCount != activeCount || previousMetrics.resolvedCount != resolvedCount) {
            val summaries = reports.take(5).map { "${it.category} (${it.severity}): ${it.title}" }
            GeminiClient.generateCommunityInsights(
                locationName = "$village ($tehsil, $district)",
                activeCount = activeCount,
                resolvedCount = resolvedCount,
                reportsSummary = summaries
            )
        } else {
            previousMetrics.aiInsightsSummary
        }

        val updatedMetrics = CommunityMetrics(
            locationKey = locationKey,
            state = state,
            district = district,
            tehsil = tehsil,
            village = village,
            healthScore = rawHealthScore,
            activeCount = activeCount,
            resolvedCount = resolvedCount,
            avgResolutionDays = avgResolutionDays,
            aiInsightsSummary = insights,
            updatedAt = System.currentTimeMillis()
        )

        metricsDao.insertMetrics(MetricsEntity.fromDomain(updatedMetrics))
    }

    private fun generateLocationKey(state: String, district: String, tehsil: String, village: String): String {
        return "${state.trim().lowercase()}_${district.trim().lowercase()}_${tehsil.trim().lowercase()}_${village.trim().lowercase()}"
            .replace(" ", "_")
    }

    // --- SECURE PERSISTENT OFFLINE SYNC QUEUE OPERATIONS ---

    suspend fun getPendingSyncItems(): List<SyncQueueEntity> = withContext(Dispatchers.IO) {
        syncQueueDao.getPendingSyncItems()
    }

    suspend fun addSyncItem(dataType: String, payload: String) = withContext(Dispatchers.IO) {
        val item = SyncQueueEntity(
            dataType = dataType,
            payload = payload,
            status = "PENDING"
        )
        syncQueueDao.insertSyncItem(item)
    }

    suspend fun updateSyncItem(item: SyncQueueEntity) = withContext(Dispatchers.IO) {
        syncQueueDao.updateSyncItem(item)
    }

    suspend fun deleteSyncItem(item: SyncQueueEntity) = withContext(Dispatchers.IO) {
        syncQueueDao.deleteSyncItem(item)
    }

    suspend fun clearSyncedItems() = withContext(Dispatchers.IO) {
        syncQueueDao.clearSyncedItems()
    }
}
