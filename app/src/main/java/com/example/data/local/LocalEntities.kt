package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.CommunityMetrics
import com.example.domain.CommunityReport
import com.example.domain.UserProfile

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val role: String,
    val locationState: String,
    val locationDistrict: String,
    val locationTehsil: String,
    val locationVillage: String,
    val reputationScore: Int,
    val createdAt: Long,
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val iterations: Int = 100000
) {
    fun toDomain() = UserProfile(
        uid = uid,
        name = name,
        email = email,
        role = role,
        locationState = locationState,
        locationDistrict = locationDistrict,
        locationTehsil = locationTehsil,
        locationVillage = locationVillage,
        reputationScore = reputationScore,
        createdAt = createdAt,
        passwordHash = passwordHash,
        passwordSalt = passwordSalt,
        iterations = iterations
    )

    companion object {
        fun fromDomain(domain: UserProfile) = UserEntity(
            uid = domain.uid,
            name = domain.name,
            email = domain.email,
            role = domain.role,
            locationState = domain.locationState,
            locationDistrict = domain.locationDistrict,
            locationTehsil = domain.locationTehsil,
            locationVillage = domain.locationVillage,
            reputationScore = domain.reputationScore,
            createdAt = domain.createdAt,
            passwordHash = domain.passwordHash,
            passwordSalt = domain.passwordSalt,
            iterations = domain.iterations
        )
    }
}

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val reportId: String,
    val reporterId: String,
    val reporterName: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val severity: String,
    val locationState: String,
    val locationDistrict: String,
    val locationTehsil: String,
    val locationVillage: String,
    val latitude: Double,
    val longitude: Double,
    val mediaUrl: String?,
    val upvotes: Int,
    val downvotes: Int,
    val createdAt: Long,
    val resolvedAt: Long?,
    val authorityRemarks: String?,
    val aiDuplicateChecked: Boolean,
    val aiImpactEstimate: String,
    val aiSummary: String,
    val aiConfidence: Float
) {
    fun toDomain() = CommunityReport(
        reportId = reportId,
        reporterId = reporterId,
        reporterName = reporterName,
        title = title,
        description = description,
        category = category,
        status = status,
        severity = severity,
        locationState = locationState,
        locationDistrict = locationDistrict,
        locationTehsil = locationTehsil,
        locationVillage = locationVillage,
        latitude = latitude,
        longitude = longitude,
        mediaUrl = mediaUrl,
        upvotes = upvotes,
        downvotes = downvotes,
        createdAt = createdAt,
        resolvedAt = resolvedAt,
        authorityRemarks = authorityRemarks,
        aiDuplicateChecked = aiDuplicateChecked,
        aiImpactEstimate = aiImpactEstimate,
        aiSummary = aiSummary,
        aiConfidence = aiConfidence
    )

    companion object {
        fun fromDomain(domain: CommunityReport) = ReportEntity(
            reportId = domain.reportId,
            reporterId = domain.reporterId,
            reporterName = domain.reporterName,
            title = domain.title,
            description = domain.description,
            category = domain.category,
            status = domain.status,
            severity = domain.severity,
            locationState = domain.locationState,
            locationDistrict = domain.locationDistrict,
            locationTehsil = domain.locationTehsil,
            locationVillage = domain.locationVillage,
            latitude = domain.latitude,
            longitude = domain.longitude,
            mediaUrl = domain.mediaUrl,
            upvotes = domain.upvotes,
            downvotes = domain.downvotes,
            createdAt = domain.createdAt,
            resolvedAt = domain.resolvedAt,
            authorityRemarks = domain.authorityRemarks,
            aiDuplicateChecked = domain.aiDuplicateChecked,
            aiImpactEstimate = domain.aiImpactEstimate,
            aiSummary = domain.aiSummary,
            aiConfidence = domain.aiConfidence
        )
    }
}

@Entity(tableName = "votes")
data class VoteEntity(
    @PrimaryKey val voteId: String,
    val reportId: String,
    val userId: String,
    val isUpvote: Boolean,
    val comment: String,
    val createdAt: Long
)

@Entity(tableName = "metrics")
data class MetricsEntity(
    @PrimaryKey val locationKey: String,
    val state: String,
    val district: String,
    val tehsil: String,
    val village: String,
    val healthScore: Double,
    val activeCount: Int,
    val resolvedCount: Int,
    val avgResolutionDays: Double,
    val aiInsightsSummary: String,
    val updatedAt: Long
) {
    fun toDomain() = CommunityMetrics(
        locationKey = locationKey,
        state = state,
        district = district,
        tehsil = tehsil,
        village = village,
        healthScore = healthScore,
        activeCount = activeCount,
        resolvedCount = resolvedCount,
        avgResolutionDays = avgResolutionDays,
        aiInsightsSummary = aiInsightsSummary,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(domain: CommunityMetrics) = MetricsEntity(
            locationKey = domain.locationKey,
            state = domain.state,
            district = domain.district,
            tehsil = domain.tehsil,
            village = domain.village,
            healthScore = domain.healthScore,
            activeCount = domain.activeCount,
            resolvedCount = domain.resolvedCount,
            avgResolutionDays = domain.avgResolutionDays,
            aiInsightsSummary = domain.aiInsightsSummary,
            updatedAt = domain.updatedAt
        )
    }
}

@Entity(
    tableName = "locations",
    indices = [androidx.room.Index(value = ["state", "district", "tehsil", "village"], unique = true)]
)
data class LocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val state: String,
    val district: String,
    val tehsil: String,
    val village: String
)

@Entity(tableName = "tenants")
data class TenantEntity(
    @PrimaryKey val tenantId: String, // format: CHAI-[STATE]-[DISTRICT]-[LOCALITY]-[RANDOM]
    val tenantName: String,
    val state: String,
    val district: String,
    val tehsil: String,
    val village: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "ACTIVE",
    val metadata: String = ""
)

@Entity(tableName = "authority_invitations")
data class AuthorityInvitationEntity(
    @PrimaryKey val invitationCode: String,
    val tenantId: String,
    val role: String, // "AUTHORITY" or "SUPER_ADMIN"
    val isUsed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000) // 7 days
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dataType: String, // "REPORT_CREATE", "REPORT_VOTE", "METRICS_UPDATE"
    val payload: String, // JSON payload containing the object data
    val createdAt: Long = System.currentTimeMillis(),
    val attempts: Int = 0,
    val status: String = "PENDING" // "PENDING", "FAILED", "SYNCED"
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String,
    val tenantId: String,
    val device: String,
    val action: String,
    val result: String, // "SUCCESS" or "FAILED"
    val details: String = ""
)

