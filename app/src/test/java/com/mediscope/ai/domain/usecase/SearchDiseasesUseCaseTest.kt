package com.mediscope.ai.domain.usecase

import app.cash.turbine.test
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.repository.DiseaseRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SearchDiseasesUseCaseTest {

    private val repository: DiseaseRepository = mockk(relaxed = true)
    private val useCase = SearchDiseasesUseCase(repository)

    @Test
    fun `short queries short-circuit without hitting the repository`() = runTest {
        useCase("a").test {
            val item = awaitItem()
            assertTrue(item is Resource.Success)
            assertEquals(emptyList<Disease>(), (item as Resource.Success).data)
            awaitComplete()
        }
        verify(exactly = 0) { repository.searchDiseases(any()) }
    }

    @Test
    fun `valid queries are trimmed and delegated to the repository`() = runTest {
        val expected = listOf(Disease(id = "flu", name = "Flu", overview = ""))
        every { repository.searchDiseases("flu") } returns flowOf(Resource.Success(expected))

        useCase("  flu  ").test {
            assertEquals(Resource.Success(expected), awaitItem())
            awaitComplete()
        }
        verify(exactly = 1) { repository.searchDiseases("flu") }
    }
}
