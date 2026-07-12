package com.mediscope.ai.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire model for the API Ninjas Disease API. Fields arrive as free-text strings
 * (sometimes semicolon/comma separated), so they stay [String] here and are
 * normalised into lists by the mapper.
 */
@Serializable
data class ApiNinjasDiseaseDto(
    @SerialName("name") val name: String? = null,
    @SerialName("symptoms") val symptoms: String? = null,
    @SerialName("causes") val causes: String? = null,
    @SerialName("treatments") val treatments: String? = null,
    @SerialName("prevention") val prevention: String? = null,
    @SerialName("risk_factors") val riskFactors: String? = null,
    @SerialName("complications") val complications: String? = null,
    @SerialName("description") val description: String? = null,
)
