package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini REST API Models ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @param:Json(name = "contents") val contents: List<Content>,
    @param:Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @param:Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @param:Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @param:Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @param:Json(name = "responseMimeType") val responseMimeType: String? = null,
    @param:Json(name = "temperature") val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @param:Json(name = "candidates") val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @param:Json(name = "content") val content: Content? = null
)

// --- AI Triage Response Schema ---

@JsonClass(generateAdapter = true)
data class AiTriageResult(
    val category: String, // "WATER", "ROADS", "SANITATION", "ELECTRICITY", "SAFETY", "HEALTH"
    val severity: String, // "LOW", "MEDIUM", "HIGH", "CRITICAL"
    val impactEstimate: String, // "LOW", "MEDIUM", "HIGH"
    val isDuplicate: Boolean,
    val summary: String
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    @Volatile
    private var strictnessLevel: String = "Strict" // "Strict", "Moderate", "Permissive"

    fun setStrictness(level: String) {
        strictnessLevel = level
    }

    fun getStrictness(): String = strictnessLevel

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Triages a citizen report using Gemini AI.
     * Extracts structured category, severity, impact estimation, duplicate checks, and highlights.
     */
    suspend fun triageReport(title: String, description: String, existingReportTitles: List<String>): AiTriageResult = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is not configured. Using local fallback triage engine.")
            return@withContext runLocalTriageFallback(title, description, existingReportTitles)
        }

        val prompt = """
            Analyze the following citizen report from an Indian village/municipality.
            Title: "$title"
            Description: "$description"
            
            Existing local reports in this area (check if the report is a duplicate of any of these):
            ${existingReportTitles.joinToString("\n") { "- $it" }}
            
            Return a JSON object conforming exactly to this structure (no markdown fences, raw JSON string):
            {
              "category": "WATER" (or ROADS, SANITATION, ELECTRICITY, SAFETY, HEALTH),
              "severity": "LOW" (or MEDIUM, HIGH, CRITICAL),
              "impactEstimate": "LOW" (or MEDIUM, HIGH),
              "isDuplicate": true/false (true if it describes the exact same event/location as any existing report, false otherwise),
              "summary": "Short 1-sentence summary of the report in English"
            }
        """.trimIndent()

        val systemInstructionText = when (strictnessLevel) {
            "Strict" -> "You are an expert civic intelligence agent. Categorize, assess, and summarize citizen complaints with extreme precision and objective realism. Do not embellish. Filter out non-civic noise completely and reject any unsafe or highly irrelevant inputs."
            "Moderate" -> "You are an expert civic intelligence agent. Categorize, assess, and summarize citizen complaints with precision and objective realism. Do not embellish."
            else -> "You are an expert civic intelligence agent. Categorize, assess, and summarize citizen complaints."
        }

        val configTemp = when (strictnessLevel) {
            "Strict" -> 0.1f
            "Moderate" -> 0.3f
            else -> 0.6f
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = configTemp
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
        )

        try {
            val response = apiService.generateContent(apiKey, request)
            val jsonString = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonString.isNullOrEmpty()) {
                val adapter = moshi.adapter(AiTriageResult::class.java)
                val cleanJson = cleanJsonString(jsonString)
                adapter.fromJson(cleanJson) ?: runLocalTriageFallback(title, description, existingReportTitles)
            } else {
                runLocalTriageFallback(title, description, existingReportTitles)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API failure, using fallback engine", e)
            runLocalTriageFallback(title, description, existingReportTitles)
        }
    }

    /**
     * Generates monthly predictive insights and community health scores.
     */
    suspend fun generateCommunityInsights(
        locationName: String,
        activeCount: Int,
        resolvedCount: Int,
        reportsSummary: List<String>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Based on current local activity, $locationName shows stable metrics. Continued collaboration and swift action on water and sanitation reports will maintain a healthy community environment."
        }

        val prompt = """
            You are a senior community planning AI. Analyze the following hyperlocal metrics for $locationName:
            - Active Unresolved Issues: $activeCount
            - Resolved Issues: $resolvedCount
            - Brief summaries of recent reports:
            ${reportsSummary.joinToString("\n") { "- $it" }}
            
            Generate a concise, professional, startup-grade Community Health Insight (maximum 2 sentences). Highlighting dominant challenges, actionability, and a forward-looking civic prediction.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.5f)
        )

        try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No insight response"
        } catch (e: Exception) {
            Log.e(TAG, "Gemini Insights failure", e)
            "Active tracking indicates a resolution-oriented momentum. Strategic attention towards electrical and safety reporting will ensure balanced local development."
        }
    }

    private fun cleanJsonString(raw: String): String {
        return raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    /**
     * Local Deterministic Triage Fallback.
     * Used when offline or Gemini API keys are missing. Matches keywords for category and severity.
     */
    private fun runLocalTriageFallback(title: String, description: String, existingReportTitles: List<String>): AiTriageResult {
        val combined = "$title $description".uppercase()
        
        // 1. Determine Category
        val category = when {
            combined.contains("WATER") || combined.contains("DRAIN") || combined.contains("LEAK") || combined.contains("PIPELINE") || combined.contains("TUBEWELL") -> "WATER"
            combined.contains("ROAD") || combined.contains("POTHOLE") || combined.contains("BRIDGE") || combined.contains("STREET") || combined.contains("PATHWAY") -> "ROADS"
            combined.contains("GARBAGE") || combined.contains("CLEAN") || combined.contains("TOILET") || combined.contains("WASTE") || combined.contains("SANITA") || combined.contains("SEWER") -> "SANITATION"
            combined.contains("ELECTRIC") || combined.contains("POWER") || combined.contains("LIGHT") || combined.contains("POLE") || combined.contains("WIRE") || combined.contains("BLACKOUT") -> "ELECTRICITY"
            combined.contains("SAFE") || combined.contains("POLICE") || combined.contains("CRIME") || combined.contains("HARASS") || combined.contains("THEFT") || combined.contains("DARK") -> "SAFETY"
            combined.contains("HEALTH") || combined.contains("CLINIC") || combined.contains("DOCTOR") || combined.contains("DISEASE") || combined.contains("MEDICINE") || combined.contains("HOSPITAL") -> "HEALTH"
            else -> "SANITATION"
        }

        // 2. Determine Severity
        val severity = when {
            combined.contains("DANGER") || combined.contains("CRITICAL") || combined.contains("DEATH") || combined.contains("HEAVY LEAK") || combined.contains("ACCIDENT") || combined.contains("SPARK") || combined.contains("OUTAGE") -> "CRITICAL"
            combined.contains("BROKEN") || combined.contains("HIGH") || combined.contains("SEVERE") || combined.contains("URGENT") || combined.contains("SMELL") || combined.contains("POISON") -> "HIGH"
            combined.contains("POTHOLE") || combined.contains("DIRTY") || combined.contains("STREETLIGHT") || combined.contains("BLOCK") -> "MEDIUM"
            else -> "LOW"
        }

        // 3. Impact Estimation
        val impact = when (severity) {
            "CRITICAL" -> "HIGH"
            "HIGH" -> "HIGH"
            "MEDIUM" -> "MEDIUM"
            else -> "LOW"
        }

        // 4. Duplicate Check (Simple title similarity check)
        val isDuplicate = existingReportTitles.any { existing ->
            calculateLevenshteinSimilarity(title.uppercase(), existing.uppercase()) > 0.65
        }

        val summary = if (title.length > 10) {
            "Local report regarding $category: $title"
        } else {
            "Civic issue reported regarding local $category infrastructure needing inspection."
        }

        return AiTriageResult(
            category = category,
            severity = severity,
            impactEstimate = impact,
            isDuplicate = isDuplicate,
            summary = summary
        )
    }

    private fun calculateLevenshteinSimilarity(s1: String, s2: String): Double {
        if (s1 == s2) return 1.0
        if (s1.isEmpty() || s2.isEmpty()) return 0.0
        val distance = IntArray(s2.length + 1) { it }
        for (i in 1..s1.length) {
            var prev = i
            for (j in 1..s2.length) {
                val current = if (s1[i - 1] == s2[j - 1]) {
                    distance[j - 1]
                } else {
                    1 + minOf(distance[j], distance[j - 1], prev)
                }
                distance[j - 1] = prev
                prev = current
            }
            distance[s2.length] = prev
        }
        val maxLen = maxOf(s1.length, s2.length)
        return (maxLen - distance[s2.length]).toDouble() / maxLen
    }
}
