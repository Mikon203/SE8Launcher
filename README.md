# Samsung Experience 8 Style Launcher

A rootless launcher that emulates the Samsung Experience 8 (Galaxy S8) launcher style.

## Features Implemented
- **5x5 Home Screen Grid** - Default S8 grid size with customizable alternatives
- **Swipe Up/Down Gesture** - Opens/closes the app drawer (like Pixel/S8 style)
- **Optional App Drawer Button** - Can be enabled in settings
- **White Rounded Icon Frames** - Samsung-style icon backgrounds
- **4x6/5x6 App Drawer Grid** - Alphabetical app listing
- **Dock with 5 App Slots** - Bottom bar
- **Folder Support** - Create and manage folders with color customization
- **Widget Host** - Support for home screen widgets
- **Light Blue Accent Colors** - S8-style theme
- **S8-Like Animations** - Slide-up drawer with smooth transitions

## Target Device
- Samsung Galaxy XCover 3 Value Edition (SM-G389F)
- Android 6.0.1 Marshmallow
- 480x800 resolution
- 1.5 GB RAM

## Installation

### Prerequisites
- Developer Options enabled
- USB Debugging enabled
- Unknown Sources enabled (Settings > Security > Unknown Sources)

### Via ADB
```bash
# Install the APK
adb install SE8Launcher.apk

# Set as default launcher
adb shell settings put secure preferred_home_activity com.jonkler.launcher/.LauncherActivity

# Launch
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
```

### Manual Installation
1. Copy `SE8Launcher.apk` to your device
2. Open the file to install
3. Set as default launcher when prompted

## Build Instructions

### Requirements
- Android SDK (platform-tools, build-tools 37+)
- Java JDK 8+
- No Gradle needed - built manually with aapt2

### Build Steps
```bash
# Navigate to project
cd SE8-Launcher

# 1. Compile resources
aapt2 compile --dir app/src/main/res -o app/build/r/resources.zip

# 2. Link and generate APK
aapt2 link -o app/build/outputs/apk/debug/SE8Launcher-unsigned.apk \
  --manifest app/src/main/AndroidManifest.xml \
  -I android-sdk/platforms/android-34/android.jar \
  -R app/build/r/resources.zip --auto-add-overlay

# 3. Compile Java code
javac -cp android-sdk/platforms/android-34/android.jar \
  -source 1.8 -target 1.8 \
  -d app/build/classes app/src/main/java/com/jonkler/launcher/*.java

# 4. Convert to DEX
java -cp android-sdk/build-tools/37.0.0/lib/d8.jar com.android.tools.r8.D8 \
  --lib android-sdk/platforms/android-34/android.jar \
  --output app/build/ app/build/classes/*.class

# 5. Add classes.dex to APK
zip -j app/build/outputs/apk/debug/SE8Launcher-unsigned.apk app/build/classes.dex

# 6. Sign APK
apksigner sign --ks keystore.jks --ks-pass pass:launcher --key-pass pass:launcher \
  --out app/build/outputs/apk/debug/SE8Launcher.apk \
  app/build/outputs/apk/debug/SE8Launcher-unsigned.apk
```

## Permissions Required
- `android.permission.GET_TASKS` - For task management (future use)

## Known Issues
- Samsung devices with TouchWiz may show recent apps screen on first Home press
- Press Home button twice to switch to SE8Launcher
- Apps may not load until the launcher has been foreground for a moment

## License
MIT License - Built for personal use and learning.

## Credits
Reference images from Ars Technica, GSM Arena, 9to5Google, and Android Central documenting the Samsung Galaxy S8 launcher design.
