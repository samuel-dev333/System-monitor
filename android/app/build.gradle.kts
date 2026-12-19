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
        versionCode = 26
        versionName = "0.5.16"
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