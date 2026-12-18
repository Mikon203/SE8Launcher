# SE8 Launcher

A lightweight Samsung Experience 8-inspired Android launcher, designed for the Galaxy XCover 3 Value Edition (SM-G389F) running Android 6.0.1.

## Current features

- Home screen with installed-app icons and labels.
- Five-slot dock populated from installed apps, with Samsung/Android app preferences when available.
- App drawer with a four-column alphabetical grid.
- Live app-name search.
- Swipe up to open the drawer and swipe down or press Back to close it.
- Tap the drawer handle to open it and the down control to close it.
- Lightweight XML-only wallpaper gradient and a simple S8-inspired visual style.
- No root required.

## Build

The project uses the Android Gradle Plugin 7.4.2 and Gradle 7.6.

```bash
gradle assembleDebug
```

The debug APK is written to:

`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions also builds the APK on pushes to `master` and uploads it as the `SE8Launcher-debug` artifact.

## Install

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then press Home and choose SE8 Launcher. To make it the default, select it in Android's Home app chooser/settings.

## Target device

- Samsung Galaxy XCover 3 Value Edition (SM-G389F)
- Android 6.0.1 Marshmallow
- 480 × 800 display

## Notes

This is an early launcher, not a complete TouchWiz replacement. Folder management and widget hosting are not implemented yet.

## License

MIT