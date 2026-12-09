package com.polka.android.presentation.model

import coil3.request.ImageRequest
import com.polka.android.data.model.SessionParticipant

data class SessionSummary (
    val sessionId: Long,
    val gameName: String,
    val gameImage: ImageRequest? = null,
    val date: String,
    val duration: String? = null,
    val place: String? = null,
    val players: List<String>? = null,
    val winners: Map<String, Boolean>? = null,
    val playersStatus: Map<String, SessionParticipant.Status>? = null,
)