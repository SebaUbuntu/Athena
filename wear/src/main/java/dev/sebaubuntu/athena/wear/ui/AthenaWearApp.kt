/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear.ui

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import dev.sebaubuntu.athena.wear.ui.navigation.AthenaWearNavDisplay

@Composable
fun AthenaWearApp() {
    AthenaWearTheme {
        AppScaffold {
            AthenaWearNavDisplay()
        }
    }
}
