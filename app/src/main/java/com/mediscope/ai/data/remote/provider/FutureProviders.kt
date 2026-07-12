package com.mediscope.ai.data.remote.provider

import com.mediscope.ai.domain.model.Disease
import javax.inject.Inject

/**
 * Placeholder implementations for future data sources named in the spec.
 * Each already satisfies [HealthContentProvider], so activating one is purely a
 * `ProviderModule` binding change plus filling in the network calls — no changes
 * ripple into the domain or UI layers.
 */

class OpenFDAProvider @Inject constructor() : HealthContentProvider {
    override val id: String = "openfda"
    override suspend fun getPopular(): List<Disease> = emptyList()
    override suspend fun search(query: String): List<Disease> = emptyList()
    override suspend fun getByName(name: String): Disease? = null
}

class WHOProvider @Inject constructor() : HealthContentProvider {
    override val id: String = "who"
    override suspend fun getPopular(): List<Disease> = emptyList()
    override suspend fun search(query: String): List<Disease> = emptyList()
    override suspend fun getByName(name: String): Disease? = null
}

class NIHProvider @Inject constructor() : HealthContentProvider {
    override val id: String = "nih"
    override suspend fun getPopular(): List<Disease> = emptyList()
    override suspend fun search(query: String): List<Disease> = emptyList()
    override suspend fun getByName(name: String): Disease? = null
}
