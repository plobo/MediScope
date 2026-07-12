package com.mediscope.ai.data.remote.provider

import com.mediscope.ai.data.mapper.diseaseIdFromName
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import com.mediscope.ai.domain.model.Medication
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Deterministic in-memory provider. Used as the offline fallback (and for
 * previews/tests) so the app renders meaningful content with zero API keys.
 */
@Singleton
class MockProvider @Inject constructor() : HealthContentProvider {

    override val id: String = "mock"

    override suspend fun getPopular(): List<Disease> {
        delay(FAKE_LATENCY_MS)
        return CATALOG
    }

    override suspend fun search(query: String): List<Disease> {
        delay(FAKE_LATENCY_MS)
        return CATALOG.filter { it.name.contains(query, ignoreCase = true) }
    }

    override suspend fun getByName(name: String): Disease? {
        delay(FAKE_LATENCY_MS)
        return CATALOG.firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: CATALOG.firstOrNull { it.id == diseaseIdFromName(name) }
    }

    private companion object {
        const val FAKE_LATENCY_MS = 250L

        private fun disease(
            name: String,
            category: DiseaseCategory,
            overview: String,
            symptoms: List<String>,
            causes: List<String>,
            treatments: List<String>,
            prevention: List<String> = emptyList(),
            riskFactors: List<String> = emptyList(),
            complications: List<String> = emptyList(),
            medications: List<Medication> = emptyList(),
        ) = Disease(
            id = diseaseIdFromName(name),
            name = name,
            overview = overview,
            symptoms = symptoms,
            causes = causes,
            treatments = treatments,
            prevention = prevention,
            riskFactors = riskFactors,
            complications = complications,
            medications = medications,
            category = category,
        )

        val CATALOG = listOf(
            disease(
                name = "Type 2 Diabetes",
                category = DiseaseCategory.ENDOCRINE,
                overview = "A chronic condition affecting how the body regulates blood sugar (glucose).",
                symptoms = listOf("Increased thirst", "Frequent urination", "Fatigue", "Blurred vision"),
                causes = listOf("Insulin resistance", "Genetics", "Excess body weight"),
                treatments = listOf("Lifestyle changes", "Metformin", "Blood sugar monitoring"),
                prevention = listOf("Regular exercise", "Balanced diet", "Weight management"),
                riskFactors = listOf("Obesity", "Family history", "Physical inactivity"),
                complications = listOf("Neuropathy", "Kidney disease", "Cardiovascular disease"),
                medications = listOf(Medication("Metformin", "Lowers blood glucose")),
            ),
            disease(
                name = "Asthma",
                category = DiseaseCategory.RESPIRATORY,
                overview = "A condition in which airways narrow, swell and produce extra mucus.",
                symptoms = listOf("Shortness of breath", "Wheezing", "Chest tightness", "Coughing"),
                causes = listOf("Airborne allergens", "Respiratory infections", "Cold air"),
                treatments = listOf("Inhaled corticosteroids", "Bronchodilators", "Avoiding triggers"),
                prevention = listOf("Identify triggers", "Follow an action plan"),
                riskFactors = listOf("Family history", "Allergies", "Smoke exposure"),
                medications = listOf(Medication("Albuterol", "Relieves acute symptoms")),
            ),
            disease(
                name = "Hypertension",
                category = DiseaseCategory.CARDIOVASCULAR,
                overview = "Persistently elevated blood pressure that raises cardiovascular risk.",
                symptoms = listOf("Often asymptomatic", "Headaches", "Shortness of breath"),
                causes = listOf("Genetics", "High-sodium diet", "Chronic stress"),
                treatments = listOf("Reduced sodium", "Regular exercise", "Antihypertensive medication"),
                prevention = listOf("Healthy diet", "Limit alcohol", "Manage stress"),
                riskFactors = listOf("Age", "Obesity", "Family history"),
            ),
            disease(
                name = "Migraine",
                category = DiseaseCategory.NEUROLOGICAL,
                overview = "A neurological condition causing recurring, often severe headaches.",
                symptoms = listOf("Throbbing pain", "Nausea", "Light sensitivity", "Aura"),
                causes = listOf("Genetics", "Hormonal changes", "Certain foods"),
                treatments = listOf("Pain relievers", "Triptans", "Rest in a dark room"),
                prevention = listOf("Identify triggers", "Consistent sleep", "Stay hydrated"),
                riskFactors = listOf("Family history", "Stress", "Hormonal shifts"),
            ),
            disease(
                name = "Influenza",
                category = DiseaseCategory.INFECTIOUS,
                overview = "A contagious respiratory illness caused by influenza viruses.",
                symptoms = listOf("Fever", "Body aches", "Fatigue", "Cough"),
                causes = listOf("Influenza A/B viruses", "Airborne droplets"),
                treatments = listOf("Rest", "Fluids", "Antiviral medication"),
                prevention = listOf("Annual vaccination", "Hand hygiene"),
                riskFactors = listOf("Age extremes", "Weakened immunity"),
            ),
        )
    }
}
