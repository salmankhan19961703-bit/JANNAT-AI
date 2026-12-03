package com.salman.jannatai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AiGateway {
    private val client = OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build()

    suspend fun reply(message: String, provider: String, backendUrl: String, backendToken: String, memory: String): String = withContext(Dispatchers.IO) {
        if (!backendUrl.startsWith("https://") || backendToken.isBlank()) {
            return@withContext "JANNAT का ऐप तैयार है। असली AI जवाब के लिए Settings में HTTPS Backend URL सेव करें। API keys APK में न रखें।"
        }
        try {
            val payload = JSONObject()
                .put("message", message)
                .put("provider", provider)
                .put("memory", memory.take(3000))
                .put("assistant", "JANNAT AI")
                .put("language", "auto")
            val body = payload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder().url(backendUrl)
                .header("Authorization", "Bearer $backendToken")
                .post(body).build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@withContext "AI सर्वर त्रुटि (${response.code}): ${raw.take(300)}"
                JSONObject(raw).optString("reply").ifBlank { "सर्वर से खाली जवाब मिला।" }
            }
        } catch (e: Exception) {
            "Backend कनेक्शन नहीं हो पाया: ${e.message ?: "network error"}"
        }
    }
}
