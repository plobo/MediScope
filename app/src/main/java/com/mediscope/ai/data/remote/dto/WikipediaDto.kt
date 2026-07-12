package com.mediscope.ai.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Wire models for the MediaWiki (Wikipedia) query API, formatversion=2. */
@Serializable
data class WikipediaResponse(
    @SerialName("query") val query: WikipediaQuery? = null,
)

@Serializable
data class WikipediaQuery(
    @SerialName("pages") val pages: List<WikipediaPage> = emptyList(),
)

@Serializable
data class WikipediaPage(
    @SerialName("pageid") val pageId: Int? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("extract") val extract: String? = null,
    @SerialName("index") val index: Int? = null,
    @SerialName("missing") val missing: Boolean = false,
)
