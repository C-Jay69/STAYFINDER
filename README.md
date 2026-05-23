# StayFinder — Premium Accommodation Aggregator & Finder

StayFinder is a visual, high-performance Android application built with **Kotlin** and **Jetpack Compose** (Material 3). It aggregates short-term vacation rentals and long-term accommodation leases in parallel using multi-threaded coroutine scrapers. Real-time listings are merged, styled dynamically, cached locally via **Room Database**, and beautifully pinpointed on an interactive map.

---

## 🎨 Core Application Architecture & Chunks

This application is composed of high-quality modern Android components integrated together:

1. **Jetpack Compose UI & Material 3**: Beautifully customized dark/light systems leveraging Material 3 components, spacious layouts, and smooth animations.
2. **Room Database Cache**: Full local SQLite persistence. The app performs background scraping and populates the database; when offline, it gracefully displays cached results accompanied by an offline banner.
3. **Multi-Threaded Aggregation Scraper**: Launches parallel coroutine pipelines with asynchronous worker scopes to fetch, clean, and merge real-time listings from **Airbnb**, **Booking.com**, **Expedia**, and local rental bureaus.
4. **Settings Control Panel**: Enables users to enter their personal Google Maps API keys and selectively toggle scraping providers (e.g. only Airbnb or Booking.com) stored in persistent SharedPreferences.
5. **Premium Detail Screen**: Features a swipeable horizontal image card gallery, full host details, map preview specs, and contextual booking redirects:
   - **Short-Term Rentals**: Launches a secure Chrome Custom Tab pointing to the booking portal.
   - **Long-Term Leases**: Automatically fires up an email intent prefilled with the host's email, subject line, and structured lease inquiry body.

---

## 🚀 Step-by-Step Deployment Instructions

### 1. Setting Up Your Google Maps API Key
To render the interactive Google Map, you need a **Google Maps SDK for Android API Key**:

#### Inside Google AI Studio BUILD Platform (Best Practice)
1. Open the **Secrets Panel** in your Google AI Studio UI.
2. Create or edit a secret named `MAPS_API_KEY`.
3. Paste your Google Cloud Maps API key as the value.
4. This value is securely, automatically compiled into the project's generated `.env` file at runtime via the Secrets Gradle Plugin so that you do **not** have to hardcode keys or commit them to version control.

#### Local Development Setup (Manual)
If you export the project to build locally in Android Studio:
1. Create a file named `.env` in the root directory (where `settings.gradle.kts` lives).
2. Paste your Google Maps Key like so:
   ```properties
   MAPS_API_KEY=AIzaSyYourActualMapsApiKeyHere
   ```
3. Build the project normally. The Secrets Gradle Plugin reads this file and populates the manifest placeholder and `BuildConfig.MAPS_API_KEY` fields.

---

### 2. Building, Running, and Exporting the Application

#### A. Running on the Instant Web Emulator
* You can view and test the application instantly in the streaming preview mobile emulator in your browser inside AI Studio.
* Use the search bar in the app to find premium stays across dynamic capitals (e.g., Tokyo, London, Paris, San Francisco, New York) or toggle the scraper choices in the custom settings screen.

#### B. Exporting the Android Source Code
If you want to open and customize the project using Android Studio:
1. Click the **Exporter / Settings menu** icon in the AI Studio editor.
2. Select **Export project as ZIP**.
3. Decompress the downloaded folder on your local machine.
4. Open **Android Studio (Ladybug or newer)**, click **File > Open**, and select the root of the decompiled directory.
5. Let Gradle download and sync dependencies.

#### C. Generating the APK / AAB
To build a production or debug package (`.apk` or `.aab`) directly:
1. Inside the AI Studio UI sidebar, go to project settings/build menu and click **Generate APK** or **Generate Bundle (AAB)**.
2. Watch the cloud-build output process.
3. Once completed, download the signed APK directly onto your Android device or share it.

---

## 🔒 Security and Privacy Safeguard

> [!WARNING]
> **Security Warning**: If you compiled this prototype with valid personal API keys embedded, please be aware that Android APK files can be easily decompiled and extracted by third-party decompilers. **Do not share the generated APK file publicly or with unauthorized individuals** to prevent potential credential misuse.

---

## 🛠️ Tech Stack & Key Libraries Used
* **Language**: 100% Kotlin with Coroutines and Flow
* **UI toolkit**: Jetpack Compose with Material 3 Design
* **Database**: Room Database (with KSP code generator)
* **Images**: Coil Image Loading library
* **Web Tabs**: AndroidX Browser (Chrome Custom Tabs)
* **API Key Injection**: Secrets Gradle Plugin (2.0.1)
