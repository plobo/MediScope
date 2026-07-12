package com.mediscope.ai.data.mapper

import com.mediscope.ai.data.remote.dto.ApiNinjasDiseaseDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DiseaseMappersTest {

    @Test
    fun `id is slugified from name`() {
        assertEquals("type-2-diabetes", diseaseIdFromName("Type 2 Diabetes"))
        assertEquals("copd", diseaseIdFromName("  COPD  "))
    }

    @Test
    fun `free-text fields are split into clean bullet lists`() {
        val dto = ApiNinjasDiseaseDto(
            name = "Influenza",
            symptoms = "Fever; cough, chills\nfatigue",
            description = "A viral infection.",
        )

        val disease = dto.toDomain()

        assertEquals("influenza", disease.id)
        assertEquals("A viral infection.", disease.overview)
        assertEquals(listOf("Fever", "cough", "chills", "fatigue"), disease.symptoms)
    }

    @Test
    fun `blank name falls back to a safe default`() {
        val disease = ApiNinjasDiseaseDto(name = null).toDomain()
        assertEquals("Unknown condition", disease.name)
        assertTrue(disease.symptoms.isEmpty())
    }
}
