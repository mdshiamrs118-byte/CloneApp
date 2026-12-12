# MyCloner
Original app-cloner UI on top of the open-source BlackBox engine (Apache-2.0).

## Setup
1. `git init && git submodule add https://github.com/FBlackBox/BlackBox.git BlackBox`
2. Open in Android Studio (JDK 17, NDK + CMake installed via SDK Manager).
3. Build and install (sideload). targetSdk is 28 on purpose; not Play-Store publishable.
4. In the app: tap "Enable Google services", then clone Play Store / Gmail and sign in there.

## If the build fails
Engine API names differ between BlackBox versions. Only `CloneEngine.kt` touches the engine;
compare it with BlackBox/app/src/main/java/.../AppsRepository.kt and adjust.

## Known limits
- Google sign-in in clones is not guaranteed (signature/package checks). Try Play Store first.
- Banking apps, games with anti-cheat, and Play Integrity-protected apps usually refuse to run.
- Android 12+ is the least stable; test on your device.
