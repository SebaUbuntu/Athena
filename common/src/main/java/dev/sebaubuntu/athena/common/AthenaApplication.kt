/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.common

import android.app.Application
import dev.sebaubuntu.athena.common.repositories.PreferencesRepository
import dev.sebaubuntu.athena.common.utils.ModulesManager
import dev.sebaubuntu.athena.common.utils.PreferencesManager
import kotlinx.coroutines.MainScope

open class AthenaApplication : Application() {
    val coroutineScope = MainScope()

    val modulesManager by lazy { ModulesManager(this) }
    val preferencesManager by lazy { PreferencesManager.get(this) }

    // Repositories
    val preferencesRepository by lazy { PreferencesRepository(preferencesManager, coroutineScope) }
}
