# SC Download Manager

Android phone app (Arabic-first, RTL, no ads, free) that opens two sites
for online viewing inside the app and downloads files through Android's
system DownloadManager.

- **Home screen:** two big cards —
  - شاهد مسلسلات — https://v5.shahidmosalsalat.business/
  - هيا شوت — https://hayyashoot.com/
  - each opens in an in-app WebView (JavaScript + DOM storage, progress
    bar, back navigation inside the WebView, links stay in the WebView).
- **Downloads:** ONLY what the site itself triggers (WebView
  `DownloadListener` hands it to the system DownloadManager, passing the
  WebView cookies/user-agent so a logged-in download keeps working), plus
  a "paste a direct link" box on the home screen. Files save to
  `Downloads/SC-Downloads` with a visible notification.
- **Downloads screen:** live status per download (downloading / done /
  failed) from DownloadManager itself, with open and delete.

## What this app does NOT do

- No scraping or parsing of pages.
- No extraction of video/stream URLs.
- No m3u8/HLS handling.
- No bypass of logins or paywalls.
- No hardcoded video source beyond the two WebView entry URLs above.

It is a generic viewer + system-download-manager wrapper, not a ripper.

## Build

GitHub Actions (`.github/workflows/build-apk.yml`) builds the signed
release APK on every push to `main`. Signing key is a dedicated keystore
(alias `scdownloadmanager`); the keystore password lives only in GitHub
secrets (`SC_DM_KEYSTORE_B64`, `SC_DM_KEYSTORE_PASSWORD`,
`SC_DM_KEY_ALIAS`, `SC_DM_KEY_PASSWORD`). Keystore backup is kept
outside this repo.

- Package: `com.sc.downloadmanager`
- Version: 1.0.0 (code 1)
- minSdk 23, targetSdk 34, compileSdk 34
- AGP 8.13.0, Kotlin 2.0.21, Gradle 8.14.3, JDK 21 in CI
