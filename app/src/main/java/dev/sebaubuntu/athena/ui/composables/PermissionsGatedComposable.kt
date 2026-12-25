/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.ui.composables

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebaubuntu.athena.R
import dev.sebaubuntu.athena.models.PermissionState
import dev.sebaubuntu.athena.ui.LocalPermissionsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun PermissionsGatedComposable(
    permissions: Array<String>,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    paddingValues: PaddingValues = PaddingValues(),
    content: @Composable () -> Unit,
) {
    val permissionsManager = LocalPermissionsManager.current

    val permissionsWithState by permissionsManager.permissionsStateFlow(
        permissions
    ).collectAsStateWithLifecycle(null)

    PermissionsGatedComposable(
        permissionsWithState = permissionsWithState,
        paddingValues = paddingValues,
        onRequestPermissions = { permissions ->
            coroutineScope.launch(Dispatchers.IO) {
                permissionsManager.requestPermissions(permissions)
            }
        },
        content = content,
    )
}

@Composable
private fun PermissionsGatedComposable(
    permissionsWithState: Map<String, PermissionState>?,
    paddingValues: PaddingValues = PaddingValues(),
    onRequestPermissions: (Array<String>) -> Unit,
    content: @Composable () -> Unit,
) {
    permissionsWithState?.also { permissionsWithState ->
        when (permissionsWithState.all { it.value == PermissionState.GRANTED }) {
            true -> content()

            false -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    permissionsWithState.filter {
                        it.value == PermissionState.DENIED
                    }.takeIf { it.isNotEmpty() }?.also {
                        Text(
                            text = stringResource(
                                R.string.permissions_denied,
                                it.keys.mapPermissionsToString().joinToString(),
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }

                    permissionsWithState.filter {
                        it.value == PermissionState.NOT_GRANTED
                    }.takeIf { it.isNotEmpty() }?.also {
                        Text(
                            text = stringResource(
                                R.string.permissions_not_granted,
                                it.keys.mapPermissionsToString().joinToString(),
                            ),
                            textAlign = TextAlign.Center,
                        )

                        Button(
                            onClick = {
                                onRequestPermissions(it.keys.toTypedArray())
                            },
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.request_permissions),
                            )
                        }
                    }
                }
            }
        }
    } ?: LinearProgressIndicator(
        modifier = Modifier
            .fillMaxWidth()
            .padding(paddingValues),
    )
}

@Composable
private fun Iterable<String>.mapPermissionsToString() = map {
    permissionStringResource(it)
}

@Composable
private fun permissionStringResource(permission: String) = when (permission) {
    Manifest.permission.ACCESS_COARSE_LOCATION ->
        dev.sebaubuntu.athena.core.R.string.permission_ACCESS_COARSE_LOCATION

    Manifest.permission.ACCESS_WIFI_STATE ->
        dev.sebaubuntu.athena.core.R.string.permission_ACCESS_WIFI_STATE

    Manifest.permission.BLUETOOTH ->
        dev.sebaubuntu.athena.core.R.string.permission_BLUETOOTH

    Manifest.permission.BLUETOOTH_ADMIN ->
        dev.sebaubuntu.athena.core.R.string.permission_BLUETOOTH_ADMIN

    Manifest.permission.BLUETOOTH_CONNECT ->
        dev.sebaubuntu.athena.core.R.string.permission_BLUETOOTH_CONNECT

    Manifest.permission.CAMERA ->
        dev.sebaubuntu.athena.core.R.string.permission_CAMERA

    Manifest.permission.HIGH_SAMPLING_RATE_SENSORS ->
        dev.sebaubuntu.athena.core.R.string.permission_HIGH_SAMPLING_RATE_SENSORS

    Manifest.permission.INTERNET ->
        dev.sebaubuntu.athena.core.R.string.permission_INTERNET

    Manifest.permission.NFC ->
        dev.sebaubuntu.athena.core.R.string.permission_NFC

    Manifest.permission.READ_PHONE_STATE ->
        dev.sebaubuntu.athena.core.R.string.permission_READ_PHONE_STATE

    Manifest.permission.USE_BIOMETRIC ->
        dev.sebaubuntu.athena.core.R.string.permission_USE_BIOMETRIC

    @Suppress("DEPRECATION") Manifest.permission.USE_FINGERPRINT ->
        dev.sebaubuntu.athena.core.R.string.permission_USE_FINGERPRINT

    Manifest.permission.UWB_RANGING ->
        dev.sebaubuntu.athena.core.R.string.permission_UWB_RANGING

    else -> null
}?.let { stringResource(it) } ?: permission
