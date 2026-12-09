package com.polka.android.presentation.gamesSys

import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.polka.android.data.usecase.collection.UpdateGameRatingUseCase
import com.polka.android.data.usecase.game.AddGameImagesUseCase
import com.polka.android.data.usecase.game.GetGameByIdUseCase
import com.polka.android.data.usecase.user.GetCurrentUserIdUseCase
import com.polka.android.presentation.common.UiConstants
import com.polka.android.presentation.model.CollectionItem
import com.polka.android.presentation.model.Game
import com.polka.android.presentation.theme.PolkaErrorTextColor
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameState(
    val game: Game? = null,

    val selectedPhotoIndex: Int? = null,
    val isSavingImages: Boolean = false,

    val isBannerVisible: Boolean = false,
    val bannerMessage: String? = null,
    val bannerTextColor: Color? = null,

    val draftRating: Int? = null,
    val isRatingMenuOpen: Boolean = false,
    val isRatingTipVisible: Boolean = false,

    val isInDetailDescription: Boolean = false,
)

sealed class GameScreenEvent {
    object onAddGameToCollectionClick : GameScreenEvent()
    object onAddSessionClick : GameScreenEvent()

    object onUserRatingClick : GameScreenEvent()
    data class onRatingChange(val rating: Int) : GameScreenEvent()
    object onRatingMenuCancel : GameScreenEvent()
    object onRatingMenuClose : GameScreenEvent()
    object onRatingTipClick : GameScreenEvent()
    object onRatingTipClose : GameScreenEvent()

    data class onPhotoClick(val photoIndex: Int) : GameScreenEvent()
    object onPhotoViewerDismiss : GameScreenEvent()
    data class onImagesSelected(val uris: List<Uri>) : GameScreenEvent()

    object onDescriptionClick : GameScreenEvent()
    object onEditClick : GameScreenEvent()
}

@HiltViewModel
class GameViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val updateGameRatingUseCase: UpdateGameRatingUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val getGameByIdUseCase: GetGameByIdUseCase,
    private val addGameImagesUseCase: AddGameImagesUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val gameId: Long = savedStateHandle.get<Long>("gameId")
        ?: throw IllegalArgumentException("gameId is required")

    private val _gameScreenEvent = MutableSharedFlow<GameScreenEvent>()
    val gameScreenEvent: SharedFlow<GameScreenEvent> = _gameScreenEvent.asSharedFlow()

    private var bannerJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                getGameByIdUseCase(gameId)
                    .collect { game ->
                        _state.update { it.copy(game = game) }
                    }
            } catch (e: Exception) {
                showErrorBanner(e.message ?: "Failed to load game")
            }
        }
    }

    fun handleEvent(event: GameScreenEvent) {
        when (event) {
            GameScreenEvent.onAddGameToCollectionClick -> handleOnAddGameToCollectionClick()
            GameScreenEvent.onAddSessionClick -> handleOnAddSessionClick()

            is GameScreenEvent.onRatingChange -> handleOnRatingChange(event.rating)
            GameScreenEvent.onRatingMenuCancel -> handleOnRatingMenuCancel()
            GameScreenEvent.onRatingMenuClose -> handleOnRatingMenuClose()
            GameScreenEvent.onRatingTipClick -> handleOnRatingTipClick()
            GameScreenEvent.onRatingTipClose -> handleOnRatingTipClose()
            GameScreenEvent.onUserRatingClick -> handleOnUserRatingClick()

            is GameScreenEvent.onPhotoClick -> handleOnPhotoClick(event.photoIndex)
            GameScreenEvent.onPhotoViewerDismiss -> handleOnPhotoViewerDismiss()
            is GameScreenEvent.onImagesSelected -> handleOnImagesSelected(event.uris)

            GameScreenEvent.onDescriptionClick -> handleOnDescriptionClick()
            GameScreenEvent.onEditClick -> handleOnEditClick()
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

    private fun handleOnAddGameToCollectionClick() {
        TODO()
    }

    private fun handleOnAddSessionClick() {
        // TODO : go to session card screen
        TODO()
    }

    private fun handleOnImagesSelected(uris: List<Uri>) {
        if (uris.isEmpty()) return

        viewModelScope.launch {
            _state.update { it.copy(isSavingImages = true) }
            try {
                addGameImagesUseCase(gameId, uris)
            } catch (e: Exception) {
                showErrorBanner(e.message ?: "Failed to save images")
            } finally {
                _state.update { it.copy(isSavingImages = false) }
            }
        }
    }

    private fun handleOnEditClick() {
        viewModelScope.launch {
            try {
                _gameScreenEvent.emit(GameScreenEvent.onEditClick)
            } catch (e: Exception) {
                showErrorBanner(e.message ?: "Failed to open edit screen")
            }
        }
    }

    private fun handleOnDescriptionClick() {
        _state.update {
            it.copy(isInDetailDescription = !state.value.isInDetailDescription)
        }
    }

    private fun handleOnPhotoClick(photoIndex: Int) {
        _state.update { it.copy(selectedPhotoIndex = photoIndex) }
    }

    private fun handleOnPhotoViewerDismiss() {
        _state.update { it.copy(selectedPhotoIndex = null) }
    }

    private fun handleOnRatingTipClick() {
        _state.update { it.copy(isRatingTipVisible = true) }
    }

    private fun handleOnRatingTipClose() {
        _state.update { it.copy(isRatingTipVisible = false) }
    }

    private fun handleOnUserRatingClick() {
        val currentRating = _state.value.game?.userRating
        _state.update {
            it.copy(
                isRatingMenuOpen = true,
                draftRating = currentRating
            )
        }
    }

    private fun handleOnRatingChange(rating: Int) {
        _state.update { it.copy(draftRating = rating) }
    }

    private fun handleOnRatingMenuCancel() {
        _state.update {
            it.copy(
                isRatingMenuOpen = false,
                draftRating = null
            )
        }
    }

    private fun handleOnRatingMenuClose() {
        val rating = _state.value.draftRating
        val gameId = _state.value.game?.id

        _state.update {
            it.copy(
                isRatingMenuOpen = false,
                draftRating = null
            )
        }

        if (gameId != null) {
            viewModelScope.launch {
                try {
                    updateGameRatingUseCase(
                        CollectionItem.Id(getCurrentUserIdUseCase(), gameId),
                        rating
                    )
                } catch (e: Exception) {
                    showErrorBanner(e.message ?: "Failed to update rating")
                }
            }
        }
    }
}