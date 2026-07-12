package com.mediscope.ai.data.remote.provider

import com.mediscope.ai.data.mapper.diseaseIdFromName
import com.mediscope.ai.data.remote.api.WikipediaService
import com.mediscope.ai.data.remote.dto.WikipediaPage
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Real, key-free disease provider backed by the Wikipedia (MediaWiki) API.
 *
 * - [search] / [getPopular] return lightweight results (title + lead paragraph).
 * - [getByName] fetches the full article and parses out structured sections
 *   (symptoms, causes, treatments, …) using the `== Section ==` markers that
 *   `exsectionformat=wiki` preserves.
 */
@Singleton
class WikipediaDiseaseProvider @Inject constructor(
    private val service: WikipediaService,
) : HealthContentProvider {

    override val id: String = "wikipedia"

    override suspend fun getPopular(): List<Disease> {
        val pages = service.getExtracts(titles = SEED.joinToString("|"), exintro = 1)
            .query?.pages.orEmpty()
        return pages
            .filter { !it.missing && !it.extract.isNullOrBlank() }
            .sortedBy { it.index ?: Int.MAX_VALUE }
            .map { it.toOverviewDisease() }
    }

    override suspend fun search(query: String): List<Disease> {
        val pages = service.search(query = query).query?.pages.orEmpty()
        return pages
            .filter { !it.extract.isNullOrBlank() }
            .sortedBy { it.index ?: Int.MAX_VALUE }
            .map { it.toOverviewDisease() }
    }

    override suspend fun getByName(name: String): Disease? {
        val page = service.getExtracts(titles = name, sectionFormat = "wiki")
            .query?.pages
            ?.firstOrNull { !it.missing && !it.extract.isNullOrBlank() }
            ?: return null

        val text = page.extract!!
        val title = page.title ?: name
        return Disease(
            id = diseaseIdFromName(title),
            name = title,
            overview = text.substringBefore("\n==").trim(),
            // Prefer the lead's "symptoms … include A, B, C" sentence (clean list);
            // fall back to the section body when the lead has none.
            symptoms = leadSymptoms(text)
                ?: firstSection(text, listOf("Signs and symptoms", "Symptoms"))?.symptomBullets().orEmpty(),
            causes = firstSection(text, listOf("Causes", "Cause"))?.sentenceBullets().orEmpty(),
            treatments = firstSection(text, listOf("Treatment", "Management", "Treatments"))?.sentenceBullets().orEmpty(),
            prevention = firstSection(text, listOf("Prevention"))?.sentenceBullets().orEmpty(),
            riskFactors = firstSection(text, listOf("Risk factors", "Risk factor"))?.riskBullets().orEmpty(),
            complications = firstSection(text, listOf("Complications", "Complication"))?.sentenceBullets().orEmpty(),
            category = DiseaseCategory.GENERAL,
        )
    }

    // --- parsing helpers ---------------------------------------------------

    private fun WikipediaPage.toOverviewDisease(): Disease {
        val name = title.orEmpty().ifBlank { "Unknown condition" }
        return Disease(
            id = diseaseIdFromName(name),
            name = name,
            overview = extract.orEmpty().substringBefore("\n==").trim(),
            category = DiseaseCategory.GENERAL,
        )
    }

    /** Returns the cleaned body of the first matching level-2 section, if any. */
    private fun firstSection(text: String, names: List<String>): String? {
        for (name in names) {
            val re = Regex(
                "\\n==\\s*${Regex.escape(name)}\\s*==\\s*(.*?)(?=\\n==\\s|\\z)",
                setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
            )
            val body = re.find(text)?.groupValues?.get(1) ?: continue
            val cleaned = body.lines()
                .filterNot { it.trim().startsWith("=") } // drop === subheaders ===
                .joinToString("\n")
                .replace(Regex("\\n{2,}"), "\n\n")
                .trim()
            if (cleaned.isNotBlank()) return cleaned
        }
        return null
    }

    /** Pulls "symptoms … include A, B and C" out of the article lead, if present. */
    private fun leadSymptoms(text: String): List<String>? {
        val lead = text.substringBefore("\n==")
        val match = Regex("symptoms[^.\\n]*?\\binclude[sd]?\\b([^.\\n]*)", RegexOption.IGNORE_CASE)
            .find(lead) ?: return null
        val items = match.groupValues[1]
            .split(',', ';')
            .flatMap { it.split(" and ", " or ", ignoreCase = true) }
            .map { it.trim().trim('.').replaceFirstChar(Char::uppercaseChar) }
            .filter { it.length in 2..50 }
            .distinct()
            .take(12)
        return items.ifEmpty { null }
    }

    private fun String.firstParagraph(): String = trim().substringBefore("\n\n").trim()

    /** Splits a symptom sentence ("… include A, B and C") into individual chips. */
    private fun String.symptomBullets(): List<String> {
        val p = firstParagraph()
        val core = if (p.contains(" include ", ignoreCase = true)) p.substringAfter(" include ") else p
        return core.split(',', ';')
            .flatMap { it.split(" and ", ignoreCase = true) }
            .map { it.trim().trim('.').replaceFirstChar(Char::uppercaseChar) }
            .filter { it.length in 2..60 }
            .distinct()
            .take(12)
    }

    private fun String.riskBullets(): List<String> {
        val p = firstParagraph()
        val core = if (p.contains(" include ", ignoreCase = true)) p.substringAfter(" include ") else p
        val split = core.split(',', ';').flatMap { it.split(" and ", ignoreCase = true) }
            .map { it.trim().trim('.').replaceFirstChar(Char::uppercaseChar) }
            .filter { it.length in 2..60 }
            .distinct()
        return split.ifEmpty { sentenceBullets() }.take(12)
    }

    /** Falls back to whole sentences for prose sections (causes, treatment, …). */
    private fun String.sentenceBullets(max: Int = 4): List<String> =
        firstParagraph()
            .split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.length > 3 }
            .take(max)

    private companion object {
        // Wikipedia article titles used to seed the home "Popular" list.
        // Capped at 20 — the extracts API returns at most 20 extracts per request.
        val SEED = listOf(
            "Type 2 diabetes", "Asthma", "Hypertension", "Migraine",
            "Influenza", "Stroke", "Pneumonia", "Tuberculosis",
            "COVID-19", "Coronary artery disease", "Chronic obstructive pulmonary disease",
            "Alzheimer's disease", "Parkinson's disease", "Epilepsy",
            "Major depressive disorder", "Anemia", "Osteoporosis",
            "Hypothyroidism", "Malaria", "Common cold",
        )
    }
}
