package com.mediscope.ai.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.RecentSearch
import com.mediscope.ai.domain.usecase.AddRecentSearchUseCase
import com.mediscope.ai.domain.usecase.GetRecentSearchesUseCase
import com.mediscope.ai.domain.usecase.SearchDiseasesUseCase
import com.mediscope.ai.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val results: Resource<List<Disease>> = Resource.Success(emptyList()),
    val recentSearches: List<RecentSearch> = emptyList(),
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchDiseases: SearchDiseasesUseCase,
    getRecentSearches: GetRecentSearchesUseCase,
    private val addRecentSearch: AddRecentSearchUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")

    private val results = query
        .debounce(DEBOUNCE_MS)
        .distinctUntilChanged()
        .flatMapLatest { searchDiseases(it) }

    val uiState: StateFlow<SearchUiState> = combine(
        query,
        results,
        getRecentSearches(),
    ) { q, res, recents ->
        SearchUiState(query = q, results = res, recentSearches = recents)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onSearchSubmitted() {
        val q = query.value.trim()
        if (q.isNotEmpty()) viewModelScope.launch { addRecentSearch(q) }
    }

    fun onRecentSearchClicked(value: String) {
        query.value = value
    }

    fun onToggleFavorite(disease: Disease) {
        viewModelScope.launch { toggleFavorite(disease) }
    }

    private companion object {
        const val DEBOUNCE_MS = 300L
    }
}
