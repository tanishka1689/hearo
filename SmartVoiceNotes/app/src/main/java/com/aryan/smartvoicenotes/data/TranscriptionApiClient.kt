package com.aryan.smartvoicenotes.data

import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject

object TranscriptionApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .build()

    suspend fun transcribeAudio(baseUrl: String, audioFile: File): String = withContext(Dispatchers.IO) {
        if (!audioFile.exists() || audioFile.length() == 0L) {
            throw IOException("Recorded audio file is empty.")
        }

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                name = "file",
                filename = audioFile.name,
                body = audioFile.asRequestBody("audio/mp4".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("${baseUrl.trim().trimEnd('/')}/transcribe")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            val payload = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                val errorMessage = parseError(payload)
                throw IOException("Transcription request failed (${response.code}): $errorMessage")
            }

            val json = try {
                JSONObject(payload)
            } catch (exception: Exception) {
                throw IOException("Invalid JSON response from backend.", exception)
            }

            return@withContext json.optString("text", "")
        }
    }

    private fun parseError(payload: String): String {
        if (payload.isBlank()) {
            return "No error details returned."
        }

        return try {
            val json = JSONObject(payload)
            json.optString("detail").ifBlank { payload }
        } catch (_: Exception) {
            payload
        }
    }
}
