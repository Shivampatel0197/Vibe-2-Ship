package com.example.data.api

import android.util.Base64
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GoogleWorkspaceClient {
    private const val TAG = "GoogleWorkspaceClient"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    /**
     * Gets the active OAuth access token from environment or a standard property.
     */
    fun getSystemAccessToken(): String? {
        val token = System.getenv("GOOGLE_OAUTH_ACCESS_TOKEN") 
            ?: System.getenv("ACCESS_TOKEN") 
            ?: System.getenv("GOOGLE_ACCESS_TOKEN")
        return if (token.isNullOrBlank()) null else token
    }

    /**
     * 1. GOOGLE SHEETS: Creates a new Google Spreadsheet and populates it with community intelligence data.
     */
    suspend fun exportReportsToSheets(
        accessToken: String,
        title: String,
        reportsData: List<Map<String, String>>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Step 1: Create Spreadsheet
            val createUrl = "https://sheets.googleapis.com/v4/spreadsheets"
            val createJson = JSONObject().apply {
                put("properties", JSONObject().apply {
                    put("title", title)
                })
            }
            
            val createRequest = Request.Builder()
                .url(createUrl)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post(createJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val createResponse = client.newCall(createRequest).execute()
            if (!createResponse.isSuccessful) {
                return@withContext Result.failure(Exception("Failed to create spreadsheet: ${createResponse.body?.string()}"))
            }

            val createBody = createResponse.body?.string() ?: ""
            val spreadsheetId = JSONObject(createBody).getString("spreadsheetId")
            val spreadsheetUrl = JSONObject(createBody).getString("spreadsheetUrl")

            // Step 2: Write Headers and Rows
            val valuesArray = JSONArray()
            
            // Header Row
            val headers = JSONArray().apply {
                put("Report ID")
                put("Title")
                put("Category")
                put("Severity")
                put("Status")
                put("Location")
                put("Description")
            }
            valuesArray.put(headers)

            // Data Rows
            reportsData.forEach { rowData ->
                val row = JSONArray().apply {
                    put(rowData["id"] ?: "")
                    put(rowData["title"] ?: "")
                    put(rowData["category"] ?: "")
                    put(rowData["severity"] ?: "")
                    put(rowData["status"] ?: "")
                    put(rowData["location"] ?: "")
                    put(rowData["description"] ?: "")
                }
                valuesArray.put(row)
            }

            val updateJson = JSONObject().apply {
                put("range", "Sheet1!A1")
                put("majorDimension", "ROWS")
                put("values", valuesArray)
            }

            val updateUrl = "https://sheets.googleapis.com/v4/spreadsheets/$spreadsheetId/values/Sheet1!A1?valueInputOption=USER_ENTERED"
            val updateRequest = Request.Builder()
                .url(updateUrl)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .put(updateJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val updateResponse = client.newCall(updateRequest).execute()
            if (!updateResponse.isSuccessful) {
                return@withContext Result.failure(Exception("Created sheet successfully, but failed to write data: ${updateResponse.body?.string()}"))
            }

            Result.success(spreadsheetUrl)
        } catch (e: Exception) {
            Log.e(TAG, "Error in exportReportsToSheets", e)
            Result.failure(e)
        }
    }

    /**
     * 2. GOOGLE DRIVE: Uploads a text/markdown civic report compilation to Google Drive.
     */
    suspend fun uploadDocToDrive(
        accessToken: String,
        fileName: String,
        content: String
    ): Result<Map<String, String>> = withContext(Dispatchers.IO) {
        try {
            val url = "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
            
            val boundary = "_____Boundary_____"
            val mediaType = "multipart/related; boundary=$boundary".toMediaType()

            val metadata = JSONObject().apply {
                put("name", fileName)
                put("mimeType", "text/plain")
            }.toString()

            val bodyBuilder = StringBuilder()
            bodyBuilder.append("--$boundary\r\n")
            bodyBuilder.append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            bodyBuilder.append(metadata)
            bodyBuilder.append("\r\n--$boundary\r\n")
            bodyBuilder.append("Content-Type: text/plain\r\n\r\n")
            bodyBuilder.append(content)
            bodyBuilder.append("\r\n--$boundary--\r\n")

            val requestBody = bodyBuilder.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("Failed to upload to Drive: ${response.body?.string()}"))
            }

            val responseBody = response.body?.string() ?: ""
            val json = JSONObject(responseBody)
            val fileId = json.getString("id")
            
            Result.success(mapOf(
                "id" to fileId,
                "name" to json.optString("name", fileName),
                "webViewLink" to "https://drive.google.com/open?id=$fileId"
            ))
        } catch (e: Exception) {
            Log.e(TAG, "Error in uploadDocToDrive", e)
            Result.failure(e)
        }
    }

    /**
     * 3. GOOGLE DRIVE: Lists files in Google Drive.
     */
    suspend fun listDriveFiles(accessToken: String): Result<List<Map<String, String>>> = withContext(Dispatchers.IO) {
        try {
            val url = "https://www.googleapis.com/drive/v3/files?pageSize=15&fields=files(id,name,mimeType,webViewLink)"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("Failed to list files: ${response.body?.string()}"))
            }

            val responseBody = response.body?.string() ?: ""
            val json = JSONObject(responseBody)
            val filesArray = json.optJSONArray("files") ?: JSONArray()
            val filesList = mutableListOf<Map<String, String>>()

            for (i in 0 until filesArray.length()) {
                val f = filesArray.getJSONObject(i)
                filesList.add(mapOf(
                    "id" to f.getString("id"),
                    "name" to f.getString("name"),
                    "mimeType" to f.optString("mimeType", ""),
                    "webViewLink" to f.optString("webViewLink", "https://drive.google.com/open?id=${f.getString("id")}")
                ))
            }

            Result.success(filesList)
        } catch (e: Exception) {
            Log.e(TAG, "Error in listDriveFiles", e)
            Result.failure(e)
        }
    }

    /**
     * 4. GMAIL: Sends a report/alert email.
     */
    suspend fun sendGmailAlert(
        accessToken: String,
        toEmail: String,
        subject: String,
        bodyText: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val url = "https://gmail.googleapis.com/v1/users/me/messages/send"
            
            // Format standard RFC 2822 email message
            val rfcMessage = """
                To: $toEmail
                Subject: $subject
                Content-Type: text/plain; charset=utf-8

                $bodyText
            """.trimIndent()

            val encodedMessage = Base64.encodeToString(rfcMessage.toByteArray(), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            
            val jsonPayload = JSONObject().apply {
                put("raw", encodedMessage)
            }

            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post(jsonPayload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("Failed to send email: ${response.body?.string()}"))
            }

            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendGmailAlert", e)
            Result.failure(e)
        }
    }

    /**
     * 5. GOOGLE CALENDAR: Schedules a community grievance or Panchayat resolution hearing.
     */
    suspend fun scheduleCalendarEvent(
        accessToken: String,
        summary: String,
        description: String,
        startTimeIso: String, // e.g. "2026-06-30T10:00:00Z"
        endTimeIso: String
    ): Result<Map<String, String>> = withContext(Dispatchers.IO) {
        try {
            val url = "https://www.googleapis.com/calendar/v3/calendars/primary/events"
            
            val jsonBody = JSONObject().apply {
                put("summary", summary)
                put("description", description)
                put("start", JSONObject().apply {
                    put("dateTime", startTimeIso)
                    put("timeZone", "Asia/Kolkata")
                })
                put("end", JSONObject().apply {
                    put("dateTime", endTimeIso)
                    put("timeZone", "Asia/Kolkata")
                })
            }

            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("Failed to schedule Calendar event: ${response.body?.string()}"))
            }

            val responseBody = response.body?.string() ?: ""
            val json = JSONObject(responseBody)
            
            Result.success(mapOf(
                "id" to json.getString("id"),
                "htmlLink" to json.getString("htmlLink"),
                "summary" to json.getString("summary")
            ))
        } catch (e: Exception) {
            Log.e(TAG, "Error in scheduleCalendarEvent", e)
            Result.failure(e)
        }
    }

    /**
     * 6. GOOGLE CALENDAR: Lists calendar events.
     */
    suspend fun listCalendarEvents(accessToken: String): Result<List<Map<String, String>>> = withContext(Dispatchers.IO) {
        try {
            val url = "https://www.googleapis.com/calendar/v3/calendars/primary/events?maxResults=10&orderBy=startTime&singleEvents=true"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("Failed to list Calendar events: ${response.body?.string()}"))
            }

            val responseBody = response.body?.string() ?: ""
            val json = JSONObject(responseBody)
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            val eventsList = mutableListOf<Map<String, String>>()

            for (i in 0 until itemsArray.length()) {
                val item = itemsArray.getJSONObject(i)
                val start = item.optJSONObject("start")?.optString("dateTime") 
                    ?: item.optJSONObject("start")?.optString("date") ?: ""
                eventsList.add(mapOf(
                    "id" to item.getString("id"),
                    "summary" to item.getString("summary"),
                    "htmlLink" to item.optString("htmlLink", ""),
                    "start" to start
                ))
            }

            Result.success(eventsList)
        } catch (e: Exception) {
            Log.e(TAG, "Error in listCalendarEvents", e)
            Result.failure(e)
        }
    }
}
