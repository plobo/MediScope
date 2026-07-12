package com.mediscope.ai.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mediscope.ai.R
import com.mediscope.ai.core.common.AppError
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.ui.components.CategoryChip
import com.mediscope.ai.ui.components.DiseaseCard
import com.mediscope.ai.ui.components.ErrorView
import com.mediscope.ai.ui.components.LoadingView
import com.mediscope.ai.ui.components.SearchEntryField
import com.mediscope.ai.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onDiseaseClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_home)) }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                // Non-editable entry point — tapping routes to the Search tab.
                SearchEntryField(
                    onClick = onSearchClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    placeholder = stringResource(R.string.action_search_hint),
                )
            }
            item {
                Text(
                    text = stringResource(R.string.medical_disclaimer),
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item { SectionHeader(stringResource(R.string.section_categories)) }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.categories) { category ->
                        CategoryChip(label = category.label)
                    }
                }
            }

            if (state.recentlyViewed.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.section_recently_viewed)) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.recentlyViewed, key = { it.id }) { disease ->
                            DiseaseCard(
                                disease = disease,
                                onClick = { onDiseaseClick(disease.id) },
                                modifier = Modifier.width(260.dp),
                            )
                        }
                    }
                }
            }

            item { SectionHeader(stringResource(R.string.section_popular)) }
            when (val popular = state.popular) {
                is Resource.Loading -> item {
                    LoadingView(modifier = Modifier.fillMaxWidth().height(160.dp))
                }
                is Resource.Error -> item {
                    ErrorView(
                        message = (popular.throwable as? AppError)?.message
                            ?: stringResource(R.string.state_error_generic),
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                    )
                }
                is Resource.Success -> items(popular.data, key = { it.id }) { disease ->
                    DiseaseCard(
                        disease = disease,
                        onClick = { onDiseaseClick(disease.id) },
                        onToggleFavorite = { viewModel.onToggleFavorite(disease) },
                    )
                }
            }
        }
    }
}
