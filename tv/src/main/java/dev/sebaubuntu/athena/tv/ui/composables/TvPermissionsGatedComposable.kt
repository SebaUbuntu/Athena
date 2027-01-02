/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.tv.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.sebaubuntu.athena.common.R
import dev.sebaubuntu.athena.common.models.PermissionState
import dev.sebaubuntu.athena.common.ui.LocalPermissionsManager
import dev.sebaubuntu.athena.common.ui.composables.permissionDisplayString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun TvPermissionsGatedComposable(
    permissions: Array<String>,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    content: @Composable () -> Unit,
) {
    val permissionsManager = LocalPermissionsManager.current

    val permissionsWithState by permissionsManager.permissionsStateFlow(
        permissions
    ).collectAsStateWithLifecycle(null)

    TvPermissionsGatedComposable(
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
private fun TvPermissionsGatedComposable(
    permissionsWithState: Map<String, PermissionState>?,
    onRequestPermissions: (Array<String>) -> Unit,
    content: @Composable () -> Unit,
) {
    permissionsWithState?.also { stateMap ->
        when (stateMap.all { it.value == PermissionState.GRANTED }) {
            true -> content()

            false -> {
                val requestButtonFocusRequester = remember { FocusRequester() }
                val notGranted = stateMap.filter { it.value == PermissionState.NOT_GRANTED }

                LaunchedEffect(notGranted.isNotEmpty()) {
                    if (notGranted.isNotEmpty()) {
                        requestButtonFocusRequester.requestFocus()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 48.dp, vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        stateMap.filter {
                            it.value == PermissionState.DENIED
                        }.takeIf { it.isNotEmpty() }?.also { denied ->
                            Text(
                                text = stringResource(
                                    R.string.permissions_denied,
                                    denied.keys
                                        .map { permissionDisplayString(it) }
                                        .joinToString(),
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                            )
                        }

                        if (notGranted.isNotEmpty()) {
                            Text(
                                text = stringResource(
                                    R.string.permissions_not_granted,
                                    notGranted.keys
                                        .map { permissionDisplayString(it) }
                                        .joinToString(),
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                            )

                            Button(
                                onClick = {
                                    onRequestPermissions(notGranted.keys.toTypedArray())
                                },
                                modifier = Modifier.focusRequester(requestButtonFocusRequester),
                            ) {
                                Text(
                                    text = stringResource(R.string.request_permissions),
                                )
                            }
                        }
                    }
                }
            }
        }
    } ?: Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        TvProgressSpinner()
    }
}
