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
        versionCode = 2
        versionName = "0.4.2"
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
            isUniversalApk = false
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
}