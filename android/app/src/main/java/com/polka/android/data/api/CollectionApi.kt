package com.polka.android.data.api

import com.polka.android.data.network.dto.collection.CollectionResponse
import com.polka.android.data.network.dto.collection.GameIdRequest
import kotlinx.serialization.json.JsonObject
import retrofit2.http.*

interface CollectionApi {

    @GET("collections/")
    suspend fun getCollection(): CollectionResponse

    @POST("collections/add")
    suspend fun addToCollection(@Body request: GameIdRequest): MessageResponse

    @HTTP(method = "DELETE", path = "collections/delete", hasBody = true)
    suspend fun removeFromCollection(@Body request: GameIdRequest)

    @PATCH("collections/{gameId}")
    suspend fun updateCollectionItem(
        @Path("gameId") gameId: Long,
        @Body body: JsonObject,
    )
}