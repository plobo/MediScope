package com.mediscope.ai.core.common

/**
 * Domain-level error taxonomy. The data layer maps low-level exceptions
 * (IOException, HttpException, …) onto these so the UI can render meaningful,
 * localised messages without knowing about Retrofit or OkHttp.
 */
sealed class AppError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    data object Network : AppError("No internet connection.")
    data object Timeout : AppError("The request timed out.")
    data class Http(val code: Int, val serverMessage: String?) :
        AppError("Server error ($code): ${serverMessage ?: "unknown"}")
    data object NotFound : AppError("No results found.")
    data object Unauthorized : AppError("Missing or invalid API key.")
    data class Unknown(val original: Throwable) : AppError(original.message ?: "Unexpected error.", original)
}
