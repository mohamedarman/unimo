plugins {
    id("org.jetbrains.kotlin.jvm") version "2.0.21" apply true
}

dependencies {
    // Shared result/error types used across modules
    implementation(project(":domain"))
    
    // Testing fixtures
    testImplementation(junit)
    testImplementation(mockk)
}