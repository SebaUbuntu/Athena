/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.tv.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import dev.sebaubuntu.athena.common.models.NavDestination
import dev.sebaubuntu.athena.common.ui.LocalNavigationBackStack
import dev.sebaubuntu.athena.tv.ui.screens.ResourceScreen
import dev.sebaubuntu.athena.tv.ui.screens.SettingsScreen

@Composable
fun AthenaTvNavDisplay() {
    val navigationBackStack = LocalNavigationBackStack.current

    val entryProvider = entryProvider {
        entry<NavDestination.Resource> {
            ResourceScreen(
                resourceIdentifier = it.identifier,
                onNavigateTo = { identifier ->
                    navigationBackStack.add(NavDestination.Resource(identifier))
                },
                onBack = {
                    if (navigationBackStack.size > 1) {
                        navigationBackStack.removeLastOrNull()
                    }
                },
            )
        }

        entry<NavDestination.Settings> {
            SettingsScreen()
        }
    }

    NavDisplay(
        backStack = navigationBackStack,
        entryProvider = entryProvider,
    )
}
