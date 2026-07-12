package com.mediscope.ai.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mediscope.ai.R
import com.mediscope.ai.core.common.AppError
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.ui.components.DiseaseCard
import com.mediscope.ai.ui.components.EmptyView
import com.mediscope.ai.ui.components.ErrorView
import com.mediscope.ai.ui.components.LoadingView
import com.mediscope.ai.ui.components.MediSearchBar

@Composable
fun SearchScreen(
    onDiseaseClick: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    fun dismissKeyboard() {
        keyboard?.hide()
        focusManager.clearFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MediSearchBar(
            query = state.query,
            onQueryChange = viewModel::onQueryChange,
            onSearch = {
                viewModel.onSearchSubmitted()
                dismissKeyboard()
            },
            placeholder = stringResource(R.string.action_search_hint),
        )

        when {
            state.query.isBlank() -> RecentSearches(
                recents = state.recentSearches.map { it.query },
                onClick = viewModel::onRecentSearchClicked,
            )

            else -> when (val results = state.results) {
                is Resource.Loading -> LoadingView()
                is Resource.Error -> ErrorView(
                    message = (results.throwable as? AppError)?.message
                        ?: stringResource(R.string.state_error_generic),
                )
                is Resource.Success -> if (results.data.isEmpty()) {
                    EmptyView(stringResource(R.string.state_empty_search))
                } else {
                    val listState = rememberLazyListState()
                    // Hide the keyboard as soon as the user scrolls the results.
                    LaunchedEffect(listState.isScrollInProgress) {
                        if (listState.isScrollInProgress) dismissKeyboard()
                    }
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(results.data, key = { it.id }) { disease ->
                            DiseaseCard(
                                disease = disease,
                                onClick = {
                                    dismissKeyboard()
                                    onDiseaseClick(disease.id)
                                },
                                onToggleFavorite = { viewModel.onToggleFavorite(disease) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSearches(recents: List<String>, onClick: (String) -> Unit) {
    if (recents.isEmpty()) {
        EmptyView("Search for a condition to get started.")
        return
    }
    LazyColumn {
        items(recents) { query ->
            ListItem(
                headlineContent = { Text(query) },
                leadingContent = { Icon(Icons.Outlined.History, contentDescription = null) },
                modifier = Modifier.clickable { onClick(query) },
            )
        }
    }
}
