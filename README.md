# ArrDroid

An Android dashboard app for your arr stack: **Radarr, Sonarr, Seerr, Transmission, and FlareSolverr**.

## Features

- Add and manage multiple arr service instances
- View real-time status (online/offline) for each service
- See key stats at a glance:
  - **Radarr** — movie count + version
  - **Sonarr** — series count + version
  - **Seerr** — pending requests
  - **Transmission** — active downloads
  - **FlareSolverr** — health check
- Pull-to-refresh and per-service refresh
- Edit or delete services anytime
- Settings saved locally on your device

## How to build

1. Install **Android Studio** (latest stable).
2. Open Android Studio → **File → Open** → select this `ArrDroid` folder.
3. Let Gradle sync and download dependencies.
4. Connect an Android device or start an emulator.
5. Click **Run** (▶) to build and install the app.

Minimum SDK: 24 (Android 7.0)
Target SDK: 34 (Android 14)

## How to use

1. Open the app — you'll see an empty dashboard.
2. Tap **+ Add Service**.
3. Fill in:
   - **Service name** (e.g. "Radarr")
   - **Host and port** (e.g. `192.168.1.50:7878`)
   - **API key** (from the service's Settings → General)
   - **Username / Password** (only needed if your service requires auth)
   - **Service type** (Radarr, Sonarr, Seerr, Transmission, or FlareSolverr)
4. Tap **Save**. The app will poll the service and show its status and stats.

## Getting API keys

- **Radarr / Sonarr**: Settings → General → API Key
- **Seerr**: Settings → General → API Key
- **Transmission**: Uses RPC/session auth; leave API key blank if not using it
- **FlareSolverr**: No API key needed by default; leave blank

## Project structure

```
app/src/main/java/com/arrdroid/app/
  data/        Service models, API clients, repository (local storage)
  ui/          Activities and ViewModel (dashboard, add/edit form, settings)
app/src/main/res/
  layout/      Screen layouts
  values/      Strings, colors, themes
  drawable/    Vector icons
  mipmap-mdpi/ Launcher icons
```

## Notes

- The app calls your services directly over your local network. Make sure your phone is on the same network as your server, or set up a VPN/tunnel.
- `usesCleartextTraffic` is enabled so plain `http://` works on local IPs. For production use over the internet, switch to HTTPS and disable cleartext traffic.
- Data is stored in `SharedPreferences` on your device only — nothing is sent anywhere else.
