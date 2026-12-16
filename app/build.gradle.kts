plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.kenari.kitchentvlauncher"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kenari.kitchentvlauncher"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0-beta1"
    }

    // Produce two useful install packages: a universal APK and a smaller
    // ARM64-only APK for current Fire TV hardware.
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a")
            isUniversalApk = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
