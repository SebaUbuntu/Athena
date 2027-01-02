/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.wear.compose.navigation3.rememberSwipeDismissableSceneStrategy
import dev.sebaubuntu.athena.common.models.NavDestination
import dev.sebaubuntu.athena.common.ui.LocalNavigationBackStack
import dev.sebaubuntu.athena.wear.ui.screens.ResourceScreen
import dev.sebaubuntu.athena.wear.ui.screens.SettingsScreen

@Composable
fun AthenaWearNavDisplay() {
    val navigationBackStack = LocalNavigationBackStack.current
    val swipeDismissableSceneStrategy = rememberSwipeDismissableSceneStrategy<NavDestination>()

    val entryProvider = entryProvider {
        entry<NavDestination.Resource> {
            ResourceScreen(
                resourceIdentifier = it.identifier,
                onNavigateTo = { identifier ->
                    navigationBackStack.add(NavDestination.Resource(identifier))
                },
                onOpenSettings = {
                    if (navigationBackStack.lastOrNull() != NavDestination.Settings) {
                        navigationBackStack.add(NavDestination.Settings)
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
        onBack = {
            if (navigationBackStack.size > 1) {
                navigationBackStack.removeLastOrNull()
            }
        },
        sceneStrategies = listOf(swipeDismissableSceneStrategy),
        entryProvider = entryProvider,
    )
}
