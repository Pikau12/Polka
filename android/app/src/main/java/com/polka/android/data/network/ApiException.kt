package com.polka.android.data.network

sealed class ApiException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Network(cause: Throwable? = null) : ApiException("No connection to the server", cause)
    class Unauthorized(cause: Throwable? = null) : ApiException("Not authorized", cause)
    class Forbidden(cause: Throwable? = null) : ApiException("Access denied", cause)
    class NotFound(cause: Throwable? = null) : ApiException("Not found", cause)
    class Conflict(cause: Throwable? = null) : ApiException("Data conflict", cause)
    class InvalidRequest(cause: Throwable? = null) : ApiException("Invalid request", cause)
    class Server(cause: Throwable? = null) : ApiException("Server error", cause)
    class Unknown(message: String = "Unknown error", cause: Throwable? = null) : ApiException(message, cause)

    override fun toString(): String = message ?: super.toString()
}