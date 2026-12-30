# 🗺️ MILES

<div align="center">
<img src="docs/app-icon.png" width="130" alt="MILES app icon">
<br><br>
<table cellpadding="28">
  <tr>
    <td align="center" valign="top" width="33.33%"><img src="docs/screenshots/1-dashboard.webp" width="70%" alt="Dashboard"><br><sub>Dashboard</sub></td>
    <td align="center" valign="top" width="33.33%"><img src="docs/screenshots/2-journal-history.webp" width="70%" alt="Journal history"><br><sub>Journal history</sub></td>
    <td align="center" valign="top" width="33.33%"><img src="docs/screenshots/3-trends-records.webp" width="70%" alt="Trends and records"><br><sub>Trends &amp; records</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top"><img src="docs/screenshots/4-training.webp" width="70%" alt="Training workouts"><br><sub>Training</sub></td>
    <td align="center" valign="top"><img src="docs/screenshots/5-maps-navigation.webp" width="70%" alt="Maps and navigation"><br><sub>Maps &amp; navigation</sub></td>
    <td align="center" valign="top"><img src="docs/screenshots/6-maps-satellite.webp" width="70%" alt="Satellite maps"><br><sub>Satellite maps</sub></td>
  </tr>
</table>
<p align="center">
  <a href="https://f-droid.org/packages/com.anshlabs.miles/">
    <img src="https://f-droid.org/badge/get-it-on.png" alt="Get it on F-Droid" height="80">
  </a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/anshlabs716/miles">
    <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80">
  </a>
</p>
</div>

### A modern, customizable, privacy-focused activity tracker for Android.

<p align="center">
  <img src="https://img.shields.io/badge/STATUS-1.1.7-success?style=for-the-badge" alt="Version 1.1.7">
  <img src="https://img.shields.io/badge/versionCode-14-blue?style=for-the-badge" alt="versionCode 14">
  <img src="https://img.shields.io/badge/KOTLIN-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/JETPACK%20COMPOSE-UI-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/MAPS-OPENSTREETMAP-7EBC6F?style=for-the-badge&logo=openstreetmap&logoColor=white" alt="OpenStreetMap">
  <img src="https://img.shields.io/badge/HEALTH%20CONNECT-SUPPORTED-4285F4?style=for-the-badge" alt="Health Connect">
  <img src="https://img.shields.io/badge/PRIVACY-LOCAL--FIRST-8A2BE2?style=for-the-badge" alt="Privacy">
  <img src="https://img.shields.io/badge/LICENSE-GPLv3-blue?style=for-the-badge" alt="GPLv3 License">
</p>

> ⌚ **MILES Wear OS is now a separate project:** https://github.com/anshlabs716/miles-wearos

> 📡 **Watch sync without Google:** MILES finds the Wear OS app on the local network (UDP beacon + TCP) — **no Google Play Services, no GMS**. Both apps are F-Droid-eligible.

**MILES** is a modern Android activity and step tracker focused on real sensor data, GPS tracking, portability, customization, and a clean UI.

> **Status:** Version 1.1.7

## ✨ Features

- Real step counting
- Real GPS tracking
- Walking, running, cycling, hiking, and workout recording
- Local activity history and statistics
- OpenStreetMap-based mapping
- Bluetooth Low Energy sensor support
- Health Connect integration
- JSON, CSV, GPX, and TCX data support
- Optional Fitness Pet 🐕
- Lazy Days
- Movement reminders
- MILES Studio diagnostics
- Themes and launcher icon customization
- Accessibility options
- Privacy-focused, local-first design

MILES does not intentionally generate fake GPS, heart-rate, or step data.

## 🔒 Privacy

MILES is designed to work without requiring:

- A MILES account
- A MILES cloud service
- A subscription
- Advertising
- Forced analytics
- A forced Google account

Your activity data stays under your control.

## 🛠️ Technology

- Kotlin
- Jetpack Compose
- Material 3
- Android SDK
- Sensor & Location APIs
- Bluetooth Low Energy / GATT
- Room
- Health Connect
- Coroutines
- OpenStreetMap-based mapping

## 📦 Build

Requirements: **JDK 17, Android SDK, Git**

```bash
git clone https://github.com/anshlabs716/miles.git
cd miles
chmod +x gradlew
./gradlew assembleDebug
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 🚧 Development

| Area | Status |
| --- | --- |
| Android app | **1.1.8 released (versionCode 15)** |
| Step tracking | Implemented |
| GPS tracking | Implemented |
| BLE sensors | Foundation implemented |
| Health Connect | In development |
| Import/export | Foundation implemented |
| MILES Studio | implemented |
| Wear OS | **Separate project** |

## 🗺️ Roadmap
-Wear OS companion development

## 📄 License

**GPLv3**

---

**Real data. Real tracking. Portable data. Your device. Your data.**

Made by **AnshLabs716**.
