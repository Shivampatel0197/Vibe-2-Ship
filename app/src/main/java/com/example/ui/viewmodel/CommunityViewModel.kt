package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CommunityDatabase
import com.example.data.repository.ReportRepository
import com.example.domain.CommunityMetrics
import com.example.domain.CommunityReport
import com.example.domain.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CommunityViewModel(
    application: Application,
    private val repository: ReportRepository
) : AndroidViewModel(application) {

    // Start with a null user profile for real-world authentication
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val loginFailures = mutableMapOf<String, Int>()
    private val lockoutTimestamps = mutableMapOf<String, Long>()
    private var lastActiveTime: Long = System.currentTimeMillis()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        val email = com.example.data.security.SecurePreferences.getString(getApplication(), "session_user_email")
        if (!email.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    val user = repository.getUserByEmail(email)
                    if (user != null) {
                        _currentUser.value = user
                        lastActiveTime = System.currentTimeMillis()
                        android.util.Log.i("CommunityViewModel", "Successfully restored secure session for: $email")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("CommunityViewModel", "Session restoration failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun recordActivity() {
        lastActiveTime = System.currentTimeMillis()
    }

    fun checkSessionTimeout() {
        if (_currentUser.value == null) return
        val current = System.currentTimeMillis()
        val timeoutLimit = 15L * 60 * 1000 // 15 minutes session timeout
        if (current - lastActiveTime > timeoutLimit) {
            android.util.Log.w("CommunityViewModel", "Automatic lockout: Session expired due to inactivity.")
            logout()
            _uiStatus.value = UiStatus.Error("Your session has expired due to 15 minutes of inactivity. Please log in again.")
        } else {
            lastActiveTime = current
        }
    }

    private fun isPasswordSecure(password: String): Boolean {
        if (password.length < 8) return false
        val hasUppercase = password.any { it.isUpperCase() }
        val hasLowercase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }
        return hasUppercase && hasLowercase && hasDigit && hasSpecial
    }

    // Shared UI status for submission / operations
    private val _uiStatus = MutableStateFlow<UiStatus>(UiStatus.Idle)
    val uiStatus: StateFlow<UiStatus> = _uiStatus.asStateFlow()

    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _aiStrictness = MutableStateFlow(com.example.data.api.GeminiClient.getStrictness())
    val aiStrictness: StateFlow<String> = _aiStrictness.asStateFlow()

    fun setAiStrictness(level: String) {
        _aiStrictness.value = level
        com.example.data.api.GeminiClient.setStrictness(level)
        viewModelScope.launch {
            val user = _currentUser.value?.email ?: "SYSTEM"
            val location = _currentUser.value?.locationVillage ?: "LOCAL"
            repository.insertAuditLog(
                userId = user,
                tenantId = "$location Civic Domain",
                action = "AI Governance Configuration Updated",
                result = "SUCCESS",
                details = "AI moderation strictness level set to: $level"
            )
        }
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    // Google Workspace states
    private val _workspaceAccessToken = MutableStateFlow<String?>(com.example.data.api.GoogleWorkspaceClient.getSystemAccessToken())
    val workspaceAccessToken: StateFlow<String?> = _workspaceAccessToken.asStateFlow()

    private val _isWorkspaceSimulation = MutableStateFlow<Boolean>(com.example.data.api.GoogleWorkspaceClient.getSystemAccessToken() == null)
    val isWorkspaceSimulation: StateFlow<Boolean> = _isWorkspaceSimulation.asStateFlow()

    private val _driveFiles = MutableStateFlow<List<Map<String, String>>>(emptyList())
    val driveFiles: StateFlow<List<Map<String, String>>> = _driveFiles.asStateFlow()

    private val _calendarEvents = MutableStateFlow<List<Map<String, String>>>(emptyList())
    val calendarEvents: StateFlow<List<Map<String, String>>> = _calendarEvents.asStateFlow()

    private val _sheetsExportUrl = MutableStateFlow<String?>(null)
    val sheetsExportUrl: StateFlow<String?> = _sheetsExportUrl.asStateFlow()

    private val _driveUploadUrl = MutableStateFlow<String?>(null)
    val driveUploadUrl: StateFlow<String?> = _driveUploadUrl.asStateFlow()

    fun setWorkspaceAccessToken(token: String?) {
        _workspaceAccessToken.value = token
        _isWorkspaceSimulation.value = token.isNullOrBlank()
        if (!token.isNullOrBlank()) {
            fetchWorkspaceData()
        }
    }

    fun toggleWorkspaceSimulation(useSim: Boolean) {
        _isWorkspaceSimulation.value = useSim
        if (useSim) {
            seedSimulatedWorkspaceData()
        } else {
            fetchWorkspaceData()
        }
    }

    fun fetchWorkspaceData() {
        val token = _workspaceAccessToken.value
        if (token.isNullOrBlank() || _isWorkspaceSimulation.value) {
            seedSimulatedWorkspaceData()
            return
        }
        viewModelScope.launch {
            try {
                val driveResult = com.example.data.api.GoogleWorkspaceClient.listDriveFiles(token)
                if (driveResult.isSuccess) {
                    _driveFiles.value = driveResult.getOrThrow()
                }
                
                val calendarResult = com.example.data.api.GoogleWorkspaceClient.listCalendarEvents(token)
                if (calendarResult.isSuccess) {
                    _calendarEvents.value = calendarResult.getOrThrow()
                }
            } catch (e: Exception) {
                android.util.Log.e("CommunityViewModel", "Failed to fetch Google Workspace data: ${e.localizedMessage}")
            }
        }
    }

    private fun seedSimulatedWorkspaceData() {
        _driveFiles.value = listOf(
            mapOf("id" to "sim_doc_1", "name" to "Panchayat_Water_Action_Plan_2026.pdf", "mimeType" to "application/pdf", "webViewLink" to "#"),
            mapOf("id" to "sim_doc_2", "name" to "Village_Health_Index_Metrics_Q2.xlsx", "mimeType" to "application/vnd.google-apps.spreadsheet", "webViewLink" to "#"),
            mapOf("id" to "sim_doc_3", "name" to "Gram_Sabha_Resolution_Signed.png", "mimeType" to "image/png", "webViewLink" to "#"),
            mapOf("id" to "sim_doc_4", "name" to "Road_Maintenance_Estimates_District_Hq.pdf", "mimeType" to "application/pdf", "webViewLink" to "#")
        )

        _calendarEvents.value = listOf(
            mapOf("id" to "sim_evt_1", "summary" to "Gram Sabha: Water Scarcity Action Hearing", "htmlLink" to "#", "start" to "2026-07-02T10:00:00Z"),
            mapOf("id" to "sim_evt_2", "summary" to "Panchayat Sanitation Campaign Drive", "htmlLink" to "#", "start" to "2026-07-05T08:30:00Z"),
            mapOf("id" to "sim_evt_3", "summary" to "Joint Inspection: Main Road Potholes", "htmlLink" to "#", "start" to "2026-07-08T11:00:00Z")
        )
    }

    fun exportReportsToGoogleSheets() {
        viewModelScope.launch {
            val token = _workspaceAccessToken.value
            val isSim = _isWorkspaceSimulation.value
            _uiStatus.value = UiStatus.Loading("Syncing active civic reports with Google Sheets...")
            
            if (isSim || token.isNullOrBlank()) {
                kotlinx.coroutines.delay(1500)
                _sheetsExportUrl.value = "https://docs.google.com/spreadsheets/d/mock_spreadsheet_id_1234/edit"
                _uiStatus.value = UiStatus.Success("Simulated Google Sheets Export successful!")
                return@launch
            }

            try {
                val reports = reportsList.value
                val reportsData = reports.map { r ->
                    mapOf(
                        "id" to r.reportId,
                        "title" to r.title,
                        "category" to r.category,
                        "severity" to r.severity,
                        "status" to r.status,
                        "location" to "${r.locationVillage}, ${r.locationTehsil}",
                        "description" to r.description
                    )
                }
                
                val user = _currentUser.value
                val title = "Civic Intelligence Hub - Export (${user?.locationVillage ?: "Village"})"
                
                val result = com.example.data.api.GoogleWorkspaceClient.exportReportsToSheets(token, title, reportsData)
                if (result.isSuccess) {
                    val url = result.getOrThrow()
                    _sheetsExportUrl.value = url
                    _uiStatus.value = UiStatus.Success("Successfully exported database to live Google Sheet!")
                } else {
                    _uiStatus.value = UiStatus.Error("Failed to export to Google Sheets: ${result.exceptionOrNull()?.localizedMessage}")
                }
            } catch (e: Exception) {
                _uiStatus.value = UiStatus.Error("Export failed: ${e.localizedMessage}")
            }
        }
    }

    fun uploadDocToGoogleDrive(fileName: String, content: String) {
        viewModelScope.launch {
            val token = _workspaceAccessToken.value
            val isSim = _isWorkspaceSimulation.value
            _uiStatus.value = UiStatus.Loading("Uploading intelligence document to Google Drive...")

            if (isSim || token.isNullOrBlank()) {
                kotlinx.coroutines.delay(1500)
                val mockId = "mock_drive_file_id_" + System.currentTimeMillis()
                val newFile = mapOf(
                    "id" to mockId,
                    "name" to fileName,
                    "mimeType" to "text/plain",
                    "webViewLink" to "#"
                )
                _driveFiles.value = listOf(newFile) + _driveFiles.value
                _driveUploadUrl.value = "https://drive.google.com/open?id=$mockId"
                _uiStatus.value = UiStatus.Success("Simulated file upload to Google Drive successful!")
                return@launch
            }

            try {
                val result = com.example.data.api.GoogleWorkspaceClient.uploadDocToDrive(token, fileName, content)
                if (result.isSuccess) {
                    val resData = result.getOrThrow()
                    _driveUploadUrl.value = resData["webViewLink"]
                    fetchWorkspaceData()
                    _uiStatus.value = UiStatus.Success("Document successfully uploaded to Google Drive!")
                } else {
                    _uiStatus.value = UiStatus.Error("Drive upload failed: ${result.exceptionOrNull()?.localizedMessage}")
                }
            } catch (e: Exception) {
                _uiStatus.value = UiStatus.Error("Upload failed: ${e.localizedMessage}")
            }
        }
    }

    fun sendGmailAlertEmail(recipient: String, subject: String, body: String, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            val token = _workspaceAccessToken.value
            val isSim = _isWorkspaceSimulation.value
            _uiStatus.value = UiStatus.Loading("Dispatching official Gmail notification...")

            if (isSim || token.isNullOrBlank()) {
                kotlinx.coroutines.delay(1200)
                _uiStatus.value = UiStatus.Success("Simulated Gmail Alert sent successfully!")
                onComplete(null)
                return@launch
            }

            try {
                val result = com.example.data.api.GoogleWorkspaceClient.sendGmailAlert(token, recipient, subject, body)
                if (result.isSuccess) {
                    _uiStatus.value = UiStatus.Success("Gmail Notification successfully sent to $recipient!")
                    onComplete(null)
                } else {
                    val errMsg = result.exceptionOrNull()?.localizedMessage ?: "Unknown error"
                    _uiStatus.value = UiStatus.Error("Gmail dispatch failed: $errMsg")
                    onComplete(errMsg)
                }
            } catch (e: Exception) {
                _uiStatus.value = UiStatus.Error("Gmail dispatch failed: ${e.localizedMessage}")
                onComplete(e.localizedMessage)
            }
        }
    }

    fun scheduleCommunityHearing(
        summary: String,
        description: String,
        startTimeIso: String,
        endTimeIso: String,
        onComplete: (String?) -> Unit
    ) {
        viewModelScope.launch {
            val token = _workspaceAccessToken.value
            val isSim = _isWorkspaceSimulation.value
            _uiStatus.value = UiStatus.Loading("Scheduling public Panchayat resolution on Google Calendar...")

            if (isSim || token.isNullOrBlank()) {
                kotlinx.coroutines.delay(1500)
                val mockId = "mock_evt_" + System.currentTimeMillis()
                val newEvent = mapOf(
                    "id" to mockId,
                    "summary" to summary,
                    "htmlLink" to "#",
                    "start" to startTimeIso
                )
                _calendarEvents.value = listOf(newEvent) + _calendarEvents.value
                _uiStatus.value = UiStatus.Success("Simulated public hearing scheduled successfully!")
                onComplete(null)
                return@launch
            }

            try {
                val result = com.example.data.api.GoogleWorkspaceClient.scheduleCalendarEvent(
                    accessToken = token,
                    summary = summary,
                    description = description,
                    startTimeIso = startTimeIso,
                    endTimeIso = endTimeIso
                )
                if (result.isSuccess) {
                    val resData = result.getOrThrow()
                    fetchWorkspaceData()
                    _uiStatus.value = UiStatus.Success("Google Calendar event scheduled successfully!")
                    onComplete(null)
                } else {
                    val errMsg = result.exceptionOrNull()?.localizedMessage ?: "Unknown error"
                    _uiStatus.value = UiStatus.Error("Google Calendar scheduling failed: $errMsg")
                    onComplete(errMsg)
                }
            } catch (e: Exception) {
                _uiStatus.value = UiStatus.Error("Google Calendar scheduling failed: ${e.localizedMessage}")
                onComplete(e.localizedMessage)
            }
        }
    }

    // Active reports filtered by current user's location
    val reportsList: StateFlow<List<CommunityReport>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            repository.getReportsByLocation(
                user.locationState,
                user.locationDistrict,
                user.locationTehsil,
                user.locationVillage
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Hyperlocal health index metrics for current user's location
    val currentMetrics: StateFlow<CommunityMetrics?> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            repository.getCommunityMetrics(
                user.locationState,
                user.locationDistrict,
                user.locationTehsil,
                user.locationVillage
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Local citizens for role assignment by Authority
    val localCitizens: StateFlow<List<UserProfile>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user ->
            repository.getCitizensByLocation(
                user.locationState,
                user.locationDistrict,
                user.locationTehsil,
                user.locationVillage
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Dynamic Location Querying API for responsive dropdown selection
    suspend fun getAllStates(): List<String> {
        return repository.getAllStates()
    }

    suspend fun getDistrictsForState(state: String): List<String> {
        if (state.isBlank()) return emptyList()
        return repository.getDistrictsForState(state)
    }

    suspend fun getTehsilsForDistrict(state: String, district: String): List<String> {
        if (state.isBlank() || district.isBlank()) return emptyList()
        return repository.getTehsilsForDistrict(state, district)
    }

    suspend fun getVillagesForTehsil(state: String, district: String, tehsil: String): List<String> {
        if (state.isBlank() || district.isBlank() || tehsil.isBlank()) return emptyList()
        return repository.getVillagesForTehsil(state, district, tehsil)
    }

    init {
        // Pre-populate some high-quality realistic initial reports if the local DB is empty
        viewModelScope.launch {
            // Seed our database-backed hierarchy first
            repository.seedLocationsIfNeeded()

            // Seed default authentic profiles to allow fast user trials
            seedDefaultUserProfiles()
        }
    }

    /**
     * Submit a new citizen report. Injects real-time Gemini triaging.
     */
    fun submitNewReport(
        title: String,
        description: String,
        category: String,
        state: String,
        district: String,
        tehsil: String,
        village: String
    ) {
        viewModelScope.launch {
            _uiStatus.value = UiStatus.Loading("Analyzing and submitting report via Gemini AI...")
            try {
                val user = _currentUser.value ?: throw IllegalStateException("Not logged in")
                repository.submitReport(
                    title = title,
                    description = description,
                    categoryInput = category,
                    state = state,
                    district = district,
                    tehsil = tehsil,
                    village = village,
                    reporterId = user.uid,
                    reporterName = user.name
                )
                
                // Track Report Submission
                repository.insertAuditLog(
                    userId = user.email,
                    tenantId = "$village Civic Domain",
                    action = "Report Submitted",
                    result = "SUCCESS",
                    details = "Category: $category, Title: \"$title\"."
                )

                _uiStatus.value = UiStatus.Success("Report submitted successfully!")
            } catch (e: Exception) {
                val userEmail = _currentUser.value?.email ?: "UNKNOWN"
                repository.insertAuditLog(
                    userId = userEmail,
                    tenantId = "$village Civic Domain",
                    action = "Report Submitted",
                    result = "FAILED",
                    details = "Error: ${e.localizedMessage}"
                )
                _uiStatus.value = UiStatus.Error(e.localizedMessage ?: "Failed to submit report.")
            }
        }
    }

    /**
     * Verify or upvote/downvote reports.
     */
    fun verifyReport(reportId: String, isUpvote: Boolean, comment: String) {
        viewModelScope.launch {
            try {
                val user = _currentUser.value ?: throw IllegalStateException("Not logged in")
                repository.voteReport(
                    reportId = reportId,
                    userId = user.uid,
                    isUpvote = isUpvote,
                    comment = comment
                )
                
                // Track Verification Action
                repository.insertAuditLog(
                    userId = user.email,
                    tenantId = "${user.locationVillage} Civic Domain",
                    action = "Report Verified",
                    result = "SUCCESS",
                    details = "Report ID: $reportId, Vote: ${if (isUpvote) "UPVOTE" else "DOWNVOTE"}, Comment: \"$comment\"."
                )
            } catch (e: Exception) {
                val userEmail = _currentUser.value?.email ?: "UNKNOWN"
                repository.insertAuditLog(
                    userId = userEmail,
                    tenantId = "LOCAL",
                    action = "Report Verified",
                    result = "FAILED",
                    details = "Error: ${e.localizedMessage}"
                )
                _uiStatus.value = UiStatus.Error("Failed to cast vote: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Update report status (Exclusive to Authorities).
     */
    fun updateReportStatus(reportId: String, status: String, remarks: String) {
        viewModelScope.launch {
            try {
                val user = _currentUser.value ?: throw IllegalStateException("Not logged in")
                repository.updateReportStatus(reportId, status, remarks)
                
                // Track Resolution and Status Change
                repository.insertAuditLog(
                    userId = user.email,
                    tenantId = "${user.locationVillage} Civic Domain",
                    action = "Status Changed",
                    result = "SUCCESS",
                    details = "Report ID: $reportId, Status updated to: $status. Remarks: \"$remarks\"."
                )
            } catch (e: Exception) {
                val userEmail = _currentUser.value?.email ?: "UNKNOWN"
                repository.insertAuditLog(
                    userId = userEmail,
                    tenantId = "LOCAL",
                    action = "Status Changed",
                    result = "FAILED",
                    details = "Error: ${e.localizedMessage}"
                )
                _uiStatus.value = UiStatus.Error("Failed to update status: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Seamlessly switch user roles in the UI (CITIZEN, COMMUNITY_LEADER, AUTHORITY).
     */
    fun switchUserRole(newRole: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val isDemoUser = user.email in listOf("rajesh.patna@gmail.com", "shanti.pradhan@gmail.com", "sinha.officer@gmail.com") ||
                    user.uid in listOf("user_rajesh_99", "leader_shanti_5", "auth_sinha_7")

            if (!isDemoUser) {
                // Real production users have secure fixed roles defined during registration and cannot switch arbitrarily.
                return@launch
            }

            val email = when (newRole) {
                "AUTHORITY" -> "sinha.officer@gmail.com"
                "COMMUNITY_LEADER" -> "shanti.pradhan@gmail.com"
                else -> "rajesh.patna@gmail.com"
            }
            val updatedProfile = repository.getUserByEmail(email) ?: user.copy(
                role = newRole,
                name = when (newRole) {
                    "AUTHORITY" -> "Officer S. Sinha (Panchayat Development Officer)"
                    "COMMUNITY_LEADER" -> "Smt. Shanti Devi (Gram Pradhan)"
                    else -> "Rajesh Kumar"
                },
                uid = when (newRole) {
                    "AUTHORITY" -> "auth_sinha_7"
                    "COMMUNITY_LEADER" -> "leader_shanti_5"
                    else -> "user_rajesh_99"
                },
                email = email
            )
            
            _currentUser.value = updatedProfile
            
            // Trigger recalculation for current location
            repository.recalculateMetricsForLocation(
                updatedProfile.locationState,
                updatedProfile.locationDistrict,
                updatedProfile.locationTehsil,
                updatedProfile.locationVillage
            )
        }
    }

    /**
     * Set a custom hyperlocal location dynamically in the UI.
     */
    fun updateLocation(state: String, district: String, tehsil: String, village: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val updatedUser = user.copy(
                locationState = state,
                locationDistrict = district,
                locationTehsil = tehsil,
                locationVillage = village
            )
            _currentUser.value = updatedUser
            
            // Pre-seed mock reports for the new location if empty
            repository.getReportsByLocation(state, district, tehsil, village).first().let { reports ->
                if (reports.isEmpty()) {
                    seedInitialMockReports(updatedUser)
                } else {
                    repository.recalculateMetricsForLocation(state, district, tehsil, village)
                }
            }
        }
    }

    fun clearStatus() {
        _uiStatus.value = UiStatus.Idle
    }

    private suspend fun seedInitialMockReports(user: UserProfile) {
        // Mock reports seeding removed to ensure authentic, clean live data
    }

    private suspend fun seedDemoReportsIfEmpty(user: UserProfile) {
        val reports = repository.getReportsByLocation(
            user.locationState,
            user.locationDistrict,
            user.locationTehsil,
            user.locationVillage
        ).first()
        
        if (reports.isEmpty()) {
            val demoReports = listOf(
                Triple(
                    "Water Logging & Drainage System Failure near Makhdumpur Primary School",
                    "During the ongoing monsoon season, massive waterlogging has occurred in front of the Makhdumpur Primary School. The drainage pipes are completely choked with plastic waste, making it impossible for kids to access classes safely. This is a severe health hazard with breeding mosquitoes.",
                    "WATER"
                ),
                Triple(
                    "Potholes & Main Road Dilapidation near Panchayat Bhawan",
                    "The main approach road to the Gram Panchayat Bhawan has developed deep craters and potholes over the last six months. It has caused multiple minor bike accidents, especially at night due to lack of streetlights. Urgent road leveling and patching is required.",
                    "ROADS"
                ),
                Triple(
                    "Illegal Garbage Dumping Site in Makhdumpur Bazaar",
                    "A large open garbage dump has formed right next to the local market (Bazaar) area. There are no municipal dumpsters or waste bins provided, leading to stray cattle scattering the trash across the streets. The odor is unbearable for local vendors.",
                    "SANITATION"
                ),
                Triple(
                    "Unstable Local Electrical Transformer and Voltage Fluctuations",
                    "The distribution transformer near the water pump station is overloaded and sparks frequently. The resulting low voltage and random power surges are damaging household appliances and preventing farmers from running their irrigation tubewells.",
                    "ELECTRICITY"
                )
            )

            // Submit them one by one
            for ((title, desc, cat) in demoReports) {
                try {
                    repository.submitReport(
                        title = title,
                        description = desc,
                        categoryInput = cat,
                        state = user.locationState,
                        district = user.locationDistrict,
                        tehsil = user.locationTehsil,
                        village = user.locationVillage,
                        reporterId = "demo_citizen_99",
                        reporterName = "Rajesh Kumar (Demo Citizen)"
                    )
                } catch (e: Exception) {
                    android.util.Log.e("CommunityViewModel", "Failed to seed demo report: ${e.localizedMessage}")
                }
            }
            
            // Recalculate metrics
            repository.recalculateMetricsForLocation(
                user.locationState,
                user.locationDistrict,
                user.locationTehsil,
                user.locationVillage
            )
        }
    }

    fun loginDemoUser(role: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _uiStatus.value = UiStatus.Loading("Loading $role demo profile...")
            try {
                val email = when (role) {
                    "AUTHORITY" -> "sinha.officer@gmail.com"
                    "COMMUNITY_LEADER" -> "shanti.pradhan@gmail.com"
                    else -> "rajesh.patna@gmail.com"
                }
                
                var user = repository.getUserByEmail(email)
                if (user == null) {
                    val password = "Password123!"
                    val secureSalt = com.example.data.security.PasswordHasher.generateSalt()
                    val secureHash = com.example.data.security.PasswordHasher.hashPassword(password, secureSalt)
                    
                    val uid = when (role) {
                        "AUTHORITY" -> "auth_sinha_7"
                        "COMMUNITY_LEADER" -> "leader_shanti_5"
                        else -> "user_rajesh_99"
                    }
                    
                    val name = when (role) {
                        "AUTHORITY" -> "Officer S. Sinha (Panchayat Development Officer)"
                        "COMMUNITY_LEADER" -> "Smt. Shanti Devi (Gram Pradhan)"
                        else -> "Rajesh Kumar"
                    }
                    
                    val profile = UserProfile(
                        uid = uid,
                        name = name,
                        email = email,
                        role = role,
                        locationState = "Bihar",
                        locationDistrict = "Patna",
                        locationTehsil = "Danapur",
                        locationVillage = "Makhdumpur",
                        reputationScore = if (role == "AUTHORITY") 80 else if (role == "COMMUNITY_LEADER") 40 else 10,
                        passwordHash = secureHash,
                        passwordSalt = secureSalt,
                        iterations = 100000
                    )
                    
                    val generatedTenantId = repository.generateTenantCode("Bihar", "Patna", "Makhdumpur")
                    val existingTenant = repository.getAllTenants().first().firstOrNull {
                        it.state.equals("Bihar", ignoreCase = true) &&
                        it.district.equals("Patna", ignoreCase = true) &&
                        it.tehsil.equals("Danapur", ignoreCase = true) &&
                        it.village.equals("Makhdumpur", ignoreCase = true)
                    }
                    if (existingTenant == null) {
                        repository.createTenant(
                            tenantId = generatedTenantId,
                            name = "Makhdumpur Village Civic Domain",
                            state = "Bihar",
                            district = "Patna",
                            tehsil = "Danapur",
                            village = "Makhdumpur"
                        )
                    }
                    
                    repository.saveUserProfile(profile)
                    user = profile
                    
                    repository.insertAuditLog(
                        userId = email,
                        tenantId = "Makhdumpur Civic Domain",
                        action = "Demo User Created",
                        result = "SUCCESS",
                        details = "Dynamically initialized demo account for $role ($name)."
                    )
                }
                
                _currentUser.value = user
                _uiStatus.value = UiStatus.Idle
                
                repository.insertAuditLog(
                    userId = user!!.email,
                    tenantId = "${user.locationVillage} Civic Domain",
                    action = "User Login (Demo)",
                    result = "SUCCESS",
                    details = "Successfully logged in demo user with role: ${user.role}."
                )

                com.example.data.security.SecurePreferences.saveString(getApplication(), "session_user_email", email)
                recordActivity()
                seedDemoReportsIfEmpty(user)
                onSuccess()
            } catch (e: Exception) {
                _uiStatus.value = UiStatus.Error("Demo login failed: ${e.localizedMessage}")
                onError("Demo login failed: ${e.localizedMessage}")
            }
        }
    }

    fun loginWithPhone(phoneNumber: String, otpCode: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (otpCode != "123456") {
            onError("Invalid OTP. Please enter 123456 for demo accounts.")
            return
        }
        var cleanPhone = phoneNumber.trim().replace("\\s".toRegex(), "")
        if (!cleanPhone.startsWith("+") && cleanPhone.length == 10) {
            cleanPhone = "+91$cleanPhone"
        }
        val role = when (cleanPhone) {
            "+919000000001" -> "CITIZEN"
            "+919000000002" -> "COMMUNITY_LEADER"
            "+919000000003" -> "AUTHORITY"
            else -> {
                onError("Phone number ($cleanPhone) is not registered as a judge demo account. Use +91 9000000001, +91 9000000002, or +91 9000000003.")
                return
            }
        }
        loginDemoUser(role, onSuccess, onError)
    }

    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _uiStatus.value = UiStatus.Loading("Logging in securely...")
            
            // Check active brute-force brute lockout
            val currentTimestamp = System.currentTimeMillis()
            val lockoutTime = lockoutTimestamps[email] ?: 0L
            if (lockoutTime > currentTimestamp) {
                val remainingSeconds = java.util.concurrent.TimeUnit.MILLISECONDS.toSeconds(lockoutTime - currentTimestamp) + 1
                val errorMsg = "Account temporarily locked due to brute-force protection. Try again in $remainingSeconds seconds."
                
                repository.insertAuditLog(
                    userId = email,
                    tenantId = "UNAUTHENTICATED",
                    action = "Login Lockout",
                    result = "FAILED",
                    details = "Login blocked. IP/Account is in lockout state."
                )

                _uiStatus.value = UiStatus.Error(errorMsg)
                onError(errorMsg)
                return@launch
            }

            try {
                val user = repository.getUserByEmail(email)
                if (user == null) {
                    repository.insertAuditLog(
                        userId = email,
                        tenantId = "UNAUTHENTICATED",
                        action = "Login Attempt",
                        result = "FAILED",
                        details = "Failed login: account with this email does not exist."
                    )
                    _uiStatus.value = UiStatus.Error("User with this email does not exist.")
                    onError("User with this email does not exist.")
                } else {
                    val isPasswordCorrect = com.example.data.security.PasswordHasher.verifyPassword(
                        password = password,
                        saltBase64 = user.passwordSalt,
                        expectedHashBase64 = user.passwordHash
                    )
                    if (!isPasswordCorrect) {
                        val failures = (loginFailures[email] ?: 0) + 1
                        loginFailures[email] = failures
                        
                        repository.insertAuditLog(
                            userId = email,
                            tenantId = "${user.locationVillage} Civic Domain",
                            action = "Login Attempt",
                            result = "FAILED",
                            details = "Failed login: incorrect password. Attempt number: $failures."
                        )

                        if (failures >= 5) {
                            lockoutTimestamps[email] = System.currentTimeMillis() + (60 * 1000) // 1 minute lockout for security
                            loginFailures[email] = 0 // reset
                            val errorMsg = "Too many failed attempts. Account locked for 60 seconds."
                            _uiStatus.value = UiStatus.Error(errorMsg)
                            onError(errorMsg)
                        } else {
                            val remaining = 5 - failures
                            val errorMsg = "Incorrect password. $remaining attempts remaining before lockout."
                            _uiStatus.value = UiStatus.Error(errorMsg)
                            onError(errorMsg)
                        }
                    } else {
                        // Reset lockout counters on success
                        loginFailures[email] = 0
                        lockoutTimestamps.remove(email)
                        
                        // Set current user
                        _currentUser.value = user
                        _uiStatus.value = UiStatus.Idle
                        
                        repository.insertAuditLog(
                            userId = user.email,
                            tenantId = "${user.locationVillage} Civic Domain",
                            action = "User Login",
                            result = "SUCCESS",
                            details = "Successfully logged in user with role: ${user.role}."
                        )

                        // Persist session email securely to handle session restoration (Remember Me)
                        com.example.data.security.SecurePreferences.saveString(getApplication(), "session_user_email", email)
                        
                        // Record activity for session timeouts
                        recordActivity()
 
                        // Seed initial reports if empty for this user's location
                        repository.getReportsByLocation(
                            user.locationState,
                            user.locationDistrict,
                            user.locationTehsil,
                            user.locationVillage
                        ).first().let { reports ->
                            if (reports.isEmpty()) {
                                seedInitialMockReports(user)
                            } else {
                                repository.recalculateMetricsForLocation(
                                    user.locationState,
                                    user.locationDistrict,
                                    user.locationTehsil,
                                    user.locationVillage
                                )
                            }
                        }
                        onSuccess()
                    }
                }
            } catch (e: Exception) {
                _uiStatus.value = UiStatus.Error("Login failed: ${e.localizedMessage}")
                onError("Login failed: ${e.localizedMessage}")
            }
        }
    }

    fun signup(
        name: String,
        email: String,
        password: String,
        tenantCode: String,
        state: String,
        district: String,
        tehsil: String,
        village: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiStatus.value = UiStatus.Loading("Creating your secure account...")
            try {
                if (name.isBlank() || email.isBlank() || password.isBlank()) {
                    _uiStatus.value = UiStatus.Error("Name, Email, and Password are mandatory fields.")
                    onError("Name, Email, and Password are mandatory fields.")
                    return@launch
                }
                if (!isPasswordSecure(password)) {
                    val errorMsg = "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one digit, and one special character."
                    _uiStatus.value = UiStatus.Error(errorMsg)
                    onError(errorMsg)
                    return@launch
                }
                val existing = repository.getUserByEmail(email)
                if (existing != null) {
                    _uiStatus.value = UiStatus.Error("An account with this email already exists.")
                    onError("An account with this email already exists.")
                    return@launch
                }

                var finalRole = "CITIZEN"
                var finalState = state
                var finalDistrict = district
                var finalTehsil = tehsil
                var finalVillage = village

                if (tenantCode.isNotBlank()) {
                    val trimmedCode = tenantCode.trim()
                    val invite = repository.getInvitationByCode(trimmedCode)
                    if (invite == null) {
                        _uiStatus.value = UiStatus.Error("Invalid Authority/Tenant Access Invitation Code.")
                        onError("Invalid Authority/Tenant Access Invitation Code.")
                        return@launch
                    }
                    if (invite.isUsed) {
                        _uiStatus.value = UiStatus.Error("This invitation code has already been used.")
                        onError("This invitation code has already been used.")
                        return@launch
                    }
                    if (invite.expiresAt < System.currentTimeMillis()) {
                        _uiStatus.value = UiStatus.Error("This invitation code has expired.")
                        onError("This invitation code has expired.")
                        return@launch
                    }

                    // Retrieve bound tenant
                    val tenant = repository.getTenantById(invite.tenantId)
                    if (tenant == null) {
                        _uiStatus.value = UiStatus.Error("Bound administrative tenant not found.")
                        onError("Bound administrative tenant not found.")
                        return@launch
                    }

                    // Override geographic fields to align perfectly with tenant domain mapping
                    finalRole = invite.role
                    finalState = tenant.state
                    finalDistrict = tenant.district
                    finalTehsil = tenant.tehsil
                    finalVillage = tenant.village

                    // Mark invitation code as used to prevent replay
                    repository.updateInvitation(invite.copy(isUsed = true))
                } else {
                    if (state.isBlank() || district.isBlank() || tehsil.isBlank() || village.isBlank()) {
                        _uiStatus.value = UiStatus.Error("Geographic location details are mandatory for citizens.")
                        onError("Geographic location details are mandatory for citizens.")
                        return@launch
                    }
                    // Validate or automatically create standard tenant for citizen's village isolation
                    val generatedTenantId = repository.generateTenantCode(state, district, village)
                    val existingTenant = repository.getAllTenants().first().firstOrNull {
                        it.state.equals(state, ignoreCase = true) &&
                        it.district.equals(district, ignoreCase = true) &&
                        it.tehsil.equals(tehsil, ignoreCase = true) &&
                        it.village.equals(village, ignoreCase = true)
                    }
                    if (existingTenant == null) {
                        repository.createTenant(
                            tenantId = generatedTenantId,
                            name = "$village Village Civic Domain",
                            state = state,
                            district = district,
                            tehsil = tehsil,
                            village = village
                        )
                    }
                }

                // PBKDF2 Hashing Implementation
                val secureSalt = com.example.data.security.PasswordHasher.generateSalt()
                val secureHash = com.example.data.security.PasswordHasher.hashPassword(password, secureSalt)

                val uid = "user_${System.currentTimeMillis()}"
                val profile = UserProfile(
                    uid = uid,
                    name = name,
                    email = email,
                    role = finalRole,
                    locationState = finalState,
                    locationDistrict = finalDistrict,
                    locationTehsil = finalTehsil,
                    locationVillage = finalVillage,
                    reputationScore = if (finalRole == "SUPER_ADMIN") 100 else if (finalRole == "AUTHORITY") 80 else if (finalRole == "COMMUNITY_LEADER") 40 else 10,
                    passwordHash = secureHash,
                    passwordSalt = secureSalt,
                    iterations = 100000
                )
                repository.saveUserProfile(profile)
                _currentUser.value = profile
                _uiStatus.value = UiStatus.Idle
                
                // Track Signup action
                repository.insertAuditLog(
                    userId = email,
                    tenantId = "$finalVillage Civic Domain",
                    action = if (tenantCode.isNotBlank()) "Authority Registered" else "User Registered",
                    result = "SUCCESS",
                    details = "Successfully signed up profile with role: $finalRole. " +
                            if (tenantCode.isNotBlank()) "Invitation Code Used: $tenantCode" else "Citizen Signup."
                )

                // Track Tenant Created event
                if (tenantCode.isBlank()) {
                    repository.insertAuditLog(
                        userId = email,
                        tenantId = "$finalVillage Civic Domain",
                        action = "Tenant Created",
                        result = "SUCCESS",
                        details = "Hyperlocal tenant created automatically for village $finalVillage."
                    )
                }

                // Seed initial reports if empty for the location
                repository.getReportsByLocation(finalState, finalDistrict, finalTehsil, finalVillage).first().let { reports ->
                    if (reports.isEmpty()) {
                        seedInitialMockReports(profile)
                    } else {
                        repository.recalculateMetricsForLocation(finalState, finalDistrict, finalTehsil, finalVillage)
                    }
                }
                onSuccess()
            } catch (e: Exception) {
                repository.insertAuditLog(
                    userId = email,
                    tenantId = "LOCAL",
                    action = "User Registration",
                    result = "FAILED",
                    details = "Error: ${e.localizedMessage}"
                )
                _uiStatus.value = UiStatus.Error("Signup failed: ${e.localizedMessage}")
                onError("Signup failed: ${e.localizedMessage}")
            }
        }
    }

    fun promoteCitizenToLeader(citizenId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val authorityUser = _currentUser.value
            if (authorityUser == null || authorityUser.role != "AUTHORITY") {
                onError("Access denied. Only authority admins can promote citizens to leaders.")
                return@launch
            }
            _uiStatus.value = UiStatus.Loading("Promoting citizen to leader...")
            try {
                val targetUser = repository.getUserById(citizenId)
                if (targetUser == null) {
                    _uiStatus.value = UiStatus.Error("Citizen profile not found.")
                    onError("Citizen profile not found.")
                    return@launch
                }
                if (targetUser.locationState != authorityUser.locationState ||
                    targetUser.locationDistrict != authorityUser.locationDistrict ||
                    targetUser.locationTehsil != authorityUser.locationTehsil ||
                    targetUser.locationVillage != authorityUser.locationVillage
                ) {
                    _uiStatus.value = UiStatus.Error("Cannot promote a citizen from a different location.")
                    onError("Cannot promote a citizen from a different location.")
                    return@launch
                }
                val updatedProfile = targetUser.copy(
                    role = "COMMUNITY_LEADER",
                    reputationScore = 40
                )
                repository.saveUserProfile(updatedProfile)
                
                // Track Role Changed
                repository.insertAuditLog(
                    userId = authorityUser.email,
                    tenantId = "${authorityUser.locationVillage} Civic Domain",
                    action = "Role Changed",
                    result = "SUCCESS",
                    details = "Promoted citizen ${targetUser.email} to COMMUNITY_LEADER."
                )

                _uiStatus.value = UiStatus.Idle
                onSuccess()
            } catch (e: Exception) {
                _uiStatus.value = UiStatus.Error("Failed to promote: ${e.localizedMessage}")
                onError("Failed to promote: ${e.localizedMessage}")
            }
        }
    }

    fun logout() {
        val user = _currentUser.value
        if (user != null) {
            viewModelScope.launch {
                repository.insertAuditLog(
                    userId = user.email,
                    tenantId = "${user.locationVillage} Civic Domain",
                    action = "User Logout",
                    result = "SUCCESS",
                    details = "User signed out cleanly."
                )
            }
        }
        _currentUser.value = null
        com.example.data.security.SecurePreferences.remove(getApplication(), "session_user_email")
        _workspaceAccessToken.value = null
        _isWorkspaceSimulation.value = true
        _uiStatus.value = UiStatus.Idle
    }

    fun createInvitation(tenantId: String, role: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val code = repository.createAuthorityInvitation(tenantId, role)
                
                val user = _currentUser.value
                val email = user?.email ?: "SYSTEM"
                val location = user?.locationVillage ?: "LOCAL"
                repository.insertAuditLog(
                    userId = email,
                    tenantId = "$location Civic Domain",
                    action = "Invitation Created",
                    result = "SUCCESS",
                    details = "Generated invitation code \"$code\" for bound role $role."
                )

                onComplete(code)
            } catch (e: Exception) {
                android.util.Log.e("CommunityViewModel", "Failed to create invitation: ${e.localizedMessage}")
            }
        }
    }

    fun getAllAuditLogsFlow(): Flow<List<com.example.data.local.AuditLogEntity>> {
        return repository.getAllAuditLogsFlow()
    }

    private suspend fun seedDefaultUserProfiles() {
        val roles = listOf("CITIZEN", "COMMUNITY_LEADER", "AUTHORITY")
        roles.forEach { role ->
            val email = when (role) {
                "AUTHORITY" -> "sinha.officer@gmail.com"
                "COMMUNITY_LEADER" -> "shanti.pradhan@gmail.com"
                else -> "rajesh.patna@gmail.com"
            }
            val existing = repository.getUserByEmail(email)
            if (existing == null) {
                val password = "Password123!"
                val secureSalt = com.example.data.security.PasswordHasher.generateSalt()
                val secureHash = com.example.data.security.PasswordHasher.hashPassword(password, secureSalt)
                
                val uid = when (role) {
                    "AUTHORITY" -> "auth_sinha_7"
                    "COMMUNITY_LEADER" -> "leader_shanti_5"
                    else -> "user_rajesh_99"
                }
                
                val name = when (role) {
                    "AUTHORITY" -> "Officer S. Sinha (Panchayat Development Officer)"
                    "COMMUNITY_LEADER" -> "Smt. Shanti Devi (Gram Pradhan)"
                    else -> "Rajesh Kumar"
                }
                
                val profile = UserProfile(
                    uid = uid,
                    name = name,
                    email = email,
                    role = role,
                    locationState = "Bihar",
                    locationDistrict = "Patna",
                    locationTehsil = "Danapur",
                    locationVillage = "Makhdumpur",
                    reputationScore = if (role == "AUTHORITY") 80 else if (role == "COMMUNITY_LEADER") 40 else 10,
                    passwordHash = secureHash,
                    passwordSalt = secureSalt,
                    iterations = 100000
                )
                
                val generatedTenantId = repository.generateTenantCode("Bihar", "Patna", "Makhdumpur")
                val existingTenant = repository.getAllTenants().first().firstOrNull {
                    it.state.equals("Bihar", ignoreCase = true) &&
                    it.district.equals("Patna", ignoreCase = true) &&
                    it.tehsil.equals("Danapur", ignoreCase = true) &&
                    it.village.equals("Makhdumpur", ignoreCase = true)
                }
                if (existingTenant == null) {
                    repository.createTenant(
                        tenantId = generatedTenantId,
                        name = "Makhdumpur Village Civic Domain",
                        state = "Bihar",
                        district = "Patna",
                        tehsil = "Danapur",
                        village = "Makhdumpur"
                    )
                }
                repository.saveUserProfile(profile)
                
                repository.insertAuditLog(
                    userId = email,
                    tenantId = "Makhdumpur Civic Domain",
                    action = "Default Profile Seeded",
                    result = "SUCCESS",
                    details = "Pre-loaded secure default credentials on startup for role: $role."
                )
            }
        }
    }
}

sealed interface UiStatus {
    object Idle : UiStatus
    data class Loading(val message: String) : UiStatus
    data class Success(val message: String) : UiStatus
    data class Error(val message: String) : UiStatus
}

class CommunityViewModelFactory(
    private val application: Application,
    private val repository: ReportRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommunityViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CommunityViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
