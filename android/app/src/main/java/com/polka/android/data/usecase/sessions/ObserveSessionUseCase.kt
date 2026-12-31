package com.polka.android.data.usecase.sessions

import com.polka.android.data.AuthRepository
import com.polka.android.data.GameRepository
import com.polka.android.data.SessionRepository
import com.polka.android.data.UserRepository
import com.polka.android.data.image.ImageRepository
import com.polka.android.data.model.Game
import com.polka.android.data.model.SessionParticipant
import com.polka.android.presentation.model.Session
import com.polka.android.presentation.model.toUiStatus
import jakarta.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class ObserveSessionUseCase @Inject constructor(
    private val gameRepository: GameRepository,
    private val sessionRepository: SessionRepository,
    private val mapper: SessionAndGameMapper,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(sessionId: Long): Flow<Session?> {
        return sessionRepository.observeSession(sessionId)
            .flatMapLatest { session ->
                if (session == null) {
                    flowOf<Session?>(null)
                } else {
                    val sessionParticipants = sessionRepository.getParticipants(sessionId)

                    gameRepository.observeGame(session.gameId)
                        .mapLatest { game ->
                            game?.let { mapper.map(session, sessionParticipants, it) }
                        }
                }
            }
    }
}

class SessionAndGameMapper @Inject constructor(
    private val imageRepository: ImageRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) {
    suspend fun map(
        session: com.polka.android.data.model.Session,
        sessionParticipants: List<SessionParticipant>,
        game: Game,
    ): Session {
        val activeUserId = authRepository.getCurrentUser().id

        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

        val durationInMillis = session.finishedAt?.let{
            Duration.ofMillis(session.finishedAt - session.startedAt)
        }

        val durationHours = durationInMillis?.let {
            durationInMillis.toHours()
        }

        val durationMinutes = durationHours?.let {
            durationHours % 60
        }

        return Session(
            id = session.id,
            gameId = game.id,
            gameName = game.name,
            isActiveUserCreated = activeUserId == session.creatorId,
            note = session.note,
            gameImageRequest = game.gameImage?.let { image -> imageRepository.toRequest(image) },
            images = emptyList(), //session.images.map { image -> imageRepository.toRequest(imageSource = ImageSource) }, // TODO
            startedAt = Instant.ofEpochMilli(session.startedAt)
                .atZone(ZoneId.systemDefault())
                .format(formatter),
            finishedAt = session.finishedAt?.let{ Instant.ofEpochMilli(it)
                .atZone(ZoneId.systemDefault())
                .format(formatter)},
            duration = durationInMillis?.let{
                "$durationHours h $durationMinutes m"
            },
            place = session.place,
            status = session.status.toUiStatus(),
            players = sessionParticipants.map {
                val userName = it.userId?.let{ userRepository.getUser(it)?.username }

                Session.SessionParticipant(
                    id = it.id,
                    userId = it.userId,
                    nameOrUserName = userName ?: it.name ?: "undefined name",
                    isWinner = it.isWinner,
                    score = it.score.toString(),
                    status = it.status.toUiStatus()
                )
            }
        )
    }
}

