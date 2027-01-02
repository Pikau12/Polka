package com.polka.android.data.network

import kotlin.coroutines.cancellation.CancellationException

internal suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e.toApiException())
    }