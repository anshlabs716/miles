# Building

How to build MILES from source with Gradle, including debug and release variants.

## Requirements

- **JDK 17**
- **Android SDK** (Android Studio, or standalone command-line tools)
- **Git**

## Debug build

```bash
git clone https://github.com/anshlabs716/miles.git
cd miles
chmod +x gradlew
./gradlew assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Release build

```bash
./gradlew assembleRelease
```

The release variant is minified with R8 (code shrinking + resource shrinking) and is
designed to build fine **unsigned**, so packagers such as F-Droid can sign with their
own key.

To sign with your own keystore, place `my-upload-key.jks` in the repository root (or
set the `KEYSTORE_PATH` environment variable) and provide `STORE_PASSWORD`,
`KEY_ALIAS` (defaults to `upload`), and `KEY_PASSWORD`. Gradle picks the keystore up
automatically when it exists and signs the APK; without one you get an unsigned APK.

Output:

```text
app/build/outputs/apk/release/app-release.apk
```

(or `app-release-unsigned.apk` when no keystore is configured)

## Continuous integration

Pushes and pull requests are built by the workflows in `.github/workflows/`
(`android-build.yml`, `android-ci.yml`, `ci.yml`, and others), so a change that
breaks the Gradle build fails before it merges.
