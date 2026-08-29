package com.example.data.remote.gemini

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<ContentDto>,
    val generationConfig: GenerationConfigDto? = null,
    val systemInstruction: ContentDto? = null
)

@JsonClass(generateAdapter = true)
data class ContentDto(
    val role: String? = null, // "user", "model", "system"
    val parts: List<PartDto>
)

@JsonClass(generateAdapter = true)
data class PartDto(
    val text: String? = null,
    val thought: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfigDto(
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null,
    val thinkingConfig: ThinkingConfigDto? = null
)

@JsonClass(generateAdapter = true)
data class ThinkingConfigDto(
    val thinkingLevel: String? = null // "HIGH", "LOW"
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<CandidateDto>? = null,
    val usageMetadata: UsageMetadataDto? = null
)

@JsonClass(generateAdapter = true)
data class CandidateDto(
    val content: ContentDto? = null,
    val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class UsageMetadataDto(
    val promptTokenCount: Int? = null,
    val candidatesTokenCount: Int? = null,
    val totalTokenCount: Int? = null
)
