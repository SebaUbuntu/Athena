/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.packages

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.FeatureInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import dev.sebaubuntu.athena.core.ext.buildMap
import dev.sebaubuntu.athena.core.models.Element
import dev.sebaubuntu.athena.core.models.Error
import dev.sebaubuntu.athena.core.models.Image.Companion.asImage
import dev.sebaubuntu.athena.core.models.Module
import dev.sebaubuntu.athena.core.models.Resource
import dev.sebaubuntu.athena.core.models.Result
import dev.sebaubuntu.athena.core.models.Screen
import dev.sebaubuntu.athena.core.models.Text.Companion.asText
import dev.sebaubuntu.athena.core.models.Value
import dev.sebaubuntu.athena.modules.packages.ext.getInstalledPackages
import dev.sebaubuntu.athena.modules.packages.ext.getPackageInfo
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flowOf

class PackagesModule(context: Context) : Module {
    class Factory : Module.Factory {
        override fun create(context: Context) = PackagesModule(context)
    }

    private val packageManager = context.packageManager

    override val id = "packages"

    override val name = R.string.section_packages_name.asText()

    override val description = R.string.section_packages_description.asText()

    override val icon = dev.sebaubuntu.athena.core.R.drawable.ic_package_2.asImage()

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
                        elements = listOfNotNull(
                            Element.Item(
                                name = "apps",
                                title = R.string.packages_applications.asText(),
                                navigateTo = identifier / "apps",
                                image = dev.sebaubuntu.athena.core.R.drawable.ic_apps
                                    .asImage(),
                            ),
                            Element.Item(
                                name = "features",
                                title = R.string.packages_features.asText(),
                                navigateTo = identifier / "features",
                                image = dev.sebaubuntu.athena.core.R.drawable.ic_extension
                                    .asImage(),
                            ),
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                Element.Item(
                                    name = "modules",
                                    title = R.string.packages_modules.asText(),
                                    navigateTo = identifier / "modules",
                                    image = dev.sebaubuntu.athena.core.R.drawable.ic_apk_document
                                        .asImage(),
                                )
                            } else {
                                null
                            },
                        ),
                    ),
                ),
            )

            Result.Success(screen)
        }.asFlow()

        "apps" -> when (identifier.path.getOrNull(1)) {
            null -> suspend {
                val applicationInfos = packageManager.getInstalledPackages(
                    PackageManager.GET_META_DATA.toLong()
                ).sortedBy(PackageInfo::packageName)

                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.packages_applications.asText(),
                    elements = applicationInfos.map { applicationInfo ->
                        applicationInfo.getElement(
                            packageManager = packageManager,
                            navigateTo = identifier / applicationInfo.packageName,
                            fallbackIcon = dev.sebaubuntu.athena.core.R.drawable.ic_apps,
                        )
                    }
                )

                Result.Success(screen)
            }.asFlow()

            else -> when (identifier.path.getOrNull(2)) {
                null -> suspend {
                    val packageName = identifier.path[1]

                    val packageInfo = runCatching {
                        packageManager.getPackageInfo(
                            packageName,
                            PackageManager.GET_META_DATA
                                    or PackageManager.GET_SHARED_LIBRARY_FILES,
                        )
                    }.getOrNull()

                    val screen = packageInfo?.getScreen(
                        identifier = identifier,
                    )

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }.asFlow()

                else -> flowOf(Result.Failure(Error.NOT_FOUND))
            }
        }

        "features" -> when (identifier.path.getOrNull(1)) {
            null -> suspend {
                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.packages_features.asText(),
                    elements = packageManager.systemAvailableFeatures
                        .sortedBy(FeatureInfo::name)
                        .map { featureInfo -> featureInfo.getElement() },
                )

                Result.Success(screen)
            }.asFlow()

            else -> flowOf(Result.Failure(Error.NOT_FOUND))
        }

        "modules" -> when (identifier.path.getOrNull(1)) {
            null -> suspend {
                val packageInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    packageManager.getInstalledPackages(
                        PackageManager.GET_META_DATA.toLong() or PackageManager.MATCH_APEX.toLong(),
                    ).filter(PackageInfo::isApex).sortedBy(PackageInfo::packageName)
                } else {
                    listOf()
                }

                val screen = Screen.ItemListScreen(
                    identifier = identifier,
                    title = R.string.packages_applications.asText(),
                    elements = packageInfos.map { packageInfo ->
                        packageInfo.getElement(
                            packageManager = packageManager,
                            navigateTo = identifier / packageInfo.packageName,
                            fallbackIcon = dev.sebaubuntu.athena.core.R.drawable.ic_apk_document,
                        )
                    }
                )

                Result.Success(screen)
            }.asFlow()

            else -> when (identifier.path.getOrNull(2)) {
                null -> suspend {
                    val packageName = identifier.path[1]

                    val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        runCatching {
                            packageManager.getPackageInfo(
                                packageName,
                                PackageManager.GET_META_DATA.toLong()
                                        or PackageManager.GET_SHARED_LIBRARY_FILES.toLong()
                                        or PackageManager.MATCH_APEX.toLong(),
                            )
                        }.getOrNull()
                    } else {
                        null
                    }

                    val screen = packageInfo?.getScreen(
                        identifier = identifier,
                    )

                    screen?.let {
                        Result.Success(it)
                    } ?: Result.Failure(Error.NOT_FOUND)
                }.asFlow()

                else -> flowOf(Result.Failure(Error.NOT_FOUND))
            }
        }

        else -> flowOf(Result.Failure(Error.NOT_FOUND))
    }

    private fun PackageInfo.getElement(
        packageManager: PackageManager,
        navigateTo: Resource.Identifier?,
        fallbackIcon: Int,
    ) = applicationInfo.let { applicationInfo ->
        Element.Item(
            name = packageName,
            title = getNameLocalizedString(packageManager),
            navigateTo = navigateTo,
            image = applicationInfo?.loadIcon(packageManager)?.asImage() ?: fallbackIcon.asImage(),
            value = Value(packageName),
        )
    }

    private fun PackageInfo.getScreen(
        identifier: Resource.Identifier,
    ) = applicationInfo.let { applicationInfo ->
        Screen.CardListScreen(
            identifier = identifier,
            title = getNameLocalizedString(packageManager),
            elements = listOfNotNull(
                Element.Card(
                    name = "general",
                    title = dev.sebaubuntu.athena.core.R.string.general.asText(),
                    elements = listOfNotNull(
                        Element.Item(
                            name = "package_name",
                            title = R.string.packages_package_info_package_name.asText(),
                            value = Value(packageName),
                        ),
                        Element.Item(
                            name = "split_names",
                            title = R.string.packages_package_info_split_names.asText(),
                            value = Value(splitNames),
                        ),
                    ),
                ),
                applicationInfo?.run {
                    Element.Card(
                        name = "application",
                        title = R.string.packages_application.asText(),
                        elements = listOfNotNull(
                            name?.let { name ->
                                Element.Item(
                                    name = "name",
                                    title = R.string.packages_application_info_name.asText(),
                                    value = Value(name),
                                )
                            },
                            Element.Item(
                                name = "package_name",
                                title = R.string.packages_application_info_package_name.asText(),
                                value = Value(packageName),
                            ),
                            when (labelRes) {
                                0 -> null
                                else -> Element.Item(
                                    name = "label",
                                    title = R.string.packages_application_info_label.asText(),
                                    value = Value(loadLabel(packageManager).toString()),
                                )
                            },
                            nonLocalizedLabel?.let { nonLocalizedLabel ->
                                Element.Item(
                                    name = "non_localized_label",
                                    title = R.string.packages_application_info_non_localized_label.asText(),
                                    value = Value(nonLocalizedLabel.toString()),
                                )
                            },
                            icon.takeIf { it != 0 }?.let {
                                Element.Item(
                                    name = "icon",
                                    title = R.string.packages_application_info_icon.asText(),
                                    image = loadIcon(packageManager)?.asImage(),
                                )
                            },
                            banner.takeIf { it != 0 }?.let {
                                Element.Item(
                                    name = "banner",
                                    title = R.string.packages_application_info_banner.asText(),
                                    image = loadBanner(packageManager)?.asImage(),
                                )
                            },
                            logo.takeIf { it != 0 }?.let {
                                Element.Item(
                                    name = "logo",
                                    title = R.string.packages_application_info_logo.asText(),
                                    image = loadLogo(packageManager)?.asImage(),
                                )
                            },
                            metaData?.let { metaData ->
                                Element.Item(
                                    name = "meta_data",
                                    title = R.string.packages_application_info_meta_data.asText(),
                                    value = Value(
                                        metaData.keySet().mapNotNull { key ->
                                            @Suppress("DEPRECATION")
                                            metaData.get(key)?.let { value ->
                                                "$key=$value"
                                            }
                                        }.toTypedArray()
                                    ),
                                )
                            },
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                                Element.Item(
                                    name = "is_archived",
                                    title = R.string.packages_application_info_is_archived.asText(),
                                    value = Value(isArchived),
                                )
                            } else {
                                null
                            },
                            taskAffinity?.let { taskAffinity ->
                                Element.Item(
                                    name = "task_affinity",
                                    title = R.string.packages_application_info_task_affinity.asText(),
                                    value = Value(taskAffinity),
                                )
                            },
                            permission?.let { permission ->
                                Element.Item(
                                    name = "permission",
                                    title = R.string.packages_application_info_permission.asText(),
                                    value = Value(permission),
                                )
                            },
                            Element.Item(
                                name = "process_name",
                                title = R.string.packages_application_info_process_name.asText(),
                                value = Value(processName),
                            ),
                            className?.let { className ->
                                Element.Item(
                                    name = "class_name",
                                    title = R.string.packages_application_info_class_name.asText(),
                                    value = Value(className),
                                )
                            },
                            loadDescription(packageManager)?.let { description ->
                                Element.Item(
                                    name = "description",
                                    title = R.string.packages_application_info_description.asText(),
                                    value = Value(description.toString()),
                                )
                            },
                            manageSpaceActivityName?.let { manageSpaceActivityName ->
                                Element.Item(
                                    name = "manage_space_activity_name",
                                    title = R.string.packages_application_info_manage_space_activity_name.asText(),
                                    value = Value(manageSpaceActivityName),
                                )
                            },
                            backupAgentName?.let { backupAgentName ->
                                Element.Item(
                                    name = "backup_agent_name",
                                    title = R.string.packages_application_info_backup_agent_name.asText(),
                                    value = Value(backupAgentName),
                                )
                            },
                            Element.Item(
                                name = "flags",
                                title = R.string.packages_application_info_flags.asText(),
                                value = Value.Bitmask(
                                    value = flags,
                                    valueToStringResId = @Suppress("DEPRECATION") mapOf(
                                        ApplicationInfo.FLAG_SYSTEM to R.string.packages_application_info_flag_system,
                                        ApplicationInfo.FLAG_DEBUGGABLE to R.string.packages_application_info_flag_debuggable,
                                        ApplicationInfo.FLAG_HAS_CODE to R.string.packages_application_info_flag_has_code,
                                        ApplicationInfo.FLAG_PERSISTENT to R.string.packages_application_info_flag_persistent,
                                        ApplicationInfo.FLAG_FACTORY_TEST to R.string.packages_application_info_flag_factory_test,
                                        ApplicationInfo.FLAG_ALLOW_TASK_REPARENTING to R.string.packages_application_info_flag_allow_task_reparenting,
                                        ApplicationInfo.FLAG_ALLOW_CLEAR_USER_DATA to R.string.packages_application_info_flag_allow_clear_user_data,
                                        ApplicationInfo.FLAG_UPDATED_SYSTEM_APP to R.string.packages_application_info_flag_updated_system_app,
                                        ApplicationInfo.FLAG_TEST_ONLY to R.string.packages_application_info_flag_test_only,
                                        ApplicationInfo.FLAG_SUPPORTS_SMALL_SCREENS to R.string.packages_application_info_flag_supports_small_screens,
                                        ApplicationInfo.FLAG_SUPPORTS_NORMAL_SCREENS to R.string.packages_application_info_flag_supports_normal_screens,
                                        ApplicationInfo.FLAG_SUPPORTS_LARGE_SCREENS to R.string.packages_application_info_flag_supports_large_screens,
                                        ApplicationInfo.FLAG_SUPPORTS_XLARGE_SCREENS to R.string.packages_application_info_flag_supports_xlarge_screens,
                                        ApplicationInfo.FLAG_RESIZEABLE_FOR_SCREENS to R.string.packages_application_info_flag_resizeable_for_screens,
                                        ApplicationInfo.FLAG_SUPPORTS_SCREEN_DENSITIES to R.string.packages_application_info_flag_supports_screen_densities,
                                        ApplicationInfo.FLAG_VM_SAFE_MODE to R.string.packages_application_info_flag_vm_safe_mode,
                                        ApplicationInfo.FLAG_ALLOW_BACKUP to R.string.packages_application_info_flag_allow_backup,
                                        ApplicationInfo.FLAG_KILL_AFTER_RESTORE to R.string.packages_application_info_flag_kill_after_restore,
                                        ApplicationInfo.FLAG_RESTORE_ANY_VERSION to R.string.packages_application_info_flag_restore_any_version,
                                        ApplicationInfo.FLAG_EXTERNAL_STORAGE to R.string.packages_application_info_flag_external_storage,
                                        ApplicationInfo.FLAG_LARGE_HEAP to R.string.packages_application_info_flag_large_heap,
                                        ApplicationInfo.FLAG_STOPPED to R.string.packages_application_info_flag_stopped,
                                        ApplicationInfo.FLAG_SUPPORTS_RTL to R.string.packages_application_info_flag_supports_rtl,
                                        ApplicationInfo.FLAG_INSTALLED to R.string.packages_application_info_flag_installed,
                                        ApplicationInfo.FLAG_IS_DATA_ONLY to R.string.packages_application_info_flag_is_data_only,
                                        ApplicationInfo.FLAG_IS_GAME to R.string.packages_application_info_flag_is_game,
                                        ApplicationInfo.FLAG_FULL_BACKUP_ONLY to R.string.packages_application_info_flag_full_backup_only,
                                        ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC to R.string.packages_application_info_flag_uses_cleartext_traffic,
                                        ApplicationInfo.FLAG_MULTIARCH to R.string.packages_application_info_flag_multiarch,
                                    ),
                                ),
                            ),
                            requiresSmallestWidthDp.takeIf { it != 0 }
                                ?.let { requiresSmallestWidthDp ->
                                    Element.Item(
                                        name = "requires_smallest_width_dp",
                                        title = R.string.packages_application_info_requires_smallest_width_dp.asText(),
                                        value = Value(requiresSmallestWidthDp),
                                    )
                                },
                            compatibleWidthLimitDp.takeIf { it != 0 }
                                ?.let { compatibleWidthLimitDp ->
                                    Element.Item(
                                        name = "compatible_width_limit_dp",
                                        title = R.string.packages_application_info_compatible_width_limit_dp.asText(),
                                        value = Value(compatibleWidthLimitDp),
                                    )
                                },
                            largestWidthLimitDp.takeIf { it != 0 }?.let {
                                Element.Item(
                                    name = "largest_width_limit_dp",
                                    title = R.string.packages_application_info_largest_width_limit_dp.asText(),
                                    value = Value(largestWidthLimitDp),
                                )
                            },
                            Element.Item(
                                name = "storage_uuid",
                                title = R.string.packages_application_info_storage_uuid.asText(),
                                value = Value(storageUuid.toString()),
                            ),
                            Element.Item(
                                name = "source_dir",
                                title = R.string.packages_application_info_source_dir.asText(),
                                value = Value(sourceDir),
                            ),
                            Element.Item(
                                name = "public_source_dir",
                                title = R.string.packages_application_info_public_source_dir.asText(),
                                value = Value(publicSourceDir),
                            ),
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                splitNames?.let { splitNames ->
                                    Element.Item(
                                        name = "split_names",
                                        title = R.string.packages_application_info_split_names.asText(),
                                        value = Value(splitNames),
                                    )
                                }
                            } else {
                                null
                            },
                            splitSourceDirs?.let { splitSourceDirs ->
                                Element.Item(
                                    name = "split_source_dirs",
                                    title = R.string.packages_application_info_split_source_dirs.asText(),
                                    value = Value(splitSourceDirs),
                                )
                            },
                            splitPublicSourceDirs?.let { splitPublicSourceDirs ->
                                Element.Item(
                                    name = "split_public_source_dirs",
                                    title = R.string.packages_application_info_split_public_source_dirs.asText(),
                                    value = Value(splitPublicSourceDirs),
                                )
                            },
                            sharedLibraryFiles?.let { sharedLibraryFiles ->
                                Element.Item(
                                    name = "shared_library_files",
                                    title = R.string.packages_application_info_shared_library_files.asText(),
                                    value = Value(sharedLibraryFiles),
                                )
                            },
                            Element.Item(
                                name = "data_dir",
                                title = R.string.packages_application_info_data_dir.asText(),
                                value = Value(dataDir),
                            ),
                            deviceProtectedDataDir?.let { deviceProtectedDataDir ->
                                Element.Item(
                                    name = "device_protected_data_dir",
                                    title = R.string.packages_application_info_device_protected_data_dir.asText(),
                                    value = Value(deviceProtectedDataDir),
                                )
                            },
                            nativeLibraryDir?.let { nativeLibraryDir ->
                                Element.Item(
                                    name = "native_library_dir",
                                    title = R.string.packages_application_info_native_library_dir.asText(),
                                    value = Value(nativeLibraryDir),
                                )
                            },
                            Element.Item(
                                name = "uid",
                                title = R.string.packages_application_info_uid.asText(),
                                value = Value(uid),
                            ),
                            Element.Item(
                                name = "min_sdk_version",
                                title = R.string.packages_application_info_min_sdk_version.asText(),
                                value = Value(minSdkVersion),
                            ),
                            Element.Item(
                                name = "target_sdk_version",
                                title = R.string.packages_application_info_target_sdk_version.asText(),
                                value = Value(targetSdkVersion),
                            ),
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Element.Item(
                                    name = "compile_sdk_version",
                                    title = R.string.packages_application_info_compile_sdk_version.asText(),
                                    value = Value(compileSdkVersion),
                                )
                            } else {
                                null
                            },
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                compileSdkVersionCodename?.let { compileSdkVersionCodename ->
                                    Element.Item(
                                        name = "compile_sdk_version_codename",
                                        title = R.string.packages_application_info_compile_sdk_version_codename.asText(),
                                        value = Value(compileSdkVersionCodename),
                                    )
                                }
                            } else {
                                null
                            },
                            Element.Item(
                                name = "enabled",
                                title = R.string.packages_application_info_enabled.asText(),
                                value = Value(enabled),
                            ),
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                appComponentFactory?.let { appComponentFactory ->
                                    Element.Item(
                                        name = "app_component_factory",
                                        title = R.string.packages_application_info_app_component_factory.asText(),
                                        value = Value(appComponentFactory),
                                    )
                                }
                            } else {
                                null
                            },
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                Element.Item(
                                    name = "category",
                                    title = R.string.packages_application_info_category.asText(),
                                    value = Value.Number(
                                        value = category,
                                        valueToStringResId = buildMap(
                                            ApplicationInfo.CATEGORY_UNDEFINED to R.string.packages_application_info_category_undefined,
                                            ApplicationInfo.CATEGORY_GAME to R.string.packages_application_info_category_game,
                                            ApplicationInfo.CATEGORY_AUDIO to R.string.packages_application_info_category_audio,
                                            ApplicationInfo.CATEGORY_VIDEO to R.string.packages_application_info_category_video,
                                            ApplicationInfo.CATEGORY_IMAGE to R.string.packages_application_info_category_image,
                                            ApplicationInfo.CATEGORY_SOCIAL to R.string.packages_application_info_category_social,
                                            ApplicationInfo.CATEGORY_NEWS to R.string.packages_application_info_category_news,
                                            ApplicationInfo.CATEGORY_MAPS to R.string.packages_application_info_category_maps,
                                            ApplicationInfo.CATEGORY_PRODUCTIVITY to R.string.packages_application_info_category_productivity,
                                        ) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                put(
                                                    ApplicationInfo.CATEGORY_ACCESSIBILITY,
                                                    R.string.packages_application_info_category_accessibility,
                                                )
                                            }
                                        },
                                    ),
                                )
                            } else {
                                null
                            },
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Element.Item(
                                    name = "request_raw_external_storage_access",
                                    title = R.string.packages_application_info_request_raw_external_storage_access.asText(),
                                    value = Value(
                                        value = requestRawExternalStorageAccess,
                                        valueToStringResId = mapOf(
                                            ApplicationInfo.RAW_EXTERNAL_STORAGE_ACCESS_DEFAULT to R.string.packages_application_info_request_raw_external_storage_access_default,
                                            ApplicationInfo.RAW_EXTERNAL_STORAGE_ACCESS_REQUESTED to R.string.packages_application_info_request_raw_external_storage_access_requested,
                                            ApplicationInfo.RAW_EXTERNAL_STORAGE_ACCESS_NOT_REQUESTED to R.string.packages_application_info_request_raw_external_storage_access_not_requested,
                                        ),
                                    ),
                                )
                            } else {
                                null
                            },
                        ),
                    )
                },
            ),
        )
    }

    private fun FeatureInfo.getElement() = Element.Item(
        name = name ?: "req_gles_version",
        title = getNameLocalizedString(),
        image = dev.sebaubuntu.athena.core.R.drawable.ic_extension
            .asImage(),
        value = when (name) {
            null -> when (reqGlEsVersion) {
                FeatureInfo.GL_ES_VERSION_UNDEFINED -> null
                else -> Value(reqGlEsVersion)
            }

            else -> version.takeIf {
                it != FeatureInfo.GL_ES_VERSION_UNDEFINED
            }?.let(Value.Companion::invoke)
        },
    )

    companion object {
        private fun PackageInfo.getNameLocalizedString(
            packageManager: PackageManager,
        ) = applicationInfo?.let { applicationInfo ->
            when (applicationInfo.labelRes) {
                0 -> null
                else -> applicationInfo.loadLabel(packageManager).asText()
            }
        } ?: dev.sebaubuntu.athena.core.R.string.unknown.asText()

        private fun FeatureInfo.getNameLocalizedString() =
            name?.asText() ?: R.string.packages_feature_required_gles_version.asText()
    }
}
