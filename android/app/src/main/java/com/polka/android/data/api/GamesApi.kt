package com.polka.android.data.api

import com.polka.android.data.network.dto.game.*
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.*

interface GamesApi {

    @GET("games/search")
    suspend fun searchGames(
        @Query("name") name: String,
        @Query("offset") offset: Int,
        @Query("limit") limit: Int,
        @Query("min_play_time_minutes") minPlayTimeMinutes: Int? = null,
        @Query("max_play_time_minutes") maxPlayTimeMinutes: Int? = null,
        @Query("min_age") minAge: Int? = null,
        @Query("available_count_players") availableCountPlayers: List<Int>? = null,
        @Query("min_weight") minWeight: Double? = null,
        @Query("max_weight") maxWeight: Double? = null,
        @Query("min_polka_rating") minPolkaRating: Double? = null,
        @Query("min_bgg_rating") minBggRating: Double? = null,
        @Query("mechanics") mechanics: List<String>? = null,
        @Query("categories") categories: List<String>? = null,
        @Query("publishers") publishers: List<String>? = null,
        @Query("designers") designers: List<String>? = null,
    ): GameSearchResponse

    @GET("games")
    suspend fun getGame(
        @Query("server_id") serverId: Long? = null,
        @Query("bgg_id") bggId: Long? = null,
    ): GameResponse

    @POST("games/create")
    suspend fun createGame(@Body request: CreateGameRequest): CreateGameResponse

    @GET("games/{id}/images")
    suspend fun getGameImages(@Path("id") gameId: Long): GameImagesResponse

    @Streaming
    @GET("games/{id}/images/{imageId}")
    suspend fun downloadGameImage(
        @Path("id") gameId: Long,
        @Path("imageId") imageId: Long,
    ): ResponseBody

    @Multipart
    @POST("games/{id}/images")
    suspend fun uploadGameImage(
        @Path("id") gameId: Long,
        @Part image: MultipartBody.Part,
    ): ImageUploadResponse

    @DELETE("games/{id}/images/{imageId}")
    suspend fun deleteGameImage(
        @Path("id") gameId: Long,
        @Path("imageId") imageId: Long,
    ): MessageResponse
}