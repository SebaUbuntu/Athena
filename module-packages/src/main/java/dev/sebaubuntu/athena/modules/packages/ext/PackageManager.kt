/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.packages.ext

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build

fun PackageManager.getPackageInfo(
    packageName: String,
    flags: Long,
): PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    getPackageInfo(
        packageName,
        PackageManager.PackageInfoFlags.of(flags),
    )
} else {
    getPackageInfo(
        packageName,
        flags.toInt(),
    )
}

fun PackageManager.getInstalledPackages(
    flags: Long,
): List<PackageInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    getInstalledPackages(
        PackageManager.PackageInfoFlags.of(flags),
    )
} else {
    getInstalledPackages(
        flags.toInt(),
    )
}
