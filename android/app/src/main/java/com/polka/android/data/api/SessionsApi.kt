package com.polka.android.data.api

import com.polka.android.data.network.dto.session.*
import retrofit2.http.*

interface SessionsApi {

    @POST("sessions")
    suspend fun createSession(@Body request: CreateSessionRequest): SessionResponse

    @GET("sessions")
    suspend fun getSessions(): SessionsResponse

    @GET("sessions/{id}")
    suspend fun getSession(@Path("id") id: Long): SessionResponse

    @PATCH("sessions/{id}")
    suspend fun updateSession(
        @Path("id") id: Long,
        @Body request: UpdateSessionRequest,
    ): SessionResponse

    @DELETE("sessions/{id}")
    suspend fun deleteSession(@Path("id") id: Long)
}