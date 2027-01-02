package com.polka.android.data.network.dto.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SessionResponse(
    val id: Long,
    @SerialName("game_id") val gameId: Long,
    @SerialName("creator_id") val creatorId: Long,
    val note: String? = null,
    val place: String? = null,
    val status: SessionStatusDto,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("finished_at") val finishedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    val participants: List<ParticipantDto> = emptyList(),
)
