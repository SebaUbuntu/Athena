/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena

import com.google.android.material.color.DynamicColors
import dev.sebaubuntu.athena.common.AthenaApplication as CommonAthenaApplication

class AthenaApplication : CommonAthenaApplication() {
    override fun onCreate() {
        super.onCreate()

        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
