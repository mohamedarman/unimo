plugins {
    id("org.jetbrains.kotlin.jvm") version "2.0.21" apply true
    id("com.android.library") version "8.7.3" apply true
}

android {
    compileSdk = 35
    targetSdk = 35
    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":core"))
    
    // Google Drive API client - OkHttp + serialization
    implementation("com.squareup.okhttp:okhttp:4.12.0")
    implementation("com.squareup.okhttp:okhttp-webmock:4.12.0") // for testing
    
    // Kotlin serialization for JSON
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.3.9")
    kapt("org.jetbrains.kotlin:kotlinx-serialization-metadata-jvm:1.3.9-RNAndroid")
    
    // Quota governor and retry policy
    implementation(project(":core"))
}