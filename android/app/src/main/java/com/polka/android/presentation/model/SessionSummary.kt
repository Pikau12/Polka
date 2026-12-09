package com.polka.android.presentation.model

import coil3.request.ImageRequest

data class SessionSummary (
    val sessionId: Long,
    val gameName: String,
    val gameImage: ImageRequest? = null,
    val date: String,
    val duration: String? = null,
    val place: String? = null,
    val players: List<String>? = null,
    val playersStatus: Map<String, Status>? = null,
) {
    enum class Status {
        WINNER, NOT_WINNER, OTHER
    }
}