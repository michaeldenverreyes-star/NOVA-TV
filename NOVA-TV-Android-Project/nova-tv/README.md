# NOVA TV — Android TV starter project

A lightweight, remote-first Android TV streaming-app starter with a Netflix-inspired dark interface. It includes Home, Movies, Series, Anime, My List, search, title details, and a basic video player.

## Compatibility target

- `minSdk 21` (Android 5.0 / API 21)
- `targetSdk 28` for this starter build
- Native Android Views; no Compose or heavyweight UI framework
- Android TV `LEANBACK_LAUNCHER` entry and touchscreen-not-required declaration
- Designed for landscape TV displays and D-pad navigation

This is a broad compatibility target, not a guarantee for every device sold as a smart TV. Some Philips models use non-Android platforms and cannot install APKs. Confirm the TV's operating system and Android version first.

## What is included

- Netflix-inspired NOVA TV home hero and horizontal title rows
- Movies, Series, Anime and My List sections
- Search by title or genre
- Details dialog with Play and Add/Remove from My List
- Basic full-screen video playback using Android `VideoView`
- Editable local catalog at `app/src/main/assets/catalog.json`
- GitHub Actions workflow to build a debug APK without installing Android Studio locally

## Important content note

The included catalog contains a few publicly hosted sample/demo video URLs for testing playback. It is not a movie or anime subscription service and does not include a licensed commercial content catalog. Add only video streams you own or are authorized to distribute. The sample anime row is only a UI example; replace its URL with an authorized anime stream. Some sample URLs may change or become unavailable.

## Build with Android Studio

1. Install Android Studio on a Windows, macOS or Linux computer.
2. Open this `NOVA-TV` folder as an existing project.
3. Allow Android Studio to install Android SDK Platform 35 and the required Gradle plugin.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK will be created at:

   `app/build/outputs/apk/debug/app-debug.apk`

The project uses Android Gradle Plugin 8.7.3, Gradle 8.9 and JDK 17.

## Build without Android Studio (GitHub Actions)

1. Create a GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Select **Build NOVA TV APK** and press **Run workflow** (or push to `main`).
4. When the workflow finishes, open its run and download the `NOVA-TV-debug-APK` artifact.
5. Extract the artifact ZIP to get `app-debug.apk`.

This cloud build requires a GitHub account. The workflow is included at `.github/workflows/build-apk.yml`.

## Install on Android TV using USB

1. Build/download `app-debug.apk` on a computer.
2. Copy `app-debug.apk` to a USB drive formatted as FAT32 or exFAT.
3. Connect the USB drive to the TV.
4. Open a file manager on the TV and select the APK. If no file manager is installed, use an available TV file manager or a trusted sideloading method; some TVs hide USB APK installation.
5. If Android asks, allow installation from that file manager/source, then install NOVA TV.
6. Find NOVA TV in the Apps list. On some TV launchers, sideloaded apps may appear under Settings → Apps rather than the home row.

Never install APKs from unknown third-party sites. Only enable installation permission for a file manager you trust, and turn it off again afterward if desired.

## Add your own movies / series / anime

Edit `app/src/main/assets/catalog.json`. Each item has this shape:

```json
{
  "title": "My Licensed Film",
  "category": "Movies",
  "genre": "Drama",
  "year": "2025",
  "description": "A short description.",
  "url": "https://your-authorized-host.example/video.mp4",
  "color": "#31516B"
}
```

Allowed category values: `Movies`, `Series`, `Anime`. The current player uses Android `VideoView`; direct HTTPS MP4 streams are the safest initial test. HLS (`.m3u8`), DRM-protected services, adaptive streaming, external subtitle selection, user accounts, remote catalog APIs and subscription billing are not implemented in this starter version and need additional playback/service integration.

After editing the catalog, rebuild the APK and reinstall it. To avoid app update conflicts, keep the same `applicationId` and sign subsequent releases with the same key.

## Philips TV compatibility check

On an Android TV, check **Settings → Device Preferences → About → Android TV OS version** (wording varies by model). If the TV has no Android TV OS / Android version and no Android app installer, it is not an Android TV device and cannot install this APK directly. A separate HDMI Android TV stick/box would be needed.

## Project structure

- `app/src/main/AndroidManifest.xml` — TV launcher and permissions
- `app/src/main/java/com/novatv/app/MainActivity.java` — TV home, rows, search and details
- `app/src/main/java/com/novatv/app/PlayerActivity.java` — video player
- `app/src/main/assets/catalog.json` — editable title catalog
- `.github/workflows/build-apk.yml` — cloud APK build
