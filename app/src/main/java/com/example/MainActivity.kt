package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.CommunityDatabase
import com.example.data.repository.ReportRepository
import com.example.ui.screens.MainDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CommunityViewModel
import com.example.ui.viewmodel.CommunityViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize our Room database and clean repository
        val database = CommunityDatabase.getDatabase(applicationContext)
        val repository = ReportRepository(
            userDao = database.userDao(),
            reportDao = database.reportDao(),
            voteDao = database.voteDao(),
            metricsDao = database.metricsDao(),
            locationDao = database.locationDao(),
            tenantDao = database.tenantDao(),
            authorityInvitationDao = database.authorityInvitationDao(),
            syncQueueDao = database.syncQueueDao(),
            auditLogDao = database.auditLogDao()
        )
        
        // Instantiating the state controller ViewModel via Factory
        val viewModel: CommunityViewModel = ViewModelProvider(
            this,
            CommunityViewModelFactory(application, repository)
        )[CommunityViewModel::class.java]

        // Schedule secure periodic background sync queue task
        com.example.data.sync.SyncManager.schedulePeriodicSync(applicationContext)

        // FLAG_SECURE is disabled in the development preview so the browser-based streaming emulator can display the screen content.
        // window.setFlags(
        //     android.view.WindowManager.LayoutParams.FLAG_SECURE,
        //     android.view.WindowManager.LayoutParams.FLAG_SECURE
        // )

        // PHASE 1: Prevent tapjacking/accessibility overlay attacks globally
        window.decorView.filterTouchesWhenObscured = true

        // PHASE 1: Run lightweight background check for rooted status
        if (com.example.data.security.SecurityIntegrityChecker.isDeviceRooted()) {
            android.util.Log.e("MainActivity", "SECURITY ALERT: This device appears to be ROOTED. Proceed with extreme caution!")
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainDashboard(viewModel = viewModel)
                }
            }
        }
    }
}
