package com.polka.android.data.network.dto.collection

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameIdRequest(@SerialName("game_id") val gameId: Long)