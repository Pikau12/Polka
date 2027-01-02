package com.polka.android.data.network

import retrofit2.HttpException
import java.io.IOException

internal fun Throwable.toApiException(): ApiException = when (this) {
    is ApiException -> this
    is HttpException -> when (code()) {
        400 -> ApiException.InvalidRequest(this)
        401 -> ApiException.Unauthorized(this)
        403 -> ApiException.Forbidden(this)
        404 -> ApiException.NotFound(this)
        409 -> ApiException.Conflict(this)
        in 500..599 -> ApiException.Server(this)
        else -> ApiException.Unknown("Unexpected response: ${code()}", this)
    }
    is IOException -> ApiException.Network(this)
    else -> ApiException.Unknown(cause = this)
}