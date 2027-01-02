/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.common.ui.composables

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun permissionDisplayString(permission: String) = when (permission) {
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
