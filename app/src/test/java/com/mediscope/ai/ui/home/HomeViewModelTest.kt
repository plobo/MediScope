package com.mediscope.ai.ui.home

import app.cash.turbine.test
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.usecase.GetPopularDiseasesUseCase
import com.mediscope.ai.domain.usecase.GetRecentlyViewedUseCase
import com.mediscope.ai.domain.usecase.ToggleFavoriteUseCase
import com.mediscope.ai.util.MainDispatcherExtension
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val getPopular: GetPopularDiseasesUseCase = mockk()
    private val getRecentlyViewed: GetRecentlyViewedUseCase = mockk()
    private val toggleFavorite: ToggleFavoriteUseCase = mockk(relaxed = true)

    private fun buildViewModel() = HomeViewModel(getPopular, getRecentlyViewed, toggleFavorite)

    @Test
    fun `uiState combines popular diseases and recently viewed`() = runTest {
        val popular = listOf(Disease(id = "flu", name = "Flu", overview = ""))
        val recent = listOf(Disease(id = "asthma", name = "Asthma", overview = ""))
        every { getPopular() } returns flowOf(Resource.Success(popular))
        every { getRecentlyViewed() } returns flowOf(recent)

        buildViewModel().uiState.test {
            // Skip the seeded initial value if it arrives before the combined one.
            var state = awaitItem()
            if (state.popular is Resource.Loading) state = awaitItem()
            assertTrue(state.popular is Resource.Success)
            assertEquals(popular, (state.popular as Resource.Success).data)
            assertEquals(recent, state.recentlyViewed)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onToggleFavorite delegates to the use case`() = runTest {
        every { getPopular() } returns flowOf(Resource.Loading)
        every { getRecentlyViewed() } returns flowOf(emptyList())
        val disease = Disease(id = "flu", name = "Flu", overview = "")

        buildViewModel().onToggleFavorite(disease)

        coVerify { toggleFavorite(disease) }
    }
}
