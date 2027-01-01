package com.polka.android.data.network.dto.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SessionStatusDto {
    @SerialName("scheduled") SCHEDULED,
    @SerialName("started") STARTED,
    @SerialName("finished") FINISHED,
    @SerialName("cancelled") CANCELLED,
}