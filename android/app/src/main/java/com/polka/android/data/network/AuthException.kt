package com.polka.android.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

sealed class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class InvalidCredentials(cause: Throwable? = null) : AuthException("Invalid login or password", cause)
    class LoginTaken(cause: Throwable? = null) : AuthException("This login or email is already taken", cause)
    class InvalidRequest(cause: Throwable? = null) : AuthException("Invalid request", cause)
    class Network(cause: Throwable? = null) : AuthException("No connection to the server", cause)
    class Server(cause: Throwable? = null) : AuthException("Server error, try again later", cause)
    class NotAuthenticated : AuthException("You are not logged in")
    class Unknown(message: String = "Unknown error", cause: Throwable? = null) : AuthException(message, cause)
    class EmailNotVerified(val verificationId: String, cause: Throwable? = null) :
        AuthException("Email is not verified", cause)

    class InvalidVerificationCode(cause: Throwable? = null) :
        AuthException("Invalid or expired verification code", cause)

    class RateLimited(cause: Throwable? = null) : AuthException("Too many requests, try again later", cause)

    class EmailServiceUnavailable(cause: Throwable? = null) :
        AuthException("Email confirmation is temporarily unavailable", cause)

    class EmailDeliveryFailed(cause: Throwable? = null) :
        AuthException("Could not send the email, try again later", cause)

    override fun toString(): String = message ?: super.toString()
}

@Serializable
private data class ErrorBody(
    val error: String? = null,
    @SerialName("verification_id") val verificationId: String? = null,
)

private val errorJson = Json { ignoreUnknownKeys = true }

private fun HttpException.readErrorBody(): ErrorBody? {
    val raw = response()?.errorBody()?.string() ?: return null
    return runCatching { errorJson.decodeFromString<ErrorBody>(raw) }.getOrNull()
}

internal fun Throwable.toAuthException(): AuthException = when (this) {
    is AuthException -> this
    is HttpException -> {
        val body = readErrorBody()
        when (code()) {
            400 -> when (body?.error) {
                "invalid_email_verification" -> AuthException.InvalidVerificationCode(this)
                else -> AuthException.InvalidRequest(this)
            }
            401 -> AuthException.InvalidCredentials(this)
            403 -> {
                val id = body?.verificationId
                if (body?.error == "email_not_verified" && id != null) {
                    AuthException.EmailNotVerified(id, this)
                } else {
                    AuthException.Unknown("Unexpected response: 403", this)
                }
            }
            409 -> AuthException.LoginTaken(this)
            429 -> AuthException.RateLimited(this)
            502 -> AuthException.EmailDeliveryFailed(this)
            503 -> when (body?.error) {
                "email_verification_unavailable" -> AuthException.EmailServiceUnavailable(this)
                else -> AuthException.Server(this)
            }
            in 500..599 -> AuthException.Server(this)
            else -> AuthException.Unknown("Unexpected response: ${code()}", this)
        }
    }
    is IOException -> AuthException.Network(this)
    else -> AuthException.Unknown(cause = this)
}