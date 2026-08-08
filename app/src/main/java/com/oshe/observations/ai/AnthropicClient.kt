package com.oshe.observations.ai

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AnthropicClient {

    private const val ENDPOINT = "https://api.anthropic.com/v1/messages"
    private const val ANTHROPIC_VERSION = "2023-06-01"

    private val client = OkHttpClient.Builder()
        .protocols(listOf(Protocol.HTTP_1_1))
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private const val PROMPT = """You are assisting a workplace safety inspector reviewing a photo taken in the field.
Look at the marked hazard in this photo and suggest a draft classification.

Respond with ONLY a single JSON object (no markdown, no commentary) with these exact keys:
{
  "category": "unsafe_condition" or "unsafe_behaviour",
  "type": "a short specific hazard type, e.g. PPE Non-Compliance, Machine Guarding, Electrical Hazard, Housekeeping / Trip Hazard, Working at Height, Manual Handling, Chemical Exposure, Spill / Leak, Noise Exposure, Ventilation / Air Quality, or another concise type",
  "severity": "low", "medium", or "high",
  "consequence": "a short phrase describing the potential consequence if uncorrected",
  "controlMeasure": "a short recommended corrective action",
  "rationale": "one brief sentence explaining your reasoning"
}

This is a draft suggestion only; a human inspector will review and edit every field before
anything is saved, so it is fine to be direct even if uncertain."""

    private const val SCAN_PROMPT = """You are assisting a workplace safety inspector who has photographed an area during an
occupational safety, health, and environment (OSHE) walkthrough.

Examine the whole photo and identify every distinct hazard you can see. Look for both:
- unsafe conditions (physical/environmental hazards: exposed wiring, blocked walkways,
  trip hazards, missing guards, damaged equipment, spills, poor storage, obstructed exits)
- unsafe behaviours/acts (a person doing something unsafe: missing PPE, unsafe lifting,
  working at height without fall protection, bypassing a guard)

Report at most 6 findings, most serious first. If you genuinely see no hazards, return an
empty findings array.

Respond with ONLY a single JSON object (no markdown, no commentary):
{
  "findings": [
    {
      "x": 0.42,
      "y": 0.63,
      "label": "short 2-4 word name for the hazard",
      "category": "unsafe_condition" or "unsafe_behaviour",
      "type": "a short specific hazard type, e.g. PPE Non-Compliance, Machine Guarding, Electrical Hazard, Housekeeping / Trip Hazard, Working at Height, Manual Handling, Chemical Exposure, Spill / Leak, Noise Exposure, Ventilation / Air Quality",
      "severity": "low", "medium", or "high",
      "consequence": "a short phrase describing what could happen if uncorrected",
      "controlMeasure": "a short recommended corrective action"
    }
  ]
}

"x" and "y" must be the hazard's centre as fractions of the image width and height, where
0,0 is the top-left corner and 1,1 is the bottom-right. Be as accurate as you can — a
marker will be placed at that point for the inspector to check.

These are draft findings only. A human inspector reviews, edits, or deletes every one
before anything is saved, so report what you observe even if you are not fully certain."""

    private const val EVIDENCE_PROMPT = """You are assisting a workplace safety investigator who is photographing the scene after an
incident has already happened. Your job is to help them notice physical things in the
photo that may be worth documenting as evidence.

CRITICAL CONSTRAINT — report only what is physically visible. Do NOT state, imply, or
speculate about:
- what caused the incident
- the sequence of events
- who was at fault or responsible
- what any person was doing
- what injuries occurred

This record may be read by a regulator or in legal proceedings. You describe observable
physical features; the investigator alone interprets them.

Identify up to 8 distinct observable features. Good examples of what to report:
damaged or broken components, displaced or disturbed items, a guard that is not in place,
PPE lying on the ground, tools and their positions, liquid or residue on a surface,
surface or floor condition, a barrier or sign that is present or absent, lighting
conditions, tags or labels on equipment, structural deformation, debris and its
distribution.

Respond with ONLY a single JSON object (no markdown, no commentary):
{
  "findings": [
    {
      "x": 0.42,
      "y": 0.63,
      "label": "short 2-4 word name for the item",
      "category": "one of: Physical item / debris, Damaged equipment, PPE, Machinery / guarding, Electrical / energy isolation, Tool, Position / layout, Environmental condition, Surface / floor condition, Substance / spill / residue, Signage / barrier, Documentation / permit / tag, Structural, Vehicle / mobile plant, Other",
      "observation": "one factual sentence describing only what is visible about this item"
    }
  ]
}

"x" and "y" are the item's centre as fractions of image width and height, 0,0 being the
top-left corner. Be as accurate as you can — a marker is placed there for the
investigator to verify.

If you can see nothing worth documenting, return an empty findings array. Do not invent
detail you cannot see."""

    sealed class AiResult {
        data class Success(val suggestion: AiSuggestion) : AiResult()
        data class Failure(val message: String) : AiResult()
    }

    sealed class ScanResult {
        data class Success(val findings: List<AiScanFinding>) : ScanResult()
        data class Failure(val message: String) : ScanResult()
    }

    sealed class EvidenceResult {
        data class Success(val findings: List<AiEvidenceFinding>) : EvidenceResult()
        data class Failure(val message: String) : EvidenceResult()
    }

    sealed class ChatResult {
        data class Success(val reply: String) : ChatResult()
        data class Failure(val message: String) : ChatResult()
    }

    suspend fun suggest(
        apiKey: String,
        model: String,
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg"
    ): AiResult = withContext(Dispatchers.IO) {
        val body = buildImageRequestBody(model, imageBytes, mimeType, PROMPT, maxTokens = 500)
        val (text, error) = callAnthropic(apiKey, body)
        if (error != null) return@withContext AiResult.Failure(error)
        val suggestion = text?.let { parseSuggestionJson(it) }
            ?: return@withContext AiResult.Failure("Could not parse AI response")
        AiResult.Success(suggestion)
    }

    suspend fun scanPhoto(
        apiKey: String,
        model: String,
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg"
    ): ScanResult = withContext(Dispatchers.IO) {
        val body = buildImageRequestBody(model, imageBytes, mimeType, SCAN_PROMPT, maxTokens = 1500)
        val (text, error) = callAnthropic(apiKey, body)
        if (error != null) return@withContext ScanResult.Failure(error)
        val result = text?.let { parseScanJson(it) }
            ?: return@withContext ScanResult.Failure("Could not parse AI response")
        ScanResult.Success(result.findings)
    }

    suspend fun scanForEvidence(
        apiKey: String,
        model: String,
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg"
    ): EvidenceResult = withContext(Dispatchers.IO) {
        val body = buildImageRequestBody(model, imageBytes, mimeType, EVIDENCE_PROMPT, maxTokens = 1500)
        val (text, error) = callAnthropic(apiKey, body)
        if (error != null) return@withContext EvidenceResult.Failure(error)
        val result = text?.let { parseEvidenceJson(it) }
            ?: return@withContext EvidenceResult.Failure("Could not parse AI response")
        EvidenceResult.Success(result.findings)
    }

    /**
     * General-purpose multi-turn text chat with the Anthropic Messages API, backing the
     * in-app assistant chatbox. [history] alternates user/assistant turns, oldest first;
     * [systemPrompt] is sent as the top-level `system` field.
     */
    suspend fun chat(
        apiKey: String,
        model: String,
        history: List<ChatTurn>,
        systemPrompt: String = DEFAULT_CHAT_SYSTEM_PROMPT
    ): ChatResult = withContext(Dispatchers.IO) {
        val messages = JSONArray()
        for (turn in history) {
            messages.put(
                JSONObject()
                    .put("role", if (turn.isUser) "user" else "assistant")
                    .put("content", turn.text)
            )
        }
        val requestJson = JSONObject()
            .put("model", model)
            .put("max_tokens", 1024)
            .put("system", systemPrompt)
            .put("messages", messages)

        val (text, error) = callAnthropic(apiKey, requestJson)
        if (error != null) return@withContext ChatResult.Failure(error)
        if (text.isNullOrBlank()) return@withContext ChatResult.Failure("Empty response from AI")
        ChatResult.Success(text)
    }

    private fun callAnthropic(apiKey: String, body: JSONObject): Pair<String?, String?> {
        val request = Request.Builder()
            .url(ENDPOINT)
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", ANTHROPIC_VERSION)
            .addHeader("content-type", "application/json")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    null to extractErrorMessage(bodyStr, response.code)
                } else {
                    extractResponseText(bodyStr) to null
                }
            }
        } catch (e: Exception) {
            null to (e.message ?: "Network error")
        }
    }

    private fun buildImageRequestBody(
        model: String,
        imageBytes: ByteArray,
        mimeType: String,
        prompt: String,
        maxTokens: Int
    ): JSONObject {
        val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
        val imageContent = JSONObject()
            .put("type", "image")
            .put(
                "source",
                JSONObject()
                    .put("type", "base64")
                    .put("media_type", mimeType)
                    .put("data", base64Image)
            )
        val textContent = JSONObject().put("type", "text").put("text", prompt)
        val userMessage = JSONObject()
            .put("role", "user")
            .put("content", JSONArray().put(imageContent).put(textContent))
        return JSONObject()
            .put("model", model)
            .put("max_tokens", maxTokens)
            .put("messages", JSONArray().put(userMessage))
    }

    private fun extractResponseText(bodyStr: String): String? {
        return try {
            val root = JSONObject(bodyStr)
            val content = root.optJSONArray("content") ?: return null
            val builder = StringBuilder()
            for (i in 0 until content.length()) {
                val block = content.optJSONObject(i)
                if (block != null && block.optString("type") == "text") {
                    builder.append(block.optString("text"))
                }
            }
            builder.toString().ifBlank { null }
        } catch (e: Exception) {
            null
        }
    }

    private fun extractErrorMessage(bodyStr: String, code: Int): String {
        return try {
            val root = JSONObject(bodyStr)
            val message = root.optJSONObject("error")?.optString("message")
            if (!message.isNullOrBlank()) "API error ($code): $message" else "API error: HTTP $code"
        } catch (e: Exception) {
            "API error: HTTP $code"
        }
    }

    private fun parseSuggestionJson(text: String): AiSuggestion? {
        val snippet = extractJsonObject(text) ?: return null
        return try {
            json.decodeFromString(AiSuggestion.serializer(), snippet)
        } catch (e: Exception) {
            null
        }
    }

    private fun parseScanJson(text: String): AiScanResult? {
        val snippet = extractJsonObject(text) ?: return null
        return try {
            json.decodeFromString(AiScanResult.serializer(), snippet)
        } catch (e: Exception) {
            null
        }
    }

    private fun parseEvidenceJson(text: String): AiEvidenceResult? {
        val snippet = extractJsonObject(text) ?: return null
        return try {
            json.decodeFromString(AiEvidenceResult.serializer(), snippet)
        } catch (e: Exception) {
            null
        }
    }

    private fun extractJsonObject(text: String): String? {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start == -1 || end == -1 || end < start) return null
        return text.substring(start, end + 1)
    }

    private const val DEFAULT_CHAT_SYSTEM_PROMPT = """You are the in-app assistant for OSHE Observations, a workplace safety, health, and
environment (OSHE) field app used by safety inspectors and incident investigators.

You can help the inspector with things like: explaining hazard types and severity ratings,
drafting consequence/control-measure wording, summarizing an observation or investigation
in plain language, explaining risk-matrix scoring, or answering general OSHE/workplace
safety questions. Keep answers concise and practical for someone using a phone in the
field. You do not have direct access to the app's stored records unless the inspector
pastes details into the chat."""
}

data class ChatTurn(val text: String, val isUser: Boolean)
