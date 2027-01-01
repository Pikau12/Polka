package com.polka.android.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class                  ResendEmailRequest(
    @SerialName("verification_id") val verificationId: String,
)