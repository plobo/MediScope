package com.mediscope.ai.data.mapper

import com.mediscope.ai.core.common.AppError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Maps low-level exceptions onto the domain [AppError] taxonomy. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppError -> this
    is SocketTimeoutException -> AppError.Timeout
    is UnknownHostException -> AppError.Network
    is IOException -> AppError.Network
    is HttpException -> when (code()) {
        401, 403 -> AppError.Unauthorized
        404 -> AppError.NotFound
        else -> AppError.Http(code(), message())
    }
    is SerializationException -> AppError.Unknown(this)
    else -> AppError.Unknown(this)
}
