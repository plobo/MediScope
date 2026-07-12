package com.mediscope.ai.data.mapper

import com.mediscope.ai.data.remote.dto.ApiNinjasDiseaseDto
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory

/** Derives a stable id from a disease name (the API Ninjas payload has none). */
fun diseaseIdFromName(name: String): String =
    name.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

/** Splits free-text medical fields ("fever; cough, chills") into clean list items. */
private fun String?.toBullets(): List<String> =
    this?.split(';', ',', '\n')
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.distinct()
        ?: emptyList()

fun ApiNinjasDiseaseDto.toDomain(): Disease {
    val safeName = name?.trim().orEmpty().ifEmpty { "Unknown condition" }
    return Disease(
        id = diseaseIdFromName(safeName),
        name = safeName,
        overview = description?.trim().orEmpty(),
        symptoms = symptoms.toBullets(),
        causes = causes.toBullets(),
        treatments = treatments.toBullets(),
        prevention = prevention.toBullets(),
        riskFactors = riskFactors.toBullets(),
        complications = complications.toBullets(),
        category = DiseaseCategory.GENERAL,
    )
}
