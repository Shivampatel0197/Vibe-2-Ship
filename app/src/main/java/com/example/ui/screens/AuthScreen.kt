package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.UserProfile
import com.example.ui.viewmodel.CommunityViewModel
import com.example.ui.viewmodel.UiStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: CommunityViewModel) {
    var isSignUp by remember { mutableStateOf(false) }
    val uiStatus by viewModel.uiStatus.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()

    fun getString(key: String): String {
        return com.example.data.localization.LocalizationManager.getString(key, currentLang)
    }
    
    // Status message state
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Form fields
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var authorityTenantCode by remember { mutableStateOf("") }
    
    // Phone/OTP Login Fields for Judges
    var loginWithPhoneMode by remember { mutableStateOf(false) }
    var phoneNumberInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var isJudgesCardExpanded by remember { mutableStateOf(true) }

    // Location Fields
    var state by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var tehsil by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }

    // Manual Entry Toggles
    var isManualState by remember { mutableStateOf(false) }
    var isManualDistrict by remember { mutableStateOf(false) }
    var isManualTehsil by remember { mutableStateOf(false) }
    var isManualVillage by remember { mutableStateOf(false) }

    val stateManualEffective = isManualState
    val districtManualEffective = isManualState || isManualDistrict
    val tehsilManualEffective = isManualState || isManualDistrict || isManualTehsil
    val villageManualEffective = isManualState || isManualDistrict || isManualTehsil || isManualVillage

    // Lists loaded dynamically from DB
    var statesList by remember { mutableStateOf(emptyList<String>()) }
    var districtsList by remember { mutableStateOf(emptyList<String>()) }
    var tehsilsList by remember { mutableStateOf(emptyList<String>()) }
    var villagesList by remember { mutableStateOf(emptyList<String>()) }

    // Fetch states on start
    LaunchedEffect(Unit) {
        statesList = viewModel.getAllStates()
    }

    // React to State selection
    LaunchedEffect(state) {
        if (!isManualState) {
            districtsList = if (state.isNotBlank()) viewModel.getDistrictsForState(state) else emptyList()
            district = ""
            tehsil = ""
            village = ""
        }
    }

    // React to District selection
    LaunchedEffect(state, district) {
        if (!isManualDistrict && !isManualState) {
            tehsilsList = if (state.isNotBlank() && district.isNotBlank()) {
                viewModel.getTehsilsForDistrict(state, district)
            } else {
                emptyList()
            }
            tehsil = ""
            village = ""
        }
    }

    // React to Tehsil selection
    LaunchedEffect(state, district, tehsil) {
        if (!isManualTehsil && !isManualDistrict && !isManualState) {
            villagesList = if (state.isNotBlank() && district.isNotBlank() && tehsil.isNotBlank()) {
                viewModel.getVillagesForTehsil(state, district, tehsil)
            } else {
                emptyList()
            }
            village = ""
        }
    }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Brand Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { viewModel.setLanguage("en") },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (currentLang == "en") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("English", fontWeight = if (currentLang == "en") FontWeight.Bold else FontWeight.Normal)
                    }
                    Text(
                        "|",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    TextButton(
                        onClick = { viewModel.setLanguage("hi") },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (currentLang == "hi") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("हिन्दी", fontWeight = if (currentLang == "hi") FontWeight.Bold else FontWeight.Normal)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Logo",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = getString("app_name"),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = getString("tagline"),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Tab Switcher
            item {
                TabRow(
                    selectedTabIndex = if (isSignUp) 1 else 0,
                    containerColor = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Tab(
                        selected = !isSignUp,
                        onClick = {
                            isSignUp = false
                            errorMessage = null
                            successMessage = null
                        },
                        text = { Text(getString("sign_in"), fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = isSignUp,
                        onClick = {
                            isSignUp = true
                            errorMessage = null
                            successMessage = null
                        },
                        text = { Text(getString("sign_up"), fontWeight = FontWeight.Bold) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Status message box
            if (errorMessage != null || successMessage != null) {
                item {
                    val isError = errorMessage != null
                    val msg = errorMessage ?: successMessage ?: ""
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isError) MaterialTheme.colorScheme.errorContainer else Color(0xFFE8F5E9)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = if (isError) "Error" else "Success",
                                tint = if (isError) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isError) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF1B5E20)
                            )
                        }
                    }
                }
            }

            if (!isSignUp) {
                // LOGIN SCREEN FORM
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Auth Type Selector
                        TabRow(
                            selectedTabIndex = if (loginWithPhoneMode) 1 else 0,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .height(40.dp)
                        ) {
                            Tab(
                                selected = !loginWithPhoneMode,
                                onClick = { loginWithPhoneMode = false },
                                text = { Text("Secure Email", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = loginWithPhoneMode,
                                onClick = { loginWithPhoneMode = true },
                                text = { Text("Phone / OTP (Judges)", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }

                        if (!loginWithPhoneMode) {
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                placeholder = { Text("e.g. rajesh.patna@gmail.com") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input"),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input"),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                                trailingIcon = {
                                    Text(
                                        text = if (passwordVisible) "Hide" else "Show",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .clickable { passwordVisible = !passwordVisible }
                                            .padding(end = 12.dp)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        } else {
                            OutlinedTextField(
                                value = phoneNumberInput,
                                onValueChange = { phoneNumberInput = it },
                                label = { Text("Phone Number") },
                                placeholder = { Text("e.g. +91 9000000001") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_phone_input"),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                ),
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { otpInput = it },
                                label = { Text("6-Digit OTP") },
                                placeholder = { Text("e.g. 123456") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_otp_input"),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "OTP") },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                errorMessage = null
                                successMessage = null
                                if (loginWithPhoneMode) {
                                    viewModel.loginWithPhone(
                                        phoneNumber = phoneNumberInput,
                                        otpCode = otpInput,
                                        onSuccess = {
                                            successMessage = "Authenticated via Secure OTP!"
                                        },
                                        onError = {
                                            errorMessage = it
                                        }
                                    )
                                } else {
                                    viewModel.login(
                                        email = email,
                                        password = password,
                                        onSuccess = {
                                            successMessage = "Logged in successfully!"
                                        },
                                        onError = {
                                            errorMessage = it
                                        }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_submit_button"),
                            shape = RoundedCornerShape(12.dp),
                            enabled = uiStatus !is UiStatus.Loading
                        ) {
                            if (uiStatus is UiStatus.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Access Dashboard",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Always display demo accounts card for judges to facilitate easy evaluation
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("judges_demo_accounts_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        ),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isJudgesCardExpanded = !isJudgesCardExpanded }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Judges Guide",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "DEMO ACCOUNTS FOR JUDGES",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.2.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isJudgesCardExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isJudgesCardExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (isJudgesCardExpanded) {
                                Text(
                                    text = "These are hackathon demo accounts provided exclusively for judges. The application uses Firebase Authentication with predefined test credentials. Click 'Use' to automatically fill credentials and switch to Phone login.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 15.sp
                                )

                                Divider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                )

                                val judgeAccounts = listOf(
                                    Triple("Citizen", "+91 9000000001", "Report issues, track progress, & engage with community"),
                                    Triple("Community Leader", "+91 9000000002", "Verify reports & coordinate local development"),
                                    Triple("Authority", "+91 9000000003", "Assign, prioritize, & resolve civic issues")
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    judgeAccounts.forEach { (role, phone, desc) ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surface
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = role,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                "OTP: 123456",
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = phone,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(top = 2.dp)
                                                    )
                                                    Text(
                                                        text = desc,
                                                        fontSize = 10.sp,
                                                        color = Color.Gray,
                                                        lineHeight = 12.sp,
                                                        modifier = Modifier.padding(top = 2.dp)
                                                    )
                                                }
                                                
                                                Button(
                                                    onClick = {
                                                        loginWithPhoneMode = true
                                                        phoneNumberInput = phone
                                                        otpInput = "123456"
                                                        errorMessage = null
                                                        successMessage = null
                                                    },
                                                    modifier = Modifier.height(32.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                    shape = RoundedCornerShape(6.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = MaterialTheme.colorScheme.primary
                                                    )
                                                ) {
                                                    Text("Use", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // SIGN UP FORM
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            placeholder = { Text("e.g. Ramesh Patel") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_name_input"),
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            placeholder = { Text("e.g. ramesh@gmail.com") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_email_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Create Password") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_password_input"),
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                            trailingIcon = {
                                Text(
                                    text = if (passwordVisible) "Hide" else "Show",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clickable { passwordVisible = !passwordVisible }
                                        .padding(end = 12.dp)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        // Authority/Tenant Access Code for Authority Admin registration
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Government Authority Access (Optional)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = authorityTenantCode,
                                onValueChange = { authorityTenantCode = it },
                                label = { Text("Authority / Tenant Access Code") },
                                placeholder = { Text("Leave blank for Citizen registration") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next
                                )
                            )
                            Text(
                                text = "Leave empty to register as a Citizen. Authorized officials must enter their secure invitation code (e.g., CHAI-INV-9X4F7K or CHAI-SUPERADMIN-2026) to register with authority or administrative privileges.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp),
                                lineHeight = 14.sp
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "HYPERLOCAL REGISTRATION LOCATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Location fields with manual fallback
                        LocationSelectionItem(
                            label = "State",
                            value = state,
                            onValueChange = { state = it },
                            suggestions = statesList,
                            placeholder = "Select/Search State",
                            isManual = stateManualEffective,
                            onManualChange = { isManualState = it }
                        )

                        LocationSelectionItem(
                            label = "District",
                            value = district,
                            onValueChange = { district = it },
                            suggestions = districtsList,
                            placeholder = "Select/Search District",
                            isManual = districtManualEffective,
                            onManualChange = { isManualDistrict = it }
                        )

                        LocationSelectionItem(
                            label = "Sub-District / Tehsil",
                            value = tehsil,
                            onValueChange = { tehsil = it },
                            suggestions = tehsilsList,
                            placeholder = "Select/Search Tehsil",
                            isManual = tehsilManualEffective,
                            onManualChange = { isManualTehsil = it }
                        )

                        LocationSelectionItem(
                            label = "Village / Ward",
                            value = village,
                            onValueChange = { village = it },
                            suggestions = villagesList,
                            placeholder = "Select/Search Village",
                            isManual = villageManualEffective,
                            onManualChange = { isManualVillage = it }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                errorMessage = null
                                successMessage = null
                                viewModel.signup(
                                    name = name,
                                    email = email,
                                    password = password,
                                    tenantCode = authorityTenantCode,
                                    state = state,
                                    district = district,
                                    tehsil = tehsil,
                                    village = village,
                                    onSuccess = {
                                        successMessage = "Account registered successfully!"
                                    },
                                    onError = {
                                        errorMessage = it
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("signup_submit_button"),
                            shape = RoundedCornerShape(12.dp),
                            enabled = uiStatus !is UiStatus.Loading
                        ) {
                            if (uiStatus is UiStatus.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Create Civic Profile",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthDropdownField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    placeholder: String,
    onNoMatchClick: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    
    val filteredSuggestions = remember(searchText, suggestions) {
        if (searchText.isBlank()) {
            suggestions.take(30)
        } else {
            suggestions.filter { it.contains(searchText, ignoreCase = true) }.take(30)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = value.ifBlank { searchText },
                onValueChange = {
                    searchText = it
                    if (value.isNotBlank() && it != value) {
                        onValueChange("")
                    }
                },
                placeholder = { Text(placeholder, fontSize = 14.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                readOnly = false,
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                // Inline search filter to handle large village sets smoothly
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Filter options...", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium
                )
                
                if (filteredSuggestions.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text("No matches found", color = Color.Gray, fontSize = 14.sp)
                                if (onNoMatchClick != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Click to enter custom $label manually ➕",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        onClick = {
                            if (onNoMatchClick != null) {
                                onNoMatchClick()
                                if (searchText.isNotBlank()) {
                                    onValueChange(searchText)
                                }
                            }
                            expanded = false
                        },
                        enabled = onNoMatchClick != null
                    )
                } else {
                    filteredSuggestions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontSize = 14.sp) },
                            onClick = {
                                onValueChange(option)
                                searchText = ""
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LocationSelectionItem(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    placeholder: String,
    isManual: Boolean,
    onManualChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (isManual) {
            Text(
                text = "$label (Manual Entry)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("Type your $label...", fontSize = 14.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { onManualChange(false) }) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Select from list",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
            Text(
                text = "Type and submit your own $label if not found in records.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 2.dp, start = 4.dp)
            )
        } else {
            AuthDropdownField(
                label = label,
                value = value,
                onValueChange = onValueChange,
                suggestions = suggestions,
                placeholder = placeholder,
                onNoMatchClick = { onManualChange(true) }
            )
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, end = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Can't find your $label? ",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Type it manually",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        onManualChange(true)
                        onValueChange("")
                    }
                )
            }
        }
    }
}

