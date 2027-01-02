/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.uwb

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.core.uwb.UwbControllerSessionScope
import androidx.core.uwb.UwbManager
import androidx.core.uwb.exceptions.UwbHardwareNotAvailableException
import androidx.core.uwb.exceptions.UwbServiceNotAvailableException
import dev.sebaubuntu.athena.core.models.Element
import dev.sebaubuntu.athena.core.models.Error
import dev.sebaubuntu.athena.core.models.Image.Companion.asImage
import dev.sebaubuntu.athena.core.models.Module
import dev.sebaubuntu.athena.core.models.Resource
import dev.sebaubuntu.athena.core.models.Result
import dev.sebaubuntu.athena.core.models.Screen
import dev.sebaubuntu.athena.core.models.Text.Companion.asText
import dev.sebaubuntu.athena.core.models.Value
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flowOf

class UwbModule(context: Context) : Module {
    class Factory : Module.Factory {
        override fun create(context: Context) = UwbModule(context)
    }

    private val uwbManager = UwbManager.createInstance(context)

    override val id = "uwb"

    override val name = R.string.section_uwb_name.asText()

    override val description = R.string.section_uwb_description.asText()

    override val icon = dev.sebaubuntu.athena.core.R.drawable.ic_communication.asImage()

    override val requiredPermissions = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            add(Manifest.permission.UWB_RANGING)
        }
    }.toTypedArray()

    override fun resolve(identifier: Resource.Identifier) = when (identifier.path.firstOrNull()) {
        null -> suspend {
            var isSupported = true
            var isEnabled = true
            var sessionScope: UwbControllerSessionScope? = null

            try {
                sessionScope = uwbManager.controllerSessionScope()
            } catch (_: UwbHardwareNotAvailableException) {
                isSupported = false
                isEnabled = false
            } catch (_: UwbServiceNotAvailableException) {
                isEnabled = false
            }

            val screen = Screen.CardListScreen(
                identifier = identifier,
                title = name,
                elements = listOfNotNull(
                    Element.Card(
                        name = "general",
                        title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                        elements = listOfNotNull(
                            Element.Item(
                                name = "supported",
                                title = R.string.uwb_supported.asText(),
                                value = Value(isSupported),
                            ),
                            if (isSupported) {
                                Element.Item(
                                    name = "enabled",
                                    title = R.string.uwb_enabled.asText(),
                                    value = Value(isEnabled),
                                )
                            } else {
                                null
                            },
                            if (isSupported && !isEnabled) {
                                Element.Item(
                                    name = "enable_uwb",
                                    title = R.string.uwb_enable_notice.asText(),
                                )
                            } else {
                                null
                            }
                        ),
                    ),
                    sessionScope?.rangingCapabilities?.let {
                        Element.Card(
                            name = "ranging_capabilities",
                            title = R.string.uwb_ranging_capabilities.asText(),
                            elements = listOf(
                                Element.Item(
                                    name = "is_distance_supported",
                                    title = R.string.uwb_is_distance_supported.asText(),
                                    value = Value(it.isDistanceSupported),
                                ),
                                Element.Item(
                                    name = "is_azimuthal_angle_supported",
                                    title = R.string.uwb_is_azimuthal_angle_supported.asText(),
                                    value = Value(it.isAzimuthalAngleSupported),
                                ),
                                Element.Item(
                                    name = "is_elevation_angle_supported",
                                    title = R.string.uwb_is_elevation_angle_supported.asText(),
                                    value = Value(it.isElevationAngleSupported),
                                ),
                                Element.Item(
                                    name = "min_ranging_interval",
                                    title = R.string.uwb_min_ranging_interval.asText(),
                                    value = Value(it.minRangingInterval),
                                ),
                                Element.Item(
                                    name = "supported_channels",
                                    title = R.string.uwb_supported_channels.asText(),
                                    value = Value(it.supportedChannels.toTypedArray()),
                                ),
                                Element.Item(
                                    name = "supported_ntf_configs",
                                    title = R.string.uwb_supported_ntf_configs.asText(),
                                    value = Value(it.supportedNtfConfigs.toTypedArray()),
                                ),
                                Element.Item(
                                    name = "supported_config_ids",
                                    title = R.string.uwb_supported_config_ids.asText(),
                                    value = Value(it.supportedConfigIds.toTypedArray()),
                                ),
                                Element.Item(
                                    name = "supported_slot_durations",
                                    title = R.string.uwb_supported_slot_durations.asText(),
                                    value = Value(it.supportedSlotDurations.toTypedArray()),
                                ),
                                Element.Item(
                                    name = "supported_ranging_update_rates",
                                    title = R.string.uwb_supported_ranging_update_rates.asText(),
                                    value = Value(it.supportedRangingUpdateRates.toTypedArray()),
                                ),
                                Element.Item(
                                    name = "is_ranging_interval_reconfigure_supported",
                                    title = R.string.uwb_is_ranging_interval_reconfigure_supported.asText(),
                                    value = Value(it.isRangingIntervalReconfigureSupported),
                                ),
                                Element.Item(
                                    name = "is_background_ranging_supported",
                                    title = R.string.uwb_is_background_ranging_supported.asText(),
                                    value = Value(it.isBackgroundRangingSupported),
                                ),
                            ),
                        )
                    },
                    sessionScope?.localAddress?.let {
                        Element.Card(
                            name = "local_address",
                            title = R.string.uwb_local_address.asText(),
                            elements = listOf(
                                Element.Item(
                                    name = "address",
                                    title = R.string.uwb_local_address_address.asText(),
                                    value = Value(it.address.toHexString()),
                                )
                            )
                        )
                    },
                    sessionScope?.uwbComplexChannel?.let {
                        Element.Card(
                            name = "complex_channel",
                            title = R.string.uwb_complex_channel.asText(),
                            elements = listOf(
                                Element.Item(
                                    name = "channel",
                                    title = R.string.uwb_complex_channel_channel.asText(),
                                    value = Value(it.channel),
                                ),
                                Element.Item(
                                    name = "preamble_index",
                                    title = R.string.uwb_complex_channel_preamble_index.asText(),
                                    value = Value(it.preambleIndex),
                                ),
                            ),
                        )
                    },
                )
            )

            Result.Success(screen)
        }.asFlow()

        else -> flowOf(Result.Failure(Error.NOT_FOUND))
    }
}
