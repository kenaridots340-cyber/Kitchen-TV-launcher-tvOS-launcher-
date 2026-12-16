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

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
