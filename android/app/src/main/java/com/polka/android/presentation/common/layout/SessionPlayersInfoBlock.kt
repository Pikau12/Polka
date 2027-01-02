package com.polka.android.presentation.common.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.polka.android.R
import com.polka.android.presentation.common.UiConstants
import com.polka.android.presentation.common.icons.SmallIcon
import com.polka.android.presentation.model.Session
import com.polka.android.presentation.theme.PolkaCardDefaultColors
import com.polka.android.presentation.theme.PolkaPlayerBackground
import com.polka.android.presentation.theme.PolkaPlayersBackground
import com.polka.android.presentation.theme.PolkaTheme
import com.polka.android.presentation.theme.PolkaVPBackground
import com.polka.android.presentation.theme.PolkaWinnerBackground

@Composable
fun SessionPlayersInfoBlock(
    modifier: Modifier = Modifier,
    players: List<Session.SessionParticipant>,
){
    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(UiConstants.MAIN_CORNER_RADIUS),
        colors = PolkaCardDefaultColors
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(UiConstants.CARD_MAIN_PADDING),
            verticalArrangement = Arrangement.spacedBy(UiConstants.CARD_MAIN_VERTICAL_GAP)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                horizontalArrangement = Arrangement.spacedBy(UiConstants.ICON_WITH_TEXT_ROW_HORIZONTAL_GAP),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallIcon(
                    icon = R.drawable.players_icon,
                    iconSize = UiConstants.PLAYERS_ICON_SIZE,
                    backgroundColor = PolkaPlayersBackground
                )

                Text(
                    text = "Players",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            for (player in players) {
                HorizontalDivider(
                    thickness = UiConstants.MAIN_DIVIDER_SIZE,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalArrangement = Arrangement.spacedBy(UiConstants.ICON_WITH_TEXT_ROW_HORIZONTAL_GAP),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallIcon(
                        icon = R.drawable.player_icon,
                        iconSize = UiConstants.PLAYER_ICON_SIZE,
                        backgroundColor = PolkaPlayerBackground
                    )

                    Text(
                        text = player.nameOrUserName,
                        style = MaterialTheme.typography.titleSmall
                    )

                    if (player.isWinner){
                        SmallIcon(
                            icon = R.drawable.winner_icon,
                            iconSize = UiConstants.WINNER_ICON_SIZE,
                            backgroundColor = PolkaWinnerBackground
                        )

                        Text(
                            text = "Winner",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    player.score?.let {
                        SmallIcon(
                            icon = R.drawable.vp_icon,
                            iconSize = UiConstants.VP_ICON_SIZE,
                            backgroundColor = PolkaVPBackground
                        )

                        Text(
                            text = player.score,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun SessionPlayersInfoPreview(){
    PolkaTheme {
        SessionPlayersInfoBlock(
            players = listOf(Session.SessionParticipant(
                id = 0,
                userId = 0,
                nameOrUserName = "Uga Buga",
                isWinner = true,
                score = "20",
                status = Session.SessionParticipant.Status.ACCEPTED
            ),
                Session.SessionParticipant(
                    id = 0,
                    userId = 0,
                    nameOrUserName = "Buga Wreck",
                    isWinner = false,
                    score = "15",
                    status = Session.SessionParticipant.Status.ACCEPTED
                ),)
        )
    }
}