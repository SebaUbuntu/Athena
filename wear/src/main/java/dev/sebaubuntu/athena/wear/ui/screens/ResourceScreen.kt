/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.wear.ui.screens

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalScrollCaptureInProgress
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.itemsIndexed
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import dev.sebaubuntu.athena.common.R
import dev.sebaubuntu.athena.common.ext.getDisplayValue
import dev.sebaubuntu.athena.common.ext.getString
import dev.sebaubuntu.athena.common.viewmodels.ResourceViewModel
import dev.sebaubuntu.athena.core.models.Element
import dev.sebaubuntu.athena.core.models.Image
import dev.sebaubuntu.athena.core.models.Resource
import dev.sebaubuntu.athena.core.models.Screen
import dev.sebaubuntu.athena.core.models.Text.Companion.asText
import dev.sebaubuntu.athena.core.models.Value
import dev.sebaubuntu.athena.wear.ui.composables.WearFlowResultComposable
import dev.sebaubuntu.athena.wear.ui.composables.WearIcon
import dev.sebaubuntu.athena.wear.ui.composables.WearPermissionsGatedComposable

@Composable
fun ResourceScreen(
    resourceIdentifier: Resource.Identifier,
    onNavigateTo: (Resource.Identifier) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val viewModel = viewModel<ResourceViewModel>(
        key = resourceIdentifier.toUri().toString(),
    ) {
        ResourceViewModel(
            application = get(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY)!!,
            resourceIdentifier = resourceIdentifier,
        )
    }

    val requiredPermissions by viewModel.requiredPermissions.collectAsStateWithLifecycle()

    WearFlowResultComposable(
        flowResult = requiredPermissions,
    ) { permissions ->
        WearPermissionsGatedComposable(
            permissions = permissions,
        ) {
            val resource by viewModel.resource.collectAsStateWithLifecycle()

            WearFlowResultComposable(
                flowResult = resource,
            ) { resolvedResource ->
                when (resolvedResource) {
                    is Screen -> when (resolvedResource) {
                        is Screen.ItemListScreen -> ItemListWearScreen(
                            screen = resolvedResource,
                            showSettingsEdgeButton = resolvedResource.identifier == Resource.Identifier.ROOT,
                            onNavigateTo = onNavigateTo,
                            onOpenSettings = onOpenSettings,
                        )

                        is Screen.CardListScreen -> CardListWearScreen(
                            screen = resolvedResource,
                            onNavigateTo = onNavigateTo,
                        )

                        is Screen.DialogScreen -> DialogWearScreen(
                            screen = resolvedResource,
                            onNavigateTo = onNavigateTo,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemListWearScreen(
    screen: Screen.ItemListScreen,
    showSettingsEdgeButton: Boolean,
    onNavigateTo: (Resource.Identifier) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val columnState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val scrollCaptureInProgress = LocalScrollCaptureInProgress.current

    val listContent: @Composable (PaddingValues) -> Unit = { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            wearListHeaderItem(
                title = screen.title,
                transformationSpec = transformationSpec,
            )

            wearElementItems(
                elements = screen.elements,
                keyPrefix = "item",
                transformationSpec = transformationSpec,
                onNavigateTo = onNavigateTo,
            )
        }
    }

    if (showSettingsEdgeButton) {
        ScreenScaffold(
            scrollState = columnState,
            scrollIndicator = {
                if (!scrollCaptureInProgress) {
                    ScrollIndicator(state = columnState)
                }
            },
            edgeButton = {
                EdgeButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.scrollable(
                        columnState,
                        orientation = Orientation.Vertical,
                        reverseDirection = true,
                        overscrollEffect = rememberOverscrollEffect(),
                    ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = stringResource(R.string.settings),
                    )
                }
            },
        ) { contentPadding ->
            listContent(contentPadding)
        }
    } else {
        ScreenScaffold(
            scrollState = columnState,
            scrollIndicator = {
                if (!scrollCaptureInProgress) {
                    ScrollIndicator(state = columnState)
                }
            },
        ) { contentPadding ->
            listContent(contentPadding)
        }
    }
}

@Composable
private fun CardListWearScreen(
    screen: Screen.CardListScreen,
    onNavigateTo: (Resource.Identifier) -> Unit,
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
            wearListHeaderItem(
                title = screen.title,
                transformationSpec = transformationSpec,
            )

            screen.elements.forEachIndexed { cardIndex, card ->
                item(key = "card_header_${card.name}_$cardIndex") {
                    ListSubHeader(
                        modifier = Modifier
                            .transformedHeight(this, transformationSpec)
                            .minimumVerticalContentPadding(
                                ListHeaderDefaults.minimumTopListContentPadding,
                                ListHeaderDefaults.minimumBottomListContentPadding,
                            ),
                        transformation = SurfaceTransformation(transformationSpec),
                        label = {
                            Text(
                                text = card.title.getString(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }

                wearElementItems(
                    elements = card.elements,
                    keyPrefix = "card_$cardIndex",
                    transformationSpec = transformationSpec,
                    onNavigateTo = onNavigateTo,
                )
            }
        }
    }
}

@Composable
private fun DialogWearScreen(
    screen: Screen.DialogScreen,
    onNavigateTo: (Resource.Identifier) -> Unit,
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
            wearListHeaderItem(
                title = screen.title,
                transformationSpec = transformationSpec,
            )

            wearElementItems(
                elements = screen.elements,
                keyPrefix = "dialog",
                transformationSpec = transformationSpec,
                onNavigateTo = onNavigateTo,
            )
        }
    }
}

private fun TransformingLazyColumnScope.wearListHeaderItem(
    title: dev.sebaubuntu.athena.core.models.Text,
    transformationSpec: TransformationSpec,
) {
    item(key = "screen_header") {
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
                text = title.getString(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun TransformingLazyColumnScope.wearElementItems(
    elements: List<Element.Item>,
    keyPrefix: String,
    transformationSpec: TransformationSpec,
    onNavigateTo: (Resource.Identifier) -> Unit,
) {
    itemsIndexed(
        items = elements,
        key = { index, item -> "${keyPrefix}_${item.name}_$index" },
    ) { _, element ->
        val navigateTo = element.navigateTo
        if (navigateTo != null) {
            FilledTonalButton(
                onClick = { onNavigateTo(navigateTo) },
                modifier = Modifier
                    .fillMaxWidth()
                    .transformedHeight(this, transformationSpec)
                    .minimumVerticalContentPadding(
                        ButtonDefaults.minimumVerticalListContentPadding,
                    ),
                transformation = SurfaceTransformation(transformationSpec),
                icon = element.image?.let { image ->
                    {
                        WearIcon(
                            image = image,
                            contentDescription = element.title.getString(),
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                    }
                },
                label = {
                    Text(
                        text = element.title.getString(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                secondaryLabel = element.value?.let { value ->
                    {
                        Text(
                            text = value.getDisplayValue(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
            )
        } else {
            TitleCard(
                title = {
                    Text(
                        text = element.title.getString(),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .transformedHeight(this, transformationSpec)
                    .minimumVerticalContentPadding(
                        CardDefaults.minimumVerticalListContentPadding
                    ),
                transformation = SurfaceTransformation(transformationSpec),
            ) {
                element.value?.let { value ->
                    Text(
                        text = value.getDisplayValue(),
                    )
                }
            }
        }
    }
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun ItemListWearScreenPreview() {
    MaterialTheme {
        AppScaffold {
            ItemListWearScreen(
                screen = Screen.ItemListScreen(
                    identifier = Resource.Identifier.ROOT,
                    title = "Athena".asText(),
                    elements = listOf(
                        Element.Item(
                            name = "device",
                            title = "Device".asText(),
                            navigateTo = Resource.Identifier("device", emptyList()),
                            image = Image.Resource(
                                dev.sebaubuntu.athena.core.R.drawable.ic_perm_device_information
                            ),
                            value = Value("General device information".asText()),
                        ),
                        Element.Item(
                            name = "cpu",
                            title = "CPU".asText(),
                            navigateTo = Resource.Identifier("cpu", emptyList()),
                            image = Image.Resource(
                                dev.sebaubuntu.athena.core.R.drawable.ic_memory
                            ),
                            value = Value("Processor cores and architecture".asText()),
                        ),
                    ),
                ),
                showSettingsEdgeButton = true,
                onNavigateTo = {},
                onOpenSettings = {},
            )
        }
    }
}
