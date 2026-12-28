# Quick Food Price Comparison

Quick Food Price Comparison is an Android app. It compares food prices per unit across more than 40 metric and imperial units. It has a list of more than 300 common foods. It uses density data for most of them to convert between mass and volume.

## Features

- Convert prices between metric and imperial units of mass and volume.
- Get a price-per-volume estimate from a price-per-mass value. The app has density data for more than 200 common foods. Other foods, such as meat, fish, bread and most snacks, have only mass prices.
- See one main price and the most common sizes. Open the full list when you need it.
- Save a history of your conversions. Restore it if you clear it by mistake.
- Export your history to a JSON file. Import it again later.
- Set your own currency symbol. The app remembers it.
- Use the app with no internet connection.

## Contents

- [Food data](#food-data)
- [Set up your computer](#set-up-your-computer)
- [Build the app](#build-the-app)
- [Run the tests](#run-the-tests)
- [Build with GitHub Actions (CI)](#build-with-github-actions-ci)
- [Release a new version](#release-a-new-version)

## Food data

The food lists are CSV files in `app/src/main/assets/`:

- `food_density.csv` is the list that the user searches. To add a food, add a row. Put a semicolon between synonyms. If a food has no density, keep `g_ml` empty. The app then shows only its mass prices. The densities come from [USDA FoodData Central](https://fdc.nal.usda.gov/) (SR Legacy). The `biblio_id` column shows the source of each row.
- `food_density_legacy.csv` is the list from version 2.5.0 and earlier. The search does not show it. Do not change or delete it, because old history entries use its food names.

## Set up your computer

You need:

- **JDK 21.** Gradle uses the Java 21 toolchain to compile the app.
- **Android SDK Platform 37.** The app compiles against SDK 37 (`compileSdk = 37`).
- **An Android device or emulator with Android 13 (API 33) or later.** You need this only to install and run the app. The tests do not need a device.

You do not need to install Gradle. The project includes the Gradle wrapper (`./gradlew`).

Do these steps:

1. Clone the repository:

    ```bash
    git clone https://github.com/phillip-bruno/quickfoodpricecomparison.git
    ```

2. Go to the project folder:

    ```bash
    cd quickfoodpricecomparison
    ```

3. Tell Gradle where your Android SDK is. Do one of these two steps:
    - Set the `ANDROID_HOME` environment variable to your SDK folder.
    - Make a `local.properties` file in the project root. Put this line in it: `sdk.dir=/path/to/Android/Sdk`

> [!NOTE]
> Android Studio makes `local.properties` for you when you open the project. Git ignores this file.

## Build the app

### Debug build

1. Build the debug APK:

    ```bash
    ./gradlew assembleDebug
    ```

2. Find the APK at `app/build/outputs/apk/debug/app-debug.apk`.

To build the app and install it on a connected device or emulator, use this command:

```bash
./gradlew installDebug
```

### Release build on your computer

A release build must have a signature. You need the release keystore file (`.jks`) and its passwords.

1. Set the signing environment variables:

    ```bash
    export KEYSTORE_FILE="../keystore.jks"
    export KEYSTORE_PASSWORD="<your-keystore-password>"
    export KEY_ALIAS="quickfood-release"
    export KEY_PASSWORD="<your-key-password>"
    ```

2. Build the signed Android App Bundle (AAB):

    ```bash
    ./gradlew bundleRelease
    ```

3. Find the AAB at `app/build/outputs/bundle/release/app-release.aab`.

To build a signed APK, use `./gradlew assembleRelease`. Find the APK at `app/build/outputs/apk/release/app-release.apk`.

> [!NOTE]
> The `KEYSTORE_FILE` path is relative to the `app/` folder. The value `../keystore.jks` points to `keystore.jks` in the project root. If you do not set `KEYSTORE_FILE`, Gradle uses this path. If you do not set `KEY_ALIAS`, Gradle uses `quickfood-release`.

> [!CAUTION]
> Do not commit the keystore file. Git ignores all `*.jks` and `*.keystore` files.

## Run the tests

All tests run on the JVM. You do not need an emulator or a device.

> [!NOTE]
> Robolectric downloads Android SDK 36 files (about 220 MB) the first time that you run the tests. It keeps them in `~/.m2/repository/`. You need an internet connection for this first run.

### Kinds of tests

All test code is in `app/src/test/java/com/wolfcola/quickfoodpricecomparison/quickfoodpricecomparison/`.

| Kind | Folder | What the tests do |
|---|---|---|
| Logic tests | `conversion/`, `data/`, `model/`, `persistence/`, `viewmodel/` | Plain JUnit tests of the app logic. |
| Behavior UI tests | `ui/` | Robolectric and Compose UI Test operate the real `MainScreen` and `MainViewModel`. The tests use in-memory fakes from `testutil/Fakes.kt`. They also test Export and Import through a fake file picker. `MainActivitySmokeTest` runs the full app with the real food data. |
| Screenshot tests | `ui/screenshots/` | [Roborazzi](https://github.com/takahirom/roborazzi) takes screenshots of each screen and component. It compares them with the golden images in `app/src/test/screenshots/`. |

The screenshot tests cover:

- Light theme and dark theme
- Large font scales (150% and 200%)
- A narrow phone (320 dp)
- Landscape orientation

### Test commands

| To do this | Run this command |
|---|---|
| Run all tests. Do not compare screenshots. | `./gradlew testDebugUnitTest` |
| Run all tests. Fail if a screenshot changes. CI runs this command. | `./gradlew verifyRoborazziDebug` |
| Run one test class | `./gradlew testDebugUnitTest --tests "*.PriceConverterTest"` |
| Record new golden screenshots | `./gradlew recordRoborazziDebug` |
| Compare screenshots. Do not fail. | `./gradlew compareRoborazziDebug` |

Run `./gradlew verifyRoborazziDebug` before you push. This is the same check that CI does.

### See the test results

- **Test report:** Open `app/build/reports/tests/testDebugUnitTest/index.html` in a browser.
- **Screenshot differences:** Open the `*_compare.png` images in `app/build/outputs/roborazzi/`.

### Update the golden screenshots

Do these steps only after an intentional UI change:

1. Record new golden screenshots:

    ```bash
    ./gradlew recordRoborazziDebug
    ```

2. Look at the changed images in `app/src/test/screenshots/`. Make sure that each change is correct.
3. If you renamed or removed a screenshot test, delete its old images. Roborazzi does not delete them.
4. Commit the new images in the same commit as the UI change.

## Build with GitHub Actions (CI)

The workflow file is `.github/workflows/android.yml`. The workflow has two jobs.

| Job | What it does | When it runs |
|---|---|---|
| **Run unit tests** | Runs `./gradlew verifyRoborazziDebug`. This command runs the logic, UI, and screenshot tests. | On a push to `main`, a pull request to `main`, a push of a version tag (for example, `v2.5.0`), and a manual run |
| **Build signed release APK & AAB** | Builds the signed release APK and AAB. This job starts only after the tests pass. | On a push or a pull request. It does not run on a manual run. |

To start a manual run, go to the **Actions** tab on GitHub. Select **Android CI**, then select **Run workflow**. A manual run does only the tests.

### Workflow artifacts

Each workflow run can attach these files. To get them, open the workflow run on GitHub and go to the **Artifacts** section.

| Artifact | Contents | When CI attaches it |
|---|---|---|
| `release-aab` | The signed AAB | After a successful build |
| `app-release` | The signed APK | After a successful build |
| `screenshot-diffs` | The `*_compare.png` images | When the tests fail |
| `test-reports` | The HTML test reports | When the tests fail |

### Repository secrets

The build job needs these repository secrets. To add them, go to **Settings > Secrets and variables > Actions** on GitHub.

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | The keystore file, encoded as Base64 |
| `KEYSTORE_PASSWORD` | The keystore password |
| `KEY_ALIAS` | The alias of the signing key |
| `KEY_PASSWORD` | The password of the signing key |

To get the Base64 value of the keystore, run this command:

```bash
base64 -w 0 keystore.jks
```

## Release a new version

1. Increase the version numbers in `app/build.gradle`:
    - `versionCode` is an integer. It must increase for each release.
    - `versionName` is the version that users see.

    ```gradle
    defaultConfig {
        versionCode = 25
        versionName = "2.6.0"
    }
    ```

2. Write the release notes. Make a file named `metadata/en-US/changelogs/<versionCode>.txt`, for example `25.txt`. Start each line with `* `:

    ```text
    * Adds a new unit
    * Fixes a rounding error
    ```

3. Run the tests:

    ```bash
    ./gradlew verifyRoborazziDebug
    ```

4. Commit the changes:

    ```bash
    git add app/build.gradle metadata/en-US/changelogs/
    git commit -m "Bump version to 2.6.0 (versionCode 25)"
    ```

5. Tag the release:

    ```bash
    git tag v2.6.0
    ```

6. Push the commit and the tag:

    ```bash
    git push origin main --tags
    ```

7. Wait for the GitHub Actions workflow to finish. Download the `release-aab` artifact from the workflow run.
8. Upload the AAB to the [Google Play Console](https://play.google.com/console):
    1. Go to **Release > Production**. For a staged rollout, go to **Testing > Closed testing**.
    2. Select **Create new release**.
    3. Upload the AAB.
    4. Add the release notes.
    5. Review the release and roll it out.
