plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
    id("com.google.gms.google-services")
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
    // AndroidX
    implementation("androidx.activity:activity-ktx:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.core:core-ktx:1.13.0")
    implementation("androidx.fragment:fragment-ktx:1.6.0")
    implementation("androidx.window:window-java:1.2.0-beta06")
    
    // Compose
    implementation("androidx.compose.ui:ui:1.8.0")
    implementation("androidx.compose.ui:ui-graphics:1.8.0")
    implementation("androidx.compose.ui:ui-tooling:1.8.0")
    implementation("androidx.compose.ui:ui-saved-state:1.8.0")
    implementation("androidx.compose.material:material:1.11.0")
    implementation("androidx.compose.material:material-icons-core:1.11.0")
    implementation("androidx.compose.animation:animation:1.8.0")
    implementation("androidx.compose.foundation:foundation:1.8.0")
    implementation("androidx.compose.foundation:foundation-layout:1.8.0")
    implementation("androidx.compose.material3:material3:1.1.0-rc03")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose-ktx:2.7.7")
    
    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    implementation("androidx.work:work-guava:2.9.0")
    
    // OKHttp for network (used in cloud layer, kept at app level for convenience)
    implementation("com.squareup.okhttp:okhttp:4.12.0")
    
    // Kotlin serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.3.9")
    implementation("org.jetbrains.kotlin:kotlinx-serialization-api:1.3.9")
    
    // Glide for image loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")
    
    // Google Services
    implementation("com.google.android.gms:play-services-auth:21.1.0")
    implementation("com.google.android.gms:play-services-base:18.3.0")
    
    // App auth - NOT used per Rules.md FP-3, Appendix A
    // No AppAuth-Android dependency
    
    // Testing
    debugImplementation(junit)
    debugImplementation(mockk)
}