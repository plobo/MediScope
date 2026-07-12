package com.mediscope.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val overview: String,
    val symptoms: List<String>,
    val causes: List<String>,
    val treatments: List<String>,
    val prevention: List<String>,
    val riskFactors: List<String>,
    val complications: List<String>,
    val medications: List<String>,
    val category: String,
    /** Epoch millis of last refresh — drives cache-expiry decisions. */
    val cachedAt: Long,
    /** True when this row came from a search/popular query (vs. only a favorite). */
    val isPopular: Boolean = false,
)
