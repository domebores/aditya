package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    // Gemini API Request Models
    data class RequestPart(val text: String)
    data class RequestContent(val parts: List<RequestPart>)
    data class RequestBodyModel(val contents: List<RequestContent>)

    // Gemini API Response Models
    data class ResponsePart(val text: String?)
    data class ResponseContent(val parts: List<ResponsePart>?)
    data class Candidate(val content: ResponseContent?)
    data class ResponseBodyModel(val candidates: List<Candidate>?)

    suspend fun generateStudyBuddyResponse(prompt: String, contextText: String = ""): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isEmpty()) {
            return@withContext "Hi! I am your AI Study Buddy. To enable my brain, please configure a valid GEMINI_API_KEY in the Secrets panel of AI Studio. \n\nBut for now, I can tell you that as an engineering student, consistency, regular problem-solving (like DSA or Circuit problems), and maintaining over 75% attendance are key to your success!"
        }

        val fullPrompt = if (contextText.isNotEmpty()) {
            "$contextText\n\nStudent asks: $prompt\n\nProvide a supportive, concise, and academically expert answer tailored to engineering branch students. Do not write too long, keep it highly conversational and structure with brief bullets if needed."
        } else {
            prompt
        }

        val requestBodyData = RequestBodyModel(
            contents = listOf(
                RequestContent(
                    parts = listOf(RequestPart(text = fullPrompt))
                )
            )
        )

        val jsonAdapter = moshi.adapter(RequestBodyModel::class.java)
        val requestJson = jsonAdapter.toJson(requestBodyData)

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = requestJson.toRequestBody(mediaType)

        val url = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                val bodyString = response.body?.string()
                if (!response.isSuccessful || bodyString == null) {
                    Log.e(TAG, "Request failed: ${response.code} - ${response.message}")
                    return@withContext "Sorry, I had trouble contacting my knowledge center. Please verify your internet connection or Gemini API key. (HTTP ${response.code})"
                }

                val responseAdapter = moshi.adapter(ResponseBodyModel::class.java)
                val responseData = responseAdapter.fromJson(bodyString)

                val answer = responseData?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (answer != null) {
                    answer
                } else {
                    Log.e(TAG, "Malformed response JSON: $bodyString")
                    "I received your question, but I couldn't process the answer payload. Please try again!"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "API call threw exception", e)
            "Error reaching AI Study Buddy: ${e.localizedMessage}. Please ensure you are connected to the Internet."
        }
    }
}
