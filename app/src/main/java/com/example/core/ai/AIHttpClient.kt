package com.example.core.ai

import kotlinx.coroutines.CancellationException
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URL
import java.net.UnknownHostException

object AIHttpClient {
    private const val CONNECT_TIMEOUT_MS = 18_000
    private const val READ_TIMEOUT_MS = 65_000

    fun isLocalHost(url: String): Boolean {
        val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
        return host == "localhost" ||
            host == "127.0.0.1" ||
            host == "10.0.2.2" ||
            host.startsWith("192.168.") ||
            host.startsWith("10.") ||
            host.endsWith(".local")
    }

    fun validateBaseUrl(provider: AIProviderType, rawUrl: String, allowInsecureHttp: Boolean): AIError? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return AIError(AIErrorCode.NO_PROVIDER_CONFIGURED, "Base URL cannot be empty.")
        }
        val uri = runCatching { URI(trimmed) }.getOrNull()
            ?: return AIError(AIErrorCode.UNKNOWN, "Invalid endpoint URL format.")
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (scheme == "http") {
            if (!allowInsecureHttp) {
                return AIError(
                    AIErrorCode.INSECURE_ENDPOINT_BLOCKED,
                    if (isLocalHost(trimmed)) {
                        "HTTP endpoint is blocked until you explicitly allow insecure local connections in Settings → AI Providers."
                    } else {
                        "Non-HTTPS endpoints are blocked by default. Switch to https:// or explicitly allow HTTP in Settings → AI Providers."
                    }
                )
            }
        } else if (scheme != "https") {
            return AIError(AIErrorCode.UNKNOWN, "Endpoint URL must start with https:// or http://.")
        }
        if (uri.host.isNullOrBlank()) {
            return AIError(AIErrorCode.UNKNOWN, "Endpoint URL is missing a hostname.")
        }
        return null
    }

    fun openConnection(
        endpoint: String,
        method: String,
        headers: Map<String, String>,
        body: String? = null
    ): HttpURLConnection {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            headers.forEach { (k, v) -> if (k.isNotBlank() && v.isNotBlank()) setRequestProperty(k, v) }
            if (body != null) {
                doOutput = true
                if (getRequestProperty("Content-Type") == null) {
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
            }
        }
        if (body != null) {
            val bytes = body.toByteArray(Charsets.UTF_8)
            conn.setFixedLengthStreamingMode(bytes.size)
            conn.outputStream.use { it.write(bytes) }
        }
        return conn
    }

    fun readBody(conn: HttpURLConnection, isError: Boolean): String {
        val stream = (if (isError) conn.errorStream else conn.inputStream) ?: return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    }

    fun sanitizeMessage(raw: String, apiKey: String): String {
        var msg = raw.trim()
        if (apiKey.isNotBlank() && apiKey.length >= 6) {
            msg = msg.replace(apiKey, "[REDACTED]")
        }
        return msg.take(320)
    }

    fun mapHttpError(status: Int, body: String, apiKey: String): AIError {
        val safeBody = sanitizeMessage(body, apiKey)
        val lower = safeBody.lowercase()
        return when {
            status == 401 -> AIError(
                AIErrorCode.INVALID_API_KEY,
                "Authentication failed (HTTP 401). Check your API key.",
                httpStatus = status
            )
            status == 403 -> AIError(
                AIErrorCode.EXPIRED_OR_UNAUTHORIZED,
                "Access denied (HTTP 403). Your API key may lack permission or be expired.",
                httpStatus = status
            )
            status == 404 -> AIError(
                AIErrorCode.UNSUPPORTED_MODEL,
                "Model or endpoint not found (HTTP 404). Verify the model ID and base URL.",
                httpStatus = status
            )
            status == 429 -> {
                if (lower.contains("quota") || lower.contains("billing") || lower.contains("insufficient_quota")) {
                    AIError(AIErrorCode.QUOTA_EXHAUSTED, "Quota exhausted (HTTP 429). Check your provider billing/quota.", status, retryable = false)
                } else {
                    AIError(AIErrorCode.RATE_LIMITED, "Rate limit reached (HTTP 429). Please wait a moment and retry.", status, retryable = true)
                }
            }
            status == 400 && (lower.contains("context") || lower.contains("token") || lower.contains("too long")) ->
                AIError(AIErrorCode.CONTEXT_TOO_LONG, "Context is too long for this model (HTTP 400).", status)
            status == 400 && (lower.contains("image") || lower.contains("vision") || lower.contains("multimodal")) ->
                AIError(AIErrorCode.VISION_NOT_SUPPORTED, "This model rejected image input (HTTP 400).", status)
            status in 500..599 -> AIError(
                AIErrorCode.SERVER_ERROR,
                "Provider server error (HTTP $status). Please try again.",
                httpStatus = status,
                retryable = true
            )
            else -> AIError(
                AIErrorCode.UNKNOWN,
                "HTTP $status: ${safeBody.ifBlank { "Request rejected by provider." }}",
                httpStatus = status
            )
        }
    }

    fun mapThrowable(t: Throwable, apiKey: String): AIError {
        if (t is CancellationException) return AIError(AIErrorCode.CANCELLED, "Request cancelled.")
        return when (t) {
            is UnknownHostException, is ConnectException -> AIError(
                AIErrorCode.NETWORK_OFFLINE,
                "Cannot reach provider. Check your internet connection or endpoint URL.",
                retryable = true
            )
            is SocketTimeoutException -> AIError(
                AIErrorCode.TIMEOUT,
                "The AI provider took too long to respond.",
                retryable = true
            )
            else -> AIError(
                AIErrorCode.UNKNOWN,
                sanitizeMessage(t.message ?: t.javaClass.simpleName, apiKey),
                retryable = false
            )
        }
    }
}
