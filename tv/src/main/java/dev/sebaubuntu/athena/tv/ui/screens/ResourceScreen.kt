/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.tv.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import androidx.tv.material3.darkColorScheme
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
import dev.sebaubuntu.athena.tv.ui.composables.TvFlowResultComposable
import dev.sebaubuntu.athena.tv.ui.composables.TvIcon
import dev.sebaubuntu.athena.tv.ui.composables.TvPermissionsGatedComposable

@Composable
fun ResourceScreen(
    resourceIdentifier: Resource.Identifier,
    onNavigateTo: (Resource.Identifier) -> Unit,
    onBack: () -> Unit,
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

    TvFlowResultComposable(
        flowResult = requiredPermissions,
    ) { permissions ->
        TvPermissionsGatedComposable(
            permissions = permissions,
        ) {
            val resource by viewModel.resource.collectAsStateWithLifecycle()

            TvFlowResultComposable(
                flowResult = resource,
            ) { resolvedResource ->
                when (resolvedResource) {
                    is Screen -> when (resolvedResource) {
                        is Screen.ItemListScreen -> {
                            if (resolvedResource.identifier == Resource.Identifier.ROOT) {
                                RootModulesGrid(
                                    screen = resolvedResource,
                                    onNavigateTo = onNavigateTo,
                                )
                            } else {
                                ItemListTvScreen(
                                    screen = resolvedResource,
                                    onNavigateTo = onNavigateTo,
                                )
                            }
                        }

                        is Screen.CardListScreen -> CardListTvScreen(
                            screen = resolvedResource,
                            onNavigateTo = onNavigateTo,
                        )

                        is Screen.DialogScreen -> DialogTvScreen(
                            screen = resolvedResource,
                            onBack = onBack,
                            onNavigateTo = onNavigateTo,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RootModulesGrid(
    screen: Screen.ItemListScreen,
    onNavigateTo: (Resource.Identifier) -> Unit,
) {
    val firstItemFocusRequester = remember { FocusRequester() }

    LaunchedEffect(screen.elements.isNotEmpty()) {
        if (screen.elements.isNotEmpty()) {
            firstItemFocusRequester.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 28.dp),
    ) {
        Text(
            text = screen.title.getString(),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 20.dp),
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .focusRestorer(firstItemFocusRequester),
            contentPadding = PaddingValues(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            itemsIndexed(
                items = screen.elements,
                key = { _, item -> item.name },
            ) { index, element ->
                ModuleGridCard(
                    element = element,
                    modifier = if (index == 0) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier
                    },
                    onNavigateTo = onNavigateTo,
                )
            }
        }
    }
}

@Composable
private fun ModuleGridCard(
    element: Element.Item,
    modifier: Modifier = Modifier,
    onNavigateTo: (Resource.Identifier) -> Unit,
) {
    Card(
        onClick = { element.navigateTo?.let(onNavigateTo) },
        modifier = modifier
            .fillMaxWidth()
            .height(124.dp),
        scale = CardDefaults.scale(focusedScale = 1.06f),
        border = CardDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            ),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                element.image?.let { image ->
                    TvIcon(
                        image = image,
                        contentDescription = element.title.getString(),
                        modifier = Modifier.size(28.dp),
                    )
                }

                Text(
                    text = element.title.getString(),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            element.value?.let { value ->
                Text(
                    text = value.getDisplayValue(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ItemListTvScreen(
    screen: Screen.ItemListScreen,
    onNavigateTo: (Resource.Identifier) -> Unit,
) {
    val firstItemFocusRequester = remember { FocusRequester() }

    LaunchedEffect(screen.elements.isNotEmpty()) {
        if (screen.elements.isNotEmpty()) {
            firstItemFocusRequester.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 28.dp),
    ) {
        Text(
            text = screen.title.getString(),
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
            itemsIndexed(
                items = screen.elements,
                key = { index, item -> "${item.name}_$index" },
            ) { index, element ->
                TvElementListItem(
                    element = element,
                    modifier = if (index == 0) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier
                    },
                    onNavigateTo = onNavigateTo,
                )
            }
        }
    }
}

@Composable
private fun CardListTvScreen(
    screen: Screen.CardListScreen,
    onNavigateTo: (Resource.Identifier) -> Unit,
) {
    val firstItemFocusRequester = remember { FocusRequester() }
    val hasFocusableItems = remember(screen.elements) {
        screen.elements.any { it.elements.isNotEmpty() }
    }

    LaunchedEffect(hasFocusableItems) {
        if (hasFocusableItems) {
            firstItemFocusRequester.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 28.dp),
    ) {
        Text(
            text = screen.title.getString(),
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
            var assignedFirstFocus = false
            screen.elements.forEachIndexed { cardIndex, card ->
                item(key = "card_header_${card.name}_$cardIndex") {
                    if (cardIndex > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Text(
                        text = card.title.getString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                itemsIndexed(
                    items = card.elements,
                    key = { itemIndex, item -> "card_${cardIndex}_${item.name}_$itemIndex" },
                ) { _, element ->
                    val isFirst = !assignedFirstFocus
                    if (isFirst) {
                        assignedFirstFocus = true
                    }
                    TvElementListItem(
                        element = element,
                        modifier = if (isFirst) {
                            Modifier.focusRequester(firstItemFocusRequester)
                        } else {
                            Modifier
                        },
                        onNavigateTo = onNavigateTo,
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogTvScreen(
    screen: Screen.DialogScreen,
    onBack: () -> Unit,
    onNavigateTo: (Resource.Identifier) -> Unit,
) {
    val firstItemFocusRequester = remember { FocusRequester() }

    LaunchedEffect(screen.elements.isNotEmpty()) {
        if (screen.elements.isNotEmpty()) {
            firstItemFocusRequester.requestFocus()
        }
    }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 420.dp, max = 640.dp)
                .heightIn(max = 520.dp)
                .padding(24.dp),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
            ) {
                Text(
                    text = screen.title.getString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                LazyColumn(
                    modifier = Modifier.focusRestorer(firstItemFocusRequester),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(
                        items = screen.elements,
                        key = { index, item -> "${item.name}_$index" },
                    ) { index, element ->
                        TvElementListItem(
                            element = element,
                            modifier = if (index == 0) {
                                Modifier.focusRequester(firstItemFocusRequester)
                            } else {
                                Modifier
                            },
                            onNavigateTo = onNavigateTo,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvElementListItem(
    element: Element.Item,
    modifier: Modifier = Modifier,
    onNavigateTo: (Resource.Identifier) -> Unit,
) {
    ListItem(
        selected = false,
        onClick = { element.navigateTo?.let(onNavigateTo) },
        modifier = modifier.fillMaxWidth(),
        headlineContent = {
            Text(
                text = element.title.getString(),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = element.value?.let { value ->
            {
                Text(
                    text = value.getDisplayValue(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        leadingContent = element.image?.let { image ->
            {
                TvIcon(
                    image = image,
                    contentDescription = element.title.getString(),
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        trailingContent = element.navigateTo?.let {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = element.title.getString(),
                )
            }
        },
    )
}

@Preview(device = Devices.TV_1080p)
@Composable
private fun RootModulesGridPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) {
            RootModulesGrid(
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
                        Element.Item(
                            name = "display",
                            title = "Display".asText(),
                            navigateTo = Resource.Identifier("display", emptyList()),
                            image = Image.Resource(
                                dev.sebaubuntu.athena.core.R.drawable.ic_display
                            ),
                            value = Value("Resolution, HDR, and refresh rates".asText()),
                        ),
                    ),
                ),
                onNavigateTo = {},
            )
        }
    }
}
