package com.polka.android.presentation.sessionsSys

import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.polka.android.data.usecase.sessions.AddSessionsImagesUseCase
import com.polka.android.data.usecase.sessions.ObserveSessionUseCase
import com.polka.android.presentation.common.UiConstants
import com.polka.android.presentation.model.Session
import com.polka.android.presentation.theme.PolkaErrorTextColor
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionState(
    val session: Session? = null,

    val isBannerVisible: Boolean = false,
    val bannerMessage: String? = null,
    val bannerTextColor: Color? = null,

    val selectedPhotoIndex: Int? = null,
    val isSavingImages: Boolean = false,
)

sealed class SessionScreenEvent{ // TODO make transfer to user screen when he/she is clicked as a player on this screen
    object onEditClick : SessionScreenEvent()

    data class onPhotoClick(val photoIndex: Int) : SessionScreenEvent()
    object onPhotoViewerDismiss : SessionScreenEvent()
    data class onImagesSelected(val uris: List<Uri>) : SessionScreenEvent()
}

@HiltViewModel
class SessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,

    private val addSessionsImagesUseCase: AddSessionsImagesUseCase,
    private val observeSessionUseCase: ObserveSessionUseCase,

) : ViewModel() {
    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    private val sessionId: Long = savedStateHandle.get<Long>("sessionId")
        ?: throw IllegalArgumentException("sessionId is required")

    private var bannerJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                observeSessionUseCase(sessionId)
                    .collect { session ->
                        _state.update { it.copy(session = session) }
                    }
            } catch (e: Exception) {
                showErrorBanner(e.message ?: "Failed to load session")
            }
        }
    }

    fun handleEvent(event: SessionScreenEvent){
        when(event) {
            SessionScreenEvent.onEditClick -> handlerOnEditClick()
            is SessionScreenEvent.onImagesSelected -> handleOnImagesSelected(event.uris)
            is SessionScreenEvent.onPhotoClick -> handleOnPhotoClick(event.photoIndex)
            SessionScreenEvent.onPhotoViewerDismiss -> handleOnPhotoViewerDismiss()
        }
    }

    private fun showErrorBanner(message: String) {
        bannerJob?.cancel()

        _state.update {
            it.copy(
                isBannerVisible = true,
                bannerMessage = message,
                bannerTextColor = PolkaErrorTextColor
            )
        }

        bannerJob = viewModelScope.launch {
            delay(UiConstants.BANNER_DURATION)
            _state.update {
                it.copy(
                    isBannerVisible = false,
                    bannerMessage = null,
                    bannerTextColor = null
                )
            }
        }
    }

    private fun handleOnImagesSelected(uris: List<Uri>) {
        if (uris.isEmpty()) return

        viewModelScope.launch {
            _state.update { it.copy(isSavingImages = true) }
            try {
                addSessionsImagesUseCase(sessionId, uris)
            } catch (e: Exception) {
                showErrorBanner(e.message ?: "Failed to save images")
            } finally {
                _state.update { it.copy(isSavingImages = false) }
            }
        }
    }

    private fun handleOnPhotoClick(photoIndex: Int) {
        _state.update { it.copy(selectedPhotoIndex = photoIndex) }
    }

    private fun handleOnPhotoViewerDismiss() {
        _state.update { it.copy(selectedPhotoIndex = null) }
    }

    private fun handlerOnEditClick(){
        // go to session card
    }
}