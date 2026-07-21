# Snake & Ladder

A Snake & Ladder board game for Android, built with Kotlin and Jetpack Compose.

- 2–4 player local hot-seat play
- 10x10 board (100 cells) drawn on Canvas with 10 snakes and 10 ladders
- Standard rules: roll a 6 for an extra turn, land exactly on 100 to win
- Animated tokens, spread across cell quadrants so stacked players stay distinguishable

## Requirements

- [Android Studio](https://developer.android.com/studio) (Narwhal or newer) or a standalone JDK 11+
- Android SDK with:
  - `compileSdk` / `targetSdk` 37
  - `minSdk` 26
- A device or emulator running Android 8.0 (API 26) or later

## Project structure

```
app/src/main/java/com/example/snakeladder/
  GameLogic.kt      # board layout, snakes/ladders map, turn/dice rules
  BoardView.kt       # Canvas board rendering + animated player tokens
  SetupScreen.kt      # player-count selection screen
  GameScreen.kt      # dice, turn indicator, win dialog
  MainActivity.kt    # app entry point
  ui/theme/Theme.kt  # Compose Material3 theme
```

## Building

From the project root:

```bash
./gradlew assembleDebug
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

To build a release APK:

```bash
./gradlew assembleRelease
```

## Running

### On a connected device or running emulator

```bash
./gradlew installDebug
adb shell am start -n com.example.snakeladder/.MainActivity
```

### Setting up an emulator from the command line

If you don't have an AVD yet, using the SDK's `cmdline-tools`:

```bash
# Install a system image (adjust the API level/ABI to your machine)
sdkmanager "system-images;android-36.1;google_apis;x86_64"

# Create the AVD
avdmanager create avd -n SnakeLadder_API36 \
  -k "system-images;android-36.1;google_apis;x86_64" -d pixel_6

# Launch it
emulator -avd SnakeLadder_API36
```

Or just open the project in Android Studio and press **Run**.

## Running tests

```bash
./gradlew test
./gradlew connectedAndroidTest   # requires a connected device/emulator
```