package com.example.data.remote.gemini

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Executes a multi-turn chat request using the appropriate Gemini model.
     * For complex queries, uses gemini-3.1-pro-preview with thinkingLevel HIGH.
     * For fast queries, uses gemini-3.1-flash-lite-preview.
     * For general tasks, uses gemini-3.5-flash.
     */
    suspend fun sendMultiTurnChat(
        modelName: String,
        conversationHistory: List<ContentDto>,
        systemPrompt: String? = null,
        enableHighThinking: Boolean = false
    ): Pair<String, String?> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return Pair(
                "Gemini API key is not configured. Please add your key in the Secrets panel in AI Studio or .env file to enable live AI responses. (Word OS is running in simulated intelligence mode for this response: I am Word OS Assistant, ready to assist your operating system needs!)",
                null
            )
        }

        val resolvedModel = if (enableHighThinking) {
            "gemini-3.1-pro-preview"
        } else {
            modelName
        }

        val thinkingConfig = if (enableHighThinking || resolvedModel == "gemini-3.1-pro-preview") {
            ThinkingConfigDto(thinkingLevel = "HIGH")
        } else null

        val genConfig = GenerationConfigDto(
            temperature = if (enableHighThinking) 1.0f else 0.7f,
            thinkingConfig = thinkingConfig
        )

        val systemInstructionDto = systemPrompt?.let {
            ContentDto(
                role = "system",
                parts = listOf(PartDto(text = it))
            )
        }

        val request = GenerateContentRequest(
            contents = conversationHistory,
            generationConfig = genConfig,
            systemInstruction = systemInstructionDto
        )

        val response = apiService.generateContent(
            model = resolvedModel,
            apiKey = apiKey,
            request = request
        )

        val candidate = response.candidates?.firstOrNull()
        val parts = candidate?.content?.parts.orEmpty()
        val textResponse = parts.joinToString("\n") { it.text ?: "" }.ifBlank { "No response text received from model." }
        
        val thinkingSummary = if (enableHighThinking) {
            "Reasoning performed via $resolvedModel (ThinkingLevel.HIGH)"
        } else null

        return Pair(textResponse, thinkingSummary)
    }
}
