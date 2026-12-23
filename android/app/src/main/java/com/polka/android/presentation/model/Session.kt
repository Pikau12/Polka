package com.polka.android.presentation.model

import coil3.request.ImageRequest

data class Session(
    val id: Long,
    val gameId: Long,
    val isActiveUserCreated: Boolean = true, // edit is available or not

    val note: String = "",

    val gameImageRequest: ImageRequest?,
    val images: List<ImageRequest>,

    val startedAt: String,
    val finishedAt: String?,
    val duration: String?,

    val place: String? = null,
    val status: Status = Status.FINISHED,

    val players: List<SessionParticipant>,
) {
    enum class Status {
        SCHEDULED, STARTED, FINISHED, CANCELLED;

        override fun toString(): String = name.lowercase()
    }

    data class SessionParticipant(
        val id: Long,
        val userId: Long?,
        val name: String?,
        val isWinner: Boolean = false,
        val score: Double? = null,
        val status: Status = Status.ACCEPTED,
    ) {
        init {
            require(userId != null || !name.isNullOrBlank()) {
                "A participant must be either a user or have a name"
            }
        }

        /**
         * ACCEPTED: takes part (friends and own sessions need no confirmation).
         * PENDING: another Polka user was added and has not answered yet.
         * DECLINED: the user refused, the player is shown as a plain name.
         */
        enum class Status { ACCEPTED, PENDING, DECLINED }
    }
}