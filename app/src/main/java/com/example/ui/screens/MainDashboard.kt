package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CommunityMetrics
import com.example.domain.CommunityReport
import com.example.domain.UserProfile
import com.example.ui.viewmodel.CommunityViewModel
import com.example.ui.viewmodel.UiStatus
import com.example.data.local.AuditLogEntity
import androidx.compose.runtime.collectAsState
import java.text.SimpleDateFormat
import java.util.*
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

data class NavigationTabInfo(
    val index: Int,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val contentDescription: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(viewModel: CommunityViewModel) {
    val currentUserState by viewModel.currentUser.collectAsState()
    
    if (currentUserState == null) {
        AuthScreen(viewModel = viewModel)
        return
    }
    
    val currentUser = currentUserState!!
    val reports by viewModel.reportsList.collectAsState()
    val metrics by viewModel.currentMetrics.collectAsState()
    val uiStatus by viewModel.uiStatus.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    var selectedReportForDetail by remember { mutableStateOf<CommunityReport?>(null) }

    val allowedTabs = remember(currentUser.role) {
        when (currentUser.role) {
            "AUTHORITY" -> listOf(
                NavigationTabInfo(0, "Dashboard", Icons.Default.Home, "Dashboard"),
                NavigationTabInfo(1, "Reports", Icons.AutoMirrored.Filled.List, "Reports"),
                NavigationTabInfo(2, "Analytics", Icons.Default.CheckCircle, "Analytics"),
                NavigationTabInfo(3, "Emergency", Icons.Default.Warning, "Emergency"),
                NavigationTabInfo(4, "Profile", Icons.Default.Person, "Profile")
            )
            "COMMUNITY_LEADER" -> listOf(
                NavigationTabInfo(0, "Dashboard", Icons.Default.Home, "Dashboard"),
                NavigationTabInfo(1, "Verify", Icons.Default.CheckCircle, "Verify"),
                NavigationTabInfo(2, "Map", Icons.Default.LocationOn, "Map"),
                NavigationTabInfo(3, "Community", Icons.Default.Menu, "Community"),
                NavigationTabInfo(4, "Profile", Icons.Default.Person, "Profile")
            )
            else -> listOf( // "CITIZEN"
                NavigationTabInfo(0, "Home", Icons.Default.Home, "Home"),
                NavigationTabInfo(1, "Report", Icons.Default.AddCircle, "Report"),
                NavigationTabInfo(2, "Map", Icons.Default.LocationOn, "Map"),
                NavigationTabInfo(3, "Feed", Icons.Default.Menu, "Feed"),
                NavigationTabInfo(4, "Profile", Icons.Default.Person, "Profile")
            )
        }
    }

    LaunchedEffect(currentUser.role) {
        if (allowedTabs.none { it.index == activeTab }) {
            activeTab = allowedTabs.firstOrNull()?.index ?: 0
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "H",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text(
                                text = "Hero AI",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${currentUser.locationVillage}, ${currentUser.locationTehsil}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                actions = {
                    // Profile/Reputation Indicator styled as an elegant Editorial tag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Reputation",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${currentUser.reputationScore} RP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp
            ) {
                allowedTabs.forEach { tab ->
                    NavigationBarItem(
                        icon = { Icon(tab.icon, contentDescription = tab.contentDescription) },
                        label = { Text(tab.title) },
                        selected = activeTab == tab.index,
                        onClick = {
                            selectedReportForDetail = null
                            activeTab = tab.index
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Stakeholder Perspective Toggle (Awesome Interactive Feature)
            val isDemoUser = currentUser.email in listOf("rajesh.patna@gmail.com", "shanti.pradhan@gmail.com", "sinha.officer@gmail.com") ||
                    currentUser.uid in listOf("user_rajesh_99", "leader_shanti_5", "auth_sinha_7")
            
            StakeholderSelectorHeader(
                activeRole = currentUser.role,
                onRoleSelected = { viewModel.switchUserRole(it) },
                locationInfo = "${currentUser.locationVillage}, ${currentUser.locationTehsil}",
                onEditLocationClick = { /* Handled in Profile options in tab 0 */ },
                isDemoUser = isDemoUser
            )

            // Main Content Router
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (selectedReportForDetail != null) {
                    ReportDetailView(
                        report = selectedReportForDetail!!,
                        currentUser = currentUser,
                        onBack = { selectedReportForDetail = null },
                        onVote = { isUpvote, comment ->
                            viewModel.verifyReport(selectedReportForDetail!!.reportId, isUpvote, comment)
                            selectedReportForDetail = null
                        },
                        onStatusUpdate = { status, remarks ->
                            viewModel.updateReportStatus(selectedReportForDetail!!.reportId, status, remarks)
                            selectedReportForDetail = null
                        }
                    )
                } else {
                    when (currentUser.role) {
                        "AUTHORITY" -> {
                            when (activeTab) {
                                0 -> AuthorityDashboardScreen(viewModel, currentUser, reports, onReportSelected = { selectedReportForDetail = it })
                                1 -> AuthorityReportsScreen(viewModel, currentUser, reports, onReportSelected = { selectedReportForDetail = it })
                                2 -> AuthorityAnalyticsScreen(viewModel, currentUser, reports)
                                3 -> AuthorityEmergencyScreen(viewModel, currentUser)
                                4 -> ProfileScreen(viewModel, currentUser, onUpdateLocation = { s, d, t, v -> viewModel.updateLocation(s, d, t, v) })
                                else -> AuthorityDashboardScreen(viewModel, currentUser, reports, onReportSelected = { selectedReportForDetail = it })
                            }
                        }
                        "COMMUNITY_LEADER" -> {
                            when (activeTab) {
                                0 -> CommunityLeaderDashboardScreen(viewModel, currentUser, reports)
                                1 -> CommunityLeaderVerifyScreen(viewModel, currentUser, reports, onReportSelected = { selectedReportForDetail = it })
                                2 -> CommunityMapScreen(reports)
                                3 -> CommunityLeaderCommunityScreen(viewModel, currentUser, reports)
                                4 -> ProfileScreen(viewModel, currentUser, onUpdateLocation = { s, d, t, v -> viewModel.updateLocation(s, d, t, v) })
                                else -> CommunityLeaderDashboardScreen(viewModel, currentUser, reports)
                            }
                        }
                        else -> { // CITIZEN
                            when (activeTab) {
                                0 -> CitizenDashboardScreen(viewModel, currentUser, reports, onReportSelected = { selectedReportForDetail = it }, onNavigateToTab = { activeTab = it })
                                1 -> ReportIssueTab(
                                    currentUser = currentUser,
                                    onReportSubmitted = { title, desc, cat, s, d, t, v ->
                                        viewModel.submitNewReport(title, desc, cat, s, d, t, v)
                                    },
                                    uiStatus = uiStatus,
                                    onClearStatus = { viewModel.clearStatus() }
                                )
                                2 -> CommunityMapScreen(reports)
                                3 -> CommunityFeedTab(
                                    reports = reports,
                                    onReportSelected = { selectedReportForDetail = it }
                                )
                                4 -> CitizenProfileScreen(viewModel, currentUser, reports)
                                else -> CitizenDashboardScreen(viewModel, currentUser, reports, onReportSelected = { selectedReportForDetail = it }, onNavigateToTab = { activeTab = it })
                            }
                        }
                    }
                }
            }
        }

        // Global Operation Status Overlay
        if (uiStatus is UiStatus.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.padding(32.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = (uiStatus as UiStatus.Loading).message,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else if (uiStatus is UiStatus.Success || uiStatus is UiStatus.Error) {
            LaunchedEffect(uiStatus) {
                kotlinx.coroutines.delay(3000)
                viewModel.clearStatus()
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiStatus is UiStatus.Success) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (uiStatus is UiStatus.Success) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (uiStatus is UiStatus.Success) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                        Text(
                            text = if (uiStatus is UiStatus.Success) (uiStatus as UiStatus.Success).message else (uiStatus as UiStatus.Error).message,
                            color = if (uiStatus is UiStatus.Success) Color(0xFF1B5E20) else Color(0xFFB71C1C),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// --- CORE UI COMPONENTS ---

@Composable
fun StakeholderSelectorHeader(
    activeRole: String,
    onRoleSelected: (String) -> Unit,
    locationInfo: String,
    onEditLocationClick: () -> Unit,
    isDemoUser: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "VILLAGE: $locationInfo",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Small role marker
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (activeRole) {
                                "AUTHORITY" -> Color(0xFFFFEBEE)
                                "COMMUNITY_LEADER" -> Color(0xFFFFF3E0)
                                else -> Color(0xFFE8F5E9)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = activeRole,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = when (activeRole) {
                            "AUTHORITY" -> Color(0xFFC62828)
                            "COMMUNITY_LEADER" -> Color(0xFFEF6C00)
                            else -> Color(0xFF2E7D32)
                        }
                    )
                }
            }

            if (isDemoUser) {
                Spacer(modifier = Modifier.height(8.dp))

                // Role selection segments
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val roles = listOf("CITIZEN", "COMMUNITY_LEADER", "AUTHORITY")
                    roles.forEach { role ->
                        val isSelected = activeRole == role
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { onRoleSelected(role) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (role) {
                                    "CITIZEN" -> "Citizen"
                                    "COMMUNITY_LEADER" -> "Leader"
                                    "AUTHORITY" -> "Authority"
                                    else -> role
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 1: METRICS & INTELLIGENCE DASHBOARD ---

@Composable
fun MetricsDashboardTab(
    currentUser: UserProfile,
    metrics: CommunityMetrics?,
    reports: List<CommunityReport>,
    viewModel: CommunityViewModel,
    onUpdateLocation: (String, String, String, String) -> Unit
) {
    var showLocationSelector by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Location Configuration Action
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLocationSelector = !showLocationSelector }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hyperlocal Focus",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${currentUser.locationVillage}, ${currentUser.locationDistrict}, ${currentUser.locationState}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (showLocationSelector) "Close" else "Change",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (showLocationSelector) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Dynamic Location Selector Form
        if (showLocationSelector) {
            item {
                LocationSelectionCard(
                    currentUser = currentUser,
                    viewModel = viewModel,
                    onLocationSelected = { s, d, t, v ->
                        onUpdateLocation(s, d, t, v)
                        showLocationSelector = false
                    }
                )
            }
        }

        // Community Health Score & Circular Gauge (Editorial Aesthetic Design)
        item {
            val score = metrics?.healthScore ?: 84.0
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "COMMUNITY HEALTH",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = String.format("%.0f%%", score),
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.4f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "+4.2% THIS WEEK",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Progress visualization bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((score / 100.0).toFloat())
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    // Explanatory note
                    Text(
                        text = "Your sector's resolve rate is higher than 92% of neighboring districts. ${metrics?.resolvedCount ?: 12} local community complaints resolved in total.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        lineHeight = 18.sp
                    )

                    // Sub-metrics badges row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            InfoBadge(
                                icon = Icons.Default.CheckCircle,
                                label = "RESOLVED",
                                value = "${metrics?.resolvedCount ?: 0}",
                                color = Color(0xFF2E7D32)
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            InfoBadge(
                                icon = Icons.Default.Warning,
                                label = "ACTIVE",
                                value = "${metrics?.activeCount ?: 0}",
                                color = if ((metrics?.activeCount ?: 0) > 0) Color(0xFFC62828) else Color(0xFF2E7D32)
                            )
                        }
                        Box(modifier = Modifier.weight(1.2f)) {
                            InfoBadge(
                                icon = Icons.Default.Refresh,
                                label = "AVG RESOLVED",
                                value = if ((metrics?.avgResolutionDays ?: 0.0) > 0) String.format("%.1f days", metrics?.avgResolutionDays ?: 0.0) else "N/A",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Gemini AI-Powered Insights Box (CRITICAL INTELLIGENCE LAYER)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "AI HYPERLOCAL INTELLIGENCE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val insight = metrics?.aiInsightsSummary ?: "Collecting hyperlocal reports to trigger predictive AI safety modeling..."
                    Text(
                        text = insight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Generated in real-time by Gemini 3.5 Flash using active community indicators.",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Local infrastructure category distribution stats
        item {
            Text(
                text = "ACTIVE REPORT CATEGORIES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                letterSpacing = 1.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val categories = listOf("WATER", "ROADS", "SANITATION", "ELECTRICITY", "SAFETY", "HEALTH")
                    categories.forEach { cat ->
                        val count = reports.count { it.category == cat && it.status != "RESOLVED" }
                        CategoryStatRow(categoryName = cat, activeCount = count, totalInVillage = reports.size)
                    }
                }
            }
        }
    }
}

@Composable
fun InfoBadge(icon: ImageVector, label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.45f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Column {
            Text(
                text = label,
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun CategoryStatRow(categoryName: String, activeCount: Int, totalInVillage: Int) {
    val barFraction = if (totalInVillage > 0) activeCount.toFloat() / totalInVillage.toFloat() else 0f
    
    val color = when (categoryName) {
        "WATER" -> Color(0xFF1E88E5)
        "ROADS" -> Color(0xFF757575)
        "SANITATION" -> Color(0xFF43A047)
        "ELECTRICITY" -> Color(0xFFFFB300)
        "SAFETY" -> Color(0xFFE53935)
        else -> Color(0xFF8E24AA)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = categoryName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = "$activeCount active", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (activeCount > 0) color else Color.Gray)
        }
        
        // Custom progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(if (barFraction > 0f) barFraction.coerceIn(0.05f, 1f) else 0f)
                    .clip(CircleShape)
                    .background(if (activeCount > 0) color else Color.LightGray)
            )
        }
    }
}

// --- LOCATION SELECTION COMPONENT ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableDropdownField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    placeholder: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    
    LaunchedEffect(value) {
        searchQuery = value
    }

    val filteredSuggestions = remember(searchQuery, suggestions) {
        if (searchQuery.isBlank() || searchQuery == value) {
            suggestions
        } else {
            suggestions.filter { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    val maxSuggestions = 50
    val displayedSuggestions = remember(filteredSuggestions) {
        filteredSuggestions.take(maxSuggestions)
    }
    val excessCount = remember(filteredSuggestions) {
        (filteredSuggestions.size - maxSuggestions).coerceAtLeast(0)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                expanded = true
                val matched = suggestions.firstOrNull { s -> s.equals(it, ignoreCase = true) }
                if (matched != null) {
                    onValueChange(matched)
                } else {
                    onValueChange(it)
                }
            },
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        if (displayedSuggestions.isNotEmpty()) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                displayedSuggestions.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            searchQuery = selectionOption
                            onValueChange(selectionOption)
                            expanded = false
                        }
                    )
                }
                if (excessCount > 0) {
                    DropdownMenuItem(
                        text = { 
                            Text(
                                text = "Showing top 50; start typing to narrow down ($excessCount more matches)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            ) 
                        },
                        onClick = {},
                        enabled = false
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionCard(
    currentUser: UserProfile,
    viewModel: CommunityViewModel,
    onLocationSelected: (String, String, String, String) -> Unit
) {
    var state by remember { mutableStateOf(currentUser.locationState) }
    var district by remember { mutableStateOf(currentUser.locationDistrict) }
    var tehsil by remember { mutableStateOf(currentUser.locationTehsil) }
    var village by remember { mutableStateOf(currentUser.locationVillage) }

    var statesList by remember { mutableStateOf(emptyList<String>()) }
    var districtsList by remember { mutableStateOf(emptyList<String>()) }
    var tehsilsList by remember { mutableStateOf(emptyList<String>()) }
    var villagesList by remember { mutableStateOf(emptyList<String>()) }

    // Load states once
    LaunchedEffect(Unit) {
        statesList = viewModel.getAllStates()
    }

    // Load districts whenever state changes, reset downstream
    LaunchedEffect(state) {
        districtsList = viewModel.getDistrictsForState(state)
        if (!districtsList.contains(district)) {
            district = ""
            tehsil = ""
            village = ""
        }
    }

    // Load tehsils whenever state or district changes
    LaunchedEffect(state, district) {
        tehsilsList = viewModel.getTehsilsForDistrict(state, district)
        if (!tehsilsList.contains(tehsil)) {
            tehsil = ""
            village = ""
        }
    }

    // Load villages whenever state, district, or tehsil changes
    LaunchedEffect(state, district, tehsil) {
        villagesList = viewModel.getVillagesForTehsil(state, district, tehsil)
        if (!villagesList.contains(village)) {
            village = ""
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "CONFIGURE HYPERLOCAL FOCUS (VERIFIED INTAKE)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            SearchableDropdownField(
                label = "State",
                value = state,
                onValueChange = { state = it },
                suggestions = statesList,
                placeholder = "Select/Search State"
            )

            SearchableDropdownField(
                label = "District",
                value = district,
                onValueChange = { district = it },
                suggestions = districtsList,
                placeholder = "Select/Search District"
            )

            SearchableDropdownField(
                label = "Sub-District / Tehsil",
                value = tehsil,
                onValueChange = { tehsil = it },
                suggestions = tehsilsList,
                placeholder = "Select/Search Tehsil"
            )

            SearchableDropdownField(
                label = "Village / Ward",
                value = village,
                onValueChange = { village = it },
                suggestions = villagesList,
                placeholder = "Select/Search Village"
            )

            Button(
                onClick = {
                    if (state.isNotBlank() && district.isNotBlank() && tehsil.isNotBlank() && village.isNotBlank()) {
                        onLocationSelected(state, district, tehsil, village)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                enabled = state.isNotBlank() && district.isNotBlank() && tehsil.isNotBlank() && village.isNotBlank()
            ) {
                Text("Lock Focus and Re-index")
            }
        }
    }
}

// --- TAB 2: REPORT AN ISSUE FORM ---

@Composable
fun ReportIssueTab(
    currentUser: UserProfile,
    onReportSubmitted: (String, String, String, String, String, String, String) -> Unit,
    uiStatus: UiStatus,
    onClearStatus: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("WATER") }
    var showError by remember { mutableStateOf(false) }
    
    val keyboardController = LocalSoftwareKeyboardController.current

    val categories = listOf("WATER", "ROADS", "SANITATION", "ELECTRICITY", "SAFETY", "HEALTH")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "INTELLIGENT CITIZEN REPORT DISPATCHER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Issue Title") },
                        placeholder = { Text("e.g. Broken Handpump near Temple") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Detailed Description") },
                        placeholder = { Text("Describe the civic issue, duration, local impacts, and specific locations...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )

                    // Category Selector Label
                    Text(
                        text = "Base Category Selection",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Flow Category Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.take(3).forEach { cat ->
                            CategoryFilterChip(
                                label = cat,
                                isSelected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.takeLast(3).forEach { cat ->
                            CategoryFilterChip(
                                label = cat,
                                isSelected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Location context notice
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "This report will be registered inside: ${currentUser.locationVillage}, ${currentUser.locationTehsil}.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Simulated Camera Attachment Button (Visual indicator)
                    OutlinedButton(
                        onClick = { /* Simulated */ },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Supporting Image / Video Evidence")
                    }
                    
                    if (showError) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Please enter both a title and a detailed description before submitting.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Dispatch CTA
                    Button(
                        onClick = {
                            if (title.isNotBlank() && description.isNotBlank()) {
                                showError = false
                                keyboardController?.hide()
                                onReportSubmitted(
                                    title,
                                    description,
                                    selectedCategory,
                                    currentUser.locationState,
                                    currentUser.locationDistrict,
                                    currentUser.locationTehsil,
                                    currentUser.locationVillage
                                )
                                // Clear Form
                                title = ""
                                description = ""
                            } else {
                                showError = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_button"),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyze & Dispatch via AI Engine")
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryFilterChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// --- TAB 3: COMMUNITY VERIFICATION FEED ---

@Composable
fun CommunityFeedTab(
    reports: List<CommunityReport>,
    onReportSelected: (CommunityReport) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Live Intelligence",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "See all",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { /* Already showing all */ }
            )
        }

        if (reports.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No local complaints found in this ward.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(reports) { report ->
                    ReportCardItem(report = report, onClick = { onReportSelected(report) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportCardItem(report: CommunityReport, onClick: () -> Unit) {
    val isActionRequired = report.status == "PENDING" || report.status == "IN_PROGRESS"
    val containerColor = if (isActionRequired) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
    val borderColor = if (isActionRequired) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Category & Severity Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val categoryColor = when (report.category) {
                        "WATER" -> Color(0xFF1E88E5)
                        "ROADS" -> Color(0xFF757575)
                        "SANITATION" -> Color(0xFF43A047)
                        "ELECTRICITY" -> Color(0xFFFFB300)
                        "SAFETY" -> Color(0xFFE53935)
                        else -> Color(0xFF8E24AA)
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(categoryColor)
                    )
                    Text(
                        text = report.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = categoryColor
                    )
                }

                SeverityBadge(severity = report.severity)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Report Title
            Text(
                text = report.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // AI summary snapshot
            Text(
                text = report.aiSummary.ifEmpty { report.description },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer statistics & status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(imageVector = Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                        Text(text = "${report.upvotes}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                        Text(text = "${report.downvotes}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                }

                StatusBadge(status = report.status)
            }
        }
    }
}

@Composable
fun SeverityBadge(severity: String) {
    val color = when (severity) {
        "CRITICAL" -> Color(0xFFD32F2F)
        "HIGH" -> Color(0xFFF57C00)
        "MEDIUM" -> Color(0xFFFBC02D)
        else -> Color(0xFF388E3C)
    }
    val backColor = when (severity) {
        "CRITICAL" -> Color(0xFFFFEBEE)
        "HIGH" -> Color(0xFFFFF3E0)
        "MEDIUM" -> Color(0xFFFFFDE7)
        else -> Color(0xFFE8F5E9)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = severity, fontSize = 9.sp, fontWeight = FontWeight.Black, color = color)
    }
}

@Composable
fun StatusBadge(status: String) {
    val (label, color, backColor) = when (status) {
        "RESOLVED" -> Triple("RESOLVED", Color(0xFF2E7D32), Color(0xFFE8F5E9))
        "IN_PROGRESS" -> Triple("IN PROGRESS", Color(0xFF1565C0), Color(0xFFE3F2FD))
        "VERIFIED" -> Triple("VERIFIED", Color(0xFF4527A0), Color(0xFFEDE7F6))
        "REJECTED" -> Triple("DISMISSED", Color(0xFF424242), Color(0xFFEEEEEE))
        else -> Triple("PENDING", Color(0xFFEF6C00), Color(0xFFFFF3E0))
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Black, color = color)
    }
}

// --- TAB 4: AUTHORITY DESK ---

@Composable
fun AuthorityTab(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>,
    onReportSelected: (CommunityReport) -> Unit
) {
    var selectedSubTab by remember { mutableStateOf(0) } // 0: Complaints, 1: Appoint Leaders, 2: Security & AI
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "GOVERNMENT ADMINISTRATION CENTER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )

        if (currentUser.role != "AUTHORITY") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "Access Restricted",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Official administrative actions are restricted to Government Authority Admins. Please log in with an Authority credential to manage resolutions and appoint community leaders.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        } else {
            // Segmented TabRow for Authority
            TabRow(
                selectedTabIndex = selectedSubTab,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                indicator = @Composable { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                val pendingCount = reports.count { it.status != "RESOLVED" && it.status != "REJECTED" }
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Complaints", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            if (pendingCount > 0) {
                                Badge(containerColor = MaterialTheme.colorScheme.error) {
                                    Text(text = pendingCount.toString(), color = Color.White, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Leaders", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Security & AI", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (selectedSubTab == 0) {
                val pendingReports = reports.filter { it.status != "RESOLVED" && it.status != "REJECTED" }
                
                if (pendingReports.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Excellent! Zero unresolved local complaints.",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(pendingReports) { report ->
                            ReportCardItem(report = report, onClick = { onReportSelected(report) })
                        }
                    }
                }
            } else if (selectedSubTab == 1) {
                val citizens by viewModel.localCitizens.collectAsState()

                if (citizens.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "No local citizens found.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "There are no registered citizens in your jurisdiction (${currentUser.locationVillage}, ${currentUser.locationTehsil}) yet.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "Registered Citizens in ${currentUser.locationVillage}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        items(citizens) { citizen ->
                            CitizenItemCard(
                                citizen = citizen,
                                onPromote = {
                                    viewModel.promoteCitizenToLeader(
                                        citizenId = citizen.uid,
                                        onSuccess = {
                                            Toast.makeText(context, "${citizen.name} has been appointed as Community Leader!", Toast.LENGTH_LONG).show()
                                        },
                                        onError = { error ->
                                            Toast.makeText(context, "Promotion failed: $error", Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            } else {
                // SECURITY & AI GOVERNANCE
                val auditLogs by viewModel.getAllAuditLogsFlow().collectAsState(initial = emptyList())
                val aiStrictness by viewModel.aiStrictness.collectAsState()
                var searchQuery by remember { mutableStateOf("") }
                var filterResult by remember { mutableStateOf("ALL") } // "ALL", "SUCCESS", "FAILED"

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // AI Governance Policy Config Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "AI GOVERNANCE POLICY CONFIG",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "Configure prompt strictness, AI safety guardrails, and categorization temperature for hyperlocal report triage.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Strict", "Moderate", "Permissive").forEach { level ->
                                        val isSelected = aiStrictness == level
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.setAiStrictness(level) },
                                            label = { Text(level) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Text(
                                    text = when (aiStrictness) {
                                        "Strict" -> "• Strict: Temperature = 0.1. Rejects non-civic noise completely with aggressive safety thresholds."
                                        "Moderate" -> "• Moderate: Temperature = 0.3. Normal classification matching standard citizen inputs."
                                        else -> "• Permissive: Temperature = 0.6. Creative categorization with relaxed constraints."
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Security Trails & Audits Header
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "IMMUTABLE COMPLIANCE AUDIT TRAILS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${auditLogs.size} logs",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                label = { Text("Search logs (email, action)...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("ALL", "SUCCESS", "FAILED").forEach { res ->
                                    val isSelected = filterResult == res
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { filterResult = res },
                                        label = { Text(res) }
                                    )
                                }
                            }
                        }
                    }

                    val filteredLogs = auditLogs.filter { log ->
                        (filterResult == "ALL" || log.result == filterResult) &&
                        (searchQuery.isBlank() ||
                         log.userId.contains(searchQuery, ignoreCase = true) ||
                         log.action.contains(searchQuery, ignoreCase = true) ||
                         log.details.contains(searchQuery, ignoreCase = true))
                    }

                    if (filteredLogs.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching audit trails found.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    } else {
                        items(filteredLogs) { log ->
                            AuditLogItemCard(log = log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogItemCard(log: com.example.data.local.AuditLogEntity) {
    val date = remember(log.timestamp) { Date(log.timestamp) }
    val format = remember { SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault()) }
    val formattedTime = format.format(date)
    
    val statusColor = if (log.result == "SUCCESS") Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
    val statusBg = if (log.result == "SUCCESS") Color(0xFFE8F5E9) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = log.result,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = statusColor
                        )
                    }
                    Text(
                        text = log.action,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = formattedTime,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Text(
                text = "Actor: ${log.userId}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            if (log.details.isNotBlank()) {
                Text(
                    text = log.details,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Device: ${log.device}",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun CitizenItemCard(
    citizen: UserProfile,
    onPromote: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = citizen.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = citizen.email,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Reputation",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Reputation: ${citizen.reputationScore} pts",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onPromote,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Text("Appoint Leader", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- DETAILED EXPANDED REPORT VIEW ---

@Composable
fun ReportDetailView(
    report: CommunityReport,
    currentUser: UserProfile,
    onBack: () -> Unit,
    onVote: (Boolean, String) -> Unit,
    onStatusUpdate: (String, String) -> Unit
) {
    var verificationComment by remember { mutableStateOf("") }
    var authorityRemarks by remember { mutableStateOf("") }

    val format = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val dateString = format.format(Date(report.createdAt))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBack() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Back to list", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        // Card Detail body
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SeverityBadge(severity = report.severity)
                        StatusBadge(status = report.status)
                    }

                    Text(text = report.title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)

                    Text(
                        text = "Dispatched: $dateString by ${report.reporterName}",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                    Text(
                        text = "CITIZEN DESCRIPTION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Gray
                    )

                    Text(text = report.description, fontSize = 14.sp, lineHeight = 20.sp)

                    if (report.aiSummary.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            Text(
                                text = "GEMINI AI ANALYSIS SNAPSHOT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Text(
                            text = report.aiSummary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }

                    if (report.authorityRemarks != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "OFFICIAL REMARKS & EVIDENCE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = report.authorityRemarks,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Action Blocks based on user role
        if (currentUser.role == "AUTHORITY" && report.status != "RESOLVED" && report.status != "REJECTED") {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "AUTHORITY DECISION INTERFACE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = authorityRemarks,
                            onValueChange = { authorityRemarks = it },
                            label = { Text("Resolution Remarks / Progress details") },
                            placeholder = { Text("Enter official notes or progress updates...") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onStatusUpdate("IN_PROGRESS", authorityRemarks) },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("In Progress")
                            }
                            Button(
                                onClick = {
                                    if (authorityRemarks.isNotBlank()) {
                                        onStatusUpdate("RESOLVED", authorityRemarks)
                                    }
                                },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Text("Mark Resolved")
                            }
                        }
                    }
                }
            }
        } else if (report.status != "RESOLVED" && report.status != "REJECTED" && report.reporterId != currentUser.uid) {
            // Citizen local verification block
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "CITIZEN VERIFICATION CONVERGENCE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        }

                        Text(
                            text = "Is this issue real, active, and located correctly? Help verify or dispute this report to influence the Community Health Index.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = verificationComment,
                            onValueChange = { verificationComment = it },
                            label = { Text("Verification Comment (Optional)") },
                            placeholder = { Text("e.g., I live nearby, this is indeed blocking school gate.") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onVote(true, verificationComment) },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Icon(imageVector = Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Verify")
                            }
                            Button(
                                onClick = { onVote(false, verificationComment) },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                            ) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Dispute")
                            }
                        }
                    }
                }
            }
        }
    }
}
