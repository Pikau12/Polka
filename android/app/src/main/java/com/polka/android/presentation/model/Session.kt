package com.polka.android.presentation.model

import coil3.request.ImageRequest
import com.polka.android.data.model.Session
import com.polka.android.data.model.SessionParticipant

data class Session(
    val id: Long,
    val gameId: Long,
    val gameName: String,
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
        val nameOrUserName: String,
        val isWinner: Boolean = false,
        val score: String? = null,
        val status: Status = Status.ACCEPTED,
    ) {
        /**
         * ACCEPTED: takes part (friends and own sessions need no confirmation).
         * PENDING: another Polka user was added and has not answered yet.
         * DECLINED: the user refused, the player is shown as a plain name.
         */
        enum class Status { ACCEPTED, PENDING, DECLINED }
    }
}

fun Session.Status.toUiStatus() : com.polka.android.presentation.model.Session.Status{
    return com.polka.android.presentation.model.Session.Status.valueOf(this.name)
}

fun SessionParticipant.Status.toUiStatus() : com.polka.android.presentation.model.Session.SessionParticipant.Status{
    return com.polka.android.presentation.model.Session.SessionParticipant.Status.valueOf(this.name)
}