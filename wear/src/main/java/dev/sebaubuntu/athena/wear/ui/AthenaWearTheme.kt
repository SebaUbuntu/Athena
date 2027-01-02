/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.dynamicColorScheme
import dev.sebaubuntu.athena.common.viewmodels.ThemeViewModel

/**
 * Wear OS app theme.
 */
@Composable
fun AthenaWearTheme(content: @Composable () -> Unit) {
    val viewModel = viewModel<ThemeViewModel>()

    val dynamicColors by viewModel.dynamicColors.collectAsStateWithLifecycle()

    val colorScheme = if (dynamicColors) {
        dynamicColorScheme(LocalContext.current) ?: ColorScheme()
    } else {
        ColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
