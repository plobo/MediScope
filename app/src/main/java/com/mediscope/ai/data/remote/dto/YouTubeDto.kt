package com.mediscope.ai.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class YouTubeSearchResponse(
    @SerialName("items") val items: List<YouTubeItem> = emptyList(),
)

@Serializable
data class YouTubeItem(
    @SerialName("id") val id: YouTubeId? = null,
    @SerialName("snippet") val snippet: YouTubeSnippet? = null,
)

@Serializable
data class YouTubeId(
    @SerialName("videoId") val videoId: String? = null,
)

@Serializable
data class YouTubeSnippet(
    @SerialName("title") val title: String? = null,
    @SerialName("channelTitle") val channelTitle: String? = null,
    @SerialName("publishedAt") val publishedAt: String? = null,
    @SerialName("thumbnails") val thumbnails: YouTubeThumbnails? = null,
)

@Serializable
data class YouTubeThumbnails(
    @SerialName("high") val high: YouTubeThumbnail? = null,
    @SerialName("medium") val medium: YouTubeThumbnail? = null,
    @SerialName("default") val default: YouTubeThumbnail? = null,
) {
    val best: YouTubeThumbnail? get() = high ?: medium ?: default
}

@Serializable
data class YouTubeThumbnail(
    @SerialName("url") val url: String? = null,
)
