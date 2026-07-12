package com.mediscope.ai.data.remote.api

import com.mediscope.ai.data.remote.dto.WikipediaResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Wikipedia (MediaWiki) query API. Free, no key required.
 *
 * - [getExtracts] fetches plain-text article extracts for one or more titles.
 *   Pass `exintro=1` for just the lead, or `exsectionformat=wiki` to keep
 *   `== Section ==` markers so structured sections can be parsed out.
 * - [search] finds article titles for a free-text query and returns their leads.
 */
interface WikipediaService {

    @GET("w/api.php?action=query&format=json&formatversion=2&prop=extracts&explaintext=1&redirects=1")
    suspend fun getExtracts(
        @Query("titles") titles: String,
        @Query("exintro") exintro: Int? = null,
        @Query("exsectionformat") sectionFormat: String? = null,
        @Query("exlimit") exLimit: String = "max",
    ): WikipediaResponse

    @GET(
        "w/api.php?action=query&format=json&formatversion=2&generator=search" +
            "&prop=extracts&explaintext=1&exintro=1&exlimit=max&gsrnamespace=0"
    )
    suspend fun search(
        @Query("gsrsearch") query: String,
        @Query("gsrlimit") limit: Int = 8,
    ): WikipediaResponse
}
