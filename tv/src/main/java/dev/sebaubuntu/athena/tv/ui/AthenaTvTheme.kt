/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.tv.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import androidx.tv.material3.lightColorScheme
import dev.sebaubuntu.athena.common.models.Theme
import dev.sebaubuntu.athena.common.viewmodels.ThemeViewModel

/**
 * TV app theme.
 */
@Composable
fun AthenaTvTheme(content: @Composable () -> Unit) {
    val viewModel = viewModel<ThemeViewModel>()

    val theme by viewModel.theme.collectAsStateWithLifecycle()

    val colorScheme = when (theme) {
        Theme.SYSTEM -> when (isSystemInDarkTheme()) {
            true -> darkColorScheme()
            false -> lightColorScheme()
        }

        Theme.LIGHT -> lightColorScheme()

        Theme.DARK -> darkColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
