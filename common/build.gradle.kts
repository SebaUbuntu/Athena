/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.sebaubuntu.athena.common"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.android.compileSdkMinor.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()

        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":core"))

    implementation(project(":module-audio"))
    implementation(project(":module-biometrics"))
    implementation(project(":module-bluetooth"))
    implementation(project(":module-build"))
    implementation(project(":module-camera"))
    implementation(project(":module-cpu"))
    implementation(project(":module-device"))
    implementation(project(":module-display"))
    implementation(project(":module-drm"))
    implementation(project(":module-gnss"))
    implementation(project(":module-gpu"))
    implementation(project(":module-health"))
    implementation(project(":module-input"))
    //implementation(project(":module-lights"))
    implementation(project(":module-media"))
    implementation(project(":module-nfc"))
    implementation(project(":module-packages"))
    implementation(project(":module-ril"))
    implementation(project(":module-security"))
    implementation(project(":module-sensors"))
    implementation(project(":module-services"))
    implementation(project(":module-storage"))
    implementation(project(":module-systemproperties"))
    implementation(project(":module-thermal"))
    implementation(project(":module-treble"))
    implementation(project(":module-user"))
    //implementation(project(":module-uwb"))
    implementation(project(":module-wifi"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
}
