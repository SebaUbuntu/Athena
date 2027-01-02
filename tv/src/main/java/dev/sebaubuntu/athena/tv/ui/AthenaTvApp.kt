/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.DrawerValue
import androidx.tv.material3.Icon
import androidx.tv.material3.NavigationDrawer
import androidx.tv.material3.NavigationDrawerItem
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import androidx.tv.material3.rememberDrawerState
import dev.sebaubuntu.athena.common.R
import dev.sebaubuntu.athena.common.models.NavDestination
import dev.sebaubuntu.athena.common.ui.LocalNavigationBackStack
import dev.sebaubuntu.athena.tv.ui.navigation.AthenaTvNavDisplay

@Composable
fun AthenaTvApp() {
    val navigationBackStack = LocalNavigationBackStack.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val currentDestination = navigationBackStack.lastOrNull()

    AthenaTvTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RectangleShape,
        ) {
            NavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 12.dp, vertical = 28.dp)
                            .selectableGroup(),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.CenterVertically
                        ),
                    ) {
                        NavigationDrawerItem(
                            selected = currentDestination is NavDestination.Resource,
                            onClick = {
                                navigationBackStack.clear()
                                navigationBackStack.add(NavDestination.DEFAULT)
                                drawerState.setValue(DrawerValue.Closed)
                            },
                            leadingContent = {
                                Icon(
                                    painter = painterResource(
                                        dev.sebaubuntu.athena.core.R.drawable.ic_perm_device_information,
                                    ),
                                    contentDescription = stringResource(R.string.app_name),
                                )
                            },
                        ) {
                            Text(text = stringResource(R.string.app_name))
                        }

                        NavigationDrawerItem(
                            selected = currentDestination == NavDestination.Settings,
                            onClick = {
                                if (currentDestination != NavDestination.Settings) {
                                    navigationBackStack.add(NavDestination.Settings)
                                }
                                drawerState.setValue(DrawerValue.Closed)
                            },
                            leadingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_settings),
                                    contentDescription = stringResource(R.string.settings),
                                )
                            },
                        ) {
                            Text(text = stringResource(R.string.settings))
                        }
                    }
                },
            ) {
                AthenaTvNavDisplay()
            }
        }
    }
}
