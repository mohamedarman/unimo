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
    implementation(project(":core"))
    
    // Room persistence
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    
    // Lifecycle - needed by Room
    implementation("androidx.lifecycle:lifecycle-runtime:2.8.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.0")
    
    // Optional: observed fields
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.0")
}