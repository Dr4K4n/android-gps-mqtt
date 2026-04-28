# GPS MQTT Tracker

An Android application that tracks GPS location in the background, stores it in SQLite, and sends records to an MQTT broker when WiFi is available.

## Features

- **Background GPS Tracking**: Collects GPS coordinates even when the app is in the background
- **Foreground Service**: Runs with a persistent notification to prevent OS from killing the service
- **SQLite Storage**: All location records stored locally in a SQLite database
- **MQTT Integration**: Sends pending records to an MQTT broker when WiFi is available
- **Auto-start on Boot**: Location tracking automatically starts when device boots
- **Configurable Intervals**: Customize GPS and MQTT check intervals
- **Settings Screen**: Configure MQTT broker host, port, topic, and credentials
- **Last 10 Records**: Main screen displays the 10 most recent location records

## Project Structure

```
LocationTracker/
├── app/
│   ├── build.gradle                    # Build configuration with dependencies & JaCoCo
│   ├── proguard-rules.pro              # ProGuard rules
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml     # App manifest with permissions & services
│       │   ├── java/de/schnitzelhoelle/androidgpsmqtt/
│       │   │   ├── model/              # Data models
│       │   │   │   ├── LocationRecord.java
│       │   │   │   └── MqttSettings.java
│       │   │   ├── db/                 # Database layer
│       │   │   │   ├── LocationDatabaseHelper.java
│       │   │   │   └── SettingsRepository.java
│       │   │   ├── service/            # Background services
│       │   │   │   ├── LocationService.java      # GPS tracking foreground service
│       │   │   │   ├── MqttService.java          # MQTT communication
│       │   │   │   ├── MqttLocationClient.java   # MQTT client logic
│       │   │   │   ├── MqttClientConnection.java # MQTT connection wrapper
│       │   │   │   ├── BootReceiver.java         # Auto-start on boot
│       │   │   │   └── WifiChangeReceiver.java   # WiFi change detection
│       │   │   ├── ui/                 # UI components
│       │   │   │   ├── MainActivity.java
│       │   │   │   └── SettingsActivity.java
│       │   │   └── adapter/            # UI adapters
│       │   │       └── LocationRecordAdapter.java
│       │   └── res/                    # Resources (layouts, strings, etc.)
│       ├── test/java/                  # Unit tests (Robolectric + JaCoCo)
│       └── androidTest/java/           # Instrumentation tests
├── build.gradle                        # Root build file (AGP 8.1.0)
├── settings.gradle                     # Project settings
└── gradle/wrapper/                     # Gradle wrapper (Gradle 8.5)
```

## Architecture

### Test Driven Development (TDD)

This project follows TDD principles:
1. **Tests written first** - Unit tests define expected behavior
2. **Minimal implementation** - Only enough code to pass tests
3. **Refactor** - Clean up code while keeping tests green

### Background Tracking Implementation

The app uses Android's **Foreground Service** API to ensure GPS tracking continues when the app is in the background:

1. **Foreground Service with Notification**: The `LocationService` runs as a foreground service with a persistent notification
2. **START_STICKY Flag**: Android will restart the service if it's killed by the system
3. **Boot Receiver**: Service automatically starts on device boot via `BootReceiver`
4. **GPS + Network Providers**: Uses both GPS and network location providers for better accuracy

### Key Components

- **LocationService**: Foreground service that collects GPS data every 5 seconds (or 10m movement)
- **MqttService**: Handles MQTT connection and sends pending records
- **BootReceiver**: Starts services automatically on device boot
- **WifiChangeReceiver**: Triggers MQTT send when WiFi becomes available
- **LocationDatabaseHelper**: SQLite database operations
- **SettingsRepository**: SharedPreferences for MQTT configuration

## Setup

### Prerequisites

- Android Studio (with SDK 33 or higher)
- Android SDK 33 (Android 13)
- Gradle 8.5
- JDK 8 or higher

### Building

```bash
cd LocationTracker
./gradlew assembleDebug
```

### Running Tests

```bash
# Unit tests (Robolectric)
./gradlew testDebugUnitTest

# Generate JaCoCo coverage report
./gradlew jacocoTestReport

# Instrumentation tests (requires device/emulator)
./gradlew connectedAndroidTest
```

## Configuration

1. Open the app and tap the ⚙ settings icon
2. Enter your MQTT broker details:
   - **Host**: Your MQTT broker address (e.g., `broker.emqx.io`)
   - **Port**: MQTT port (default: 1883)
   - **Topic**: Publishing topic (e.g., `location/updates`)
   - **Username/Password**: Optional authentication
3. Tap "Save Settings"
4. Tap "Start Tracking" to begin GPS tracking

## Permissions

The app requires the following permissions:

- `ACCESS_FINE_LOCATION` - GPS location access
- `ACCESS_COARSE_LOCATION` - Network-based location
- `INTERNET` - MQTT communication
- `ACCESS_WIFI_STATE` / `CHANGE_WIFI_STATE` - WiFi monitoring
- `RECEIVE_BOOT_COMPLETED` - Auto-start on boot
- `FOREGROUND_SERVICE` - Persistent notification
- `FOREGROUND_SERVICE_LOCATION` - Location foreground service type (Android 14+)

## Database Schema

**Table: locations**

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER | Primary key (auto-increment) |
| latitude | REAL | GPS latitude |
| longitude | REAL | GPS longitude |
| accuracy | REAL | GPS accuracy in meters |
| timestamp | INTEGER | Unix timestamp (ms) |
| status | TEXT | PENDING, SENT, or ERROR |

## MQTT Message Format

Location records are sent as JSON:

```json
{
  "id": 1,
  "lat": 37.774900,
  "lng": -122.419400,
  "acc": 10.5,
  "ts": 1617234567890,
  "status": "PENDING"
}
```

## Test Coverage

This project uses **JaCoCo** for code coverage reporting:

- **Unit Tests**: 37 tests covering LocationService, MqttService, MainActivity, and SettingsActivity
- **Coverage Report**: Generated at `app/build/reports/jacoco/jacocoTestReport/html/index.html`

## License

MIT License
