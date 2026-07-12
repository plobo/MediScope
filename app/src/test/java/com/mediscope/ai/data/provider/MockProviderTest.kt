package com.mediscope.ai.data.provider

import com.mediscope.ai.data.remote.provider.MockProvider
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MockProviderTest {

    private val provider = MockProvider()

    @Test
    fun `getPopular returns a non-empty catalog`() = runTest {
        val result = provider.getPopular()
        assertFalse(result.isEmpty())
    }

    @Test
    fun `search matches by name case-insensitively`() = runTest {
        val result = provider.search("ASTHMA")
        assertTrue(result.any { it.name.equals("Asthma", ignoreCase = true) })
    }

    @Test
    fun `getByName resolves via slug id`() = runTest {
        assertNotNull(provider.getByName("hypertension"))
        assertEquals("Migraine", provider.getByName("migraine")?.name)
        assertNull(provider.getByName("not-a-real-disease"))
    }
}
