package com.mediscope.ai.data.repository

import com.mediscope.ai.core.common.DispatcherProvider
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.data.local.dao.CachedImageDao
import com.mediscope.ai.data.local.dao.CachedVideoDao
import com.mediscope.ai.data.mapper.toAppError
import com.mediscope.ai.data.mapper.toDomain
import com.mediscope.ai.data.mapper.toEntity
import com.mediscope.ai.data.remote.provider.ImageProvider
import com.mediscope.ai.data.remote.provider.SummaryProvider
import com.mediscope.ai.data.remote.provider.VideoProvider
import com.mediscope.ai.domain.model.AiSummary
import com.mediscope.ai.domain.model.EducationalVideo
import com.mediscope.ai.domain.model.MedicalImage
import com.mediscope.ai.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepositoryImpl @Inject constructor(
    private val videoProvider: VideoProvider,
    private val imageProvider: ImageProvider,
    private val summaryProvider: SummaryProvider,
    private val videoDao: CachedVideoDao,
    private val imageDao: CachedImageDao,
    private val dispatchers: DispatcherProvider,
) : MediaRepository {

    override fun getEducationalVideos(diseaseName: String): Flow<Resource<List<EducationalVideo>>> = flow {
        emit(Resource.Loading)
        val cached = videoDao.getForDisease(diseaseName).map { it.toDomain() }
        if (cached.isNotEmpty()) emit(Resource.Success(cached))
        try {
            val remote = videoProvider.searchEducationalVideos(diseaseName)
            if (remote.isNotEmpty()) {
                videoDao.upsertAll(remote.map { it.toEntity(diseaseName, System.currentTimeMillis()) })
                emit(Resource.Success(remote))
            } else if (cached.isEmpty()) {
                emit(Resource.Success(emptyList()))
            }
        } catch (e: Exception) {
            if (cached.isEmpty()) emit(Resource.Error(e.toAppError()))
        }
    }.flowOn(dispatchers.io)

    override fun getMedicalImages(diseaseName: String): Flow<Resource<List<MedicalImage>>> = flow {
        emit(Resource.Loading)
        val cached = imageDao.getForDisease(diseaseName).map { it.toDomain() }
        if (cached.isNotEmpty()) emit(Resource.Success(cached))
        try {
            val remote = imageProvider.getImages(diseaseName)
            if (remote.isNotEmpty()) {
                imageDao.upsertAll(remote.map { it.toEntity(diseaseName, System.currentTimeMillis()) })
                emit(Resource.Success(remote))
            } else if (cached.isEmpty()) {
                emit(Resource.Success(emptyList()))
            }
        } catch (e: Exception) {
            if (cached.isEmpty()) emit(Resource.Error(e.toAppError()))
        }
    }.flowOn(dispatchers.io)

    override fun getAiSummary(
        diseaseId: String,
        diseaseName: String,
        overview: String,
    ): Flow<Resource<AiSummary>> = flow {
        emit(Resource.Loading)
        try {
            val summary = summaryProvider.summarize(diseaseName, overview).copy(diseaseId = diseaseId)
            emit(Resource.Success(summary))
        } catch (e: Exception) {
            emit(Resource.Error(e.toAppError()))
        }
    }.flowOn(dispatchers.io)
}
