# Ray Optics Gallery - Android App

An Android WebView application that wraps the [Ray Optics Simulation](https://phydemo.app/ray-optics/) web application, designed for use on smart monitors and interactive whiteboards in schools and educational institutes.

## Features

- **Opens directly to Gallery** - Launches straight to the simulation gallery
- **Fullscreen Mode** - Optimized for smart monitors and whiteboards
- **Touch-Friendly** - Works with interactive displays
- **Offline Capable** - All assets bundled in the APK
- **Old Android Support** - Works on Android 5.0 (API 21) and above
- **Screen Always On** - Keeps display active during use
- **Hardware Accelerated** - Smooth performance with WebView acceleration

## Requirements

### For Building
- Java JDK 11 or higher
- Android SDK with Build Tools
- Gradle 8.2+ (downloaded automatically)

### For Running
- Android 5.0 Lollipop (API 21) or higher
- Minimum 2GB RAM recommended

## Building

### Using Build Script

**Linux/Mac:**
```bash
chmod +x build.sh
./build.sh
```

**Windows:**
```cmd
build.bat
```

### Manual Build

1. Copy the frontend files to the assets folder:
   ```bash
   mkdir -p app/src/main/assets/www
   cp -r ../frontend/* app/src/main/assets/www/
   ```

2. Build the APK:
   ```bash
   ./gradlew assembleRelease
   ```

3. Find the APK at:
   ```
   app/build/outputs/apk/release/app-release-unsigned.apk
   ```

### Using Android Studio

1. Open this folder in Android Studio
2. Copy `../frontend` folder to `app/src/main/assets/www/`
3. Build > Build Bundle(s) / APK(s) > Build APK(s)

## Signing the APK

For distribution, you need to sign the APK:

```bash
# Generate a keystore (one-time)
keytool -genkey -v -keystore ray-optics.keystore -alias rayoptics -keyalg RSA -keysize 2048 -validity 10000

# Sign the APK
jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 -keystore ray-optics.keystore app/build/outputs/apk/release/app-release-unsigned.apk rayoptics

# Align the APK (optional but recommended)
zipalign -v 4 app-release-unsigned.apk RayOpticsGallery.apk
```

## Project Structure

```
android-app/
├── app/
│   ├── src/main/
│   │   ├── assets/www/          # Frontend files (copy from ../frontend)
│   │   ├── java/.../            # Java source code
│   │   ├── res/                 # Android resources
│   │   └── AndroidManifest.xml
│   ├── build.gradle             # App-level build config
│   └── proguard-rules.pro
├── gradle/                      # Gradle wrapper
├── build.gradle                 # Project-level build config
├── settings.gradle
├── build.sh                     # Linux/Mac build script
├── build.bat                    # Windows build script
└── README.md
```

## Configuration

### Changing Start Page

Edit `MainActivity.java` and modify `START_PATH`:
```java
private static final String START_PATH = "gallery/index.html";
```

### Screen Orientation

The app is set to landscape by default. To change, edit `AndroidManifest.xml`:
```xml
android:screenOrientation="landscape"
```

Options: `landscape`, `portrait`, `sensor`, `unspecified`

### Minimum Android Version

To change minimum supported Android version, edit `app/build.gradle`:
```gradle
minSdk 21  // Android 5.0
```

## Technical Details

### How Path Resolution Works

The app uses a custom `WebViewClient` that:
1. Intercepts all requests to `https://app.local/`
2. Maps URLs to local assets in `assets/www/`
3. Handles absolute paths (`/gallery`) and relative paths (`../simulator`)
4. Serves files with correct MIME types

### Supported File Types

- HTML, CSS, JavaScript (including ES modules)
- Images: PNG, JPEG, GIF, SVG, WebP, AVIF, ICO
- Fonts: WOFF, WOFF2, TTF, OTF, EOT
- Media: MP3, MP4, WebM, OGG, WAV
- Data: JSON, XML, TXT, PDF
- WebAssembly: WASM

## Troubleshooting

### White screen on launch
- Ensure frontend files are copied to `app/src/main/assets/www/`
- Check that `gallery/index.html` exists in assets

### JavaScript not working
- JavaScript is enabled by default
- Check logcat for errors: `adb logcat | grep RayOpticsGallery`

### Pages not loading
- Check the path in logcat output
- Ensure all required files are in the assets folder

### Performance issues
- Hardware acceleration is enabled by default
- For older devices, try reducing simulation complexity

## License

This application is licensed under the Apache License 2.0, the same license as the original Ray Optics Simulation project.

See [LICENSE](LICENSE) for the full license text.

## Credits

- **Ray Optics Simulation** - Original web application by [Yi-Ting Tu](https://github.com/ricktu288) and contributors
- **Project Website** - https://phydemo.app/ray-optics/
- **Source Repository** - https://github.com/ricktu288/ray-optics

## Contributing

Contributions are welcome! Please ensure any modifications comply with the Apache 2.0 license terms.
