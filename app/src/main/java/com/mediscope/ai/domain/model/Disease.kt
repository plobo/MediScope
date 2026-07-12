package com.mediscope.ai.domain.model

/** Core domain entity. Pure Kotlin — no framework, serialization, or persistence annotations. */
data class Disease(
    val id: String,
    val name: String,
    val overview: String,
    val symptoms: List<String> = emptyList(),
    val causes: List<String> = emptyList(),
    val treatments: List<String> = emptyList(),
    val prevention: List<String> = emptyList(),
    val riskFactors: List<String> = emptyList(),
    val complications: List<String> = emptyList(),
    val medications: List<Medication> = emptyList(),
    val category: DiseaseCategory = DiseaseCategory.GENERAL,
    val isFavorite: Boolean = false,
)

data class Medication(
    val name: String,
    val purpose: String? = null,
)

enum class DiseaseCategory(val label: String) {
    CARDIOVASCULAR("Cardiovascular"),
    RESPIRATORY("Respiratory"),
    NEUROLOGICAL("Neurological"),
    INFECTIOUS("Infectious"),
    DIGESTIVE("Digestive"),
    ENDOCRINE("Endocrine"),
    MENTAL_HEALTH("Mental health"),
    DERMATOLOGICAL("Dermatological"),
    GENERAL("General");

    companion object {
        fun fromLabel(label: String?): DiseaseCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: GENERAL
    }
}
