/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.common.ext

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.sebaubuntu.athena.core.models.Text

/**
 * @see Text.getString
 */
@Composable
fun Text.getString() = getString(LocalContext.current)
