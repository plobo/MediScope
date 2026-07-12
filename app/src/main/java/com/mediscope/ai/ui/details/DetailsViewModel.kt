package com.mediscope.ai.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.core.common.map
import com.mediscope.ai.domain.model.AiSummary
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.EducationalVideo
import com.mediscope.ai.domain.model.MedicalImage
import com.mediscope.ai.domain.usecase.GetAiSummaryUseCase
import com.mediscope.ai.domain.usecase.GetDiseaseDetailsUseCase
import com.mediscope.ai.domain.usecase.GetEducationalVideosUseCase
import com.mediscope.ai.domain.usecase.GetMedicalImagesUseCase
import com.mediscope.ai.domain.usecase.MarkDiseaseViewedUseCase
import com.mediscope.ai.domain.usecase.ObserveFavoriteStateUseCase
import com.mediscope.ai.domain.usecase.ToggleFavoriteUseCase
import com.mediscope.ai.ui.navigation.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getDiseaseDetails: GetDiseaseDetailsUseCase,
    observeFavoriteState: ObserveFavoriteStateUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val markViewed: MarkDiseaseViewedUseCase,
    private val getEducationalVideos: GetEducationalVideosUseCase,
    private val getMedicalImages: GetMedicalImagesUseCase,
    private val getAiSummary: GetAiSummaryUseCase,
) : ViewModel() {

    private val diseaseId: String = checkNotNull(savedStateHandle[Destination.Details.ARG_ID])

    init {
        viewModelScope.launch { markViewed(diseaseId) }
    }

    val disease: StateFlow<Resource<Disease>> = combine(
        getDiseaseDetails(diseaseId),
        observeFavoriteState(diseaseId),
    ) { res, isFav -> res.map { it.copy(isFavorite = isFav) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Resource.Loading)

    private val loadedDisease: Flow<Disease> = disease
        .map { it.dataOrNull }
        .filterNotNull()
        .distinctUntilChanged { a, b -> a.id == b.id }

    val videos: StateFlow<Resource<List<EducationalVideo>>> = loadedDisease
        .flatMapLatest { getEducationalVideos(it.name) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Resource.Loading)

    val images: StateFlow<Resource<List<MedicalImage>>> = loadedDisease
        .flatMapLatest { getMedicalImages(it.name) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Resource.Loading)

    // AI summary is generated only when the user asks for it.
    private val summaryRequested = MutableStateFlow(false)

    val aiSummary: StateFlow<Resource<AiSummary>?> = summaryRequested
        .flatMapLatest { requested ->
            if (!requested) {
                flowOf(null)
            } else {
                val d = disease.value.dataOrNull
                if (d == null) flowOf(null) else getAiSummary(d.id, d.name, d.overview)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onGenerateSummary() {
        summaryRequested.value = true
    }

    fun onToggleFavorite() {
        val current = disease.value.dataOrNull ?: return
        viewModelScope.launch { toggleFavorite(current) }
    }
}
