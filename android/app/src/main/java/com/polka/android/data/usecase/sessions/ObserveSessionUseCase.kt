package com.polka.android.data.usecase.sessions

import coil3.decode.ImageSource
import com.polka.android.data.AuthRepository
import com.polka.android.data.GameRepository
import com.polka.android.data.SessionRepository
import com.polka.android.data.image.ImageRepository
import com.polka.android.presentation.model.Session
import jakarta.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import java.time.Duration
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.Instant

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
                    gameRepository.observeGame(session.gameId)
                        .mapLatest { game ->
                            game?.let { mapper.map(session, it) }
                        }
                }
            }
    }
}

class SessionAndGameMapper @Inject constructor(
    private val imageRepository: ImageRepository,
    private val authRepository: AuthRepository,
) {
    suspend fun map(
        session: com.polka.android.data.model.Session,
        game: com.polka.android.data.model.Game,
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
            status = Session.Status.FINISHED, //session.status, // TODO
            players = emptyList(), // TODO
            gameName = game.name
        )
    }
}

