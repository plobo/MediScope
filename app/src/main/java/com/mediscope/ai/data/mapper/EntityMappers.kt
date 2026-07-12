package com.mediscope.ai.data.mapper

import com.mediscope.ai.data.local.entity.CachedImageEntity
import com.mediscope.ai.data.local.entity.CachedVideoEntity
import com.mediscope.ai.data.local.entity.DiseaseEntity
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import com.mediscope.ai.domain.model.EducationalVideo
import com.mediscope.ai.domain.model.MedicalImage
import com.mediscope.ai.domain.model.Medication

fun DiseaseEntity.toDomain(isFavorite: Boolean = false): Disease = Disease(
    id = id,
    name = name,
    overview = overview,
    symptoms = symptoms,
    causes = causes,
    treatments = treatments,
    prevention = prevention,
    riskFactors = riskFactors,
    complications = complications,
    medications = medications.map { Medication(name = it) },
    category = DiseaseCategory.fromLabel(category),
    isFavorite = isFavorite,
)

fun Disease.toEntity(cachedAt: Long, isPopular: Boolean = false): DiseaseEntity = DiseaseEntity(
    id = id,
    name = name,
    overview = overview,
    symptoms = symptoms,
    causes = causes,
    treatments = treatments,
    prevention = prevention,
    riskFactors = riskFactors,
    complications = complications,
    medications = medications.map { it.name },
    category = category.label,
    cachedAt = cachedAt,
    isPopular = isPopular,
)

fun CachedVideoEntity.toDomain(): EducationalVideo = EducationalVideo(
    id = id,
    title = title,
    channelTitle = channelTitle,
    thumbnailUrl = thumbnailUrl,
    videoUrl = videoUrl,
    publishedAt = publishedAt,
)

fun EducationalVideo.toEntity(diseaseKey: String, cachedAt: Long): CachedVideoEntity = CachedVideoEntity(
    id = id,
    diseaseKey = diseaseKey,
    title = title,
    channelTitle = channelTitle,
    thumbnailUrl = thumbnailUrl,
    videoUrl = videoUrl,
    publishedAt = publishedAt,
    cachedAt = cachedAt,
)

fun CachedImageEntity.toDomain(): MedicalImage = MedicalImage(
    id = id,
    url = url,
    caption = caption,
    attribution = attribution,
)

fun MedicalImage.toEntity(diseaseKey: String, cachedAt: Long): CachedImageEntity = CachedImageEntity(
    id = id,
    diseaseKey = diseaseKey,
    url = url,
    caption = caption,
    attribution = attribution,
    cachedAt = cachedAt,
)
