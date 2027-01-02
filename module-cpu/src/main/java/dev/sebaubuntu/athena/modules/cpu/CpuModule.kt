/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.cpu

import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import dev.sebaubuntu.athena.core.models.Element
import dev.sebaubuntu.athena.core.models.Error
import dev.sebaubuntu.athena.core.models.Image.Companion.asImage
import dev.sebaubuntu.athena.core.models.Module
import dev.sebaubuntu.athena.core.models.Resource
import dev.sebaubuntu.athena.core.models.Result
import dev.sebaubuntu.athena.core.models.Screen
import dev.sebaubuntu.athena.core.models.Text.Companion.asText
import dev.sebaubuntu.athena.core.models.Value
import dev.sebaubuntu.athena.modules.cpu.models.Cache
import dev.sebaubuntu.athena.modules.cpu.models.LinuxCpu
import dev.sebaubuntu.athena.modules.cpu.models.Midr
import dev.sebaubuntu.athena.modules.cpu.utils.CpuInfoUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class CpuModule : Module {
    class Factory : Module.Factory {
        override fun create(context: Context) = CpuModule()
    }

    override val id = "cpu"

    override val name = R.string.section_cpu_name.asText()

    override val description = R.string.section_cpu_description.asText()

    override val icon = dev.sebaubuntu.athena.core.R.drawable.ic_developer_board.asImage()

    override val requiredPermissions = arrayOf<String>()

    override fun resolve(identifier: Resource.Identifier) = when (identifier.path.firstOrNull()) {
        null -> pollFlow {
            val screen = Screen.CardListScreen(
                identifier = identifier,
                title = name,
                elements = listOf(
                    Element.Card(
                        name = "abi",
                        title = R.string.cpu_abi.asText(),
                        elements = listOf(
                            Element.Item(
                                name = "supported_abis",
                                title = R.string.cpu_supported_abis.asText(),
                                value = Value(Build.SUPPORTED_ABIS),
                            ),
                            Element.Item(
                                name = "supported_64_bit_abis",
                                title = R.string.cpu_supported_64_bit_abis.asText(),
                                value = Value(Build.SUPPORTED_64_BIT_ABIS),
                            ),
                            Element.Item(
                                name = "supported_32_bit_abis",
                                title = R.string.cpu_supported_32_bit_abis.asText(),
                                value = Value(Build.SUPPORTED_32_BIT_ABIS),
                            ),
                        ),
                    ),
                    Element.Card(
                        name = "general",
                        title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                        elements = listOfNotNull(
                            CpuInfoUtils.getProcessors().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "processors",
                                    title = R.string.cpu_processors.asText(),
                                    navigateTo = identifier / "processors",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getCores().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "cores",
                                    title = R.string.cpu_cores.asText(),
                                    navigateTo = identifier / "cores",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getClusters().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "clusters",
                                    title = R.string.cpu_clusters.asText(),
                                    navigateTo = identifier / "clusters",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getPackages().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "packages",
                                    title = R.string.cpu_packages.asText(),
                                    navigateTo = identifier / "packages",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_developer_board
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getUarchs().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "uarchs",
                                    title = R.string.cpu_uarchs.asText(),
                                    navigateTo = identifier / "uarchs",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_architecture
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getL1iCaches().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "l1i_caches",
                                    title = R.string.cpu_l1i_caches.asText(),
                                    navigateTo = identifier / "l1i_caches",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory_alt
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getL1dCaches().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "l1d_caches",
                                    title = R.string.cpu_l1d_caches.asText(),
                                    navigateTo = identifier / "l1d_caches",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory_alt
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getL2Caches().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "l2_caches",
                                    title = R.string.cpu_l2_caches.asText(),
                                    navigateTo = identifier / "l2_caches",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory_alt
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getL3Caches().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "l3_caches",
                                    title = R.string.cpu_l3_caches.asText(),
                                    navigateTo = identifier / "l3_caches",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory_alt
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                            CpuInfoUtils.getL4Caches().takeIf { it.isNotEmpty() }?.let {
                                Element.Item(
                                    name = "l4_caches",
                                    title = R.string.cpu_l4_caches.asText(),
                                    navigateTo = identifier / "l4_caches",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_memory_alt
                                        .asImage(),
                                    value = Value(it.size),
                                )
                            },
                        ),
                    ),
                )
            )

            Result.Success(screen)
        }

        "clusters" -> when (identifier.path.getOrNull(1)) {
            null -> pollFlow {
                val clusters = CpuInfoUtils.getClusters()

                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.cpu_clusters.asText(),
                    elements = clusters.map {
                        Element.Item(
                            name = "${it.clusterId}",
                            title = R.string.cpu_cluster_title.asText(it.clusterId),
                            navigateTo = identifier / "${it.clusterId}",
                            image = dev.sebaubuntu.athena.core.R.drawable.ic_memory
                                .asImage(),
                        )
                    },
                )

                Result.Success(screen)
            }

            else -> when (identifier.path.getOrNull(2)) {
                null -> pollFlow {
                    val clusterId = identifier.path[1].toUIntOrNull()

                    val cluster = clusterId?.let { clusterId ->
                        CpuInfoUtils.getClusters().firstOrNull {
                            it.clusterId == clusterId
                        }
                    }

                    val screen = cluster?.let { cluster ->
                        Screen.CardListScreen(
                            identifier = identifier,
                            title = R.string.cpu_cluster_title.asText(cluster.clusterId),
                            elements = listOfNotNull(
                                Element.Card(
                                    name = "general",
                                    title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                                    elements = listOfNotNull(
                                        Element.Item(
                                            name = "processor_start",
                                            title = R.string.cpu_processor_start.asText(),
                                            value = Value(cluster.processorStart),
                                        ),
                                        Element.Item(
                                            name = "processor_count",
                                            title = R.string.cpu_processor_count.asText(),
                                            value = Value(cluster.processorCount),
                                        ),
                                        Element.Item(
                                            name = "core_start",
                                            title = R.string.cpu_core_start.asText(),
                                            value = Value(cluster.coreStart),
                                        ),
                                        Element.Item(
                                            name = "core_count",
                                            title = R.string.cpu_core_count.asText(),
                                            value = Value(cluster.coreCount),
                                        ),
                                        Element.Item(
                                            name = "cluster_id",
                                            title = R.string.cpu_cluster_id.asText(),
                                            value = Value(cluster.clusterId),
                                        ),
                                        Element.Item(
                                            name = "vendor",
                                            title = R.string.cpu_vendor.asText(),
                                            value = Value(cluster.vendor),
                                        ),
                                        Element.Item(
                                            name = "uarch",
                                            title = R.string.cpu_uarch.asText(),
                                            value = Value(cluster.uarch),
                                        ),
                                        cluster.cpuid?.let {
                                            Element.Item(
                                                name = "cpuid",
                                                title = R.string.cpu_cpuid.asText(),
                                                value = Value(it),
                                            )
                                        },
                                        Element.Item(
                                            name = "frequency",
                                            title = R.string.cpu_frequency.asText(),
                                            value = Value(cluster.frequency),
                                        ),
                                    ),
                                ),
                                cluster.midr?.getCardElement(),
                            ),
                        )
                    }

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }

                else -> flowOf(Result.Failure(Error.NOT_FOUND))
            }
        }

        "cores" -> when (identifier.path.getOrNull(1)) {
            null -> pollFlow {
                val cores = CpuInfoUtils.getCores()

                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.cpu_cores.asText(),
                    elements = cores.map { core ->
                        Element.Item(
                            name = "${core.coreId}",
                            title = R.string.cpu_core_title.asText(core.coreId),
                            navigateTo = identifier / "${core.coreId}",
                            image = dev.sebaubuntu.athena.core.R.drawable.ic_memory
                                .asImage(),
                        )
                    },
                )

                Result.Success(screen)
            }

            else -> when (identifier.path.getOrNull(2)) {
                null -> pollFlow {
                    val coreId = identifier.path[1].toUIntOrNull()

                    val core = coreId?.let { coreId ->
                        CpuInfoUtils.getCores().firstOrNull {
                            it.coreId == coreId
                        }
                    }

                    val screen = core?.let { core ->
                        Screen.CardListScreen(
                            identifier = identifier,
                            title = R.string.cpu_core_title.asText(core.coreId),
                            elements = listOfNotNull(
                                Element.Card(
                                    name = "general",
                                    title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                                    elements = listOfNotNull(
                                        Element.Item(
                                            name = "processor_start",
                                            title = R.string.cpu_processor_start.asText(),
                                            value = Value(core.processorStart),
                                        ),
                                        Element.Item(
                                            name = "processor_count",
                                            title = R.string.cpu_processor_count.asText(),
                                            value = Value(core.processorCount),
                                        ),
                                        Element.Item(
                                            name = "core_id",
                                            title = R.string.cpu_core_id.asText(),
                                            value = Value(core.coreId),
                                        ),
                                        Element.Item(
                                            name = "${core.cluster.clusterId}",
                                            title = R.string.cpu_cluster_id.asText(),
                                            value = Value(core.cluster.clusterId),
                                        ),
                                        Element.Item(
                                            name = "vendor",
                                            title = R.string.cpu_vendor.asText(),
                                            value = Value(core.vendor),
                                        ),
                                        Element.Item(
                                            name = "uarch",
                                            title = R.string.cpu_uarch.asText(),
                                            value = Value(core.uarch),
                                        ),
                                        core.cpuid?.let {
                                            Element.Item(
                                                name = "cpuid",
                                                title = R.string.cpu_cpuid.asText(),
                                                value = Value(it),
                                            )
                                        },
                                        Element.Item(
                                            name = "frequency",
                                            title = R.string.cpu_frequency.asText(),
                                            value = Value(core.frequency),
                                        ),
                                    ),
                                ),
                            ),
                        )
                    }

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }

                else -> flowOf(Result.Failure(Error.NOT_FOUND))
            }
        }

        "l1d_caches" -> cachePath(
            identifier = identifier,
            cachesGetter = CpuInfoUtils::getL1dCaches,
            cachesStringResId = R.string.cpu_l1d_caches,
            cacheStringResId = R.string.cpu_l1d_cache_title,
        )

        "l1i_caches" -> cachePath(
            identifier = identifier,
            cachesGetter = CpuInfoUtils::getL1iCaches,
            cachesStringResId = R.string.cpu_l1i_caches,
            cacheStringResId = R.string.cpu_l1i_cache_title,
        )

        "l2_caches" -> cachePath(
            identifier = identifier,
            cachesGetter = CpuInfoUtils::getL2Caches,
            cachesStringResId = R.string.cpu_l2_caches,
            cacheStringResId = R.string.cpu_l2_cache_title,
        )

        "l3_caches" -> cachePath(
            identifier = identifier,
            cachesGetter = CpuInfoUtils::getL3Caches,
            cachesStringResId = R.string.cpu_l3_caches,
            cacheStringResId = R.string.cpu_l3_cache_title,
        )

        "l4_caches" -> cachePath(
            identifier = identifier,
            cachesGetter = CpuInfoUtils::getL4Caches,
            cachesStringResId = R.string.cpu_l4_caches,
            cacheStringResId = R.string.cpu_l4_cache_title,
        )

        "packages" -> when (identifier.path.getOrNull(1)) {
            null -> pollFlow {
                val packages = CpuInfoUtils.getPackages()

                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.cpu_packages.asText(),
                    elements = packages.withIndex().map { (index, value) ->
                        Element.Item(
                            name = "$index",
                            title = R.string.cpu_package_title.asText(index),
                            navigateTo = identifier / "$index",
                            image = dev.sebaubuntu.athena.core.R.drawable.ic_developer_board
                                .asImage(),
                            value = Value(value.name),
                        )
                    },
                )

                Result.Success(screen)
            }

            else -> when (identifier.path.getOrNull(2)) {
                null -> pollFlow {
                    val packageIndex = identifier.path[1].toIntOrNull()

                    val value = packageIndex?.let { packageIndex ->
                        CpuInfoUtils.getPackages().withIndex().firstOrNull { (index, _) ->
                            index == packageIndex
                        }
                    }

                    val screen = value?.let { (index, value) ->
                        Screen.CardListScreen(
                            identifier = identifier,
                            title = R.string.cpu_package_title.asText(index),
                            elements = listOf(
                                Element.Card(
                                    name = "general",
                                    title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                                    elements = listOf(
                                        Element.Item(
                                            name = "name",
                                            title = R.string.cpu_package_name.asText(),
                                            value = Value(value.name),
                                        ),
                                        Element.Item(
                                            name = "processor_start",
                                            title = R.string.cpu_processor_start.asText(),
                                            value = Value(value.processorStart),
                                        ),
                                        Element.Item(
                                            name = "processor_count",
                                            title = R.string.cpu_processor_count.asText(),
                                            value = Value(value.processorCount),
                                        ),
                                        Element.Item(
                                            name = "core_start",
                                            title = R.string.cpu_core_start.asText(),
                                            value = Value(value.coreStart),
                                        ),
                                        Element.Item(
                                            name = "core_count",
                                            title = R.string.cpu_core_count.asText(),
                                            value = Value(value.coreCount),
                                        ),
                                        Element.Item(
                                            name = "cluster_start",
                                            title = R.string.cpu_cluster_start.asText(),
                                            value = Value(value.clusterStart),
                                        ),
                                        Element.Item(
                                            name = "cluster_count",
                                            title = R.string.cpu_cluster_count.asText(),
                                            value = Value(value.clusterCount),
                                        ),
                                    ),
                                ),
                            ),
                        )
                    }

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }

                else -> flowOf(Result.Failure(Error.NOT_FOUND))
            }
        }

        "processors" -> when (identifier.path.getOrNull(1)) {
            null -> pollFlow {
                val processors = CpuInfoUtils.getProcessors()

                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.cpu_processors.asText(),
                    elements = processors.map {
                        Element.Item(
                            name = "${it.linuxId}",
                            title = R.string.cpu_processor.asText(it.linuxId),
                            navigateTo = identifier / "${it.linuxId}",
                            image = dev.sebaubuntu.athena.core.R.drawable.ic_memory
                                .asImage(),
                        )
                    },
                )

                Result.Success(screen)
            }

            else -> when (identifier.path.getOrNull(2)) {
                null -> pollFlow {
                    val linuxId = identifier.path[1].toUIntOrNull()

                    val processor = linuxId?.let { linuxId ->
                        CpuInfoUtils.getProcessors().firstOrNull {
                            it.linuxId == linuxId
                        }
                    }

                    val screen = processor?.let { processor ->
                        val linuxCpu = LinuxCpu.fromProcessor(processor)

                        Screen.CardListScreen(
                            identifier = identifier,
                            title = R.string.cpu_processor.asText(processor.linuxId),
                            elements = listOf(
                                Element.Card(
                                    name = "general",
                                    title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                                    elements = listOfNotNull(
                                        Element.Item(
                                            name = "smt_id",
                                            title = R.string.cpu_processor_smt_id.asText(),
                                            value = Value(processor.smtId),
                                        ),
                                        Element.Item(
                                            name = "core_id",
                                            title = R.string.cpu_core_id.asText(),
                                            value = Value(processor.core.coreId),
                                        ),
                                        Element.Item(
                                            name = "cluster_id",
                                            title = R.string.cpu_cluster_id.asText(),
                                            value = Value(processor.cluster.clusterId),
                                        ),
                                        Element.Item(
                                            name = "linux_id",
                                            title = R.string.cpu_processor_linux_id.asText(),
                                            value = Value(processor.linuxId),
                                        ),
                                        processor.apicId?.let {
                                            Element.Item(
                                                name = "apic_id",
                                                title = R.string.cpu_processor_apic_id.asText(),
                                                value = Value(it),
                                            )
                                        },
                                        Element.Item(
                                            name = "cache",
                                            title = R.string.cpu_processor_cache.asText(),
                                            value = Value(processor.cache.toString()),
                                        ),
                                    ),
                                ),
                                Element.Card(
                                    name = "status",
                                    title = R.string.cpu_status.asText(),
                                    elements = listOfNotNull(
                                        linuxCpu.isOnline?.let {
                                            Element.Item(
                                                name = "is_online",
                                                title = R.string.cpu_is_online.asText(),
                                                value = Value(it),
                                            )
                                        },
                                        linuxCpu.currentFrequencyHz?.let { currentFrequencyHz ->
                                            Element.Item(
                                                name = "current_frequency_hz",
                                                title = R.string.cpu_current_frequency.asText(),
                                                value = Value.FrequencyValue(currentFrequencyHz),
                                            )
                                        },
                                        linuxCpu.minimumFrequencyHz?.let { minimumFrequencyHz ->
                                            Element.Item(
                                                name = "minimum_frequency_hz",
                                                title = R.string.cpu_minimum_frequency.asText(),
                                                value = Value.FrequencyValue(minimumFrequencyHz),
                                            )
                                        },
                                        linuxCpu.maximumFrequencyHz?.let { maximumFrequencyHz ->
                                            Element.Item(
                                                name = "maximum_frequency_hz",
                                                title = R.string.cpu_maximum_frequency.asText(),
                                                value = Value.FrequencyValue(maximumFrequencyHz),
                                            )
                                        },
                                        linuxCpu.scalingCurrentFrequencyHz?.let { scalingCurrentFrequencyHz ->
                                            Element.Item(
                                                name = "scaling_current_frequency_hz",
                                                title = R.string.cpu_scaling_current_frequency.asText(),
                                                value = Value.FrequencyValue(
                                                    scalingCurrentFrequencyHz
                                                ),
                                            )
                                        },
                                        linuxCpu.scalingMinimumFrequencyHz?.let { scalingMinimumFrequencyHz ->
                                            Element.Item(
                                                name = "scaling_minimum_frequency_hz",
                                                title = R.string.cpu_scaling_minimum_frequency.asText(),
                                                value = Value.FrequencyValue(
                                                    scalingMinimumFrequencyHz
                                                ),
                                            )
                                        },
                                        linuxCpu.scalingMaximumFrequencyHz?.let { scalingMaximumFrequencyHz ->
                                            Element.Item(
                                                name = "scaling_maximum_frequency_hz",
                                                title = R.string.cpu_scaling_maximum_frequency.asText(),
                                                value = Value.FrequencyValue(
                                                    scalingMaximumFrequencyHz
                                                ),
                                            )
                                        },
                                    ),
                                )
                            ),
                        )
                    }

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }

                else -> flowOf(Result.Failure(Error.NOT_FOUND))
            }
        }

        "uarchs" -> when (identifier.path.getOrNull(1)) {
            null -> pollFlow {
                val uarchs = CpuInfoUtils.getUarchs()

                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.cpu_uarchs.asText(),
                    elements = uarchs.withIndex().map { (index, uarchInfo) ->
                        Element.Item(
                            name = "$index",
                            title = R.string.cpu_uarch_title.asText(index),
                            navigateTo = identifier / "$index",
                            image = dev.sebaubuntu.athena.core.R.drawable.ic_architecture
                                .asImage(),
                            value = Value(uarchInfo.uarch),
                        )
                    },
                )

                Result.Success(screen)
            }

            else -> when (identifier.path.getOrNull(2)) {
                null -> pollFlow {
                    val uarchIndex = identifier.path[1].toIntOrNull()

                    val uarch = uarchIndex?.let { uarchIndex ->
                        CpuInfoUtils.getUarchs().withIndex().firstOrNull { (index, _) ->
                            index == uarchIndex
                        }
                    }

                    val screen = uarch?.let { (index, uarch) ->
                        Screen.CardListScreen(
                            identifier = identifier,
                            title = R.string.cpu_uarch_title.asText(index),
                            elements = listOfNotNull(
                                Element.Card(
                                    name = "general",
                                    title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                                    elements = listOfNotNull(
                                        Element.Item(
                                            name = "uarch",
                                            title = R.string.cpu_uarch.asText(),
                                            value = Value(uarch.uarch),
                                        ),
                                        uarch.cpuid?.let {
                                            Element.Item(
                                                name = "cpuid",
                                                title = R.string.cpu_cpuid.asText(),
                                                value = Value(it),
                                            )
                                        },
                                        Element.Item(
                                            name = "processor_count",
                                            title = R.string.cpu_processor_count.asText(),
                                            value = Value(uarch.processorCount),
                                        ),
                                        Element.Item(
                                            name = "core_count",
                                            title = R.string.cpu_core_count.asText(),
                                            value = Value(uarch.coreCount),
                                        ),
                                    ),
                                ),
                                uarch.midr?.getCardElement(),
                            ),
                        )
                    }

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }

                else -> flowOf(Result.Failure(Error.NOT_FOUND))
            }
        }

        else -> flowOf(Result.Failure(Error.NOT_FOUND))
    }

    private fun cachePath(
        identifier: Resource.Identifier,
        cachesGetter: () -> List<Cache>,
        @StringRes cachesStringResId: Int,
        @StringRes cacheStringResId: Int,
    ) = when (identifier.path.getOrNull(1)) {
        null -> pollFlow {
            val caches = cachesGetter()

            val screen = Screen.ItemListScreen(
                identifier = identifier,
                title = cachesStringResId.asText(),
                elements = caches.withIndex().map { (index, _) ->
                    Element.Item(
                        name = "$index",
                        title = cacheStringResId.asText(index),
                        navigateTo = identifier / "$index",
                        image = dev.sebaubuntu.athena.core.R.drawable.ic_memory_alt
                            .asImage(),
                    )
                },
            )

            Result.Success(screen)
        }

        else -> when (identifier.path.getOrNull(2)) {
            null -> pollFlow {
                val cacheIndex = identifier.path[1].toIntOrNull()

                val cache = cacheIndex?.let { cacheIndex ->
                    cachesGetter().withIndex().firstOrNull { (index, _) ->
                        index == cacheIndex
                    }
                }

                val screen = cache?.let { (index, cache) ->
                    Screen.CardListScreen(
                        identifier = identifier,
                        title = cacheStringResId.asText(index),
                        elements = listOfNotNull(
                            Element.Card(
                                name = "general",
                                title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                                elements = listOfNotNull(
                                    Element.Item(
                                        name = "size",
                                        title = R.string.cpu_cache_size.asText(),
                                        value = Value.Bytes(cache.size.toLong()),
                                    ),
                                    Element.Item(
                                        name = "associativity",
                                        title = R.string.cpu_cache_associativity.asText(),
                                        value = Value(cache.associativity),
                                    ),
                                    Element.Item(
                                        name = "sets",
                                        title = R.string.cpu_cache_sets.asText(),
                                        value = Value(cache.sets),
                                    ),
                                    Element.Item(
                                        name = "partitions",
                                        title = R.string.cpu_cache_partitions.asText(),
                                        value = Value(cache.partitions),
                                    ),
                                    Element.Item(
                                        name = "line_size",
                                        title = R.string.cpu_cache_line_size.asText(),
                                        value = Value(cache.lineSize),
                                    ),
                                    Element.Item(
                                        name = "flags",
                                        title = R.string.cpu_cache_flags.asText(),
                                        value = Value(cache.flags),
                                    ),
                                    Element.Item(
                                        name = "processor_start",
                                        title = R.string.cpu_processor_start.asText(),
                                        value = Value(cache.processorStart),
                                    ),
                                    Element.Item(
                                        name = "processor_count",
                                        title = R.string.cpu_processor_count.asText(),
                                        value = Value(cache.processorCount),
                                    ),
                                ),
                            ),
                        ),
                    )
                }

                screen?.let {
                    Result.Success(it)
                } ?: Result.Failure(Error.NOT_FOUND)
            }

            else -> flowOf(Result.Failure(Error.NOT_FOUND))
        }
    }

    private fun Midr.getCardElement() = Element.Card(
        name = "midr",
        title = R.string.cpu_midr.asText(),
        elements = listOf(
            Element.Item(
                name = "implementer",
                title = R.string.cpu_midr_implementer.asText(),
                value = Value(implementer),
            ),
            Element.Item(
                name = "variant",
                title = R.string.cpu_midr_variant.asText(),
                value = Value(variant),
            ),
            Element.Item(
                name = "architecture",
                title = R.string.cpu_midr_architecture.asText(),
                value = Value(architecture),
            ),
            Element.Item(
                name = "primary_part_number",
                title = R.string.cpu_midr_primary_part_number.asText(),
                value = Value(primaryPartNumber),
            ),
            Element.Item(
                name = "revision",
                title = R.string.cpu_midr_revision.asText(),
                value = Value(revision),
            ),
        ),
    )

    private fun <T> pollFlow(
        delayDuration: Duration = 1.seconds,
        block: suspend () -> T,
    ) = flow {
        while (true) {
            emit(block())

            delay(delayDuration)
        }
    }

    companion object {
        init {
            System.loadLibrary("athena_cpu")
        }
    }
}
