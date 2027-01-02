package com.polka.android.data.network.dto.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameSearchItem(
    val id: Long,                                     // 0 if the game came only from BGG
    @SerialName("bgg_id") val bggId: Long = 0,
    val name: String,
    @SerialName("year_published") val yearPublished: Int? = null,
)
