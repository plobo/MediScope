package com.mediscope.ai.data.remote.api

import com.mediscope.ai.data.remote.dto.YouTubeSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeService {
    @GET("search")
    suspend fun searchVideos(
        @Query("q") query: String,
        @Query("key") apiKey: String,
        @Query("part") part: String = "snippet",
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 10,
        @Query("safeSearch") safeSearch: String = "strict",
        @Query("relevanceLanguage") language: String = "en",
    ): YouTubeSearchResponse
}
