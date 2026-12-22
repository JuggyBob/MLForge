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
 * Adapter for OpenAI-compatible chat completion APIs:
 * OpenAI, xAI, Groq, Mistral, OpenRouter, and Custom OpenAI-Compatible endpoints.
 */
object OpenAIStyleAdapter {
    fun buildChatUrl(baseUrl: String): String {
        val b = baseUrl.trimEnd('/')
        return if (b.endsWith("/chat/completions")) b else "$b/chat/completions"
    }

    fun buildModelsUrl(baseUrl: String): String {
        val b = baseUrl.trimEnd('/').removeSuffix("/chat/completions")
        return "$b/models"
    }

    fun buildHeaders(req: AIRequest): Map<String, String> = buildMap {
        if (req.apiKey.isNotBlank()) put("Authorization", "Bearer ${req.apiKey}")
        if (req.provider == AIProviderType.OPENROUTER) {
            put("HTTP-Referer", "https://mlforge.local")
            put("X-Title", "ML Forge")
        }
        if (req.extraHeaderName.isNotBlank() && req.extraHeaderValue.isNotBlank()) {
            put(req.extraHeaderName.trim(), req.extraHeaderValue.trim())
        }
    }

    fun buildRequestBodyJson(req: AIRequest, stream: Boolean): JSONObject {
        val messages = JSONArray()
        if (req.systemPrompt.isNotBlank()) {
            messages.put(JSONObject().put("role", "system").put("content", req.systemPrompt))
        }
        req.messages.forEach { turn ->
            val role = when (turn.role) {
                ChatRole.USER -> "user"
                ChatRole.ASSISTANT -> "assistant"
                ChatRole.SYSTEM -> "system"
            }
            if (turn.images.isEmpty()) {
                messages.put(JSONObject().put("role", role).put("content", turn.text))
            } else {
                val parts = JSONArray()
                if (turn.text.isNotBlank()) {
                    parts.put(JSONObject().put("type", "text").put("text", turn.text))
                }
                turn.images.forEach { img ->
                    parts.put(
                        JSONObject()
                            .put("type", "image_url")
                            .put(
                                "image_url",
                                JSONObject().put("url", "data:${img.mimeType};base64,${img.base64Jpeg}")
                            )
                    )
                }
                messages.put(JSONObject().put("role", role).put("content", parts))
            }
        }
        return JSONObject().apply {
            put("model", req.modelId)
            put("messages", messages)
            val m = req.modelId.lowercase()
            val isOpenAIReasoning = req.provider == AIProviderType.OPENAI && (
                m.startsWith("o1") || m.startsWith("o3") || m.startsWith("o4") ||
                    m.startsWith("gpt-6.2") || m.startsWith("gpt-6.3") || m.startsWith("gpt-5")
                )
            if (!isOpenAIReasoning) {
                put("temperature", req.temperature.toDouble())
            }
            if (req.provider == AIProviderType.OPENAI) {
                put("max_completion_tokens", req.maxTokens)
            } else {
                put("max_tokens", req.maxTokens)
            }
            if (stream) put("stream", true)
            if (req.jsonMode && req.provider in setOf(
                    AIProviderType.OPENAI,
                    AIProviderType.GROQ,
                    AIProviderType.MISTRAL,
                    AIProviderType.XAI
                )
            ) {
                put("response_format", JSONObject().put("type", "json_object"))
            }
        }
    }

    fun extractTextFromResponse(json: JSONObject): String {
        val choices = json.optJSONArray("choices") ?: return ""
        if (choices.length() == 0) return ""
        val message = choices.optJSONObject(0)?.optJSONObject("message") ?: return ""
        val content = message.opt("content")
        return when (content) {
            is String -> content
            is JSONArray -> buildString {
                for (i in 0 until content.length()) {
                    append(content.optJSONObject(i)?.optString("text", "") ?: "")
                }
            }
            else -> ""
        }
    }

