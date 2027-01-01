package com.polka.android.data.network.dto.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateSessionRequest(
    val note: String? = null,
    val place: String? = null,
    val status: SessionStatusDto? = null,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("finished_at") val finishedAt: String? = null,
    val participants: List<ParticipantDto>? = null,
)
