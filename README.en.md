[中文](README.md) | English

# AMFix

An LSPosed module that fixes the issue where triple-clicking the headset button does not return to the previous track when using a wired headset with Apple Music on some Android devices. It can also replace the lyrics font with a font of your choice.

## Features

- Wired headset: single click play/pause, double click next, triple click previous
- Wired headsets only; Bluetooth headsets are unaffected
- Status detection: Apple Music running + wired headset connected + module enabled in LSPosed; "Module active" only when all three are true
- Custom lyrics font: pick any ttf / otf, lyrics page only
- Four-page UI: Home / More options / Settings / About with horizontal swiping
- Two UI styles: Material 3 Expressive / Miuix (soft-glass dropdowns and liquid-glass bottom bar on HyperOS 4 with advanced material enabled, classic style otherwise)
- Theme mode: Follow system / Dark mode / Light mode
- Dark mode, Simplified Chinese / Traditional Chinese / English

## Requirements

- Root (KernelSU / Magisk, etc.)
- LSPosed (Zygisk)
- Apple Music 7.0.0 (other versions untested)
- Android 8.0+

## Install

1. Install the APK
2. Enable the module in LSPosed and check Apple Music in its scope (built in by default)
3. Connect a wired headset
4. Open this app and tap "Restart" at the top right
5. Open Apple Music manually and press the headset button three times



## Privacy

- No data is collected or uploaded
- Root is used only to restart (stop) Apple Music, read the LSPosed module state, and write the font and switch state into Apple Music's private directory

## Build

Gradle build (JDK 17 + Android SDK):

```bash
export AMFIX_KS_PASS=your-signing-password
bash build-gradle.sh
```

Output: `app/build/outputs/apk/release/app-release.apk`. The legacy `build.sh` / `build-linux.sh` scripts are kept.

## Feedback

Please include:

- LSPosed logs
- Device model, system version, Apple Music version


## Disclaimer

Unofficial project, not affiliated with Apple Inc. Apple Music is a trademark of Apple Inc. For personal use only, at your own risk.

## License

[MIT](LICENSE)
