/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalScrollCaptureInProgress
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import dev.sebaubuntu.athena.common.R
import dev.sebaubuntu.athena.common.models.PermissionState
import dev.sebaubuntu.athena.common.ui.LocalPermissionsManager
import dev.sebaubuntu.athena.common.ui.composables.permissionDisplayString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun WearPermissionsGatedComposable(
    permissions: Array<String>,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    content: @Composable () -> Unit,
) {
    val permissionsManager = LocalPermissionsManager.current

    val permissionsWithState by permissionsManager.permissionsStateFlow(
        permissions
    ).collectAsStateWithLifecycle(null)

    WearPermissionsGatedComposable(
        permissionsWithState = permissionsWithState,
        onRequestPermissions = { missingPermissions ->
            coroutineScope.launch(Dispatchers.IO) {
                permissionsManager.requestPermissions(missingPermissions)
            }
        },
        content = content,
    )
}

@Composable
private fun WearPermissionsGatedComposable(
    permissionsWithState: Map<String, PermissionState>?,
    onRequestPermissions: (Array<String>) -> Unit,
    content: @Composable () -> Unit,
) {
    permissionsWithState?.also { stateMap ->
        when (stateMap.all { it.value == PermissionState.GRANTED }) {
            true -> content()

            false -> {
                val columnState = rememberTransformingLazyColumnState()
                val transformationSpec = rememberTransformationSpec()
                val scrollCaptureInProgress = LocalScrollCaptureInProgress.current

                val denied = stateMap.filter { it.value == PermissionState.DENIED }
                val notGranted = stateMap.filter { it.value == PermissionState.NOT_GRANTED }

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
                        if (denied.isNotEmpty()) {
                            item(key = "permissions_denied") {
                                Text(
                                    text = stringResource(
                                        R.string.permissions_denied,
                                        denied.keys
                                            .map { permissionDisplayString(it) }
                                            .joinToString(),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }

                        if (notGranted.isNotEmpty()) {
                            item(key = "permissions_not_granted") {
                                Text(
                                    text = stringResource(
                                        R.string.permissions_not_granted,
                                        notGranted.keys
                                            .map { permissionDisplayString(it) }
                                            .joinToString(),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }

                            item(key = "request_permissions") {
                                Button(
                                    onClick = {
                                        onRequestPermissions(notGranted.keys.toTypedArray())
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .transformedHeight(this, transformationSpec)
                                        .minimumVerticalContentPadding(
                                            ButtonDefaults.minimumVerticalListContentPadding
                                        ),
                                    transformation = SurfaceTransformation(transformationSpec),
                                    label = {
                                        Text(
                                            text = stringResource(R.string.request_permissions),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    } ?: ScreenScaffold {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}
