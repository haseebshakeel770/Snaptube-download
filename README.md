# 🎬 Video Downloader (Premium Android App)

A modern, professional, premium Android Video Downloader app built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **MVVM architecture**.

![Android](https://img.shields.io/badge/Android-8.0%2B-green)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-blue)
![Compose](https://img.shields.io/badge/Compose-BOM%202024.09-brightgreen)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## ✨ Features

- 🎨 **Premium UI** — Purple/Blue/Black gradient theme, glassy bottom nav, smooth animations
- 🔗 **Link Analysis** — Validates URLs, shows metadata, quality/format selection
- ⬇️ **Video Downloads** — Direct MP4, WebM, MKV links (360p–1080p)
- 🎵 **Audio Downloads** — MP3 / M4A / AAC extraction
- 📊 **Download Manager** — Active/Completed/Failed tabs, pause/resume/cancel/retry/delete
- ▶️ **Media3 ExoPlayer** — Built-in video player with speed control
- ⚙️ **Settings** — Theme (Dark/Light/System), notifications, history, about
- 💾 **Room Database** — Persistent download history
- 🔔 **Notifications** — Progress, completion, failure (foreground service)
- 💰 **AdMob Ready** — Banner, interstitial, rewarded (test IDs included)

---

## 🚀 Quick Start (Android Studio)

### 1. Requirements
- **Android Studio** Hedgehog (2023.1.1) or newer
- **JDK 17**
- **Android SDK** with API 34

### 2. Open the Project
1. Clone / download the project folder.
2. Open **Android Studio** → **File → Open** → select the project root.
3. Wait for Gradle sync to complete.

### 3. Add `google-services.json`
AdMob requires Firebase config:
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a project → add Android app with package `com.pro.videodownloader`
3. Download `google-services.json`
4. Place it in `app/google-services.json`

> ⚠️ **Without this file, the build will fail** (google-services plugin requires it).

### 4. Build & Run
```bash
./gradlew assembleDebug
