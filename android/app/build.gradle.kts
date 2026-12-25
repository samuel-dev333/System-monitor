plugins {
    id("com.android.application")
}

android {
    namespace = "dev.samuel.systemmonitor"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.samuel.systemmonitor"
        minSdk = 23
        targetSdk = 36
        versionCode = 44
        versionName = "1.26.11.1"
        ndk { abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64") }
    }

    ndkVersion = "30.0.16248370"

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.31.6"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.core:core:1.17.0")
    implementation("com.android.installreferrer:installreferrer:2.2")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
