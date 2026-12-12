plugins {
    id("com.android.application")
}

android {
    namespace = "ru.magixnvrsk.kidsplay"
    compileSdk = 35

    defaultConfig {
        applicationId = "ru.magixnvrsk.kidsplay"
        minSdk = 13
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}
