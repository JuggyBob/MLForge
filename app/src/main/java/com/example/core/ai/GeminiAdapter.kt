package com.example.core.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Native Google Gemini API adapter:
 * - POST {baseUrl}/v1beta/models/{model}:generateContent
 * - POST {baseUrl}/v1beta/models/{model}:streamGenerateContent?alt=sse
 * - GET  {baseUrl}/v1beta/models
 */
object GeminiAdapter {
    fun buildRequestUrl(baseUrl: String, modelId: String, stream: Boolean): String {
        val cleanBase = baseUrl.trimEnd('/')
        val cleanModel = modelId.removePrefix("models/").trim()
        return if (stream) {
            "$cleanBase/v1beta/models/$cleanModel:streamGenerateContent?alt=sse"
        } else {
            "$cleanBase/v1beta/models/$cleanModel:generateContent"
        }
    }

    fun buildRequestBodyJson(req: AIRequest): JSONObject {
        val contents = JSONArray()
        req.messages.forEach { turn ->
            val role = if (turn.role == ChatRole.ASSISTANT) "model" else "user"
            val parts = JSONArray()
            if (turn.text.isNotBlank()) {
                parts.put(JSONObject().put("text", turn.text))
            }
            turn.images.forEach { img ->
                parts.put(
                    JSONObject().put(
                        "inline_data",
                        JSONObject()
                            .put("mime_type", img.mimeType)
                            .put("data", img.base64Jpeg)
                    )
                )
            }
            if (parts.length() > 0) {
                contents.put(
                    JSONObject()
                        .put("role", role)
                        .put("parts", parts)
                )
            }
        }
        val m = req.modelId.lowercase()
        val isThinkingFamily = m.contains("gemini-3") || m.contains("gemini-4")
        val genCfg = JSONObject()
            .put("maxOutputTokens", req.maxTokens)
        // Google recommends leaving temperature at default (1.0) on Gemini 3.x/4.x thinking models
        if (!isThinkingFamily) {
            genCfg.put("temperature", req.temperature.toDouble())
        }
        if (req.jsonMode) {
            genCfg.put("responseMimeType", "application/json")
        }
        return JSONObject().apply {
            if (req.systemPrompt.isNotBlank()) {
                put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", req.systemPrompt))
                    )
                )
            }
            put("contents", contents)
            put("generationConfig", genCfg)
        }
    }

    fun extractTextFromResponse(json: JSONObject): String {
        val candidates = json.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.optJSONObject(i) ?: continue
            // Skip internal reasoning/thought summaries so they never leak into visible output
            if (part.optBoolean("thought", false)) continue
            val t = part.optString("text", "")
            sb.append(t)
        }
        return sb.toString()
    }

    fun parseSseLine(line: String): String? {
        if (!line.startsWith("data:")) return null
        val payload = line.removePrefix("data:").trim()
        if (payload.isEmpty() || payload == "[DONE]") return null
        return runCatching { extractTextFromResponse(JSONObject(payload)) }
            .getOrNull()
            ?.takeIf { it.isNotEmpty() }
    }

    suspend fun generate(req: AIRequest): Result<AIResult> = withContext(Dispatchers.IO) {
        try {
            val url = buildRequestUrl(req.baseUrl, req.modelId, stream = false)
            val body = buildRequestBodyJson(req).toString()
            val conn = AIHttpClient.openConnection(
                endpoint = url,
                method = "POST",
                headers = mapOf("x-goog-api-key" to req.apiKey),
                body = body
            )
            try {
                val status = conn.responseCode
                val respText = AIHttpClient.readBody(conn, status >= 400)
                if (status >= 400) {
                    return@withContext Result.failure(AIProviderException(AIHttpClient.mapHttpError(status, respText, req.apiKey)))
                }
                val parsed = JSONObject(respText)
                val out = extractTextFromResponse(parsed)
                if (out.isBlank()) {
                    return@withContext Result.failure(AIProviderException(AIError(AIErrorCode.MALFORMED_OUTPUT, "Gemini returned an empty response.")))
                }
                Result.success(AIResult(out, req.modelId, AIProviderType.GEMINI))
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            if (t is AIProviderException) Result.failure(t)
            else Result.failure(AIProviderException(AIHttpClient.mapThrowable(t, req.apiKey)))
        }
    }

    fun stream(req: AIRequest): Flow<AIStreamEvent> = flow {
        val url = buildRequestUrl(req.baseUrl, req.modelId, stream = true)
        val body = buildRequestBodyJson(req).toString()
        val conn = try {
            AIHttpClient.openConnection(
                endpoint = url,
                method = "POST",
                headers = mapOf(
                    "x-goog-api-key" to req.apiKey,
                    "Accept" to "text/event-stream"
                ),
                body = body
            )
        } catch (t: Throwable) {
            emit(AIStreamEvent.Failed(AIHttpClient.mapThrowable(t, req.apiKey)))
            return@flow
        }
        try {
            val status = conn.responseCode
            if (status >= 400) {
                val errBody = AIHttpClient.readBody(conn, isError = true)
                emit(AIStreamEvent.Failed(AIHttpClient.mapHttpError(status, errBody, req.apiKey)))
                return@flow
            }
            val full = StringBuilder()
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val line = reader.readLine() ?: break
                    val delta = parseSseLine(line)
                    if (delta != null) {
                        full.append(delta)
                        emit(AIStreamEvent.Delta(delta))
                    }
                }
            }
            emit(AIStreamEvent.Done(full.toString(), req.modelId))
        } catch (t: Throwable) {
            emit(AIStreamEvent.Failed(AIHttpClient.mapThrowable(t, req.apiKey)))
        } finally {
            conn.disconnect()
        }
    }.flowOn(Dispatchers.IO)

    suspend fun listModels(baseUrl: String, apiKey: String): Result<List<AIModelInfo>> = withContext(Dispatchers.IO) {
        try {
            val url = "${baseUrl.trimEnd('/')}/v1beta/models"
            val conn = AIHttpClient.openConnection(
                endpoint = url,
                method = "GET",
                headers = mapOf("x-goog-api-key" to apiKey)
            )
            try {
                val status = conn.responseCode
                val body = AIHttpClient.readBody(conn, status >= 400)
                if (status >= 400) {
                    return@withContext Result.failure(AIProviderException(AIHttpClient.mapHttpError(status, body, apiKey)))
                }
                val modelsArr = JSONObject(body).optJSONArray("models") ?: JSONArray()
                val out = mutableListOf<AIModelInfo>()
                for (i in 0 until modelsArr.length()) {
                    val m = modelsArr.optJSONObject(i) ?: continue
                    val methods = m.optJSONArray("supportedGenerationMethods")
                    var supportsGen = false
                    if (methods != null) {
                        for (j in 0 until methods.length()) {
                            if (methods.optString(j) == "generateContent") supportsGen = true
                        }
                    }
                    if (!supportsGen) continue
                    val id = m.optString("name").removePrefix("models/")
                    if (id.isBlank()) continue
                    val label = m.optString("displayName", id)
                    val ctx = m.optInt("inputTokenLimit").takeIf { it > 0 }
                    out.add(
                        ModelCapabilityRegistry.enrichModel(
                            AIProviderType.GEMINI,
                            AIModelInfo(
                                id = id,
                                displayName = label,
                                provider = AIProviderType.GEMINI,
                                capabilities = ModelCapabilityRegistry.inferCapabilities(AIProviderType.GEMINI, id)
                                    .copy(contextWindowTokens = ctx)
                            )
                        )
                    )
                }
                Result.success(ModelCapabilityRegistry.mergeWithCatalog(AIProviderType.GEMINI, out))
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            if (t is AIProviderException) Result.failure(t)
            else Result.failure(AIProviderException(AIHttpClient.mapThrowable(t, apiKey)))
        }
    }
}

class AIProviderException(val error: AIError) : Exception(error.message)
