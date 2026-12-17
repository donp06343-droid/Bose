# J1 NEXUS

Standalone Java Android application for Samsung Galaxy J1 (SM-J100M), targeting Android 4.4.4 / API 19.

Builds are configured in `.github/workflows/build.yml` and publish the debug APK as a GitHub Actions artifact.

This project lives on the `j1-nexus` branch. The original `main` branch remains unchanged.

Build configuration updated for hosted Android SDK installation.

CI package list uses the supported comma-separated SDK format.

Build runner SDK installation now uses the preinstalled command-line manager directly.

SDK manager path corrected for the hosted runner image.

Fixed Java 8 compatibility setting for Gradle build.

CI now pins Gradle 8.7 directly, avoiding dynamic wrapper generation.
