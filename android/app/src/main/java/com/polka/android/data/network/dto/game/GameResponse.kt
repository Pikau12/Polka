package com.polka.android.data.network.dto.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameResponse(
    @SerialName("server_id") val serverId: Long,
    @SerialName("bgg_id") val bggId: Long? = null,    // null for locally created games
    val name: String,
    val description: String? = null,
    @SerialName("year_published") val yearPublished: Int = 0,   // 0 means unknown
    @SerialName("bgg_rating") val bggRating: Double? = null,
    @SerialName("polka_rating") val polkaRating: Double? = null,
    @SerialName("best_count_players") val bestCountPlayers: List<Int>? = null,
    @SerialName("available_count_players") val availableCountPlayers: List<Int>? = null,
    @SerialName("min_play_time_minutes") val minPlayTimeMinutes: Int? = null,
    @SerialName("max_play_time_minutes") val maxPlayTimeMinutes: Int? = null,
    @SerialName("min_age") val minAge: Int? = null,
    val weight: Double? = null,
)
