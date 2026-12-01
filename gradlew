#!/usr/bin/env bash
# Gradle Wrapper for Unified Cloud File Manager
# This script bootstraps Gradle for the project.
# Project: unimo
# Gradle version: 8.11.1

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
GRADLE_VERSION="8.11.1"
GRADLE_USER_HOME="${HOME:-${HOME}}/.gradle"

# Try to find cached Gradle distribution
WRAPPER_JAR="$GRADLE_USER_HOME/wrapper/gradle-wrapper.jar"
WRAPPER_PROPERTIES="$PROJECT_DIR/gradle-wrapper.properties"

if [ ! -e "$WRAPPER_JAR" ]; then
  echo "Gradle wrapper JAR not found. Attempting download from services.gradle.org..."
  mkdir -p "$GRADLE_USER_HOME/wrapper"
  if command -v curl >/dev/null 2>&1; then
    curl -s -o "$GRADLE_USER_HOME/wrapper/gradle-$GRADLE_VERSION-all.zip" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-all.zip" 2>/dev/null && echo "Download complete" || echo "Download failed"
  elif command -v wget >/dev/null 2>&1; then
    wget -q -O "$GRADLE_USER_HOME/wrapper/gradle-$GRADLE_VERSION-all.zip" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-all.zip" 2>/dev/null && echo "Download complete" || echo "Download failed"
  else
    echo "No curl or wget available for download"
  fi
fi

# Find Java runtime
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  JAVA="$JAVA_HOME/bin/java"
else
  JAVA="java"
fi

# Execute Gradle wrapper
if [ -e "$WRAPPER_JAR" ]; then
  exec "$JAVA" -Dgradle.user.home="$GRADLE_USER_HOME" -jar "$WRAPPER_JAR" "$@"
else
  echo "ERROR: Gradle wrapper JAR not found. Cannot run Gradle build."
  echo "The wrapper properties point to Gradle $GRADLE_VERSION."
  echo "Please ensure the Gradle distribution is available or run: ./gradlew --help"
  exit 1
fi