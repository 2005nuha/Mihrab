# MIHRAB | محراب

MIHRAB is an Arabic Android app for reading and listening to Morning and Evening Athkar and finding the Qibla from Gaza City. It uses the phone’s light and motion sensors to open the relevant Athkar screen and its proximity sensor to pause recitation.

## Features

- **Morning and Evening Athkar.** Read bundled Arabic supplications in a right-to-left interface, with repetition counts and references where supplied.
- **Offline recitation.** Both Athkar screens include bundled recordings. Playback starts automatically when allowed, with manual play and pause, a seek bar, and 10-second skip controls.
- **Live Qibla compass.** The compass combines accelerometer and magnetometer readings, corrects the heading for magnetic declination, and shows the direction of the Kaaba relative to the phone. It indicates alignment within 5° when sensor accuracy is sufficient.
- **Smart navigation and reminders.** Ambient light and Y-axis rotation can open the appropriate Athkar screen. Stable light changes can also post local Morning or Evening reminders.
- **Settings.** Configure light navigation, gyroscope navigation, proximity pause, and each reminder independently. Settings also shows which sensors are available and lets you restore defaults.

## Sensor behavior

| Sensor or control | Input | Behavior |
| --- | --- | --- |
| Ambient light | Stable reading above 20 lux | Opens Morning Athkar when light navigation is enabled. |
| Ambient light | Stable reading below 15 lux | Opens Evening Athkar when light navigation is enabled. A real 0 lux reading counts as low light. |
| Ambient light | 15–20 lux, inclusive | Leaves the current screen in place. At startup, light-based navigation waits for a stable high or low reading. |
| Gyroscope | Positive Y-axis rotation gesture | Opens Evening Athkar when gyroscope navigation is enabled. |
| Gyroscope | Negative Y-axis rotation gesture | Opens Morning Athkar when gyroscope navigation is enabled. |
| Proximity | Sensor reports Near | Pauses recitation when proximity pause is enabled. Later light transitions are also suppressed while the sensor reports Near. |
| Accelerometer and magnetometer | Device orientation and magnetic field | Update the live Qibla compass. |
| Brightness slider | Manual adjustment on an Athkar screen | Adjusts the app window’s brightness. The previous brightness is restored when the screen pauses. |

Light readings must remain in the same band for 650 ms to establish a change. The 15–20 lux band preserves the previous high or low classification. A short cooldown after manual navigation prevents immediate sensor-driven reopening.

### Light-based notifications

A stable light transition can post a reminder while MIHRAB is active on Home or an Athkar screen. Each reminder follows its own setting, and tapping it opens the corresponding Athkar screen. Android 13 and later require notification permission. The first stable light classification establishes the reminder baseline. Reminders are driven by ambient light and have no background schedule.

## Technology stack and architecture

- **UI.** Kotlin, Jetpack Compose, Material 3, and Navigation Compose.
- **State and preferences.** AndroidX ViewModel and Lifecycle, Kotlin coroutines and Flow, and Preferences DataStore.
- **Android APIs.** SensorManager, GeomagneticField, MediaPlayer, AudioManager, and NotificationManager.
- **Build.** Gradle Wrapper 9.4.1 and Android Gradle Plugin 9.2.1.

MIHRAB follows **MVVM**. Compose routes render observable state and forward user actions. ViewModels manage sensor readings, playback, compass state, and preferences. The smart navigation coordinator applies preferences and cooldowns to sensor events. Bundled JSON and MP3 resources supply the reading and audio content.

## Project structure

```text
app/src/main/
├── assets/                         Arabic Athkar JSON
├── java/com/example/mihrab/
│   ├── notifications/              Local Athkar reminders
│   └── ui/
│       ├── components/             Shared Compose components
│       ├── navigation/             Nav host and smart navigation coordinator
│       ├── screens/                Splash, Home, Athkar, Qibla, and Settings
│       ├── sensors/                Shared sensor state and gesture detection
│       └── theme/                  Typography, colors, and RTL layout
└── res/                            Artwork, fonts, strings, and recordings
docs/screenshots/                   Application screenshot directory
gradle/                             Version catalog and Gradle Wrapper
```

## Build and install

1. Open the project root in Android Studio with support for AGP 9.2.1. Install Android SDK Platform **36.1** and Android SDK Build-Tools **36.0.0**. Use **JDK 21** for this project’s Gradle daemon. [Android SDK setup](https://developer.android.com/about/versions/16/qpr2/setup-sdk) · [AGP compatibility](https://developer.android.com/build/releases/agp-9-2-0-release-notes)
2. Connect a physical device running **Android 7.0 (API 24)** or later, enable USB debugging, select the `app` configuration, and choose **Run** in Android Studio.

To build the debug APK from the project root, use the wrapper for your platform.

```bash
./gradlew :app:assembleDebug
```

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. With Android SDK Platform-Tools on your path, install it using `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

### Device sensors

The full experience requires an ambient light sensor, gyroscope, proximity sensor, accelerometer, and magnetometer. The sensor behavior table shows which features use each one. Manual Athkar navigation, reading, and playback remain available on devices without those sensors.

## Known limitations

- The Qibla bearing uses **Gaza City** as its fixed reference. The app does not detect the device’s location, so the displayed bearing is specific to that reference.
- Compass alignment depends on device calibration and the local magnetic environment. Missing sensors, low accuracy, or an almost vertical phone can prevent a reliable heading.
- Sensor shortcuts depend on the hardware and on the app being active. Light reminders follow ambient conditions, which vary with indoor lighting and sensor placement.

## Screenshots

Application captures will be added to [docs/screenshots/](docs/screenshots/).

## Demo video

A demo video has yet to be added.
