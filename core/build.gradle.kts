plugins {
    id("org.jetbrains.kotlin.jvm")
}

dependencies {
    // Shared result/error types used across modules
    implementation(project(":domain"))
    
    // Testing fixtures
    testImplementation(junit)
    testImplementation(mockk)
}