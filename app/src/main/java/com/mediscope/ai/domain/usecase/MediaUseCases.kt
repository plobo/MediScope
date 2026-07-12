package com.mediscope.ai.domain.usecase

import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.AiSummary
import com.mediscope.ai.domain.model.EducationalVideo
import com.mediscope.ai.domain.model.MedicalImage
import com.mediscope.ai.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEducationalVideosUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    operator fun invoke(diseaseName: String): Flow<Resource<List<EducationalVideo>>> =
        repository.getEducationalVideos(diseaseName)
}

class GetMedicalImagesUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    operator fun invoke(diseaseName: String): Flow<Resource<List<MedicalImage>>> =
        repository.getMedicalImages(diseaseName)
}

class GetAiSummaryUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    operator fun invoke(id: String, name: String, overview: String): Flow<Resource<AiSummary>> =
        repository.getAiSummary(id, name, overview)
}
