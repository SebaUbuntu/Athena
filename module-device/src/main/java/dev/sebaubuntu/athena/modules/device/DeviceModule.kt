/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.device

import android.app.ActivityManager
import android.content.Context
import android.os.Build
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

class DeviceModule(context: Context) : Module {
    class Factory : Module.Factory {
        override fun create(context: Context) = DeviceModule(context)
    }

    private val activityManager = context.getSystemService(ActivityManager::class.java)

    override val id = "device"

    override val name = R.string.section_device_name.asText()

    override val description = R.string.section_device_description.asText()

    override val icon = dev.sebaubuntu.athena.core.R.drawable.ic_perm_device_information.asImage()

    override val requiredPermissions = arrayOf<String>()

    override fun resolve(identifier: Resource.Identifier) = when (identifier.path.firstOrNull()) {
        null -> suspend {
            val screen = Screen.CardListScreen(
                identifier = identifier,
                title = name,
                elements = listOfNotNull(
                    Element.Card(
                        name = "general",
                        title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                        elements = listOf(
                            Element.Item(
                                name = "device",
                                title = R.string.device_device.asText(),
                                value = Value(Build.DEVICE),
                            ),
                            Element.Item(
                                name = "brand",
                                title = R.string.device_brand.asText(),
                                value = Value(Build.BRAND),
                            ),
                            Element.Item(
                                name = "model",
                                title = R.string.device_model.asText(),
                                value = Value(Build.MODEL),
                            ),
                            Element.Item(
                                name = "manufacturer",
                                title = R.string.device_manufacturer.asText(),
                                value = Value(Build.MANUFACTURER),
                            ),
                            Element.Item(
                                name = "product_name",
                                title = R.string.device_product_name.asText(),
                                value = Value(Build.PRODUCT),
                            ),
                            Element.Item(
                                name = "hardware_name",
                                title = R.string.device_hardware_name.asText(),
                                value = Value(Build.HARDWARE),
                            ),
                            Element.Item(
                                name = "board_name",
                                title = R.string.device_board_name.asText(),
                                value = Value(Build.BOARD),
                            ),
                        ),
                    ),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Element.Card(
                            name = "sku",
                            title = R.string.device_sku.asText(),
                            elements = listOf(
                                Element.Item(
                                    name = "hardware_sku",
                                    title = R.string.device_hardware_sku.asText(),
                                    value = Value(Build.SKU),
                                ),
                                Element.Item(
                                    name = "odm_sku",
                                    title = R.string.device_odm_sku.asText(),
                                    value = Value(Build.ODM_SKU),
                                ),
                            ),
                        )
                    } else {
                        null
                    },
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Element.Card(
                            name = "soc",
                            title = R.string.device_soc.asText(),
                            elements = listOf(
                                Element.Item(
                                    name = "manufacturer",
                                    title = R.string.device_soc_manufacturer.asText(),
                                    value = Value(Build.SOC_MANUFACTURER),
                                ),
                                Element.Item(
                                    name = "model",
                                    title = R.string.device_soc_model.asText(),
                                    value = Value(Build.SOC_MODEL),
                                ),
                            ),
                        )
                    } else {
                        null
                    },
                    ActivityManager.MemoryInfo().apply {
                        activityManager.getMemoryInfo(this)
                    }.let { memoryInfo ->
                        Element.Card(
                            name = "ram",
                            title = R.string.device_ram.asText(),
                            elements = listOfNotNull(
                                Element.Item(
                                    name = "total_memory",
                                    title = R.string.device_ram_total_memory.asText(),
                                    value = Value.Bytes(memoryInfo.totalMem),
                                ),
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                    Element.Item(
                                        name = "advertised_memory",
                                        title = R.string.device_ram_advertised_memory.asText(),
                                        value = Value.Bytes(memoryInfo.advertisedMem),
                                    )
                                } else {
                                    null
                                },
                                Element.Item(
                                    name = "available_memory",
                                    title = R.string.device_ram_available_memory.asText(),
                                    value = Value.Bytes(memoryInfo.availMem),
                                ),
                                Element.Item(
                                    name = "low_memory_threshold",
                                    title = R.string.device_ram_low_memory_threshold.asText(),
                                    value = Value.Bytes(memoryInfo.threshold),
                                ),
                                Element.Item(
                                    name = "currently_on_low_memory",
                                    title = R.string.device_ram_currently_on_low_memory.asText(),
                                    value = Value(memoryInfo.lowMemory),
                                ),
                            ),
                        )
                    },
                ),
            )

            Result.Success(screen)
        }.asFlow()

        else -> flowOf(Result.Failure(Error.NOT_FOUND))
    }
}
