/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.display

import android.content.Context
import android.hardware.display.DeviceProductInfo
import android.hardware.display.DisplayManager
import android.hardware.input.InputManager
import android.os.Build
import android.view.Display
import androidx.annotation.RequiresApi
import dev.sebaubuntu.athena.core.models.Element
import dev.sebaubuntu.athena.core.models.Error
import dev.sebaubuntu.athena.core.models.Image.Companion.asImage
import dev.sebaubuntu.athena.core.models.Module
import dev.sebaubuntu.athena.core.models.Resource
import dev.sebaubuntu.athena.core.models.Result
import dev.sebaubuntu.athena.core.models.Screen
import dev.sebaubuntu.athena.core.models.Text.Companion.asText
import dev.sebaubuntu.athena.core.models.Value
import dev.sebaubuntu.athena.modules.display.ext.displayFlow
import dev.sebaubuntu.athena.modules.display.ext.displaysFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest

class DisplayModule(context: Context) : Module {
    class Factory : Module.Factory {
        override fun create(context: Context) = DisplayModule(context)
    }

    private val displayManager = context.getSystemService(DisplayManager::class.java)!!

    private val inputManager = context.getSystemService(InputManager::class.java)!!

    override val id = "display"

    override val name = R.string.section_display_name.asText()

    override val description = R.string.section_display_description.asText()

    override val icon = dev.sebaubuntu.athena.core.R.drawable.ic_display.asImage()

    override val requiredPermissions = arrayOf<String>()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun resolve(identifier: Resource.Identifier) = when (identifier.path.firstOrNull()) {
        null -> displayManager.displaysFlow().mapLatest { displays ->
            val screen = Screen.ItemListScreen(
                identifier = identifier,
                title = name,
                elements = displays.map { display ->
                    Element.Item(
                        name = "${display.displayId}",
                        title = R.string.display_title.asText(display.displayId),
                        navigateTo = identifier / "${display.displayId}",
                        image = dev.sebaubuntu.athena.core.R.drawable.ic_display
                            .asImage(),
                        value = Value(display.name),
                    )
                },
            )

            Result.Success(screen)
        }

        else -> when (identifier.path.getOrNull(1)) {
            null -> identifier.path.first().toIntOrNull()?.let { displayId ->
                displayManager.displayFlow(displayId).mapLatest { display ->
                    val screen = display?.getScreen(
                        identifier = identifier,
                    )

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }
            } ?: flowOf(Result.Failure(Error.NOT_FOUND))

            else -> flowOf(Result.Failure(Error.NOT_FOUND))
        }
    }

