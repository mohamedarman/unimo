plugins {
    id("org.jetbrains.kotlin.jvm") version "2.0.21" apply true
}

// Domain is a pure Kotlin JVM module with NO Android framework imports
// L-1 through L-6 from Rules.md §4 must be enforced

dependencies {
    // Core utilities only - no Android, no Room, no Drive, no OkHttp
    // These will be added by dependent modules as needed
}