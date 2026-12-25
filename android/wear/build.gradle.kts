plugins {
    id("com.android.application")
}

android {
    namespace = "dev.samuel.systemmonitor.wear"
    compileSdk = 36

    buildFeatures { buildConfig = true }

    defaultConfig {
        applicationId = "dev.samuel.systemmonitor.wear"
        minSdk = 30
        targetSdk = 36
        versionCode = 45
        versionName = "1.26.12.1"
        ndk { abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64") }
    }

    ndkVersion = "30.0.16248370"

    externalNativeBuild {
        cmake {
            path = file("../app/src/main/cpp/CMakeLists.txt")
            version = "3.31.6"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
