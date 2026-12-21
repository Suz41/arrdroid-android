# ArrDroid

A lightweight Android dashboard for managing your self-hosted media services.

ArrDroid brings your **Radarr, Sonarr, Seerr, Transmission, and FlareSolverr** instances into one place.

## Features

- Manage multiple service instances
- View service availability and status
- See service-specific information:
  - Radarr: movie count and version
  - Sonarr: series count and version
  - Seerr: pending requests
  - Transmission: active downloads
  - FlareSolverr: health status
- Refresh all services or individual services
- Add, edit, and remove service connections
- Store configuration locally on the device

## Requirements

- Android 7.0 (API 24) or later
- A reachable instance of each service you want to connect

## Setup

1. Install and open ArrDroid.
2. Select **Add Service**.
3. Choose the service type.
4. Enter a name and the service address, including its port.
5. Add the API key or authentication details if required.
6. Save the connection.

Your phone must be able to reach the configured server. This can be through the same local network or a VPN.

## Build

### Android Studio

1. Open the project in Android Studio.
2. Allow Gradle to sync.
3. Select the release build variant.
4. Build the APK using **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

### Command line

```bash
gradle --no-daemon :app:assembleRelease
```

The release APK is generated at:

```
app/build/outputs/apk/release/
```

GitHub Actions also builds the release APK when relevant changes are pushed to `main`. Download the generated APK from the workflow run's **Artifacts** section.

## Service credentials

- **Radarr / Sonarr:** Settings > General > API Key
- **Seerr:** Settings > General > API Key
- **Transmission:** Uses its RPC endpoint and configured authentication
- **FlareSolverr:** No API key is required by default

## Privacy and network

Service configuration is stored locally on the device using Android SharedPreferences. ArrDroid connects directly to the service addresses you configure.

HTTP connections are supported for local networks. For connections over the internet, use HTTPS and secure your services appropriately.

## Tech stack

- Kotlin
- Android SDK
- AndroidX and Material Components
- OkHttp
- Kotlin Coroutines

## License

No license has been specified for this repository.