    fun parseSseLine(line: String): String? {
        if (!line.startsWith("data:")) return null
        val payload = line.removePrefix("data:").trim()
        if (payload.isEmpty() || payload == "[DONE]") return null
        return runCatching {
            val o = JSONObject(payload)
            val choices = o.optJSONArray("choices") ?: return null
            if (choices.length() == 0) return null
            val delta = choices.optJSONObject(0)?.optJSONObject("delta") ?: return null
            delta.optString("content").takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    suspend fun generate(req: AIRequest): Result<AIResult> = withContext(Dispatchers.IO) {
        try {
            val url = buildChatUrl(req.baseUrl)
            val body = buildRequestBodyJson(req, stream = false).toString()
            val conn = AIHttpClient.openConnection(url, "POST", buildHeaders(req), body)
            try {
                val status = conn.responseCode
                val respText = AIHttpClient.readBody(conn, status >= 400)
                if (status >= 400) {
                    return@withContext Result.failure(AIProviderException(AIHttpClient.mapHttpError(status, respText, req.apiKey)))
                }
                val text = extractTextFromResponse(JSONObject(respText))
                if (text.isBlank()) {
                    return@withContext Result.failure(AIProviderException(AIError(AIErrorCode.MALFORMED_OUTPUT, "${req.provider.displayName} returned an empty response.")))
                }
                Result.success(AIResult(text, req.modelId, req.provider))
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            if (t is AIProviderException) Result.failure(t)
            else Result.failure(AIProviderException(AIHttpClient.mapThrowable(t, req.apiKey)))
        }
    }

    fun stream(req: AIRequest): Flow<AIStreamEvent> = flow {
        val url = buildChatUrl(req.baseUrl)
        val body = buildRequestBodyJson(req, stream = true).toString()
        val headers = buildHeaders(req) + ("Accept" to "text/event-stream")
        val conn = try {
            AIHttpClient.openConnection(url, "POST", headers, body)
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

    suspend fun listModels(
        provider: AIProviderType,
        baseUrl: String,
        apiKey: String,
        extraHeaderName: String = "",
        extraHeaderValue: String = ""
    ): Result<List<AIModelInfo>> = withContext(Dispatchers.IO) {
        try {
            val url = buildModelsUrl(baseUrl)
            val headers = buildMap {
                if (apiKey.isNotBlank()) put("Authorization", "Bearer $apiKey")
                if (extraHeaderName.isNotBlank() && extraHeaderValue.isNotBlank()) {
                    put(extraHeaderName.trim(), extraHeaderValue.trim())
                }
            }
            val conn = AIHttpClient.openConnection(url, "GET", headers)
            try {
                val status = conn.responseCode
                val body = AIHttpClient.readBody(conn, status >= 400)
                if (status >= 400) {
                    return@withContext Result.failure(AIProviderException(AIHttpClient.mapHttpError(status, body, apiKey)))
                }
                val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
                val out = mutableListOf<AIModelInfo>()
                for (i in 0 until data.length()) {
                    val m = data.optJSONObject(i) ?: continue
                    val id = m.optString("id").trim()
                    if (id.isBlank()) continue
                    val name = m.optString("name", id).ifBlank { id }
                    val ctx = m.optInt("context_length").takeIf { it > 0 }
                    out.add(
                        ModelCapabilityRegistry.enrichModel(
                            provider,
                            AIModelInfo(
                                id = id,
                                displayName = name,
                                provider = provider,
                                capabilities = ModelCapabilityRegistry.inferCapabilities(provider, id)
                                    .copy(contextWindowTokens = ctx)
                            )
                        )
                    )
                }
                Result.success(ModelCapabilityRegistry.mergeWithCatalog(provider, out))
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            if (t is AIProviderException) Result.failure(t)
            else Result.failure(AIProviderException(AIHttpClient.mapThrowable(t, apiKey)))
        }
    }
}
