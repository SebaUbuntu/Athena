/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalScrollCaptureInProgress
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.dynamicColorScheme
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import dev.sebaubuntu.athena.common.R
import dev.sebaubuntu.athena.common.ui.LocalPermissionsManager
import dev.sebaubuntu.athena.common.viewmodels.SettingsViewModel

@Composable
fun SettingsScreen() {
    val permissionsManager = LocalPermissionsManager.current

    val settingsViewModel = viewModel {
        SettingsViewModel(
            application = get(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY)!!,
            permissionsManager = permissionsManager,
        )
    }

    val dynamicColors by settingsViewModel.dynamicColors.collectAsStateWithLifecycle(
        initialValue = true,
    )
    val context = LocalContext.current
    val supportsDynamicColors = remember(context) {
        dynamicColorScheme(context) != null
    }

    SettingsScreenContent(
        supportsDynamicColors = supportsDynamicColors,
        dynamicColors = dynamicColors,
        onDynamicColorsChange = { enabled ->
            settingsViewModel.setPreferenceValue(settingsViewModel.dynamicColors, enabled)
        },
    )
}

@Composable
private fun SettingsScreenContent(
    supportsDynamicColors: Boolean,
    dynamicColors: Boolean,
    onDynamicColorsChange: (Boolean) -> Unit,
) {
    val columnState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val scrollCaptureInProgress = LocalScrollCaptureInProgress.current

    ScreenScaffold(
        scrollState = columnState,
        scrollIndicator = {
            if (!scrollCaptureInProgress) {
                ScrollIndicator(state = columnState)
            }
        },
    ) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "settings_header") {
                ListHeader(
                    modifier = Modifier
                        .transformedHeight(this, transformationSpec)
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                            ListHeaderDefaults.minimumBottomListContentPadding,
                        ),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    Text(
                        text = stringResource(R.string.settings),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (supportsDynamicColors) {
                item(key = "general_header") {
                    ListSubHeader(
                        modifier = Modifier
                            .transformedHeight(this, transformationSpec)
                            .minimumVerticalContentPadding(
                                ListHeaderDefaults.minimumTopListContentPadding,
                                ListHeaderDefaults.minimumBottomListContentPadding,
                            ),
                        transformation = SurfaceTransformation(transformationSpec),
                        label = {
                            Text(text = stringResource(R.string.settings_general))
                        },
                    )
                }

                item(key = "dynamic_colors") {
                    SwitchButton(
                        checked = dynamicColors,
                        onCheckedChange = onDynamicColorsChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec)
                            .minimumVerticalContentPadding(
                                ButtonDefaults.minimumVerticalListContentPadding,
                            ),
                        transformation = SurfaceTransformation(transformationSpec),
                        label = {
                            Text(
                                text = stringResource(R.string.dynamic_colors),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        secondaryLabel = {
                            Text(
                                text = stringResource(R.string.dynamic_colors_description),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }

            item(key = "about_header") {
                ListSubHeader(
                    modifier = Modifier
                        .transformedHeight(this, transformationSpec)
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                            ListHeaderDefaults.minimumBottomListContentPadding,
                        ),
                    transformation = SurfaceTransformation(transformationSpec),
                    label = {
                        Text(text = stringResource(R.string.about))
                    },
                )
            }

            item(key = "about_developer") {
                TitleCard(
                    title = {
                        Text(text = stringResource(R.string.about_developer))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec)
                        .minimumVerticalContentPadding(
                            CardDefaults.minimumVerticalListContentPadding
                        ),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    Text(text = stringResource(R.string.developer_name))
                }
            }

            item(key = "about_application") {
                TitleCard(
                    title = {
                        Text(text = stringResource(R.string.about_application))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec)
                        .minimumVerticalContentPadding(
                            CardDefaults.minimumVerticalListContentPadding
                        ),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    Text(text = stringResource(R.string.app_name))
                }
            }
        }
    }
}

@WearPreviewDevices
@Composable
private fun SettingsScreenPreview() {
    MaterialTheme {
        AppScaffold {
            SettingsScreenContent(
                supportsDynamicColors = true,
                dynamicColors = true,
                onDynamicColorsChange = {},
            )
        }
    }
}
