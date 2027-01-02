/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.compositionLocalOf

val LocalSnackbarHostState: CompositionLocal<SnackbarHostState> = compositionLocalOf(
    defaultFactory = ::SnackbarHostState
)
