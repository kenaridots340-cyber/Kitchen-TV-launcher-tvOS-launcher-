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
        versionCode = 2702
        versionName = "27.2"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a")
            isUniversalApk = true
        }
    }

    buildTypes {
        debug {
            versionNameSuffix = "-test"
        }
        release {
            isMinifyEnabled = false
            // For a distributable release, configure signing from protected GitHub secrets.
        }
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
