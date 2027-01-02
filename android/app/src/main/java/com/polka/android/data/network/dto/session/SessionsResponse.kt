package com.polka.android.data.network.dto.session

import kotlinx.serialization.Serializable

@Serializable
data class SessionsResponse(val sessions: List<SessionResponse>)