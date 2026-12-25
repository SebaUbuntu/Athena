/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.core.models

import androidx.annotation.DrawableRes

/**
 * Something that can be drawn.
 */
sealed interface Image {
    /**
     * An Android Bitmap.
     */
    data class Bitmap(val bitmap: android.graphics.Bitmap) : Image

    /**
     * An Android Drawable.
     */
    data class Drawable(val drawable: android.graphics.drawable.Drawable) : Image

    /**
     * An Android drawable resource ID.
     */
    data class Resource(@DrawableRes val id: Int) : Image

    companion object {
        fun android.graphics.Bitmap.asImage() = Bitmap(this)
        fun android.graphics.drawable.Drawable.asImage() = Drawable(this)
        fun @receiver:DrawableRes Int.asImage() = Resource(this)
    }
}
