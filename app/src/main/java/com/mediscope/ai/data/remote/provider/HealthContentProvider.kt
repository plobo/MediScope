package com.mediscope.ai.data.remote.provider

import com.mediscope.ai.domain.model.Disease

/**
 * Common contract every external health-content source must implement.
 *
 * The repository depends only on this interface, so swapping API Ninjas for
 * OpenFDA/WHO/NIH/etc. is a one-line change in `ProviderModule` — no ViewModel,
 * UseCase, or Repository code changes. Implementations return domain [Disease]
 * objects; all DTO mapping is their private concern.
 */
interface HealthContentProvider {
    /** Stable identifier, e.g. "api-ninjas". Used for logging and cache keys. */
    val id: String

    /** A curated set of common conditions for the home screen. */
    suspend fun getPopular(): List<Disease>

    /** Free-text search. Returns an empty list when nothing matches. */
    suspend fun search(query: String): List<Disease>

    /** Full detail for one condition, or null if the source has no entry. */
    suspend fun getByName(name: String): Disease?
}
