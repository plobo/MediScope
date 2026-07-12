package com.mediscope.ai.data.remote.provider

import com.mediscope.ai.data.remote.api.YouTubeService
import com.mediscope.ai.domain.model.AiSummary
import com.mediscope.ai.domain.model.EducationalVideo
import com.mediscope.ai.domain.model.MedicalImage
import kotlinx.coroutines.delay
import javax.inject.Inject

/** Abstractions so YouTube / image / OpenAI sources can each be replaced independently. */

interface VideoProvider {
    suspend fun searchEducationalVideos(query: String): List<EducationalVideo>
}

interface ImageProvider {
    suspend fun getImages(query: String): List<MedicalImage>
}

interface SummaryProvider {
    suspend fun summarize(name: String, overview: String): AiSummary
}

// --- YouTube-backed video provider -----------------------------------------

class YouTubeVideoProvider @Inject constructor(
    private val service: YouTubeService,
    private val apiKey: String,
) : VideoProvider {
    override suspend fun searchEducationalVideos(query: String): List<EducationalVideo> =
        service.searchVideos(query = "$query medical explanation", apiKey = apiKey)
            .items
            .mapNotNull { item ->
                val videoId = item.id?.videoId ?: return@mapNotNull null
                val snippet = item.snippet
                EducationalVideo(
                    id = videoId,
                    title = snippet?.title.orEmpty(),
                    channelTitle = snippet?.channelTitle.orEmpty(),
                    thumbnailUrl = snippet?.thumbnails?.best?.url.orEmpty(),
                    videoUrl = "https://www.youtube.com/watch?v=$videoId",
                    publishedAt = snippet?.publishedAt,
                )
            }
}

// --- Mock media providers (offline / no-key fallback) ----------------------

class MockVideoProvider @Inject constructor() : VideoProvider {
    override suspend fun searchEducationalVideos(query: String): List<EducationalVideo> {
        delay(200)
        return listOf(
            EducationalVideo(
                id = "mock1",
                title = "Understanding $query — a clinician's overview",
                channelTitle = "MedScope Education",
                thumbnailUrl = "",
                videoUrl = "https://www.youtube.com/results?search_query=$query",
            ),
        )
    }
}

class MockImageProvider @Inject constructor() : ImageProvider {
    override suspend fun getImages(query: String): List<MedicalImage> {
        delay(200)
        return emptyList()
    }
}

class MockSummaryProvider @Inject constructor() : SummaryProvider {
    override suspend fun summarize(name: String, overview: String): AiSummary {
        delay(300)
        val text = overview.ifBlank {
            "$name is a medical condition. Consult a licensed clinician for guidance."
        }
        return AiSummary(
            diseaseId = name,
            plainLanguage = "In simple terms: $text",
        )
    }
}
