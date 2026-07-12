package com.mediscope.ai.domain.repository

import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.AiSummary
import com.mediscope.ai.domain.model.EducationalVideo
import com.mediscope.ai.domain.model.MedicalImage
import kotlinx.coroutines.flow.Flow

/** Videos, images, and AI summaries — each backed by a swappable provider. */
interface MediaRepository {
    fun getEducationalVideos(diseaseName: String): Flow<Resource<List<EducationalVideo>>>
    fun getMedicalImages(diseaseName: String): Flow<Resource<List<MedicalImage>>>
    fun getAiSummary(diseaseId: String, diseaseName: String, overview: String): Flow<Resource<AiSummary>>
}
