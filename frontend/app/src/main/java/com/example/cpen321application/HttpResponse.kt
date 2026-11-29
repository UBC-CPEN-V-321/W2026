package com.example.cpen321application

import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection

private val successfulStatus = 200..299

internal data class HttpResponse(val status: Int, val text: String) {
    val successful: Boolean get() = status in successfulStatus
    fun jsonOrEmpty(): JSONObject = try { JSONObject(text) } catch (_: JSONException) { JSONObject() }
}

internal class ResponseTooLargeException : IOException("The service response is too large.")

internal fun HttpURLConnection.readHttpResponse(policy: HttpPolicy): HttpResponse {
    val status = responseCode
    val text = if (status in successfulStatus) {
        inputStream?.use { it.readBody(policy.successLimitBytes, truncate = false) }
    } else {
        errorStream?.use { it.readBody(policy.errorLimitBytes, truncate = true) }
    }
    return HttpResponse(status, text.orEmpty())
}

private fun InputStream.readBody(limit: Int?, truncate: Boolean): String {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val length = if (truncate && limit != null) minOf(buffer.size, limit - output.size()) else buffer.size
        if (length == 0) break
        val read = read(buffer, 0, length)
        if (read < 0) break
        if (limit != null && read > limit - output.size()) throw ResponseTooLargeException()
        output.write(buffer, 0, read)
    }
    return output.toString("UTF-8")
}
