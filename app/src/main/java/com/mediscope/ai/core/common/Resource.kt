package com.mediscope.ai.core.common

/**
 * A typed wrapper for the outcome of an operation that can succeed with data,
 * fail with a [Throwable], or be in progress.
 *
 * Used across the data and domain layers so callers can react to every state
 * without leaking exceptions or nullable sentinels.
 */
sealed interface Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val throwable: Throwable, val cachedData: Any? = null) : Resource<Nothing>
    data object Loading : Resource<Nothing>

    val dataOrNull: T?
        get() = (this as? Success)?.data
}

inline fun <T, R> Resource<T>.map(transform: (T) -> R): Resource<R> = when (this) {
    is Resource.Success -> Resource.Success(transform(data))
    is Resource.Error -> this
    Resource.Loading -> Resource.Loading
}
