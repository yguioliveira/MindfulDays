package dev.mindfuldays.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class ReflectionClient(private val endpoint: String) : ReflectionSource {
    override suspend fun fetch(id: Int, language: String): String = withContext(Dispatchers.IO) {
        val http = URL(endpoint).openConnection() as HttpURLConnection
        try {
            http.requestMethod = "POST"
            http.instanceFollowRedirects = false
            http.connectTimeout = 30_000
            http.readTimeout = 65_000
            http.doOutput = true
            http.setRequestProperty("Content-Type", "application/json")
            val body = JSONObject().put("id", id).put("language", language).toString()
            http.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (http.responseCode != 200) throw IOException("Reflection unavailable")
            val result = http.inputStream.bufferedReader().use { JSONObject(it.readText()).optString("text").trim() }
            if (result.isEmpty()) throw IOException("Empty reflection")
            result
        } catch (invalid: org.json.JSONException) { throw IOException("Invalid reflection", invalid) }
        finally { http.disconnect() }
    }
}
