package com.mediscope.ai.domain.model

data class EducationalVideo(
    val id: String,
    val title: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val publishedAt: String? = null,
)

data class MedicalImage(
    val id: String,
    val url: String,
    val caption: String? = null,
    val attribution: String? = null,
)

data class AiSummary(
    val diseaseId: String,
    val plainLanguage: String,
    val disclaimer: String = "Educational only — not medical advice.",
)
