package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.CommunityReport
import com.example.ui.viewmodel.CommunityViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceTab(
    viewModel: CommunityViewModel,
    reports: List<CommunityReport>
) {
    val accessToken by viewModel.workspaceAccessToken.collectAsState()
    val isSimulation by viewModel.isWorkspaceSimulation.collectAsState()
    val driveFiles by viewModel.driveFiles.collectAsState()
    val calendarEvents by viewModel.calendarEvents.collectAsState()
    val sheetsUrl by viewModel.sheetsExportUrl.collectAsState()
    val driveUploadUrl by viewModel.driveUploadUrl.collectAsState()

    val uriHandler = LocalUriHandler.current

    // Internal states
    var tokenInput by remember { mutableStateOf("") }
    var isEditingToken by remember { mutableStateOf(false) }
    
    // Gmail Form state
    var gmailRecipient by remember { mutableStateOf("panchayat.officer.bihar@gmail.com") }
    var gmailSubject by remember { mutableStateOf("Gram Panchayat - High Severity Civic Intelligence Alert") }
    var gmailBody by remember { mutableStateOf("") }

    // Calendar Form state
    var selectedReportForHearing by remember { mutableStateOf<CommunityReport?>(null) }
    var hearingHourOffset by remember { mutableIntStateOf(24) } // Hours from now
    var hearingDurationMinutes by remember { mutableIntStateOf(60) }

    // Picker Dialog State
    var showPickerByDialog by remember { mutableStateOf(false) }
    var selectedPickerFileMetadata by remember { mutableStateOf<Map<String, String>?>(null) }

    // Auto-fetch data if connected or simulation
    LaunchedEffect(accessToken, isSimulation) {
        viewModel.fetchWorkspaceData()
    }

    // Auto-update Gmail Body with high severity reports
    LaunchedEffect(reports) {
        val criticalReports = reports.filter { it.severity == "CRITICAL" || it.severity == "HIGH" }
        val bodyBuilder = StringBuilder()
        bodyBuilder.append("Respected Panchayat Development Officer / Ward Representative,\n\n")
        bodyBuilder.append("We are broadcasting the official Community Intelligence Alert regarding active unresolved grievances in our village jurisdiction:\n\n")
        if (criticalReports.isEmpty()) {
            bodyBuilder.append("- All major services operating within safe index targets.\n")
        } else {
            criticalReports.forEach { r ->
                bodyBuilder.append("📍 ISSUE: ${r.title}\n")
                bodyBuilder.append("   - Category: ${r.category}\n")
                bodyBuilder.append("   - Severity: ${r.severity}\n")
                bodyBuilder.append("   - Description: ${r.description}\n\n")
            }
        }
        bodyBuilder.append("Please initiate rapid review and coordinate with ward taskforces accordingly.\n\n")
        bodyBuilder.append("Generated securely via Hero AI - Community Intelligence Hub.\n")
        gmailBody = bodyBuilder.toString()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp)
    ) {
        // --- 1. Connection Status Banner (Modern & Glassy) ---
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Google Workspace Hub",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Drive · Sheets · Gmail · Calendar",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Connection Status Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSimulation) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isSimulation) "Sandbox Preview" else "Live Connected",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSimulation) Color(0xFFE65100) else Color(0xFF2E7D32)
                            )
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Sandbox Mode Info / Access Token editing
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isSimulation) "Using simulated workspace database" else "Linked to Google OAuth Client",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = if (isSimulation) "Use Live Token" else "Disconnect Token",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable {
                                        if (isSimulation) {
                                            isEditingToken = true
                                        } else {
                                            viewModel.setWorkspaceAccessToken(null)
                                        }
                                    }
                            )
                        }

                        AnimatedVisibility(visible = isEditingToken) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = tokenInput,
                                    onValueChange = { tokenInput = it },
                                    label = { Text("Paste Google OAuth Token") },
                                    placeholder = { Text("ya29.a0Ax...") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (tokenInput.isNotBlank()) {
                                                viewModel.setWorkspaceAccessToken(tokenInput)
                                                isEditingToken = false
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Connect")
                                    }
                                    OutlinedButton(
                                        onClick = { isEditingToken = false },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 2. Google Sheets: Civic Database Sync ---
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Sheets Logo",
                                tint = Color(0xFF2E7D32)
                            )
                        }
                        Column {
                            Text(
                                text = "Google Sheets Sync",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Live collaborative database pipeline",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Instantly export your hyperlocal community reports, AI triage categories, severity levels, and active status updates directly into a secure Google Spreadsheet for sharing, reporting, and analysis.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { viewModel.exportReportsToGoogleSheets() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("workspace_sheets_sync_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Database to Sheets", fontWeight = FontWeight.Bold)
                    }

                    AnimatedVisibility(visible = sheetsUrl != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                                    .clickable { sheetsUrl?.let { uriHandler.openUri(it) } },
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Export Completed", tint = Color(0xFF2E7D32))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Spreadsheet Generated Successfully!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                    Text(
                                        text = sheetsUrl ?: "",
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Open", tint = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }
        }

        // --- 3. Google Calendar: Public Panchayat Hearings ---
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE3F2FD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Calendar Logo",
                                tint = Color(0xFF1565C0)
                            )
                        }
                        Column {
                            Text(
                                text = "Google Calendar Hearings",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Panchayat public dispute resolutions",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Establish democratic resolution workflows. Select a submitted civic grievance and schedule an official hearing or public Panchayat meeting in Google Calendar directly to secure governance timelines.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Issue Selector
                    Text(
                        text = "SELECT PENDING ISSUE FOR HEARING:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (reports.isEmpty()) {
                        Text(
                            text = "No pending reports found for this village.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        // Horizontal scroll or simplified row selector
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(4.dp)
                        ) {
                            var expanded by remember { mutableStateOf(false) }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = !expanded }
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedReportForHearing?.title ?: "Select a grievance report...",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (selectedReportForHearing == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.fillMaxWidth(0.85f)
                            ) {
                                reports.forEach { r ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(r.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("Severity: ${r.severity} · Category: ${r.category}", fontSize = 11.sp)
                                            }
                                        },
                                        onClick = {
                                            selectedReportForHearing = r
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Schedule Configuration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("STARTING IN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        hearingHourOffset = if (hearingHourOffset == 24) 48 else 24
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (hearingHourOffset == 24) "Tomorrow" else "In 2 days",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Select")
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("DURATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        hearingDurationMinutes = if (hearingDurationMinutes == 60) 120 else 60
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$hearingDurationMinutes Mins",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Select")
                            }
                        }
                    }

                    Button(
                        onClick = {
                            selectedReportForHearing?.let { r ->
                                val now = LocalDateTime.now()
                                val start = now.plusHours(hearingHourOffset.toLong())
                                val end = start.plusMinutes(hearingDurationMinutes.toLong())
                                
                                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
                                val startIso = start.format(formatter)
                                val endIso = end.format(formatter)

                                viewModel.scheduleCommunityHearing(
                                    summary = "Official Panchayat Hearing: ${r.title}",
                                    description = "Public Grievance resolution for report ${r.reportId}. Description: ${r.description}",
                                    startTimeIso = startIso,
                                    endTimeIso = endIso,
                                    onComplete = { /* Handled via ViewModel uiStatus overlay */ }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("workspace_schedule_hearing_button"),
                        enabled = selectedReportForHearing != null,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Schedule")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Schedule Public Hearing", fontWeight = FontWeight.Bold)
                    }

                    // List upcoming hearings from calendar
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Text(
                        text = "UPCOMING SCHEDULED PANCHAYAT HEARINGS:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (calendarEvents.isEmpty()) {
                        Text(
                            text = "No hearings scheduled yet on primary calendar.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            calendarEvents.take(3).forEach { evt ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                evt["summary"] ?: "",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val rawTime = evt["start"] ?: ""
                                            val formattedTime = if (rawTime.contains("T")) {
                                                rawTime.substring(0, 10) + " @ " + rawTime.substring(11, 16) + " UTC"
                                            } else {
                                                rawTime
                                            }
                                            Text(
                                                "Time: $formattedTime",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Open Link",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable {
                                                    val link = evt["htmlLink"] ?: ""
                                                    if (link != "#" && link.isNotBlank()) {
                                                        uriHandler.openUri(link)
                                                    }
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 4. Google Drive: Secure Document Vault & Google Picker ---
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF3E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Drive Logo",
                                tint = Color(0xFFE65100)
                            )
                        }
                        Column {
                            Text(
                                text = "Google Drive Vault & Picker",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Secure digital record archive",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Backup core community evidence or action plans securely to Google Drive. Use our Secure Google Picker element to securely choose files directly from your cloud storage.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Secure Google Picker Trigger
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "SECURE GOOGLE PICKER FILE SELECTOR:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Button(
                                onClick = { showPickerByDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("workspace_trigger_picker"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.List, contentDescription = "Browse Drive")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Launch Google Picker Dialog", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            if (selectedPickerFileMetadata != null) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = "File Loaded", tint = Color(0xFF2E7D32))
                                        Column {
                                            Text(
                                                "Selected: ${selectedPickerFileMetadata!!["name"]}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "ID: ${selectedPickerFileMetadata!!["id"]} (Securely imported)",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Backup compilation
                    Button(
                        onClick = {
                            val activeReportTexts = reports.joinToString("\n\n") { r ->
                                "- TITLE: ${r.title}\n  Category: ${r.category}\n  Severity: ${r.severity}\n  Status: ${r.status}\n  Description: ${r.description}"
                            }
                            val fileContent = """
                                ===================================================
                                    HERO AI - OFFICIAL COMMUNITY INTELLIGENCE DIGEST
                                ===================================================
                                Village Jurisdiction: ${reports.firstOrNull()?.locationVillage ?: "Local"}
                                Total Active Reports: ${reports.size}
                                Generated At: ${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))}
                                
                                ACTIVE REPORTS LISTING:
                                $activeReportTexts
                                
                                ===================================================
                                    PANCHAYAT PUBLIC CO-ORDINATION DEVELOPMENT WORK
                                ===================================================
                            """.trimIndent()

                            viewModel.uploadDocToGoogleDrive(
                                fileName = "Civic_Intelligence_Digest_${System.currentTimeMillis() / 1000}.txt",
                                content = fileContent
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("workspace_drive_backup_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Upload")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Backup Active Digest to Drive", fontWeight = FontWeight.Bold)
                    }

                    // Display Drive listing
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Text(
                        text = "SECURELY SYNCED DRIVE FILES:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (driveFiles.isEmpty()) {
                        Text(
                            text = "No synced documents found in directory.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            driveFiles.take(4).forEach { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .clickable {
                                            val url = file["webViewLink"] ?: ""
                                            if (url != "#" && url.isNotBlank()) {
                                                uriHandler.openUri(url)
                                            }
                                        }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Document",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            file["name"] ?: "",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "View", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 5. Gmail: Civic Intelligence Alerts Broadcast ---
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFEBEE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Gmail Logo",
                                tint = Color(0xFFC62828)
                            )
                        }
                        Column {
                            Text(
                                text = "Gmail Broadcaster",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Instant official taskforce dispatch",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Broadcast compiled community intelligence alerts to block authorities, district taskforces, or gram sabha members with a single click.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = gmailRecipient,
                        onValueChange = { gmailRecipient = it },
                        label = { Text("Recipient Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = gmailSubject,
                        onValueChange = { gmailSubject = it },
                        label = { Text("Email Subject") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = gmailBody,
                        onValueChange = { gmailBody = it },
                        label = { Text("Email Message Alert") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            viewModel.sendGmailAlertEmail(
                                recipient = gmailRecipient,
                                subject = gmailSubject,
                                body = gmailBody,
                                onComplete = { /* Handled via uiStatus overlay */ }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("workspace_gmail_broadcast_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send Email")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Broadcast Official Alert via Gmail", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // --- Secure Google Picker Immersive Modal Dialog ---
    if (showPickerByDialog) {
        Dialog(onDismissRequest = { showPickerByDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = "Secure", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Secure Google Picker",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { showPickerByDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Text(
                        text = "Secured authorization pipeline. Browse and select high-fidelity evidence or signed resolutions directly from your Google Drive storage.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Divider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Display Drive files list within the picker dialog
                    if (driveFiles.isEmpty()) {
                        Text(
                            text = "No files found to select in your Google Drive folder.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "CHOOSE FILE TO SECURELY ATTACH:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            driveFiles.forEach { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .clickable {
                                            selectedPickerFileMetadata = file
                                            showPickerByDialog = false
                                        }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "File Type",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = file["name"] ?: "",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Select", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}
