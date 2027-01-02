/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.core.graphics.drawable.toBitmap
import androidx.wear.compose.material3.Icon
import dev.sebaubuntu.athena.core.models.Image

@Composable
fun WearIcon(
    image: Image,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    when (image) {
        is Image.Bitmap -> Icon(
            bitmap = image.bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            tint = Color.Unspecified,
        )

        is Image.Drawable -> Icon(
            bitmap = image.drawable.toBitmap().asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            tint = Color.Unspecified,
        )

        is Image.Resource -> Icon(
            painter = painterResource(image.id),
            contentDescription = contentDescription,
            modifier = modifier,
        )
    }
}
