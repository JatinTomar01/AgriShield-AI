# 🌾 AgriShield AI

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min_SDK-24-blue)](https://developer.android.com/about/dashboards)
[![Target SDK](https://img.shields.io/badge/Target_SDK-34-green)](https://developer.android.com/about/versions/14)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**AgriShield AI** is an edge-first, offline-capable native Android application engineered to diagnose foliar plant diseases and deliver actionable agronomic remedies directly on-device without requiring internet connectivity.

---

## 📌 Problem Overview

Crop pests and fungal pathogens account for significant yield losses among smallholder farmers. Traditional digital diagnostic platforms depend on cloud-based computer vision APIs, making them inaccessible in rural farm environments with poor or nonexistent cellular coverage.

**AgriShield AI** resolves this by executing the entire detection pipeline locally:
- Hardware-accelerated camera frames via **CameraX**.
- Foliage isolation using the **Excess Green Index (ExG)**.
- Pathogen identification via **HSV color space segmentation**.
- Dynamic, area-based **dosage calculations** and vernacular voice guidance.

---

## 🚀 Key Features

* **100% Offline Edge Diagnostics:** Operates without any cellular network or cloud dependency.
* **Foliage Isolation (ExG Pipeline):** Distinguishes foliage from background noise (e.g., soil, hands, surfaces) using ExG calculations:
  $$\text{ExG} = 2G - R - B$$
* **Multi-Pathogen Heuristics:** Detects early blight lesions, rust pustules, and chlorotic spotting across target crops.
* **Dynamic Acreage & Treatment Calculator:** Automatically calculates chemical/organic concentrations and knapsack spray tank counts based on selected field acreage (0.5 to 5.0 acres).
* **Vernacular Audio Assistance:** Integrated bilingual Text-to-Speech (English & हिन्दी) for enhanced rural accessibility.
* **On-Device Logging:** Lightweight local SQLite persistence tracking diagnostic history with timestamps and confidence scores.

---

## 🛠️ Tech Stack & Architecture

| Component | Technology | Description |
| :--- | :--- | :--- |
| **Language** | Kotlin | Modern, memory-safe Android development |
| **Camera Framework** | AndroidX CameraX | Low-latency image capture and preview pipeline |
| **Edge Segmentation** | ExG & HSV Color Profiling | On-device pixel-level foliage isolation & disease scoring |
| **Speech Engine** | Android `TextToSpeech` API | Real-time vernacular TTS (`en_US` and `hi_IN`) |
| **Local Storage** | Android SQLite (`SQLiteOpenHelper`) | Offline scan history persistence |
| **UI Components** | AndroidX Material 3 | Responsive mobile interface |
| **Build Configuration** | Gradle Kotlin DSL (`.kts`) | Declarative build system |

---

## 📋 Disease Classification Matrix

| Pathogen / Condition | Scientific Name | Primary Symptoms | Recommended Bio/Organic Remedy |
| :--- | :--- | :--- | :--- |
| **Early Blight** | *Alternaria solani* | Dark concentric brown/black lesions | *Trichoderma viride* (5ml/L) + Canopy pruning |
| **Common Rust** | *Puccinia spp.* | Raised orange/reddish-brown pustules | Wettable sulfur powder (3g/L) / Neem oil extract |
| **Leaf Spot** | *Cercospora / Septoria* | Chlorotic halos & scattered brown necrotic spots | *Pseudomonas fluorescens* (5g/L) foliar spray |
| **Healthy Foliage** | N/A | High chlorophyll density, uniform green hue | Standard NPK 19:19:19 fertigation |

---

## 📂 Project Structure
```text
AgriShield-AI/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/agrishield/
│   │       │   ├── MainActivity.kt           # CameraX lifecycle, UI events, TTS engine
│   │       │   └── PlantDiseaseEngine.kt     # ExG & HSV diagnostic heuristic pipeline
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   └── activity_main.xml     # Single-screen dashboard UI
│   │       │   └── values/                   # Strings, colors, and theme attributes
│   │       └── AndroidManifest.xml           # Camera and hardware permissions
│   └── build.gradle.kts                      # Module-level Gradle configuration
├── gradle/                                   # Gradle wrapper binaries
├── build.gradle.kts                          # Project-level build script
├── settings.gradle.kts                       # Repository & module orchestration
└── README.md                                 # Project documentation
```
---

## ⚙️ Getting Started

### Prerequisites
* Android Studio (Iguana / Ladybug or newer)
* Android SDK 34
* Android device or emulator running Android 7.0 (API 24) or higher with camera support

### Installation & Run

**Clone the repository:**
   ```bash
   git clone [https://github.com/JatinTomar01/AgriShield-AI.git](https://github.com/JatinTomar01/AgriShield-AI.git)
```

   Open the project:

Launch Android Studio.

Select Open and choose the cloned AgriShield-AI directory.

Build and Deploy:

Connect your Android phone with USB Debugging enabled.

Run the project using Shift + F10 or the Run (▶) button.

## 👥 Team: VibeCoders

| Name | Role | GitHub |
| :--- | :--- | :--- |
| **Jatin Tomar** | Android Architecture & Computer Vision Engine | [@JatinTomar01](https://github.com/JatinTomar01) |
| **Kunal Deegwal** | Edge Integration & Data Pipelines | Contributor |

## Omnikon National Hackathon 2026
