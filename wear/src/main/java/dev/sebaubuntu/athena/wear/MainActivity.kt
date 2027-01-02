/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import dev.sebaubuntu.athena.common.ui.LocalPermissionsManager
import dev.sebaubuntu.athena.common.utils.PermissionsManager
import dev.sebaubuntu.athena.wear.ui.AthenaWearApp

class MainActivity : ComponentActivity() {
    private val permissionsManager = PermissionsManager(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CompositionLocalProvider(LocalPermissionsManager provides permissionsManager) {
                AthenaWearApp()
            }
        }
    }
}
