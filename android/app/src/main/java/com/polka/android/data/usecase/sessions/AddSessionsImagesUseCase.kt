package com.polka.android.data.usecase.sessions

import android.net.Uri
import com.polka.android.data.SessionRepository
import com.polka.android.data.image.ImageRepository
import com.polka.android.data.image.ImageSource
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AddSessionsImagesUseCase @Inject constructor(
    private val imageRepository: ImageRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(sessionId: Long, uris: List<Uri>) {
        if (uris.isEmpty()) return

        val unsavedSources = uris.map { ImageSource.Unsaved(it) }

        withContext(Dispatchers.IO) {
            val savedImages = imageRepository.saveAll(unsavedSources)

            val session = sessionRepository.getSessionById(sessionId)
                ?: throw IllegalStateException("Session with id $sessionId not found")

            val updatedSession = session.copy(
                images = session.images + savedImages
            )

            val participants = sessionRepository.getParticipants(sessionId) // Maybe we should make additional session update method with no required participants in it

            sessionRepository.updateSession(updatedSession, participants)
        }
    }
}