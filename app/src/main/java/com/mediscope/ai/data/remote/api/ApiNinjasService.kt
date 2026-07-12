package com.mediscope.ai.data.remote.api

import com.mediscope.ai.data.remote.dto.ApiNinjasDiseaseDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/** API Ninjas Disease API. The key is passed per-request via the X-Api-Key header. */
interface ApiNinjasService {
    @GET("v1/disease")
    suspend fun getDisease(
        @Query("name") name: String,
        @Header("X-Api-Key") apiKey: String,
    ): List<ApiNinjasDiseaseDto>
}
