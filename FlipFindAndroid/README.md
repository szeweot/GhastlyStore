# FLIPFIND Android

Native Android app (Kotlin + Jetpack Compose), monochrome glass-inspired UI and adaptive launcher icon.

## Build
Open this folder in Android Studio, or run:
```bash
gradle assembleDebug
```
The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions also builds the APK and uploads it as the `FLIPFIND-Android-APK` artifact.

## Current prototype status
The four category tabs, local filtering, sorting, and outbound OLX Ukraine search links are implemented. Listing cards and market prices are sample data only; live OLX listings are not connected. A permitted listing data source/API and price-estimation pipeline are needed before the app can claim to scan live listings or calculate reliable resale margins.
