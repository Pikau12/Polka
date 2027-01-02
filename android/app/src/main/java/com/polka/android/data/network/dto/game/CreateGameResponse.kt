package com.polka.android.data.network.dto.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateGameResponse(
    @SerialName("game_id") val gameId: Long,
    val name: String,
)
