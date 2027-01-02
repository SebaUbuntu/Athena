/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.tv.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.RadioButton
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import dev.sebaubuntu.athena.common.R
import dev.sebaubuntu.athena.common.models.Theme
import dev.sebaubuntu.athena.common.ui.LocalPermissionsManager
import dev.sebaubuntu.athena.common.viewmodels.SettingsViewModel
import dev.sebaubuntu.athena.core.models.Result
import dev.sebaubuntu.athena.tv.ui.composables.TvProgressSpinner

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val permissionsManager = LocalPermissionsManager.current

    val settingsViewModel = viewModel {
        SettingsViewModel(
            application = get(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY)!!,
            permissionsManager = permissionsManager,
        )
    }

    val currentTheme by settingsViewModel.theme.collectAsStateWithLifecycle(Theme.SYSTEM)
    val exportDataStatus by settingsViewModel.exportDataStatus.collectAsStateWithLifecycle(null)

    var showThemeDialog by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    val firstItemFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        firstItemFocusRequester.requestFocus()
    }

    LaunchedEffect(exportDataStatus) {
        exportMessage = when (val status = exportDataStatus) {
            is SettingsViewModel.ExportDataStatus.Processing -> {
                context.getString(R.string.export_data_in_progress)
            }

            is SettingsViewModel.ExportDataStatus.PermissionsNotGranted -> {
                context.getString(R.string.export_data_missing_permissions)
            }

            is SettingsViewModel.ExportDataStatus.Done -> when (val result = status.result) {
                is Result.Success -> context.getString(R.string.export_data_success)
                is Result.Failure -> context.getString(
                    R.string.export_data_error,
                    result.error.name,
                )
            }

            null -> exportMessage
        }
    }

    val createJsonDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(settingsViewModel::exportData) }

    fun openLinkSafely(@StringRes linkStringResId: Int) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    context.getString(linkStringResId).toUri(),
                )
            )
        } catch (_: ActivityNotFoundException) {
            // TV devices may not have a web browser installed
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 28.dp),
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .focusRestorer(firstItemFocusRequester),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // General
            item(key = "header_general") {
                SettingsSectionHeader(titleStringResId = R.string.settings_general)
            }

            item(key = "pref_theme") {
                ListItem(
                    selected = false,
                    onClick = { showThemeDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(firstItemFocusRequester),
                    headlineContent = {
                        Text(text = stringResource(R.string.theme))
                    },
                    supportingContent = {
                        Text(text = stringResource(currentTheme.labelResId()))
                    },
                    trailingContent = {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = stringResource(R.string.theme),
                        )
                    },
                )
            }

            // Export data
            item(key = "header_export") {
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSectionHeader(titleStringResId = R.string.export_data)
            }

            item(key = "pref_export") {
                ListItem(
                    selected = false,
                    onClick = {
                        try {
                            createJsonDocumentLauncher.launch("data.json")
                        } catch (_: ActivityNotFoundException) {
                            exportMessage = context.getString(
                                R.string.export_data_error,
                                "UNSUPPORTED",
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    headlineContent = {
                        Text(text = stringResource(R.string.export_data))
                    },
                    supportingContent = {
                        Text(
                            text = exportMessage
                                ?: stringResource(R.string.export_data_description),
                        )
                    },
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.ic_data_object),
                            contentDescription = stringResource(R.string.export_data),
                        )
                    },
                )
            }

            // About
            item(key = "header_about") {
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSectionHeader(titleStringResId = R.string.about)
            }

            item(key = "about_developer") {
                ListItem(
                    selected = false,
                    onClick = { openLinkSafely(R.string.about_developer_github_link) },
                    modifier = Modifier.fillMaxWidth(),
                    headlineContent = {
                        Text(text = stringResource(R.string.about_developer))
                    },
                    supportingContent = {
                        Text(text = stringResource(R.string.developer_name))
                    },
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.ic_github),
                            contentDescription = stringResource(R.string.github),
                        )
                    },
                )
            }

            item(key = "about_application_website") {
                ListItem(
                    selected = false,
                    onClick = { openLinkSafely(R.string.about_application_website_link) },
                    modifier = Modifier.fillMaxWidth(),
                    headlineContent = {
                        Text(text = stringResource(R.string.about_application_website))
                    },
                    supportingContent = {
                        Text(text = stringResource(R.string.about_application_website_link))
                    },
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.ic_globe),
                            contentDescription = stringResource(R.string.about_application_website),
                        )
                    },
                )
            }

            item(key = "about_application_repository") {
                ListItem(
                    selected = false,
                    onClick = { openLinkSafely(R.string.about_application_repository_link) },
                    modifier = Modifier.fillMaxWidth(),
                    headlineContent = {
                        Text(text = stringResource(R.string.about_application_repository))
                    },
                    supportingContent = {
                        Text(text = stringResource(R.string.about_application_repository_link))
                    },
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.ic_github),
                            contentDescription = stringResource(R.string.about_application_repository),
                        )
                    },
                )
            }
        }
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = currentTheme,
            onDismiss = { showThemeDialog = false },
            onSelectTheme = { selectedTheme ->
                settingsViewModel.setPreferenceValue(settingsViewModel.theme, selectedTheme)
                showThemeDialog = false
            },
        )
    }

    if (exportDataStatus == SettingsViewModel.ExportDataStatus.Processing) {
        Dialog(onDismissRequest = {}) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier.padding(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    TvProgressSpinner(size = 36.dp, strokeWidth = 3.dp)
                    Text(
                        text = stringResource(R.string.export_data_in_progress),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(@StringRes titleStringResId: Int) {
    Text(
        text = stringResource(titleStringResId),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun ThemeSelectionDialog(
    currentTheme: Theme,
    onDismiss: () -> Unit,
    onSelectTheme: (Theme) -> Unit,
) {
    val selectedFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        selectedFocusRequester.requestFocus()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 360.dp, max = 520.dp)
                .padding(24.dp),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.theme),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                Theme.entries.forEach { themeOption ->
                    val isSelected = themeOption == currentTheme
                    ListItem(
                        selected = isSelected,
                        onClick = { onSelectTheme(themeOption) },
                        modifier = if (isSelected) {
                            Modifier
                                .fillMaxWidth()
                                .focusRequester(selectedFocusRequester)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                        headlineContent = {
                            Text(text = stringResource(themeOption.labelResId()))
                        },
                        trailingContent = {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                            )
                        },
                    )
                }
            }
        }
    }
}

@StringRes
private fun Theme.labelResId(): Int = when (this) {
    Theme.SYSTEM -> R.string.theme_system
    Theme.LIGHT -> R.string.theme_light
    Theme.DARK -> R.string.theme_dark
}
