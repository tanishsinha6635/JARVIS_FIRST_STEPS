package com.jarvis.firststeps.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Calls the user's HTTPS JARVIS backend. API credentials never enter the Android app. */
object RemoteAssistantClient {
    suspend fun ask(baseUrl: String, message: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = baseUrl.trim().trimEnd('/')
            require(clean.startsWith("https://")) { "Use an HTTPS backend URL." }
            require(message.length <= 6000) { "Message is too long." }
            val connection = (URL("$clean/chat").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12000
                readTimeout = 45000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }
            try {
                val body = JSONObject().put("message", message).toString().toByteArray(Charsets.UTF_8)
                connection.outputStream.use { it.write(body) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    val error = runCatching { JSONObject(responseText).optString("error") }.getOrNull()
                    error("Backend returned HTTP $code${if (error.isNullOrBlank()) "" else ": $error"}")
                }
                val json = JSONObject(responseText)
                json.optString("reply").takeIf { it.isNotBlank() } ?: error("Backend returned an empty reply.")
            } finally {
                connection.disconnect()
            }
        }
    }
}
