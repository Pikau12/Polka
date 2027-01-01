package com.polka.android.data.network.dto.collection

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CollectionGameDto(
    @SerialName("ID") val id: Long,
    @SerialName("BggID") val bggId: Long? = null,
    @SerialName("Name") val name: String,
    @SerialName("Description") val description: String? = null,
    @SerialName("YearPublished") val yearPublished: Int? = null,
    @SerialName("BggRating") val bggRating: Double? = null,
    @SerialName("PolkaRating") val polkaRating: Double? = null,
    @SerialName("BestCountPlayers") val bestCountPlayers: List<Int>? = null,
    @SerialName("AvailableCountPlayers") val availableCountPlayers: List<Int>? = null,
    @SerialName("MinPlayTimeMinutes") val minPlayTimeMinutes: Int? = null,
    @SerialName("MaxPlayTimeMinutes") val maxPlayTimeMinutes: Int? = null,
    @SerialName("MinAge") val minAge: Int? = null,
    @SerialName("Weight") val weight: Double? = null,
    @SerialName("CreatedAt") val createdAt: String,
    @SerialName("UpdatedAt") val updatedAt: String,
)