package com.polka.android.presentation.common.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.polka.android.presentation.common.UiConstants
import com.polka.android.presentation.theme.PolkaGameDescriptionBlockColors
import com.polka.android.presentation.theme.PolkaTheme

@Composable
fun NoteBlock(
    modifier: Modifier = Modifier,
    text: String
){
    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(UiConstants.MAIN_CORNER_RADIUS),
        colors = PolkaGameDescriptionBlockColors
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(UiConstants.TEXT_BLOCK_MAIN_PADDING),
            verticalArrangement = Arrangement.spacedBy(UiConstants.TEXT_BLOCK_VERTICAL_GAP)
        ) {
            Text(
                modifier = Modifier.padding(horizontal = UiConstants.TEXT_BLOCK_ADDITIONAL_HORIZONTAL_PADDING),
                text = "Note",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                modifier = Modifier.padding(horizontal = UiConstants.TEXT_BLOCK_ADDITIONAL_HORIZONTAL_PADDING),
                text = text,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 400)
@Composable
fun NoteBlockPreview() {
    PolkaTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            NoteBlock(
                text = "Decide the fate of the woodland as asymmetric factions fight for contrasting goals."
            )
        }
    }
}