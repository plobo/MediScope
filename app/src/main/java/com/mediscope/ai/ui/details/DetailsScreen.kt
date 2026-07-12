package com.mediscope.ai.ui.details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mediscope.ai.R
import com.mediscope.ai.core.common.AppError
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.ui.components.BulletList
import com.mediscope.ai.ui.components.ErrorView
import com.mediscope.ai.ui.components.FavoriteButton
import com.mediscope.ai.ui.components.ImageCarousel
import com.mediscope.ai.ui.components.LoadingView
import com.mediscope.ai.ui.components.SectionHeader
import com.mediscope.ai.ui.components.SymptomChip
import com.mediscope.ai.ui.components.TreatmentCard
import com.mediscope.ai.ui.components.VideoCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(
    onBack: () -> Unit,
    viewModel: DetailsViewModel = hiltViewModel(),
) {
    val diseaseState by viewModel.disease.collectAsStateWithLifecycle()
    val videosState by viewModel.videos.collectAsStateWithLifecycle()
    val imagesState by viewModel.images.collectAsStateWithLifecycle()
    val summaryState by viewModel.aiSummary.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text((diseaseState as? Resource.Success)?.data?.name ?: stringResource(R.string.title_details))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val disease = (diseaseState as? Resource.Success)?.data
                    if (disease != null) {
                        FavoriteButton(
                            isFavorite = disease.isFavorite,
                            onToggle = viewModel::onToggleFavorite,
                        )
                        IconButton(onClick = { context.shareDisease(disease) }) {
                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.action_share))
                        }
                    }
                },
            )
        },
    ) { padding ->
        when (val state = diseaseState) {
            is Resource.Loading -> LoadingView(Modifier.padding(padding))
            is Resource.Error -> ErrorView(
                message = (state.throwable as? AppError)?.message
                    ?: stringResource(R.string.state_error_generic),
                modifier = Modifier.padding(padding),
            )
            is Resource.Success -> DiseaseContent(
                disease = state.data,
                videosState = videosState,
                imagesState = imagesState,
                summaryState = summaryState,
                onGenerateSummary = viewModel::onGenerateSummary,
                onOpenVideo = { url ->
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiseaseContent(
    disease: Disease,
    videosState: Resource<List<com.mediscope.ai.domain.model.EducationalVideo>>,
    imagesState: Resource<List<com.mediscope.ai.domain.model.MedicalImage>>,
    summaryState: Resource<com.mediscope.ai.domain.model.AiSummary>?,
    onGenerateSummary: () -> Unit,
    onOpenVideo: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (disease.overview.isNotBlank()) {
            SectionHeader(stringResource(R.string.section_overview))
            Text(disease.overview, style = MaterialTheme.typography.bodyLarge)
        }

        Section(stringResource(R.string.section_symptoms), disease.symptoms.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                disease.symptoms.forEach { SymptomChip(it) }
            }
        }

        Section(stringResource(R.string.section_causes), disease.causes.isNotEmpty()) {
            BulletList(disease.causes)
        }

        Section(stringResource(R.string.section_treatments), disease.treatments.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                disease.treatments.forEach { TreatmentCard(it) }
            }
        }

        Section(stringResource(R.string.section_prevention), disease.prevention.isNotEmpty()) {
            BulletList(disease.prevention)
        }

        Section(stringResource(R.string.section_risk_factors), disease.riskFactors.isNotEmpty()) {
            BulletList(disease.riskFactors)
        }

        Section(stringResource(R.string.section_complications), disease.complications.isNotEmpty()) {
            BulletList(disease.complications)
        }

        Section(stringResource(R.string.section_medications), disease.medications.isNotEmpty()) {
            BulletList(disease.medications.map { m -> m.purpose?.let { "${m.name} — $it" } ?: m.name })
        }

        // AI summary (on-demand)
        SectionHeader(stringResource(R.string.section_ai_summary))
        when (val summary = summaryState) {
            null -> Button(onClick = onGenerateSummary) { Text("Generate AI summary") }
            is Resource.Loading -> LoadingView(Modifier.fillMaxWidth().padding(vertical = 16.dp))
            is Resource.Error -> ErrorView(
                message = (summary.throwable as? AppError)?.message ?: "Could not generate summary.",
                onRetry = onGenerateSummary,
                modifier = Modifier.fillMaxWidth(),
            )
            is Resource.Success -> Column {
                Text(summary.data.plainLanguage, style = MaterialTheme.typography.bodyLarge)
                Text(
                    summary.data.disclaimer,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        // Educational videos
        (videosState as? Resource.Success)?.data?.takeIf { it.isNotEmpty() }?.let { videos ->
            SectionHeader(stringResource(R.string.section_videos))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(videos, key = { it.id }) { video ->
                    VideoCard(video = video, onClick = { onOpenVideo(video.videoUrl) })
                }
            }
        }

        // Medical images
        (imagesState as? Resource.Success)?.data?.takeIf { it.isNotEmpty() }?.let { images ->
            SectionHeader(stringResource(R.string.section_images))
            ImageCarousel(images)
        }

        Text(
            text = stringResource(R.string.medical_disclaimer),
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 24.dp),
        )
    }
}

@Composable
private fun Section(title: String, visible: Boolean, content: @Composable () -> Unit) {
    if (!visible) return
    SectionHeader(title)
    content()
}

private fun android.content.Context.shareDisease(disease: Disease) {
    val text = buildString {
        appendLine(disease.name)
        if (disease.overview.isNotBlank()) appendLine(disease.overview)
        appendLine("\nShared from MediScope AI — educational only, not medical advice.")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, disease.name)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(intent, "Share via"))
}
