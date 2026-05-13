# Heads Up

A free, open-source Android app that watches the tilt of your phone and reminds you to lift your head before your neck files a complaint.

> **Tech-neck** is the strain that builds up in your cervical spine from hours of looking down at a phone. Heads Up is a small posture-aware service that nudges you when you've been looking down too long.

**Live site:** [labmints.com/headsup](https://labmints.com/headsup/)

---

## What it does

- Reads the device's **rotation vector sensor** a few times per second
- When the phone has been tilted past your threshold for longer than the grace period, fires an alert
- Alert channels are individually toggleable: vibration, sound, on-screen toast, persistent notification
- **Politely suppresses** alerts during phone calls, when the screen is off, and when the camera is in use (so you can still take photos)
- Survives reboots via a boot receiver + foreground service
- No camera, no internet, no analytics, no ads

## Tech stack

| Area              | Choice                                           |
| ----------------- | ------------------------------------------------ |
| Language          | Kotlin                                           |
| UI                | Jetpack Compose + Material 3                     |
| Architecture      | MVVM with a small state machine for posture      |
| Concurrency       | Kotlin coroutines + `Flow`                       |
| Background work   | Foreground service, `foregroundServiceType=health` |
| Persistence       | DataStore (Proto)                                |
| Sensors           | `TYPE_ROTATION_VECTOR`                           |
| Boot              | `BOOT_COMPLETED` + `LOCKED_BOOT_COMPLETED` receiver |
| Notifications     | Compat notification with action buttons          |
| Min SDK           | Android 8.0 (API 26)                             |
| Target SDK        | Android 14 (API 34)                              |
| Tests             | JVM unit tests for `PostureDetector` + `PostureSession` |

## Project structure

```
app/src/main/kotlin/com/headsup/
├── HeadsUpApp.kt                      // Application class
├── MainActivity.kt                    // single-activity Compose host
├── boot/BootReceiver.kt               // re-arms the monitor on boot
├── data/
│   ├── PostureSettings.kt             // settings model
│   └── PostureSettingsRepository.kt   // DataStore-backed persistence
├── di/AppModule.kt                    // dependency wiring
├── notification/
│   ├── PostureNotificationFactory.kt  // builds the persistent notification
│   └── PostureActionReceiver.kt       // handles pause/resume/etc. actions
├── posture/
│   ├── PostureDetector.kt             // pure logic: angle → posture state
│   ├── PostureSession.kt              // tracks streaks + transitions
│   ├── PostureMonitorService.kt       // foreground service entry point
│   ├── RotationSensorSource.kt        // sensor → Flow<RotationData>
│   └── InterruptionSource.kt          // call/camera/screen suppressors
├── ui/
│   ├── home/                          // HomeScreen, HomeViewModel, HomeContract
│   └── theme/                         // Color, Theme, Type
└── workers/PostureKeepaliveWorker.kt  // periodic keep-alive
```

## Build

```bash
./gradlew :app:assembleRelease
```

The signed APK lands at `app/build/outputs/apk/release/`.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

`PostureDetectorTest` covers landscape + portrait orientation matrices; `PostureSessionTest` exercises the streak-and-transition state machine.

## Permissions

| Permission                     | Why                                       |
| ------------------------------ | ----------------------------------------- |
| `FOREGROUND_SERVICE`           | Run the posture monitor reliably          |
| `FOREGROUND_SERVICE_HEALTH`    | Android 14+ requires a typed FGS          |
| `VIBRATE`                      | Vibration alert channel                   |
| `WAKE_LOCK`                    | Sample the sensor while screen is on      |
| `POST_NOTIFICATIONS`           | Show the persistent monitor notification  |
| `RECEIVE_BOOT_COMPLETED`       | Re-arm after the device reboots           |

No network or camera permissions.

## Origin

Inspired by an older app called *UpRight* (`io.trasim.upright.free`). This is a fresh Kotlin/Compose rewrite from scratch — no shared code, no ads, no Firebase.

## License

MIT — see [LICENSE](LICENSE).
