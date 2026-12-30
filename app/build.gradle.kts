plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

val troveVersionCode = rootProject.extra["troveVersionCode"] as Int
val troveVersionName = rootProject.extra["troveVersionName"] as String
val trovePreReleaseSuffix = rootProject.extra["trovePreReleaseSuffix"] as String
val troveBuildId = rootProject.extra["troveBuildId"] as String

android {
    namespace = "com.hectorzaga.personaltrove"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.hectorzaga.personaltrove"
        minSdk = 26
        targetSdk = 35
        versionCode = troveVersionCode
        versionName = troveVersionName

        buildConfigField("String", "BUILD_ID", "\"$troveBuildId\"")
        buildConfigField("String", "BASE_VERSION_NAME", "\"$troveVersionName\"")

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }

    val hasReleaseSigning = rootProject.extra["troveHasReleaseSigning"] as Boolean
    if (hasReleaseSigning) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(rootProject.extra["troveKeystoreFile"] as String)
                storePassword = rootProject.extra["troveKeystorePassword"] as String
                keyAlias = rootProject.extra["troveKeyAlias"] as String
                keyPassword = rootProject.extra["troveKeyPassword"] as String
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            if (trovePreReleaseSuffix.isNotEmpty()) {
                versionNameSuffix = "-$trovePreReleaseSuffix"
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = if (trovePreReleaseSuffix.isNotEmpty()) {
                "-$trovePreReleaseSuffix+$troveBuildId"
            } else {
                "+$troveBuildId"
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

val abiCodes = mapOf("armeabi-v7a" to 1, "arm64-v8a" to 2, "x86_64" to 3)
android.applicationVariants.all {
    val variantBuildType = buildType.name
    outputs.map { it as com.android.build.gradle.internal.api.ApkVariantOutputImpl }.forEach { output ->
        val abi = output.getFilter(com.android.build.OutputFile.ABI)
        val abiMultiplier = abiCodes[abi] ?: 0
        output.versionCodeOverride = (android.defaultConfig.versionCode ?: 1) * 10 + abiMultiplier
        val buildSuffix = if (variantBuildType == "release") "" else "-$variantBuildType"
        val abiSegment = if (abi.isNullOrBlank()) "" else "-$abi"
        output.outputFileName = "PersonalTrove-$troveVersionName$abiSegment$buildSuffix.apk"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.work.runtime.ktx)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
}
