plugins {
    id("com.android.application") version "8.7.3" apply true
    id("org.jetbrains.kotlin.android") version "2.0.21" apply true
    id("org.jetbrains.kotlin.kapt") version "2.0.21" apply true
    id("com.google.gms.google-services") version "4.4.2" apply true
}

android {
    namespace = "unimo.app"
    compileSdk = 35
    targetSdk = 35

    defaultConfig {
        applicationId = "unimo.app"
        minSdk = 26
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.8.0"
    }

    packagingOptions {
        + "META-INF/*"
    }
}

dependencies {
    // Performance and convenience
    debugImplementation("com.facebook.flavor:flavor-installer") { hide = true }
}