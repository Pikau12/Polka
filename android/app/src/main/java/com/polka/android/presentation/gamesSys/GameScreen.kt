package com.polka.android.presentation.gamesSys

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.polka.android.R
import com.polka.android.presentation.common.buttons.AddSessionButton
import com.polka.android.presentation.common.buttons.AddToCollectionButton
import com.polka.android.presentation.common.buttons.EditButton
import com.polka.android.presentation.common.dialogs.PhotoViewer
import com.polka.android.presentation.common.dialogs.RatingTipPopUp
import com.polka.android.presentation.common.layout.DescriptionBlock
import com.polka.android.presentation.common.layout.PhotoBlock
import com.polka.android.presentation.common.layout.GameRatingBlock
import com.polka.android.presentation.common.layout.MainGameInfoBlock
import com.polka.android.presentation.common.layout.TopBar
import com.polka.android.presentation.common.menus.GameRatingMenu

@Composable
fun GameScreen(
    navController: NavController,
    viewModel: GameViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.handleEvent(GameScreenEvent.onImagesSelected(uris))
        }
    }

    // Log the error only when the game changes
    LaunchedEffect(state.game) {
        val game = state.game
        if (game != null && !game.isUserCreated) {
            if (game.bggAverageRating == null ||
                game.polkaAverageRating == null ||
                game.bggAverageRatingColor == null ||
                game.polkaAverageRatingColor == null ||
                game.bggNumberOfRatings == null ||
                game.polkaNumberOfRatings == null
            ) {
                Log.e("Game screen error", "one of the rating fields of game is null when game is not user created")
            }
        }
    }

    Box {
        Image(
            painter = painterResource(R.drawable.collection_screen_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        state.game?.let { game ->
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopBar(
                        text = game.name,
                        navController = navController
                    ) {
                        if (!game.isInUserCollection) {
                            AddToCollectionButton {
                                viewModel.handleEvent(GameScreenEvent.onAddGameToCollectionClick)
                            }
                        } else {
                            AddSessionButton {
                                viewModel.handleEvent(GameScreenEvent.onAddSessionClick)
                            }
                        }

                        if (game.isActiveUserCreation) {
                            EditButton {
                                viewModel.handleEvent(GameScreenEvent.onEditClick)
                            }
                        }
                    }
                }
            ) { paddingValues ->
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.padding(paddingValues)
                    ) {
                        item {
                            MainGameInfoBlock(
                                image = game.gameImage,
                                releaseYear = game.releaseYear,
                                playerCount = game.playerCount,
                                bestPlayerCount = game.bestPlayerCount,
                                timeRange = game.timeRange,
                                averageSessionTime = game.averageSessionTime,
                                ageRestriction = game.ageRestriction,
                                weight = game.weight,
                                weightColor = game.weightColor,
                            )
                        }

                        if (game.shortDescription != null && game.description != null) {
                            item {
                                DescriptionBlock(
                                    state.isInDetailDescription,
                                    onClick = {
                                        viewModel.handleEvent(GameScreenEvent.onDescriptionClick)
                                    },
                                    shortDescription = game.shortDescription,
                                    fullDescription = game.description
                                )
                            }
                        }

                        if (!game.isUserCreated) {
                            item {
                                GameRatingBlock(
                                    bggAverageRating = game.bggAverageRating ?: "N/A",
                                    bggAverageRatingColor = game.bggAverageRatingColor
                                        ?: Color.Gray,
                                    polkaAverageRating = game.polkaAverageRating ?: "N/A",
                                    polkaAverageRatingColor = game.polkaAverageRatingColor
                                        ?: Color.Gray,
                                    bggNumberOfRatings = game.bggNumberOfRatings ?: "0",
                                    polkaNumberOfRatings = game.polkaNumberOfRatings ?: "0",
                                    userRating = game.userRating,
                                    userRatingColor = game.userRatingColor,
                                    onUserRatingClick = {
                                        viewModel.handleEvent(GameScreenEvent.onUserRatingClick)
                                    },
                                    isInCollection = game.isInUserCollection
                                )
                            }
                        }

                        if (game.isInUserCollection) {
                            item {
                                PhotoBlock(
                                    images = game.userImages,
                                    onAddPhotoClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onPhotoClick = { index ->
                                        viewModel.handleEvent(GameScreenEvent.onPhotoClick(index))
                                    }
                                )
                            }
                        }
                    }

                    // Blocking UI when images is saving
                    if (state.isSavingImages) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { /* snap up click */ }
                                .background(Color.Black.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            state.selectedPhotoIndex?.let { selectedPhotoIndex ->
                PhotoViewer(
                    images = game.userImages,
                    initialIndex = selectedPhotoIndex,
                    onDismiss = {
                        viewModel.handleEvent(GameScreenEvent.onPhotoViewerDismiss)
                    }
                )
            }

            GameRatingMenu(
                expanded = state.isRatingMenuOpen,
                onCancelClick = {
                    viewModel.handleEvent(GameScreenEvent.onRatingMenuCancel)
                },
                onTipClick = {
                    viewModel.handleEvent(GameScreenEvent.onRatingTipClick)
                },
                onDismissRequest = {
                    viewModel.handleEvent(GameScreenEvent.onRatingMenuClose)
                },
                onRatingListItemClick = { rating ->
                    viewModel.handleEvent(GameScreenEvent.onRatingChange(rating))
                },
                rating = game.userRating,
            )

            if (state.isRatingTipVisible) {
                RatingTipPopUp {
                    viewModel.handleEvent(GameScreenEvent.onRatingTipClose)
                }
            }
        }?: run {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* snap up click */ }
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.gameScreenEvent.collect {
            when (it) {
                is GameScreenEvent.onEditClick -> {
                    // TODO : go to GameCardScreen
                }
                else -> {} // TODO : add navigation
            }
        }
    }
}