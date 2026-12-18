# Samsung Experience 8 Style Launcher
## For Galaxy XCover 3 Value Edition (Android 6.0.1)

A rootless launcher that emulates the Samsung Experience 8 (Galaxy S8) launcher style.

### Features Implemented
- **5x5 Home Screen Grid** - Default S8 grid size with customizable alternatives
- **Swipe Up/Down Gesture** - Opens/closes the app drawer (like Pixel/S8 style)
- **Optional App Drawer Button** - Can be enabled in settings
- **White Rounded Icon Frames** - Samsung-style icon backgrounds
- **4x6/5x6 App Drawer Grid** - Alphabetical app listing
- **Dock with 5 App Slots** - Bottom bar for frequently used apps
- **Folder Support** - Create and manage folders with color customization
- **Widget Host** - Support for home screen widgets
- **Light Blue Accent Colors** - S8-style theme
- **S8-Like Animations** - Slide-up drawer, smooth transitions

### Target Device
- Samsung Galaxy XCover 3 Value Edition (SM-G389F)
- Android 6.0.1 Marshmallow
- 480x800 resolution
- 1.5 GB RAM

### Installation

#### Prerequisites
- Developer Options enabled
- USB Debugging enabled
- Unknown Sources enabled (Settings > Security > Unknown Sources)

#### APK Location
`app/build/outputs/apk/debug/SE8Launcher.apk`

#### Install via ADB
```bash
# Connect device via USB
adb devices

# Install the APK
adb install SE8Launcher.apk

# If you get an error about version, use:
adb install -r SE8Launcher.apk
```

#### Set as Default Launcher
After installing, you need to set it as the default launcher:

1. Press Home button
2. If prompted "Complete action using", select "SE8Launcher"
3. Tap "Always" to set as default

Or manually:
```bash
adb shell cmd package set-default-launcher com.jonkler.launcher
```

#### Uninstall
```bash
adb uninstall com.jonkler.launcher
```

### Build Instructions

#### Requirements
- Android SDK (platform-tools, build-tools 37+)
- Java JDK 8+
- No Gradle needed - built manually with aapt2

#### Build Steps
```bash
# Navigate to project
cd /home/mikon/SE8-Launcher

# Compile resources
aapt2 compile --dir app/src/main/res -o app/build/r/resources.zip

# Link and generate APK
aapt2 link -o app/build/outputs/apk/debug/SE8Launcher-unsigned.apk \
  --manifest app/src/main/AndroidManifest.xml \
  -I android-sdk/platforms/android-34/android.jar \
  -R app/build/r/resources.zip --auto-add-overlay

# Compile Java code
javac -cp android-sdk/platforms/android-34/android.jar \
  -source 1.8 -target 1.8 \
  -d app/build/classes app/src/main/java/com/jonkler/launcher/*.java

# Convert to DEX
java -cp android-sdk/build-tools/37.0.0/lib/d8.jar com.android.tools.r8.D8 \
  --lib android-sdk/platforms/android-34/android.jar \
  --output app/build/ app/build/classes/*.class

# Add classes.dex to APK
zip -j app/build/outputs/apk/debug/SE8Launcher-unsigned.apk app/build/classes.dex

# Sign APK
apksigner sign --ks keystore.jks --ks-pass pass:launcher --key-pass pass:launcher \
  --out app/build/outputs/apk/debug/SE8Launcher.apk \
  app/build/outputs/apk/debug/SE8Launcher-unsigned.apk
```

### Permissions Required
- `android.permission.WRITE_SECURE_SETTINGS` - To write secure settings (for launcher)
- `android.permission.BIND_LAUNCHER_ACTIVITY` - To be recognized as a launcher
- `android.permission.GET_TASKS` - For task management (future use)

### Future Features (To Do)
- [ ] App drawer sorting (alphabetical, by usage)
- [ ] App hiding/unhiding
- [ ] Wallpaper selection
- [ ] Grid size customization
- [ ] Icon pack support
- [ ] Dock customization
- [ ] Folder icon previews

### License
Built for personal use and learning. Not affiliated with Samsung.