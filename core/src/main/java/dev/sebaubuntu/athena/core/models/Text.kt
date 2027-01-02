/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.core.models

import android.content.Context
import androidx.annotation.StringRes

/**
 * Something that can be read.
 */
sealed interface Text {
    /**
     * A Kotlin CharSequence.
     */
    data class CharSequence(val charSequence: kotlin.CharSequence) : Text {
        override fun getString(context: Context) = charSequence.toString()
    }

    /**
     * A Kotlin String.
     */
    data class String(val string: kotlin.String) : Text {
        override fun getString(context: Context) = string
    }

    /**
     * An Android string resource ID.
     */
    class StringResource(
        @StringRes val id: Int,
        vararg val formatArgs: Any?,
    ) : Text {
        override fun getString(context: Context) = when (formatArgs.isEmpty()) {
            true -> context.getString(id)
            false -> context.getString(id, *formatArgs)
        }
    }

    /**
     * Get the string representation of the localized string.
     */
    fun getString(context: Context): kotlin.String

    companion object {
        fun kotlin.CharSequence.asText() = CharSequence(this)
        fun kotlin.String.asText() = String(this)
        fun @receiver:StringRes Int.asText(
            vararg formatArgs: Any?,
        ) = StringResource(this, *formatArgs)
    }
}
