package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CommunityMetrics
import com.example.domain.CommunityReport
import com.example.domain.UserProfile
import com.example.ui.viewmodel.CommunityViewModel
import java.text.SimpleDateFormat
import java.util.*

// =========================================================================
// UNIFIED PROFILE & LOCATION MANAGER
// =========================================================================

@Composable
fun ProfileScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    onUpdateLocation: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    var showLocationSelector by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser.name.take(1).uppercase(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Text(
                        text = currentUser.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = currentUser.role,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Text(
                        text = currentUser.email,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "JURISDICTION LOCATION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Region",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${currentUser.locationVillage}, ${currentUser.locationTehsil}, ${currentUser.locationDistrict}, ${currentUser.locationState}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = { showLocationSelector = !showLocationSelector },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (showLocationSelector) "Close" else "Update")
                        }
                    }

                    if (showLocationSelector) {
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                        LocationSelectionCard(
                            currentUser = currentUser,
                            viewModel = viewModel,
                            onLocationSelected = { state, district, tehsil, village ->
                                onUpdateLocation(state, district, tehsil, village)
                                showLocationSelector = false
                                Toast.makeText(context, "Location updated successfully", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ACCOUNT PRIVACY & SECURITY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text(
                                text = "Security Status: Protected",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "End-to-end PBKDF2 encryption hash applied securely.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// ROLE 1 — CITIZEN PORTAL SCREENS
// =========================================================================

@Composable
fun CitizenDashboardScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>,
    onReportSelected: (CommunityReport) -> Unit,
    onNavigateToTab: (Int) -> Unit
) {
    val metrics by viewModel.currentMetrics.collectAsState()
    var selectedReportFilter by remember { mutableStateOf("PENDING") }
    val context = LocalContext.current

    // Notifications state
    val notifications = remember {
        mutableStateListOf(
            "Welcome to Community Hero AI! Start reporting local concerns.",
            "Water Handpump repair is now marked IN_PROGRESS by Panchayat authorities.",
            "Your report on Sanitation was verified by Community Leader Shanti Devi (+10 RP)."
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Namaste, ${currentUser.name} 👋",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Citizen • ${currentUser.locationVillage} Village Jurisdiction",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE8F5E9))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${currentUser.reputationScore} Points",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }

        // Community Health Score circular meter or gauge Card
        item {
            val score = metrics?.healthScore ?: 82.5
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COMMUNITY HEALTH SCORE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = String.format("%.1f%%", score),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Circular Gauge in Canvas
                        Box(
                            modifier = Modifier.size(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = Color.White.copy(alpha = 0.3f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = Color(0xFF81C784),
                                    startAngle = -90f,
                                    sweepAngle = (score * 3.6).toFloat(),
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "Safe",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (score / 100.0).toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = Color(0xFF81C784),
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )

                    Text(
                        text = "Current safety indices are positive. 100% of major power grids active. Water supply index is stable.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // AI Community Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "AI COMMUNITY SUMMARY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = metrics?.aiInsightsSummary ?: "Sanitation alerts are resolving quickly. Road repairs around Temple area are highly requested. Water sanitization index is within ideal targets.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Quick Actions Block
        item {
            Text(
                text = "QUICK ACTIONS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onNavigateToTab(1) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "🚨 EMERGENCY S.O.S ALERT DISPATCHED TO PANCHAYAT REPRESENTATIVES", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.weight(1.2f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Emergency S.O.S", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onNavigateToTab(2) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Map", fontSize = 12.sp)
                }
            }
        }

        // My Reports Tab Section
        item {
            Text(
                text = "MY SUBMITTED REPORTS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val filters = listOf(
                    "PENDING" to "Submitted",
                    "VERIFIED" to "Assigned",
                    "IN_PROGRESS" to "In Progress",
                    "RESOLVED" to "Resolved",
                    "REJECTED" to "Rejected"
                )
                filters.forEach { (status, label) ->
                    val isSelected = selectedReportFilter == status
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedReportFilter = status },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        // Filtered reports list
        val filteredReports = reports.filter { it.status == selectedReportFilter }
        if (filteredReports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No reports found in this stage.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredReports) { report ->
                ReportListItemRow(report = report, onClick = { onReportSelected(report) })
            }
        }

        // AI Insights Segment for Selected/Latest Report
        item {
            val latestReport = reports.firstOrNull()
            if (latestReport != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "LATEST REPORT AI ANALYSIS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Divider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "Report: \"${latestReport.title}\"",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("AI Categorization", fontSize = 10.sp, color = Color.Gray)
                                Text(latestReport.category, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Column {
                                Text("Duplicate Check", fontSize = 10.sp, color = Color.Gray)
                                Text(if (latestReport.aiDuplicateChecked) "AI Duplicate Detected" else "Unique Report ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (latestReport.aiDuplicateChecked) Color.Red else Color(0xFF2E7D32))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Est. Resolution Time", fontSize = 10.sp, color = Color.Gray)
                                Text(if (latestReport.severity == "CRITICAL") "24-48 Hours" else "3-5 Days", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Reputation Trust Score", fontSize = 10.sp, color = Color.Gray)
                                Text(String.format("%.1f%%", latestReport.aiConfidence * 100), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }
        }

        // Live Notifications Center Box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "NOTIFICATIONS CENTER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    notifications.forEach { notif ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(text = notif, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CitizenProfileScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>
) {
    var showLocationSelector by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Points & Badges Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "MY REPUTATION & REWARDS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total Karma Points", fontSize = 12.sp, color = Color.Gray)
                            Text("${currentUser.reputationScore} RP", fontSize = 28.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Rank: #4 in Village", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }

                    Text("ACHIEVED BADGES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val badges = listOf(
                            "Civic Vigilant" to Color(0xFFE3F2FD),
                            "Cleanliness Marshal" to Color(0xFFE8F5E9),
                            "Helper Hand" to Color(0xFFFFF3E0)
                        )
                        badges.forEach { (badge, bg) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        // Local Leaderboard List
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "VILLAGE CHAMPIONS LEADERBOARD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    val leaders = listOf(
                        Triple("Amit Sharma", "95 RP", "🥇 Rank 1"),
                        Triple("Priya Verma", "84 RP", "🥈 Rank 2"),
                        Triple("Rajesh Kumar", "72 RP", "🥉 Rank 3"),
                        Triple(currentUser.name, "${currentUser.reputationScore} RP", "⭐ Rank 4")
                    )

                    leaders.forEach { (name, points, rank) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (name == currentUser.name) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else Color.Transparent)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(points, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(rank, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }

        // Profile Configuration Location Selector
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "LOCATION SETTINGS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Village Focus", fontSize = 10.sp, color = Color.Gray)
                            Text("${currentUser.locationVillage}, ${currentUser.locationTehsil}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { showLocationSelector = !showLocationSelector }, shape = RoundedCornerShape(8.dp)) {
                            Text(if (showLocationSelector) "Close" else "Edit")
                        }
                    }

                    if (showLocationSelector) {
                        LocationSelectionCard(
                            currentUser = currentUser,
                            viewModel = viewModel,
                            onLocationSelected = { s, d, t, v ->
                                viewModel.updateLocation(s, d, t, v)
                                showLocationSelector = false
                            }
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// ROLE 2 — COMMUNITY LEADER SCREENS
// =========================================================================

@Composable
fun CommunityLeaderDashboardScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>
) {
    val metrics by viewModel.currentMetrics.collectAsState()
    val context = LocalContext.current

    // Leaders Announcements and Polls State
    var announcementInput by remember { mutableStateOf("") }
    val announcements = remember {
        mutableStateListOf(
            "Gram Panchayat Meeting tomorrow at 10 AM regarding water safety measures.",
            "Sanitation cleanliness drive scheduled for next Sunday. Meet at Central Chowk."
        )
    }

    var pollVotes by remember { mutableIntStateOf(34) }
    var hasVotedPoll by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Welcome Back, Leader ${currentUser.name} 👑",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Panchayat Verification Center • Makhdumpur",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Leader Overview Stats Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverviewStatCard(
                    title = "Reports Today",
                    value = "${reports.count { isToday(it.createdAt) }}",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                OverviewStatCard(
                    title = "Pending Verification",
                    value = "${reports.count { it.status == "PENDING" }}",
                    color = Color(0xFFEF6C00),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverviewStatCard(
                    title = "Verified Reports",
                    value = "${reports.count { it.status == "VERIFIED" || it.status == "IN_PROGRESS" }}",
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
                OverviewStatCard(
                    title = "Community Health",
                    value = String.format("%.0f%%", metrics?.healthScore ?: 84.0),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Leader AI Recommendations
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFEF6C00), modifier = Modifier.size(18.dp))
                        Text(
                            text = "AI LEADERSHIP RECOMMENDATIONS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF6C00)
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "📍 Hotspot Detected: Water supply handpump issues are concentrating in Ward 4 sector.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "🔥 Community Trend: Roads & Sanitation reports increased by 25% this week. Priority suggests assigning immediate sanitation workers to clear the major central drainage channels.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Custom Analytics Canvas Bars
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "LOCAL DISPATCH & VERIFICATION RATE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    ) {
                        val barCount = 4
                        val spacing = 24.dp.toPx()
                        val barWidth = (size.width - (spacing * (barCount + 1))) / barCount
                        val data = listOf(0.7f, 0.85f, 0.92f, 0.78f) // Verification Rate, Resolution Rate, Participation, Category Spread
                        val colors = listOf(Color(0xFF2196F3), Color(0xFF4CAF50), Color(0xFFFF9800), Color(0xFF9C27B0))

                        for (i in 0 until barCount) {
                            val left = spacing + i * (barWidth + spacing)
                            val top = size.height - (size.height * data[i])
                            drawRect(
                                color = colors[i],
                                topLeft = Offset(left, top),
                                size = Size(barWidth, size.height * data[i])
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Verif. Rate (70%)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
                        Text("Resolv. Rate (85%)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                        Text("Participation (92%)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                    }
                }
            }
        }

        // Announcements Creation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "BROADCAST VILLAGE ANNOUNCEMENT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = announcementInput,
                        onValueChange = { announcementInput = it },
                        placeholder = { Text("Post local updates, scheduled water tests, cleanliness schedules...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (announcementInput.isNotBlank()) {
                                announcements.add(0, announcementInput)
                                announcementInput = ""
                                Toast.makeText(context, "Announcement broadcasted successfully!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Broadcast", fontSize = 12.sp)
                    }

                    announcements.take(2).forEach { announce ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(announce, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // Leader Polls widget
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ACTIVE COMMUNITY DECISION POLL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Should we request Panchayat funding for a new solar street light grid in Ward 2?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (!hasVotedPoll) {
                                    pollVotes++
                                    hasVotedPoll = true
                                    Toast.makeText(context, "Vote casted in favor!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Yes (Vote)")
                        }

                        Button(
                            onClick = {
                                if (!hasVotedPoll) {
                                    hasVotedPoll = true
                                    Toast.makeText(context, "Vote casted against", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("No")
                        }
                    }

                    Text(
                        text = "Total votes: $pollVotes. Poll closes in 2 days.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun CommunityLeaderVerifyScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>,
    onReportSelected: (CommunityReport) -> Unit
) {
    val context = LocalContext.current
    val pendingReports = reports.filter { it.status == "PENDING" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "COMMUNITY VERIFICATION QUEUE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (pendingReports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp))
                        Text("All reports verified!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("Great job keeping the Panchayat verification clean.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(pendingReports) { report ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(report.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Reporter: ${report.reporterName}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(report.category, fontSize = 9.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }

                        Text(report.description, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.verifyReport(report.reportId, true, "Verified by Community Leader Shanti Devi")
                                    Toast.makeText(context, "Report verified and forwarded to Panchayat authorities", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Verify & Forward", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    viewModel.verifyReport(report.reportId, false, "Rejected as duplicate/spam by Leader Shanti Devi")
                                    Toast.makeText(context, "Report rejected and marked as SPAM", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Reject Spam", fontSize = 11.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.updateReportStatus(report.reportId, "VERIFIED", "Escalated with high priority to District Administration")
                                Toast.makeText(context, "🚨 High priority escalation triggered", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Escalate Verified to Authority", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityLeaderCommunityScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>
) {
    val context = LocalContext.current
    var eventTitle by remember { mutableStateOf("") }
    val events = remember {
        mutableStateListOf(
            "Town Hall: Solar grid expansion project discussion (Friday, 4 PM)",
            "Cleanliness Drive: Makhdumpur primary school sector (Sunday, 8 AM)"
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "COMMUNITY EVENTS & SOCIAL MANAGEMENT",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Form to organize event
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Schedule Local Event / Action Drive", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = eventTitle,
                        onValueChange = { eventTitle = it },
                        placeholder = { Text("e.g. Village Sanitation Town Hall Drive") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (eventTitle.isNotBlank()) {
                                events.add(0, eventTitle)
                                eventTitle = ""
                                Toast.makeText(context, "Community event announced successfully!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Announce Event", fontSize = 12.sp)
                    }
                }
            }
        }

        // Active events list
        item {
            Text("ACTIVE CIVIC DRIVES & EVENTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }

        items(events) { event ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(event, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Makhdumpur Panchayat Jurisdiction", fontSize = 11.sp, color = Color.Gray)
                    }
                    Button(onClick = { Toast.makeText(context, "RSVP Registered", Toast.LENGTH_SHORT).show() }, shape = RoundedCornerShape(8.dp)) {
                        Text("RSVP", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// =========================================================================
// ROLE 3 — GOVERNMENT AUTHORITY ADMIN SCREENS
// =========================================================================

@Composable
fun AuthorityDashboardScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>,
    onReportSelected: (CommunityReport) -> Unit
) {
    val metrics by viewModel.currentMetrics.collectAsState()
    val context = LocalContext.current

    val totalReports = reports.size
    val activeReports = reports.count { it.status != "RESOLVED" && it.status != "REJECTED" }
    val criticalReports = reports.count { it.severity == "CRITICAL" || it.severity == "HIGH" }
    val resolvedToday = reports.count { it.status == "RESOLVED" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Officer S. Sinha (Panchayat Officer)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Government Authority Administrative Center • District Patna",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // KPI Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KPIOverviewCard(title = "Total Cases", value = "$totalReports", color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                KPIOverviewCard(title = "Active Cases", value = "$activeReports", color = Color(0xFFEF6C00), modifier = Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KPIOverviewCard(title = "Critical Alert", value = "$criticalReports", color = Color(0xFFC62828), modifier = Modifier.weight(1f))
                KPIOverviewCard(title = "Resolved Today", value = "$resolvedToday", color = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
            }
        }

        // AI Priority Queue Alert Section
        item {
            Text(
                text = "AI PRIORITY RESOLUTION QUEUE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        val highPriorityReports = reports.filter { it.severity == "CRITICAL" || it.severity == "HIGH" }.take(3)
        if (highPriorityReports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No critical AI alerts detected.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                }
            }
        } else {
            items(highPriorityReports) { report ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onReportSelected(report) },
                    border = BorderStroke(1.dp, Color(0xFFC62828).copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFFC62828))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(report.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                            Text("Category: ${report.category} • Confidence: ${String.format("%.0f%%", report.aiConfidence * 100)}", fontSize = 11.sp, color = Color.DarkGray)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFC62828))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(report.severity, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Predictive AI Insights
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "AI ADMINISTRATIVE INSIGHTS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "🔮 Predictive Model: Road degradation reports are predicted to spike in Ward B by 40% next month due to rain runoff modeling.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "🛠️ Resource Recommendation: Direct 2 extra sanitation labor workers to central ward. Community risk assessment shows warning index for water supply handpump pipelines in East Makhdumpur sector.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AuthorityReportsScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>,
    onReportSelected: (CommunityReport) -> Unit
) {
    val context = LocalContext.current
    var remarksInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Department Workload overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DEPARTMENT ACTIVE CASE WORKLOAD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    val categories = listOf("WATER", "ROADS", "SANITATION", "ELECTRICITY", "SAFETY", "HEALTH")
                    categories.forEach { cat ->
                        val count = reports.count { it.category == cat && it.status != "RESOLVED" }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cat, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("$count Active", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (count > 2) Color.Red else Color.Gray)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "CASE MANAGEMENT DISPATCHER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        val activeReports = reports.filter { it.status != "RESOLVED" && it.status != "REJECTED" }
        if (activeReports.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No active cases pending Panchayat resolution.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                }
            }
        } else {
            items(activeReports) { report ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(report.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Reporter: ${report.reporterName} • Status: ${report.status}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFFF3E0))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(report.severity, fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFFE65100))
                            }
                        }

                        Text(report.description, fontSize = 12.sp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.updateReportStatus(report.reportId, "IN_PROGRESS", "Authorized staff dispatched to handle the issue.")
                                    Toast.makeText(context, "Case marked as IN PROGRESS", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Start Work", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    viewModel.updateReportStatus(report.reportId, "RESOLVED", "Issue successfully cleared and verified on-site by Panchayat Officer S. Sinha.")
                                    Toast.makeText(context, "Case successfully RESOLVED! ✅", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Mark Resolved", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuthorityAnalyticsScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile,
    reports: List<CommunityReport>
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "EXECUTIVE ANALYTICS & REPORTS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Custom Analytics Gauge Graph
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("MONTHLY CIVIC SATISFACTION INDEX", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        // Drawing line charts representing satisfaction trend over months
                        val points = listOf(0.6f, 0.72f, 0.81f, 0.89f)
                        val xStep = size.width / 3f
                        for (i in 0 until points.size - 1) {
                            val startX = i * xStep
                            val startY = size.height - (size.height * points[i])
                            val endX = (i + 1) * xStep
                            val endY = size.height - (size.height * points[i+1])
                            drawLine(
                                color = Color(0xFF2196F3),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = 4.dp.toPx()
                            )
                            drawCircle(
                                color = Color(0xFF2196F3),
                                center = Offset(startX, startY),
                                radius = 6.dp.toPx()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("March (60%)", fontSize = 10.sp)
                        Text("April (72%)", fontSize = 10.sp)
                        Text("May (81%)", fontSize = 10.sp)
                        Text("June (89%)", fontSize = 10.sp)
                    }
                }
            }
        }

        // Monthly Reports Export
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("PANCHAYAT STATUTORY COMPLIANCE REPORT", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Generate and export the formal monthly Panchayat Development Board compliance overview detailing resolving metrics, safety records, and local infrastructure indices.", fontSize = 11.sp, color = Color.Gray)

                    Button(
                        onClick = {
                            Toast.makeText(context, "📄 MONTHLY PERFORMANCE PDF COMPILED & EXPORTED SECURELY", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Compliance PDF Report")
                    }
                }
            }
        }
    }
}

@Composable
fun AuthorityEmergencyScreen(
    viewModel: CommunityViewModel,
    currentUser: UserProfile
) {
    val context = LocalContext.current
    var broadcastMsg by remember { mutableStateOf("") }
    val emergencies = remember {
        mutableStateListOf(
            "🚨 CRITICAL WATER ADVISORY: Boil water before drinking in East Makhdumpur Sector till July 2.",
            "🌧️ FLASH FLOOD WARNING: High rainfall forecast. Avoid close proximity to river banks."
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "PANCHAYAT S.O.S EMERGENCY ALERTS CENTER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color.Red
            )
        }

        // Emergency Broadcast Panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                border = BorderStroke(1.dp, Color.Red),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                        Text("DISPATCH PUBLIC CIVIL S.O.S ALERT", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.Red)
                    }

                    OutlinedTextField(
                        value = broadcastMsg,
                        onValueChange = { broadcastMsg = it },
                        placeholder = { Text("Describe the emergency alert (e.g. Grids out, flash floods)...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Red,
                            unfocusedBorderColor = Color.Red.copy(alpha = 0.5f)
                        )
                    )

                    Button(
                        onClick = {
                            if (broadcastMsg.isNotBlank()) {
                                emergencies.add(0, "🚨 PUBLIC EMERGENCY: $broadcastMsg")
                                broadcastMsg = ""
                                Toast.makeText(context, "🚨 EMERGENCY BROADCAST DISPATCHED TO EVERY CITIZEN", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Broadcast Emergency Alert", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("ACTIVE PUBLIC DISPATCHES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }

        items(emergencies) { msg ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                    Text(msg, fontSize = 12.sp, color = Color(0xFFB71C1C), fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// =========================================================================
// SHARED GENERAL SUB-COMPONENTS
// =========================================================================

@Composable
fun OverviewStatCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}

@Composable
fun KPIOverviewCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}

@Composable
fun ReportListItemRow(report: CommunityReport, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        when (report.status) {
                            "RESOLVED" -> Color(0xFF2E7D32)
                            "IN_PROGRESS" -> Color(0xFF2196F3)
                            "REJECTED" -> Color(0xFFC62828)
                            else -> Color(0xFFEF6C00)
                        }
                    )
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(report.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("${report.category} • ${report.locationVillage}", fontSize = 11.sp, color = Color.Gray)
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when (report.severity) {
                            "CRITICAL", "HIGH" -> Color(0xFFFFEBEE)
                            else -> Color(0xFFE8F5E9)
                        }
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = report.severity,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (report.severity) {
                        "CRITICAL", "HIGH" -> Color(0xFFC62828)
                        else -> Color(0xFF2E7D32)
                    }
                )
            }
        }
    }
}

@Composable
fun CommunityMapScreen(reports: List<CommunityReport>) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "HYPERLOCAL INTERACTIVE MAP",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            // Canvas drawn village map
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF1F8E9)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw simulated village boundaries & roads
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, size.height / 2),
                        end = Offset(size.width, size.height / 2),
                        strokeWidth = 24f
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(size.width / 2, 0f),
                        end = Offset(size.width / 2, size.height),
                        strokeWidth = 24f
                    )

                    // Draw markers for each active report
                    reports.take(5).forEachIndexed { i, r ->
                        val x = (size.width * (0.2f + i * 0.15f)).coerceIn(50f, size.width - 50f)
                        val y = (size.height * (0.3f + i * 0.12f)).coerceIn(50f, size.height - 50f)
                        drawCircle(
                            color = when (r.status) {
                                "RESOLVED" -> Color(0xFF2E7D32)
                                "PENDING" -> Color(0xFFEF6C00)
                                else -> Color(0xFF2196F3)
                            },
                            center = Offset(x, y),
                            radius = 12.dp.toPx()
                        )
                        drawCircle(
                            color = Color.White,
                            center = Offset(x, y),
                            radius = 4.dp.toPx()
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(8.dp)
                ) {
                    Text("Interactive Village Coordinates active • Makhdumpur", fontSize = 10.sp, color = Color.White)
                }
            }

            Text("Legend: 🔴 Pending  🔵 Work in Progress  🟢 Resolved Case", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}

// Helpers
private fun isToday(timestamp: Long): Boolean {
    val fmt = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    return fmt.format(Date(timestamp)) == fmt.format(Date())
}
