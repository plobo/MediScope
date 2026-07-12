package com.mediscope.ai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import com.mediscope.ai.domain.usecase.GetPopularDiseasesUseCase
import com.mediscope.ai.domain.usecase.GetRecentlyViewedUseCase
import com.mediscope.ai.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val popular: Resource<List<Disease>> = Resource.Loading,
    val recentlyViewed: List<Disease> = emptyList(),
    val categories: List<DiseaseCategory> = DiseaseCategory.entries.filter { it != DiseaseCategory.GENERAL },
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    getPopularDiseases: GetPopularDiseasesUseCase,
    getRecentlyViewed: GetRecentlyViewedUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        getPopularDiseases(),
        getRecentlyViewed(),
    ) { popular, recent ->
        HomeUiState(popular = popular, recentlyViewed = recent)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onToggleFavorite(disease: Disease) {
        viewModelScope.launch { toggleFavorite(disease) }
    }
}
