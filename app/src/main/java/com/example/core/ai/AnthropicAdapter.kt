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
 * Native Anthropic Claude Messages API adapter:
 * - POST {baseUrl}/v1/messages
 * - Headers: x-api-key, anthropic-version: 2023-06-01
 * - Top-level `system` string + base64 image blocks + SSE `content_block_delta`
 */
object AnthropicAdapter {
    const val ANTHROPIC_VERSION = "2023-06-01"

    fun buildRequestUrl(baseUrl: String): String =
        "${baseUrl.trimEnd('/')}/v1/messages"

    fun buildModelsUrl(baseUrl: String): String =
        "${baseUrl.trimEnd('/')}/v1/models?limit=100"

    fun omitsTemperature(modelId: String): Boolean {
        val m = modelId.trim().lowercase()
        return m.contains("claude-sonnet-5") ||
            m.contains("claude-opus-5") ||
            m.contains("claude-haiku-5") ||
            m.contains("claude-fable") ||
            m.contains("claude-4-7") ||
            m.contains("claude-opus-4-7") ||
            m.contains("claude-sonnet-4-7") ||
            m.contains("claude-haiku-4-7")
    }

    fun buildRequestBodyJson(req: AIRequest, stream: Boolean): JSONObject {
        val messages = JSONArray()
        req.messages.forEach { turn ->
            val role = if (turn.role == ChatRole.ASSISTANT) "assistant" else "user"
            val content = JSONArray()
            turn.images.forEach { img ->
                content.put(
                    JSONObject()
                        .put("type", "image")
                        .put(
                            "source",
                            JSONObject()
                                .put("type", "base64")
                                .put("media_type", img.mimeType)
                                .put("data", img.base64Jpeg)
                        )
                )
            }
            if (turn.text.isNotBlank()) {
                content.put(JSONObject().put("type", "text").put("text", turn.text))
            }
            if (content.length() > 0) {
                messages.put(JSONObject().put("role", role).put("content", content))
            }
        }
        return JSONObject().apply {
            put("model", req.modelId)
            put("max_tokens", req.maxTokens)
            if (!omitsTemperature(req.modelId)) {
                put("temperature", req.temperature.toDouble())
            }
            if (stream) put("stream", true)
            if (req.systemPrompt.isNotBlank()) put("system", req.systemPrompt)
            put("messages", messages)
        }
    }

    fun extractTextFromResponse(json: JSONObject): String {
        val content = json.optJSONArray("content") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until content.length()) {
            val block = content.optJSONObject(i) ?: continue
            if (block.optString("type") == "text") {
                sb.append(block.optString("text", ""))
            }
        }
        return sb.toString()
    }

    fun parseSseLine(line: String): String? {
        if (!line.startsWith("data:")) return null
        val payload = line.removePrefix("data:").trim()
        if (payload.isEmpty() || payload == "[DONE]") return null
        return runCatching {
            val o = JSONObject(payload)
            if (o.optString("type") == "content_block_delta") {
                o.optJSONObject("delta")?.optString("text")?.takeIf { it.isNotEmpty() }
            } else null
        }.getOrNull()
    }

    suspend fun generate(req: AIRequest): Result<AIResult> = withContext(Dispatchers.IO) {
        try {
            val url = buildRequestUrl(req.baseUrl)
            val body = buildRequestBodyJson(req, stream = false).toString()
            val conn = AIHttpClient.openConnection(
                endpoint = url,
                method = "POST",
                headers = mapOf(
                    "x-api-key" to req.apiKey,
                    "anthropic-version" to ANTHROPIC_VERSION
                ),
                body = body
            )
            try {
                val status = conn.responseCode
                val respText = AIHttpClient.readBody(conn, status >= 400)
                if (status >= 400) {
                    return@withContext Result.failure(AIProviderException(AIHttpClient.mapHttpError(status, respText, req.apiKey)))
                }
                val text = extractTextFromResponse(JSONObject(respText))
                if (text.isBlank()) {
                    return@withContext Result.failure(AIProviderException(AIError(AIErrorCode.MALFORMED_OUTPUT, "Anthropic returned an empty response.")))
                }
                Result.success(AIResult(text, req.modelId, AIProviderType.ANTHROPIC))
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            if (t is AIProviderException) Result.failure(t)
            else Result.failure(AIProviderException(AIHttpClient.mapThrowable(t, req.apiKey)))
        }
    }

    fun stream(req: AIRequest): Flow<AIStreamEvent> = flow {
        val url = buildRequestUrl(req.baseUrl)
        val body = buildRequestBodyJson(req, stream = true).toString()
        val conn = try {
            AIHttpClient.openConnection(
                endpoint = url,
                method = "POST",
                headers = mapOf(
                    "x-api-key" to req.apiKey,
                    "anthropic-version" to ANTHROPIC_VERSION,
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
            val url = buildModelsUrl(baseUrl)
            val conn = AIHttpClient.openConnection(
                endpoint = url,
                method = "GET",
                headers = mapOf(
                    "x-api-key" to apiKey,
                    "anthropic-version" to ANTHROPIC_VERSION
                )
            )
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
                    val name = m.optString("display_name", id).ifBlank { id }
                    out.add(
                        ModelCapabilityRegistry.enrichModel(
                            AIProviderType.ANTHROPIC,
                            AIModelInfo(
                                id = id,
                                displayName = name,
                                provider = AIProviderType.ANTHROPIC,
                                capabilities = ModelCapabilityRegistry.inferCapabilities(AIProviderType.ANTHROPIC, id)
                            )
                        )
                    )
                }
                Result.success(ModelCapabilityRegistry.mergeWithCatalog(AIProviderType.ANTHROPIC, out))
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            if (t is AIProviderException) Result.failure(t)
            else Result.failure(AIProviderException(AIHttpClient.mapThrowable(t, apiKey)))
        }
    }
}
