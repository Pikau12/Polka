package com.polka.android.data.network.dto.game

import kotlinx.serialization.Serializable

@Serializable
data class GameImagesResponse(val images: List<ImageIdDto>)
