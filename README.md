# Quick Food Price Comparison

An Android app that instantly compares food prices per unit across 40+ metric and imperial measurements, using real density data for 500+ food items.

## Features

- Convert between metric and imperial units for both mass and volume
- Get price-per-volume estimates using density data for 500+ food items across 20 categories
- Save a history of conversions for later reference
- Export and import conversion history as JSON
- Customizable currency symbol
- Works completely offline

## Building

### Prerequisites

- JDK 21
- Android SDK with compileSdk 37

### Debug Build

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

### Release Build (Local)

Set the signing environment variables and build:

```bash
export KEYSTORE_FILE="../keystore.jks"
export KEYSTORE_PASSWORD="<your-keystore-password>"
export KEY_ALIAS="quickfood-release"
export KEY_PASSWORD="<your-key-password>"

./gradlew bundleRelease
```

The signed AAB will be at `app/build/outputs/bundle/release/app-release.aab`.

### Release Build (CI/CD)

The GitHub Actions workflow at `.github/workflows/android.yml` runs the unit tests and then builds a signed release APK and AAB automatically.

It triggers on:
- Pushing to `main` or opening a pull request against `main`
- Pushing a version tag (e.g. `v2.0.0`)
- Manual dispatch from the Actions tab (runs the unit tests only)

The workflow requires these repository secrets (Settings > Secrets and variables > Actions):

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | Base64-encoded keystore file (see below) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Signing key alias |
| `KEY_PASSWORD` | Signing key password |

To generate the base64 keystore value:

```bash
base64 -w 0 keystore.jks
```

The built AAB is uploaded as a downloadable artifact on the workflow run.

## Releasing a New Version

1. Bump `versionCode` (integer, must increase every release) and `versionName` in `app/build.gradle`:

    ```gradle
    defaultConfig {
        versionCode 12
        versionName "2.1.0"
    }
    ```

2. Commit the version bump:

    ```bash
    git add app/build.gradle
    git commit -m "Bump version to 2.1.0 (versionCode 12)"
    ```

3. Tag the release and push:

    ```bash
    git tag v2.1.0
    git push origin main --tags
    ```

4. The GitHub Actions workflow will build the signed AAB. Download it from the workflow run's artifacts.

5. Upload the AAB to [Google Play Console](https://play.google.com/console):
    - Go to Release > Production (or Testing > Closed testing for staged rollout)
    - Create new release
    - Upload the AAB
    - Add release notes
    - Review and roll out

## Running Tests

All tests run on the JVM; no emulator or device is needed.

- **Logic tests** (`app/src/test/.../conversion`, `model`, `persistence`, `viewmodel`): plain JUnit.
- **Behavior UI tests** (`app/src/test/.../ui`): Robolectric + Compose UI Test drive the real
  `MainScreen` and `MainViewModel` over in-memory fakes (`testutil/Fakes.kt`), including
  Export/Import through a fake file picker. `MainActivitySmokeTest` runs the real app with
  the bundled food data.
- **Screenshot tests** (`app/src/test/.../ui/screenshots`): [Roborazzi](https://github.com/takahirom/roborazzi)
  compares each screen and component, in light and dark theme, at large font scales, on a
  narrow phone and in landscape, against the golden images in `app/src/test/screenshots/`.

Run everything except the screenshot comparison:

```bash
./gradlew testDebugUnitTest
```

Run everything and fail on any screenshot change (what CI runs):

```bash
./gradlew verifyRoborazziDebug
```

After an intentional UI change, re-record the goldens and commit them with the change:

```bash
./gradlew recordRoborazziDebug
```

To see what changed without failing, run `./gradlew compareRoborazziDebug` and open the
`*_compare.png` images in `app/build/outputs/roborazzi/`. When CI fails on a screenshot, the
same images are attached to the run as the `screenshot-diffs` artifact.
