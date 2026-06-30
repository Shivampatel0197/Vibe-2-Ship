package com.example.domain

data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val role: String, // "CITIZEN", "COMMUNITY_LEADER", "AUTHORITY"
    val locationState: String,
    val locationDistrict: String,
    val locationTehsil: String,
    val locationVillage: String,
    val reputationScore: Int = 10,
    val createdAt: Long = System.currentTimeMillis(),
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val iterations: Int = 100000
)

data class CommunityReport(
    val reportId: String,
    val reporterId: String,
    val reporterName: String,
    val title: String,
    val description: String,
    val category: String, // "WATER", "ROADS", "SANITATION", "ELECTRICITY", "SAFETY", "HEALTH"
    val status: String, // "PENDING", "VERIFIED", "IN_PROGRESS", "RESOLVED", "REJECTED"
    val severity: String, // "LOW", "MEDIUM", "HIGH", "CRITICAL"
    val locationState: String,
    val locationDistrict: String,
    val locationTehsil: String,
    val locationVillage: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val mediaUrl: String? = null,
    val upvotes: Int = 0,
    val downvotes: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null,
    val authorityRemarks: String? = null,
    
    // AI analysis parsed on submission
    val aiDuplicateChecked: Boolean = false,
    val aiImpactEstimate: String = "MEDIUM",
    val aiSummary: String = "",
    val aiConfidence: Float = 0.85f
)

data class VerificationVote(
    val voteId: String,
    val reportId: String,
    val userId: String,
    val isUpvote: Boolean,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class CommunityMetrics(
    val locationKey: String, // format: state_district_tehsil_village
    val state: String,
    val district: String,
    val tehsil: String,
    val village: String,
    val healthScore: Double, // 0 to 100
    val activeCount: Int,
    val resolvedCount: Int,
    val avgResolutionDays: Double,
    val aiInsightsSummary: String,
    val updatedAt: Long = System.currentTimeMillis()
)
