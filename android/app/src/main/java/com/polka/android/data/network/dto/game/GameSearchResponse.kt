package com.polka.android.data.network.dto.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameSearchResponse(
    val games: List<GameSearchItem>,
    @SerialName("next_offset") val nextOffset: Int,
    @SerialName("has_next") val hasNext: Boolean,
)