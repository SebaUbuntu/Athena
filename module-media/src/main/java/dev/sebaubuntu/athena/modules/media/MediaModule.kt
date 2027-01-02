/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.media

import android.content.Context
import android.media.MediaCodecInfo
import android.media.MediaCodecList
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

class MediaModule : Module {
    class Factory : Module.Factory {
        override fun create(context: Context) = MediaModule()
    }

    override val id = "media"

    override val name = R.string.section_media_name.asText()

    override val description = R.string.section_media_description.asText()

    override val icon = dev.sebaubuntu.athena.core.R.drawable.ic_video_settings.asImage()

    override val requiredPermissions = arrayOf<String>()

    override fun resolve(identifier: Resource.Identifier) = when (identifier.path.firstOrNull()) {
        null -> suspend {
            val screen = Screen.ItemListScreen(
                identifier = identifier,
                title = name,
                elements = getAllCodecs().map { mediaCodecInfo ->
                    Element.Item(
                        name = mediaCodecInfo.name,
                        title = mediaCodecInfo.name.asText(),
                        navigateTo = identifier / mediaCodecInfo.name,
                        image = dev.sebaubuntu.athena.core.R.drawable.ic_video_settings
                            .asImage(),
                        value = Value(mediaCodecInfo.supportedTypes),
                    )
                },
            )

            Result.Success(screen)
        }.asFlow()

        else -> when (identifier.path.getOrNull(1)) {
            null -> suspend {
                val codecName = identifier.path.first()

                val mediaCodecInfo = getAllCodecs().firstOrNull { mediaCodecInfo ->
                    mediaCodecInfo.name == codecName
                }

                val screen = mediaCodecInfo?.let { mediaCodecInfo ->
                    Screen.CardListScreen(
                        identifier = identifier,
                        title = mediaCodecInfo.name.asText(),
                        elements = listOfNotNull(
                            Element.Card(
                                name = "general",
                                title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                                elements = listOfNotNull(
                                    Element.Item(
                                        name = "name",
                                        title = R.string.media_codec_name.asText(),
                                        value = Value(mediaCodecInfo.name),
                                    ),
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        Element.Item(
                                            name = "canonical_name",
                                            title = R.string.media_codec_canonical_name.asText(),
                                            value = Value(mediaCodecInfo.canonicalName),
                                        )
                                    } else {
                                        null
                                    },
                                    Element.Item(
                                        name = "is_encoder",
                                        title = R.string.media_codec_is_encoder.asText(),
                                        value = Value(mediaCodecInfo.isEncoder),
                                    ),
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        Element.Item(
                                            name = "is_hardware_accelerated",
                                            title = R.string.media_codec_is_hardware_accelerated.asText(),
                                            value = Value(mediaCodecInfo.isHardwareAccelerated),
                                        )
                                    } else {
                                        null
                                    },
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        Element.Item(
                                            name = "is_software_only",
                                            title = R.string.media_codec_is_software_only.asText(),
                                            value = Value(mediaCodecInfo.isSoftwareOnly),
                                        )
                                    } else {
                                        null
                                    },
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        Element.Item(
                                            name = "is_vendor",
                                            title = R.string.media_codec_is_vendor.asText(),
                                            value = Value(mediaCodecInfo.isVendor),
                                        )
                                    } else {
                                        null
                                    },
                                    Element.Item(
                                        name = "supported_types",
                                        title = R.string.media_codec_supported_types.asText(),
                                        value = Value(mediaCodecInfo.supportedTypes),
                                    ),
                                ),
                            ),
                        ),
                    )
                }

                screen?.let {
                    Result.Success(it)
                } ?: Result.Failure(Error.NOT_FOUND)
            }.asFlow()

            else -> flowOf(Result.Failure(Error.NOT_FOUND))
        }
    }

    private fun getAllCodecs(): Array<MediaCodecInfo> = MediaCodecList(
        MediaCodecList.ALL_CODECS
    ).codecInfos
}
