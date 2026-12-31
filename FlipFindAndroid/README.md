# FLIPFIND Android

Native Android app (Kotlin + Jetpack Compose), monochrome glass-inspired UI and adaptive launcher icon.

## Four free OLX searches

- Displays and phone screens
- Working phones
- Broken phones / phones for parts
- Cheap phones worth comparing for resale

Each category opens an OLX Ukraine search for all of Ukraine, with price ascending requested. You can add a model or keyword to the search.

## Important limitation

This version uses OLX's own search page and does not scrape OLX or display fabricated sample listings. Current offers, listing details and direct advert links are shown by OLX after opening the search. No API key or paid service is needed.

## Build

Open this folder in Android Studio, or run:
```bash
gradle assembleDebug
```
The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions also builds the APK and uploads it as the `FLIPFIND-Android-APK` artifact.
