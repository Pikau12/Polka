package com.polka.android.presentation.common.buttons

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.polka.android.presentation.common.UiConstants

@Composable
fun AddPhotoButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    borderWidth: Dp = 5.dp
){
    Box(
        modifier = modifier
            .fillMaxHeight()
            .aspectRatio(1f)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(UiConstants.MAIN_CORNER_RADIUS)
            )
            .border(
                borderWidth,
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(UiConstants.MAIN_CORNER_RADIUS)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ){

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = "Add photo button",
                modifier = Modifier.size(70.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Add photo",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}