# Step Counter (Android)

A lightweight native Android starter app using the phone's built-in `TYPE_STEP_COUNTER` sensor.

## Included
- Live step count for the current day while the app is running
- Daily goal control (500-step increments)
- Estimated distance (assumes 0.75 m per step)
- Estimated calories (rough estimate: 0.04 kcal per step)
- Activity-recognition permission handling
- Saves today's baseline and goal locally

## Build and install
1. Install Android Studio (Hedgehog or newer) and the Android SDK.
2. Open this folder in Android Studio.
3. Let Gradle sync; install SDK Platform 35 if prompted.
4. Connect an Android phone, enable Developer options/USB debugging, then press Run.
5. To create an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Important limitations
- A phone must contain a compatible hardware step-counter sensor. Some devices do not.
- This starter version updates while the app is open; it does not include an always-on background service.
- Step count is based on the sensor's cumulative count since the last device reboot. Android may delay sensor updates.
- Distance and calories are estimates, not medical measurements.
- If permission is denied, Android will not provide step data.


## Build an APK automatically with GitHub Actions (no Android Studio needed)

1. Create a new **empty GitHub repository**.
2. Extract this ZIP and upload the *contents* of the `StepCounterAndroid` folder to the repository root (make sure the `.github/workflows/build-apk.yml` file is included).
3. On GitHub, open the repository's **Actions** tab. If prompted, enable GitHub Actions.
4. Select **Build Step Counter APK** and click **Run workflow**. You can also push a commit to `main` or `master` to start a build automatically.
5. Wait for the workflow to finish successfully. Open the completed workflow run and download the **StepCounter-debug-apk** artifact.
6. Extract the downloaded artifact ZIP. Install `app-debug.apk` on your Android phone. If Android asks, allow installation from that source.

The workflow uses Java 17, Gradle 8.9, Android SDK Platform 35 and Android Gradle Plugin 8.7.3. GitHub builds a **debug APK**; it is suitable for personal testing and sideloading, but is not a signed release APK for Play Store publishing.

Note: the phone must have a compatible hardware step-counter sensor and the app needs the Physical activity permission. This starter app counts steps while it is open; it does not yet provide persistent always-on background tracking.
