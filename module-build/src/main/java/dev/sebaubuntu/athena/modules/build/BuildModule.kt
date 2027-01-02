/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.build

import android.content.Context
import android.os.Build
import androidx.security.state.SecurityStateManagerCompat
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
import java.util.Date

class BuildModule(context: Context) : Module {
    class Factory : Module.Factory {
        override fun create(context: Context) = BuildModule(context)
    }

    private val securityStateManager = SecurityStateManagerCompat(context)

    private val globalSecurityState = securityStateManager.getGlobalSecurityState()

    override val id = "build"

    override val name = R.string.section_build_name.asText()

    override val description = R.string.section_build_description.asText()

    override val icon = dev.sebaubuntu.athena.core.R.drawable.ic_build.asImage()

    override val requiredPermissions = arrayOf<String>()

    override fun resolve(identifier: Resource.Identifier) = when (identifier.path.firstOrNull()) {
        null -> suspend {
            val screen = Screen.CardListScreen(
                identifier = identifier,
                title = name,
                elements = listOfNotNull(
                    Element.Card(
                        name = "information",
                        title = R.string.build_information.asText(),
                        elements = listOfNotNull(
                            Element.Item(
                                name = "build_fingerprint",
                                title = R.string.build_information_fingerprint.asText(),
                                value = Value(Build.FINGERPRINT),
                            ),
                            Element.Item(
                                name = "build_tags",
                                title = R.string.build_tags.asText(),
                                value = Value(Build.TAGS),
                            ),
                            Element.Item(
                                name = "build_type",
                                title = R.string.build_type.asText(),
                                value = Value(Build.TYPE),
                            ),
                            Element.Item(
                                name = "build_date",
                                title = R.string.build_date.asText(),
                                value = Value(Date(Build.TIME)),
                            ),
                            Element.Item(
                                name = "build_host",
                                title = R.string.build_host.asText(),
                                value = Value(Build.HOST),
                            ),
                            Element.Item(
                                name = "build_user",
                                title = R.string.build_user.asText(),
                                value = Value(Build.USER),
                            ),
                            Element.Item(
                                name = "build_id",
                                title = R.string.build_id.asText(),
                                value = Value(Build.ID),
                            ),
                            Element.Item(
                                name = "build_display",
                                title = R.string.build_display.asText(),
                                value = Value(Build.DISPLAY),
                            ),
                            Element.Item(
                                name = "build_version_release",
                                title = R.string.build_version_release.asText(),
                                value = Value(Build.VERSION.RELEASE),
                            ),
                            Element.Item(
                                name = "build_version_codename",
                                title = R.string.build_version_codename.asText(),
                                value = Value(Build.VERSION.CODENAME),
                            ),
                            Element.Item(
                                name = "build_version_sdk_int",
                                title = R.string.build_version_sdk_int.asText(),
                                value = Value(Build.VERSION.SDK_INT),
                            ),
                            Element.Item(
                                name = "build_version_preview_sdk_int",
                                title = R.string.build_version_preview_sdk_int.asText(),
                                value = Value(Build.VERSION.PREVIEW_SDK_INT),
                            ),
                            Element.Item(
                                name = "build_security_patch",
                                title = R.string.build_security_patch.asText(),
                                value = Value(Build.VERSION.SECURITY_PATCH),
                            ),
                            Element.Item(
                                name = "build_base_os",
                                title = R.string.build_base_os.asText(),
                                value = Value(Build.VERSION.BASE_OS),
                            ),
                            Element.Item(
                                name = "build_version_incremental",
                                title = R.string.build_incremental.asText(),
                                value = Value(Build.VERSION.INCREMENTAL),
                            ),
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                Element.Item(
                                    name = "build_release_or_codename",
                                    title = R.string.build_release_or_codename.asText(),
                                    value = Value(Build.VERSION.RELEASE_OR_CODENAME),
                                )
                            } else {
                                null
                            },
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Element.Item(
                                    name = "media_performance_class",
                                    title = R.string.build_media_performance_class.asText(),
                                    value = Value(Build.VERSION.MEDIA_PERFORMANCE_CLASS),
                                )
                            } else {
                                null
                            },
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Element.Item(
                                    name = "build_release_or_preview_display",
                                    title = R.string.build_release_or_preview_display.asText(),
                                    value = Value(Build.VERSION.RELEASE_OR_PREVIEW_DISPLAY),
                                )
                            } else {
                                null
                            },
                        ),
                    ),
                    Element.Card(
                        name = "jvm",
                        title = R.string.jvm.asText(),
                        elements = listOf(
                            Element.Item(
                                name = "name",
                                title = R.string.jvm_name.asText(),
                                value = System.getProperty("java.vm.name")?.let {
                                    Value(it)
                                },
                            ),
                            Element.Item(
                                name = "vendor",
                                title = R.string.jvm_vendor.asText(),
                                value = System.getProperty("java.vm.vendor")?.let {
                                    Value(it)
                                },
                            ),
                            Element.Item(
                                name = "version",
                                title = R.string.jvm_version.asText(),
                                value = System.getProperty("java.vm.version")?.let {
                                    Value(it)
                                },
                            ),
                            Element.Item(
                                name = "class_version",
                                title = R.string.jvm_class_version.asText(),
                                value = System.getProperty("java.class.version")?.let {
                                    Value(it)
                                },
                            ),
                            Element.Item(
                                name = "specification_name",
                                title = R.string.jvm_specification_name.asText(),
                                value = System.getProperty("java.specification.name")?.let {
                                    Value(it)
                                },
                            ),
                            Element.Item(
                                name = "specification_vendor",
                                title = R.string.jvm_specification_vendor.asText(),
                                value = System.getProperty("java.specification.vendor")?.let {
                                    Value(it)
                                },
                            ),
                            Element.Item(
                                name = "specification_version",
                                title = R.string.jvm_specification_version.asText(),
                                value = System.getProperty("java.specification.version")?.let {
                                    Value(it)
                                },
                            ),
                        ),
                    ),
                    Element.Card(
                        name = "vendor",
                        title = R.string.build_vendor.asText(),
                        elements = listOf(
                            Element.Item(
                                name = "security_patch_level",
                                title = R.string.build_vendor_security_patch_level.asText(),
                                value = globalSecurityState.getString(
                                    SecurityStateManagerCompat.Companion.KEY_VENDOR_SPL
                                )?.let {
                                    Value(it)
                                },
                            ),
                        ),
                    ),
                    Element.Card(
                        name = "kernel",
                        title = R.string.kernel.asText(),
                        elements = listOfNotNull(
                            Element.Item(
                                name = "version",
                                title = R.string.kernel_version.asText(),
                                value = globalSecurityState.getString(
                                    SecurityStateManagerCompat.Companion.KEY_KERNEL_VERSION
                                )?.let {
                                    Value(it)
                                },
                            ),
                            Element.Item(
                                name = "complete_version",
                                title = R.string.kernel_complete_version.asText(),
                                value = System.getProperty("os.version")?.let {
                                    Value(it)
                                },
                            ),
                        ),
                    ),
                    Element.Card(
                        name = "firmware",
                        title = R.string.firmware.asText(),
                        elements = listOfNotNull(
                            Element.Item(
                                name = "bootloader_version",
                                title = R.string.firmware_bootloader_version.asText(),
                                value = Value(Build.BOOTLOADER),
                            ),
                            Build.getRadioVersion()?.let {
                                Element.Item(
                                    name = "radio_version",
                                    title = R.string.firmware_radio_version.asText(),
                                    value = Value(it),
                                )
                            },
                        ),
                    ),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Build.getFingerprintedPartitions().takeIf {
                            it.isNotEmpty()
                        }?.let { fingerprintedPartitions ->
                            Element.Card(
                                name = "fingerprinted_partitions",
                                title = R.string.fingerprinted_partitions.asText(),
                                elements = fingerprintedPartitions.map {
                                    Element.Item(
                                        name = it.name,
                                        title = it.name.asText(),
                                        value = Value(it.fingerprint),
                                    )
                                },
                            )
                        }
                    } else {
                        null
                    },
                ),
            )

            Result.Success(screen)
        }.asFlow()

        else -> flowOf(Result.Failure(Error.NOT_FOUND))
    }
}
