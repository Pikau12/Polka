package com.polka.android.presentation.common

import androidx.compose.ui.unit.dp
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

object UiConstants {
    val BANNER_DURATION: Duration = 3000.milliseconds
    val BANNER_ALPHA: Float = 0.5f

    val SESSION_TILE_SINGLE_ROW_HEIGHT = 50.dp
    val SESSION_TILE_TWO_ROWS_HEIGHT = 94.dp
    val SESSION_TILE_THREE_ROWS_HEIGHT = 138.dp

    val STROKE_SIZE = 3.dp

    val TOPBAR_GAP = 8.dp
    val TOPBAR_HEIGHT = 40.dp

    val BUTTON_SIZE = 40.dp
    val BUTTON_CORNER_RADIUS = 20.dp
    val BUTTON_ICON_SIZE = 24.dp

    val MAIN_CORNER_RADIUS = 16.dp
    val MAINGAMEINFOBLOCK_CARD_HEIGHT = 160.dp // TODO: safe remove with correct replacement
    val MAIN_GAME_IMAGE_HEIGHT = 140.dp

    val SMALL_ICON_SIZE = 20.dp
    val RELEASE_YEAR_ICON_SIZE = SMALL_ICON_SIZE
    val PLAYERS_COUNT_ICON_SIZE = SMALL_ICON_SIZE
    val TIME_RANGE_ICON_SIZE = 22.dp
    val AGE_RESTRICTION_ICON_SIZE = 22.dp
    val PLACE_ICON_SIZE = 22.dp
    val RATING_ICON_SIZE = SMALL_ICON_SIZE
    val WEIGHT_ICON_SIZE = SMALL_ICON_SIZE

    val SMALL_ICON_BACKGROUND_SIZE = 30.dp
    val SMALL_ICON_BACKGROUND_CORNER_RADIUS = 8.dp

    val SPACE_BETWEEN_RATING_AND_STAR_ICON = 3.dp

    val PHOTO_BLOCK_HEIGHT = 160.dp
    val PHOTO_BORDER_SIZE = 5.dp

    val CARD_MAIN_PADDING = 10.dp
    val CARD_MAIN_HORIZONTAL_GAP = 13.dp
    val CARD_MAIN_VERTICAL_GAP = 6.dp
    val TEXT_BLOCK_HORIZONTAL_GAP = 10.dp
    val TEXT_BLOCK_VERTICAL_GAP = 6.dp
    val TEXT_BLOCK_ADDITIONAL_HORIZONTAL_PADDING = 5.dp

    val ICON_WITH_TEXT_ROW_HORIZONTAL_GAP = 10.dp
}