package com.example.cpen321application

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException

internal data class HttpPolicy(
    val connectTimeoutMs: Int,
    val readTimeoutMs: Int,
    val successLimitBytes: Int? = null,
    val errorLimitBytes: Int? = null,
)

/** Shared transport only; callers retain their own response and error contracts. */
internal object HttpTransport {
    fun open(baseUrl: String, path: String): HttpURLConnection {
        val uri = try { URI(baseUrl.trimEnd('/') + path) }
        catch (e: URISyntaxException) { throw IllegalArgumentException("The backend address is not configured correctly.", e) }
        require(!uri.host.isNullOrBlank() && uri.userInfo == null &&
            (uri.scheme == "https" || (BuildConfig.DEBUG && uri.scheme == "http"))) {
            "Configure a valid HTTPS backend address."
        }
        return uri.toURL().openConnection() as HttpURLConnection
    }

    fun request(connection: HttpURLConnection, method: String, body: JSONObject?, token: String?, policy: HttpPolicy): HttpResponse {
        try {
            connection.connectTimeout = policy.connectTimeoutMs
            connection.readTimeout = policy.readTimeoutMs
            connection.instanceFollowRedirects = false
            connection.requestMethod = method
            connection.setRequestProperty("Accept", "application/json")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                val payload = body.toString().toByteArray(Charsets.UTF_8)
                connection.setFixedLengthStreamingMode(payload.size)
                connection.outputStream.use { it.write(payload) }
            }
            return connection.readHttpResponse(policy)
        } finally { connection.disconnect() }
    }
}