    private fun Display.getScreen(
        identifier: Resource.Identifier,
    ) = Screen.CardListScreen(
        identifier = identifier,
        title = R.string.display_title.asText(displayId),
        elements = listOfNotNull(
            Element.Card(
                name = "general",
                title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                elements = listOfNotNull(
                    Element.Item(
                        name = "id",
                        title = R.string.display_id.asText(),
                        value = Value(displayId),
                    ),
                    Element.Item(
                        name = "name",
                        title = R.string.display_name.asText(),
                        value = Value(name),
                    ),
                    *if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        deviceProductInfo?.let { deviceProductInfo ->
                            listOfNotNull(
                                deviceProductInfo.name?.let {
                                    Element.Item(
                                        name = "product_name",
                                        title = R.string.display_product_name.asText(),
                                        value = Value(it),
                                    )
                                },
                                Element.Item(
                                    name = "manufacturer_pnp_id",
                                    title = R.string.display_manufacturer_pnp_id.asText(),
                                    value = Value(deviceProductInfo.manufacturerPnpId),
                                ),
                                Element.Item(
                                    name = "manufacturer_product_id",
                                    title = R.string.display_manufacturer_product_id.asText(),
                                    value = Value(deviceProductInfo.productId),
                                ),
                                deviceProductInfo.modelYear.takeIf { it != -1 }?.let {
                                    Element.Item(
                                        name = "model_year",
                                        title = R.string.display_model_year.asText(),
                                        value = Value(it),
                                    )
                                },
                                deviceProductInfo.manufactureWeek.takeIf { it != -1 }?.let {
                                    Element.Item(
                                        name = "manufacture_week",
                                        title = R.string.display_manufacture_week.asText(),
                                        value = Value(it),
                                    )
                                },
                                deviceProductInfo.manufactureYear.takeIf { it != -1 }?.let {
                                    Element.Item(
                                        name = "manufacture_year",
                                        title = R.string.display_manufacture_year.asText(),
                                        value = Value(it),
                                    )
                                },
                                Element.Item(
                                    name = "connection_to_sink_type",
                                    title = R.string.display_connection_to_sink_type.asText(),
                                    value = Value(
                                        deviceProductInfo.connectionToSinkType,
                                        connectionToSinkTypeToStringResId,
                                    ),
                                ),
                            ).toTypedArray()
                        }.orEmpty()
                    } else {
                        arrayOf()
                    },
                    Element.Item(
                        name = "is_valid",
                        title = R.string.display_is_valid.asText(),
                        value = Value(isValid),
                    ),
                    Element.Item(
                        name = "flags",
                        title = R.string.display_flags.asText(),
                        value = Value.Bitmask(
                            value = flags,
                            valueToStringResId = mapOf(
                                Display.FLAG_SUPPORTS_PROTECTED_BUFFERS to R.string.display_flag_supports_protected_buffers,
                                Display.FLAG_SECURE to R.string.display_flag_secure,
                                Display.FLAG_PRIVATE to R.string.display_flag_private,
                                Display.FLAG_PRESENTATION to R.string.display_flag_presentation,
                                Display.FLAG_ROUND to R.string.display_flag_round,
                                1 shl 5 to R.string.display_flag_can_show_with_insecure_keyguard,
                                1 shl 6 to R.string.display_flag_should_show_system_decorations,
                                1 shl 7 to R.string.display_flag_trusted,
                                1 shl 8 to R.string.display_flag_own_display_group,
                                1 shl 9 to R.string.display_flag_always_unlocked,
                                1 shl 10 to R.string.display_flag_touch_feedback_disabled,
                                1 shl 11 to R.string.display_flag_own_focus,
                                1 shl 12 to R.string.display_flag_steal_top_focus_disabled,
                                1 shl 13 to R.string.display_flag_rear,
                                1 shl 14 to R.string.display_flag_rotates_with_content,
                                1 shl 15 to R.string.display_flag_allows_content_mode_switch,
                                1 shl 30 to R.string.display_flag_scaling_disabled,
                            ),
                        ),
                    ),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Element.Item(
                            name = "is_hdr",
                            title = R.string.display_is_hdr.asText(),
                            value = Value(isHdr),
                        )
                    } else {
                        null
                    },
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Element.Item(
                            name = "is_wide_color_gamut",
                            title = R.string.display_is_wide_color_gamut.asText(),
                            value = Value(isWideColorGamut),
                        )
                    } else {
                        null
                    },
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        preferredWideGamutColorSpace?.let {
                            Element.Item(
                                name = "preferred_wcg_color_space",
                                title = R.string.display_preferred_wcg_color_space.asText(),
                                value = Value(it.name),
                            )
                        }
                    } else {
                        null
                    },
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        Element.Item(
                            name = "is_minimal_post_processing_supported",
                            title = R.string.display_is_minimal_post_processing_supported.asText(),
                            value = Value(isMinimalPostProcessingSupported),
                        )
                    } else {
                        null
                    },
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        inputManager.getHostUsiVersion(this)?.let {
                            Element.Item(
                                name = "host_usi_version",
                                title = R.string.display_host_usi_version.asText(),
                                value = Value(
                                    "${it.majorVersion}.${it.minorVersion}",
                                ),
                            )
                        }
                    } else {
                        null
                    },
                ),
            ),
            *mode.let { currentMode ->
                supportedModes.map {
                    Element.Card(
                        name = "mode_${it.modeId}",
                        title = when (it == currentMode) {
                            true -> R.string.display_mode_active
                            false -> R.string.display_mode_not_active
                        }.asText(it.modeId),
                        elements = listOfNotNull(
                            Element.Item(
                                name = "id",
                                title = R.string.display_mode_id.asText(),
                                value = Value(it.modeId),
                            ),
                            Element.Item(
                                name = "resolution",
                                title = R.string.display_mode_resolution.asText(),
                                value = Value(
                                    "${it.physicalWidth}x${it.physicalHeight}@${it.refreshRate}",
                                    R.string.display_mode_resolution_format,
                                    it.physicalWidth, it.physicalHeight, it.refreshRate,
                                ),
                            ),
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Element.Item(
                                    name = "alternative_refresh_rates",
                                    title = R.string.display_mode_alternative_refresh_rates.asText(),
                                    value = Value(
                                        it.alternativeRefreshRates.toTypedArray(),
                                    ),
                                )
                            } else {
                                null
                            },
                            Element.Item(
                                name = "supported_hdr_types",
                                title = R.string.display_mode_supported_hdr_types.asText(),
                                value = Value(
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                        it.supportedHdrTypes.toTypedArray()
                                    } else {
                                        @Suppress("DEPRECATION")
                                        hdrCapabilities?.supportedHdrTypes?.toTypedArray()
                                    } ?: arrayOf(),
                                    hdrTypeToStringResId,
                                ),
                            ),
                        ),
                    )
                }.toTypedArray()
            },
        ),
    )

    companion object {
        @RequiresApi(Build.VERSION_CODES.S)
        private val connectionToSinkTypeToStringResId = mapOf(
            DeviceProductInfo.CONNECTION_TO_SINK_UNKNOWN to R.string.display_connection_to_sink_unknown,
            DeviceProductInfo.CONNECTION_TO_SINK_BUILT_IN to R.string.display_connection_to_sink_built_in,
            DeviceProductInfo.CONNECTION_TO_SINK_DIRECT to R.string.display_connection_to_sink_direct,
            DeviceProductInfo.CONNECTION_TO_SINK_TRANSITIVE to R.string.display_connection_to_sink_transitive,
        )

        private val hdrTypeToStringResId = mutableMapOf(
            Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION to R.string.display_hdr_type_dolby_vision,
            Display.HdrCapabilities.HDR_TYPE_HDR10 to R.string.display_hdr_type_hdr10,
            Display.HdrCapabilities.HDR_TYPE_HLG to R.string.display_hdr_type_hlg
        ).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                this[Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS] =
                    R.string.display_hdr_type_hdr10_plus
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                this[Display.HdrCapabilities.HDR_TYPE_INVALID] = R.string.display_hdr_type_invalid
            }
        }.toMap()
    }
}
