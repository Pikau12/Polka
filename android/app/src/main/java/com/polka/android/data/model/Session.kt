package com.polka.android.data.model

import com.polka.android.data.image.ImageSource

data class Session(
    val id: Long = 0,
    val gameId: Long,
    val creatorId: Long?,

    val note: String = "",
    val images: List<ImageSource.Saved> = emptyList(),

    val startedAt: Long = System.currentTimeMillis(),
    val finishedAt: Long? = null,

    val place: String? = null,
    val status: Status = Status.FINISHED,

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    enum class Status { SCHEDULED, STARTED, FINISHED, CANCELLED }
}