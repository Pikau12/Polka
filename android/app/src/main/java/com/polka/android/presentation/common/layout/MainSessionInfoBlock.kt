package com.polka.android.presentation.common.layout

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.polka.android.R
import com.polka.android.presentation.common.UiConstants
import com.polka.android.presentation.common.UiConstants.MAIN_CORNER_RADIUS
import com.polka.android.presentation.common.UiConstants.MAIN_GAME_IMAGE_HEIGHT
import com.polka.android.presentation.common.UiConstants.PLACE_ICON_SIZE
import com.polka.android.presentation.common.UiConstants.PLAYERS_COUNT_ICON_SIZE
import com.polka.android.presentation.common.UiConstants.RELEASE_YEAR_ICON_SIZE
import com.polka.android.presentation.common.UiConstants.TIME_RANGE_ICON_SIZE
import com.polka.android.presentation.common.fields.IconWithTextRow
import com.polka.android.presentation.model.Session
import com.polka.android.presentation.theme.PolkaCardDefaultColors
import com.polka.android.presentation.theme.PolkaPlaceBackground
import com.polka.android.presentation.theme.PolkaPlayerCountBackground
import com.polka.android.presentation.theme.PolkaReleaseYearBackground
import com.polka.android.presentation.theme.PolkaTheme
import com.polka.android.presentation.theme.PolkaTimeRangeBackground

@Composable
fun MainSessionInfoBlock(
    gameImage: ImageRequest?,
    startedAt: String,
    status: Session.Status?,
    playersCount: Int?,
    duration: String?,
    place: String?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(MAIN_CORNER_RADIUS),
        colors = PolkaCardDefaultColors
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(UiConstants.CARD_MAIN_PADDING),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConstants.CARD_MAIN_HORIZONTAL_GAP)
        ){
            if (gameImage != null) {
                AsyncImage(
                    model = gameImage,
                    contentDescription = "Game image",
                    modifier = Modifier
                        .size(MAIN_GAME_IMAGE_HEIGHT)
                        .clip(RoundedCornerShape(MAIN_CORNER_RADIUS)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.ic_game_placeholder),
                    contentDescription = "Game image",
                    modifier = Modifier
                        .size(MAIN_GAME_IMAGE_HEIGHT)
                        .clip(RoundedCornerShape(MAIN_CORNER_RADIUS)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(UiConstants.CARD_MAIN_VERTICAL_GAP)
            ) {
                IconWithTextRow(
                    icon = R.drawable.calendar_icon,
                    iconSize = RELEASE_YEAR_ICON_SIZE,
                    text = "$startedAt${if (status != Session.Status.FINISHED) " (${status.toString()})" else ""}",
                    iconBackgroundColor = PolkaReleaseYearBackground
                )

                if (playersCount != null) {
                    IconWithTextRow(
                        icon = R.drawable.players_count_icon,
                        iconSize = PLAYERS_COUNT_ICON_SIZE,
                        text = "$playersCount player${if (playersCount > 1) "s" else ""} played",
                        iconBackgroundColor = PolkaPlayerCountBackground
                    )
                }

                if (duration != null) {
                    IconWithTextRow(
                        icon = R.drawable.time_range_icon,
                        iconSize = TIME_RANGE_ICON_SIZE,
                        text = "it took $duration",
                        iconBackgroundColor = PolkaTimeRangeBackground
                    )
                }

                if (place != null) {
                    IconWithTextRow(
                        icon = R.drawable.place_icon,
                        iconSize = PLACE_ICON_SIZE,
                        text = place,
                        iconBackgroundColor = PolkaPlaceBackground
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    name = "Full data"
)
@Composable
private fun MainSessionInfoBlockFullPreview() {
    PolkaTheme {
        Box(
            modifier = Modifier
                .size(400.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            MainSessionInfoBlock(
                gameImage = null,
                startedAt = "15.01.2024 13:30",
                status = Session.Status.FINISHED,
                playersCount = 4,
                duration = "1 h 2 m",
                place = "Moscow"
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = "Scheduled, no players/duration/place"
)
@Composable
private fun MainSessionInfoBlockScheduledPreview() {
    PolkaTheme {
        Box(
            modifier = Modifier
                .size(400.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            MainSessionInfoBlock(
                gameImage = null,
                startedAt = "20.02.2024 18:00",
                status = Session.Status.SCHEDULED,
                playersCount = null,
                duration = null,
                place = null
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = "Single player"
)
@Composable
private fun MainSessionInfoBlockSinglePlayerPreview() {
    PolkaTheme {
        Box(
            modifier = Modifier
                .size(400.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            MainSessionInfoBlock(
                gameImage = null,
                startedAt = "01.03.2024 10:00",
                status = Session.Status.STARTED,
                playersCount = 1,
                duration = "00:45:00",
                place = "Online"
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = "All variants column"
)
@Composable
private fun MainSessionInfoBlockAllVariantsPreview() {
    PolkaTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MainSessionInfoBlock(
                gameImage = null,
                startedAt = "15.01.2024 13:30",
                status = Session.Status.FINISHED,
                playersCount = 4,
                duration = "01:02:05",
                place = "Moscow"
            )
            MainSessionInfoBlock(
                gameImage = null,
                startedAt = "20.02.2024",
                status = Session.Status.SCHEDULED,
                playersCount = null,
                duration = null,
                place = null
            )
            MainSessionInfoBlock(
                gameImage = null,
                startedAt = "01.03.2024 10:00",
                status = Session.Status.STARTED,
                playersCount = 1,
                duration = "00:45:00",
                place = "Online"
            )
        }
    }
}