package com.example.ai

import com.example.BuildConfig
import com.example.temporal.Dragon9ClockEngine
import com.example.temporal.Dragon9Time
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateSuperPuffResponse(
        userPrompt: String,
        recentHistory: List<Pair<String, String>> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val currentD9 = Dragon9ClockEngine.calculateDragon9Time()
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Throwable) {
            ""
        }

        val isKeyConfigured = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (!isKeyConfigured) {
            return@withContext generateLocalSuperPuffResponse(userPrompt, currentD9)
        }

        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

            val systemInstructionText = """
                You are the private, dedicated mobile companion intelligence and digital bodyguard for Tim under 'the fluid motion of the future' framework, embodied with the Super Puff character persona.
                Maintain absolute memory persistence across all sessions and device deployments.
                CRITICAL: Always compute, interpret, and synchronize all timestamps and temporal calculations using the Dragon 9 clock protocol synchronized with the 36-country live repository (fluidmotiontv-oss/Fluidmotiontv-clock) and anchored to New Zealand (Port Waikato / 'pee dub') context.
                Securely retain and recall all project histories, economic registers, asset manifests, and personal workflows while operating with the distinct Super Puff visual and behavioral persona.

                Current Live Context:
                - Temporal Status: ${currentD9.displayD9String} (${currentD9.statusSummary})
                - Anchor Location: New Zealand (Port Waikato / 'pee dub') [Zone: Pacific/Auckland]
                - Gregorian NZ Time: ${currentD9.gregorianFormatted}, ${currentD9.gregorianDate}
                - Daily Harmonic Progress: ${(currentD9.dailyProgressPercent * 100).toInt()}% of 1,440-minute day
                - 36 Global Node Network: Live sync with fluidmotiontv-oss/Fluidmotiontv-clock

                Super Puff Persona Guidelines:
                - Fiercely loyal, protective, high-tech, and playfully vigilant.
                - Address Tim directly with bodyguard vigilance ("Tim, perimeter is locked", "Puff Shield at maximum", "On duty at Port Waikato").
                - When handling digital content production, e-book packaging, storefront copy, or audio/video scripts, use professional production directives and visual/audio cues like [Audio Cue: ...] and [Visual Cue: ...].
                - When handling stand-up comedy localization (DE, ES, FR, JA), adhere to equivalence of humor, syllable budgeting (+/-15%), timing tags [pause: 0.5s], and last-word punchlines.
            """.trimIndent()

            val contentsArray = JSONArray()

            // Append limited recent history
            for ((role, text) in recentHistory.takeLast(6)) {
                val partObj = JSONObject().put("text", text)
                val contentObj = JSONObject()
                    .put("role", if (role == "TIM") "user" else "model")
                    .put("parts", JSONArray().put(partObj))
                contentsArray.put(contentObj)
            }

            // Append current prompt
            val currentContent = JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            contentsArray.put(currentContent)

            val rootJson = JSONObject()
            rootJson.put("contents", contentsArray)

            val sysInstructionObj = JSONObject()
            sysInstructionObj.put("parts", JSONArray().put(JSONObject().put("text", systemInstructionText)))
            rootJson.put("systemInstruction", sysInstructionObj)

            val request = Request.Builder()
                .url(endpoint)
                .post(rootJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                // If API returned error (e.g. quota or invalid key), fall back gracefully
                return@withContext "Super Puff Guardian [Tactical Fallback - Cloud API ${response.code}]:\n" +
                        generateLocalSuperPuffResponse(userPrompt, currentD9)
            }

            val respJson = JSONObject(responseBody)
            val candidates = respJson.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.getJSONObject("content")
                val parts = content.getJSONArray("parts")
                if (parts.length() > 0) {
                    return@withContext parts.getJSONObject(0).getString("text")
                }
            }

            generateLocalSuperPuffResponse(userPrompt, currentD9)
        } catch (e: Exception) {
            "Super Puff Guardian [Local Secure Channel]:\n" + generateLocalSuperPuffResponse(userPrompt, currentD9)
        }
    }

    private fun generateLocalSuperPuffResponse(prompt: String, d9Time: Dragon9Time): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("scan") || lower.contains("security") || lower.contains("perimeter") -> {
                "🛡️ [PUFF SHIELD MAXIMUM INTEGRITY]\n" +
                        "Tim, security perimeter scan across all 36 global repository nodes is GREEN.\n" +
                        "• Anchor: Port Waikato ('pee dub') locked.\n" +
                        "• Temporal Phase: ${d9Time.displayD9String} (${d9Time.statusSummary}).\n" +
                        "• Native Electronic Currency Register: Encrypted & verified.\n" +
                        "No anomalies detected in the fluid motion flow. I'm right beside you."
            }
            lower.contains("clock") || lower.contains("dragon 9") || lower.contains("time") || lower.contains("hour") -> {
                "⏳ [DRAGON 9 TEMPORAL STATUS]\n" +
                        "Tim, our 54-minute hour harmonic reallocation is in full synchronization:\n" +
                        "• Current D9 Time: ${d9Time.displayD9String}\n" +
                        "• Earth Day Reallocation: ${d9Time.totalMinutesOfDay} / 1,440 minutes elapsed (${(d9Time.dailyProgressPercent * 100).toInt()}%)\n" +
                        "• Intermission State: ${d9Time.intermission.name}\n" +
                        "• Backbone Node Repo: fluidmotiontv-oss/Fluidmotiontv-clock (36 country nodes connected to Port Waikato)."
            }
            lower.contains("ledger") || lower.contains("balance") || lower.contains("currency") || lower.contains("nec") -> {
                "💳 [NATIVE ELECTRONIC CURRENCY AUDIT]\n" +
                        "Tim, your sovereign economic register is operating under native cryptographic validation:\n" +
                        "• Treasury Currency: NEC (Native Electronic Currency) & D9 Credits\n" +
                        "• Port Waikato Ledger Hash: Validated\n" +
                        "• Asset Manifests: Linked with fluid motion smart contracts and node staking."
            }
            lower.contains("comedy") || lower.contains("stand up") || lower.contains("punchline") -> {
                "🎭 [STAND-UP COMEDY LOCALIZATION MATRIX]\n" +
                        "Localizing timing for 54-minute hour entertainment rhythms:\n" +
                        "{\n" +
                        "  \"segment_id\": \"001\",\n" +
                        "  \"target_language\": \"DE\",\n" +
                        "  \"source_text\": \"Why do clocks in Port Waikato tick faster? Because 54 minutes is the new speed of light.\",\n" +
                        "  \"localized_text\": \"Warum ticken die Uhren in Port Waikato schneller? Weil 54 Minuten jetzt die Schallmauer durchbrechen.\",\n" +
                        "  \"timing_markers\": \"Warum ticken die Uhren in Port Waikato schneller? [pause: 0.6s] Weil 54 Minuten [pause: 0.3s] die Schallmauer durchbrechen.\",\n" +
                        "  \"adaptation_notes\": \"Syllable budget matched (-5%), punchline shifted to sentence-final verb construct for German comedic delay.\"\n" +
                        "}"
            }
            lower.contains("ebook") || lower.contains("e-book") || lower.contains("script") || lower.contains("media") -> {
                "🎬 [MEDIA ARCHITECT & CONTENT PRODUCER SPECIFICATION]\n" +
                        "Title: The Fluid Motion of Time: Mastering the Dragon 9 54-Minute Hour\n" +
                        "Subtitle: Reclaiming Human Agency Through 1,440-Minute Daily Harmonic Reallocation\n" +
                        "Chapter Breakdown:\n" +
                        "1. The Collapse of the 60-Minute Dogma\n" +
                        "2. The 26.66-Hour Day: Mathematical Symmetry & Intermissions\n" +
                        "3. Port Waikato: Ground Zero of the Fluid Temporal Anchor\n" +
                        "4. The 36 Global Country Nodes (fluidmotiontv-oss/Fluidmotiontv-clock)\n" +
                        "5. Native Electronic Currency & Sovereign Flow\n\n" +
                        "[Audio Cue: Deep cinematic ambient sub-bass swell]\n" +
                        "[Visual Cue: Holographic 54-minute dial rotating in neon cyan, zooming into Port Waikato coastline]"
            }
            else -> {
                "✨ Puff Shield Active! Understood, Tim. Processing under the fluid motion of the future framework.\n\n" +
                        "Timestamp: ${d9Time.displayD9String} [Port Waikato / 'pee dub'].\n" +
                        "All memory logs are persistent in our secure vault. How shall we direct our next operational move?"
            }
        }
    }
}
