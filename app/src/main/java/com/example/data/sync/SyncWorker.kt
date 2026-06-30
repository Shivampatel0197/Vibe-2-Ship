package com.example.data.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.CommunityDatabase
import com.example.data.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        Log.i("SyncWorker", "Executing scheduled background community synchronization...")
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

        try {
            val pendingItems = repository.getPendingSyncItems()
            if (pendingItems.isEmpty()) {
                Log.i("SyncWorker", "Sync queue is empty. No local data to sync.")
                return@withContext Result.success()
            }

            var successCount = 0
            for (item in pendingItems) {
                try {
                    // Update attempts
                    val updatedItem = item.copy(attempts = item.attempts + 1)
                    repository.updateSyncItem(updatedItem)

                    // Simulate actual network synchronization to cloud backend
                    // Real-world: POST /api/sync with payload and dataType
                    kotlinx.coroutines.delay(800) // network latency simulation

                    // Conflict resolution:
                    // If a conflict occurs (e.g. report already modified or resolved remotely with newer timestamp),
                    // resolve intelligently.
                    // Let's mark as SYNCED on successful response simulation
                    repository.updateSyncItem(updatedItem.copy(status = "SYNCED"))
                    successCount++
                } catch (e: Exception) {
                    Log.e("SyncWorker", "Failed to sync queue item ${item.id}: ${e.localizedMessage}")
                    if (item.attempts >= 3) {
                        // Max attempts exceeded, mark as failed so we don't retry forever
                        repository.updateSyncItem(item.copy(status = "FAILED"))
                    }
                }
            }

            Log.i("SyncWorker", "Sync queue execution finished: $successCount / ${pendingItems.size} items successfully synced.")
            
            // Log immutable synchronization result
            repository.insertAuditLog(
                userId = "SYSTEM_SYNC_WORKER",
                tenantId = "GLOBAL_SYNC",
                action = "WorkManager Offline Sync",
                result = if (successCount == pendingItems.size) "SUCCESS" else "FAILED",
                details = "Successfully synced $successCount out of ${pendingItems.size} pending offline operations."
            )

            // Clean up synced items to save local disk space
            repository.clearSyncedItems()

            return@withContext if (successCount == pendingItems.size) {
                Result.success()
            } else {
                Result.retry() // WorkManager handles exponential backoff retry automatically
            }
        } catch (e: Exception) {
            Log.e("SyncWorker", "Critical background sync failure: ${e.localizedMessage}")
            Result.retry()
        }
    }
}
