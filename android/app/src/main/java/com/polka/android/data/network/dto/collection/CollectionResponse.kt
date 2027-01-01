package com.polka.android.data.network.dto.collection

import kotlinx.serialization.Serializable

@Serializable
data class CollectionResponse(val games: List<CollectionGameDto>)