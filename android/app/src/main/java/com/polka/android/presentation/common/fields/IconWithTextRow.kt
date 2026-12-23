package com.polka.android.presentation.common.fields

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.polka.android.presentation.common.UiConstants
import com.polka.android.presentation.common.icons.SmallIcon

@Composable
fun IconWithTextRow(
    @DrawableRes icon: Int,
    iconSize: Dp,
    text: String,
    iconBackgroundColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiConstants.ICON_WITH_TEXT_ROW_HORIZONTAL_GAP),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SmallIcon(
            icon = icon,
            iconSize = iconSize,
            backgroundColor = iconBackgroundColor
        )

        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}