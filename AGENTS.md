# AGENTS.md — android-gps-mqtt

## Project

Android app that runs a foreground service, polls GPS every few seconds, and publishes coordinates to a configurable MQTT broker.

## Architecture

- `Service` (foreground, with persistent notification) → `FusedLocationProviderClient` → MQTT publisher
- MQTT config (broker URI, port, topic, auth) stored in `SharedPreferences` or build config
- Kotlin/JVM target, minSdk 26+ (FusedLocationProvider requires API 26+)

## Key setup

- Android SDK with `google()` and `mavenCentral()` in settings.gradle
- Kotlin 1.9+ (or AGP default), AGP 8+
- MQTT client: Paho (`org.eclipse.paho:org.eclipse.paho.client.mqttv3`) or Eclipse Mosquitto

## Permissions (must be declared in manifest)

- `ACCESS_FINE_LOCATION` (required for GPS)
- `ACCESS_COARSE_LOCATION` (fallback)
- `FOREGROUND_SERVICE`
- `FOREGROUND_SERVICE_LOCATION` (Android 14+)
- `POST_NOTIFICATIONS` (Android 13+)
- `INTERNET` (MQTT)

For Android 10+ (API 29+) background location: `ACCESS_BACKGROUND_LOCATION` required if tracking continues when app goes to background.

## Runtime permissions

Location permissions must be requested at runtime before starting the service. `ACCESS_BACKGROUND_LOCATION` needs a separate request if tracking continues when app is not in foreground.

## Build / run

```
./gradlew assembleDebug          # build debug APK
./gradlew installDebug           # install to connected device
./gradlew connectedDebugAndroidTest  # run instrumentation tests
```

## Gotchas

- Foreground service requires a notification channel (Android 8+) and `startForeground()` within 5 seconds
- On Android 12+, `FOREGROUND_SERVICE_LOCATION` type must be specified in the service manifest entry
- FusedLocationProvider may return cached/coarse location; use `LocationRequest.PRIORITY_HIGH_ACCURACY` for GPS
- MQTT reconnection must be handled — network drops are common
- Battery optimization / Doze mode will kill background services unless whitelisted; consider ignoring battery optimization
- Emulator GPS is unreliable — test on physical device
