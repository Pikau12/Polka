package com.polka.android.presentation.sessionsSys

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.polka.android.R
import com.polka.android.presentation.common.buttons.EditButton
import com.polka.android.presentation.common.dialogs.CircularIndicatorOnScreen
import com.polka.android.presentation.common.dialogs.PhotoViewer
import com.polka.android.presentation.common.layout.MainSessionInfoBlock
import com.polka.android.presentation.common.layout.NoteBlock
import com.polka.android.presentation.common.layout.PhotoBlock
import com.polka.android.presentation.common.layout.SessionPlayersInfoBlock
import com.polka.android.presentation.common.layout.TopBar

@Composable
fun SessionScreen (
    navController: NavController,

    viewModel: SessionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    val lazyColumnState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.handleEvent(SessionScreenEvent.onImagesSelected(uris))
        }
    }

    Box {
        Image(
            painter = painterResource(R.drawable.sessions_screen_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        state.session?.let{
            val session = state.session!!

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopBar(
                        text = session.gameName,
                        navController = navController
                    ) {
                        EditButton {
                            viewModel.handleEvent(SessionScreenEvent.onEditClick)
                        }
                    }
                }
            ){ paddingValues ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    state = lazyColumnState,
                ) {
                    item {
                        MainSessionInfoBlock(
                            session.gameImageRequest,
                            startedAt = session.startedAt,
                            status = session.status,
                            playersCount = session.players.size,
                            duration = session.duration,
                            place = session.place,
                        )
                    }

                    item {
                        NoteBlock(
                            text = session.note
                        )
                    }

                    item {
                        SessionPlayersInfoBlock(
                            players = session.players
                        )
                    }

                    item {
                        PhotoBlock(
                            images = session.images,
                            onAddPhotoClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onPhotoClick = { index ->
                                viewModel.handleEvent(SessionScreenEvent.onPhotoClick(index))
                            }
                        )
                    }
                }

                state.selectedPhotoIndex?.let { selectedPhotoIndex ->
                    PhotoViewer(
                        images = session.images,
                        initialIndex = selectedPhotoIndex,
                        onDismiss = {
                            viewModel.handleEvent(SessionScreenEvent.onPhotoViewerDismiss)
                        }
                    )
                }
            }

            if (state.isSavingImages) {
                CircularIndicatorOnScreen(
                    text = "Images is saving"
                )
            }
        }?: run {
            CircularIndicatorOnScreen(
                "Session is loading"
            )
        }
    }
}