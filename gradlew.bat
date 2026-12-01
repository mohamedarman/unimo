@echo off
:: Gradle Wrapper for Unified Cloud File Manager
:: This script bootstraps Gradle for the project.

set SCRIPT_DIR=%~dp0
set GRADLE_WRAPPER_VERSION=8.11.1

:: Try to find cached Gradle distribution
set GRADLE_USER_HOME=%APPDATA%\Gradle
if not exist "%GRADLE_USER_HOME%\wrapper\gradle-wrapper.jar" (
    echo Downloading Gradle %GRADLE_WRAPPER_VERSION%...
    mkdir "%GRADLE_USER_HOME%\wrapper" 2>nul
    curl -s -o "%GRADLE_USER_HOME%\wrapper\gradle-%GRADLE_WRAPPER_VERSION%-all.zip" "https://services.gradle.org/distributions/gradle-%GRADLE_WRAPPER_VERSION%-all.zip" 2>nul
)

:: Run Gradle - use system JAVA_HOME or fall back to installed JDK
set JAVA_HOME=%JAVA_HOME%
if not defined JAVA_HOME (
    set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot
)
"%JAVA_HOME%\bin\java.exe" -Dgradle.user.home=%GRADLE_USER_HOME% -jar "%GRADLE_USER_HOME%\wrapper\gradle-wrapper.jar" %*

echo.
echo Gradle build complete.
pause