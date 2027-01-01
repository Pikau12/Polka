package com.polka.android.data.network.dto.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParticipantDto(
    val id: Long? = null,
    @SerialName("user_id") val userId: Long? = null,
    val name: String? = null,
    val score: Int = 0,
    @SerialName("is_winner") val isWinner: Boolean,
)
