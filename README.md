<div align="center">

  # 🤖 ResuAI – AI-Powered Resume Analyzer

  [![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
  [![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
  [![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
  [![Gemini AI](https://img.shields.io/badge/AI-Google%20Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white)](https://ai.google.dev/)
  [![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-FF6F00?style=for-the-badge)](https://developer.android.com/topic/architecture)
  [![License](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

  <p align="center">
    <b>Analyze Your Resume • Evaluate Skills • Identify Skill Gaps • Improve Career Opportunities</b>
  </p>

</div>

---

## 📌 Overview

**ResuAI** is a modern, production-ready Android application designed to help job seekers evaluate and optimize their resumes for target job roles. Powered by **Google's Gemini AI**, ResuAI performs deep resume analysis, provides an overall resume match score, extracts key summary insights, highlights strengths & technical skills, detects missing skill gaps, and suggests actionable recommendations to boost hiring potential.

Built following modern **Android Development Best Practices**, **Clean Architecture**, **MVVM Design Pattern**, **Jetpack Compose (Material 3)**, and **Room Database**.

---

## 📸 App Screenshots & Key Features

| 🚀 Splash & Onboarding | 📄 PDF Upload & Text Extraction | 📊 AI Evaluation & Skill Chips | 📜 History & Detailed Analysis |
| :-: | :-: | :-: | :-: |
| <img src="docs/screenshots/splash.png" width="220" alt="Splash Screen"/> | <img src="docs/screenshots/analyzer.png" width="220" alt="Resume Analyzer"/> | <img src="docs/screenshots/result.png" width="220" alt="Analysis Result"/> | <img src="docs/screenshots/history.png" width="220" alt="Resume History"/> |

### ✨ Highlights
- 📄 **PDF Selection & Instant Extraction:** Choose PDF resumes directly from storage and view extracted text preview or full text in a custom scrollable modal pop-up.
- 🎯 **Target Job Description Comparison:** Paste job descriptions to evaluate resume alignment against specific job roles.
- ⚡ **AI Evaluation Engine:** Instant score generation (0–100) with dynamic color badges (Green for Excellent, Blue for Good, Orange/Red for Needs Improvement).
- 🏷️ **Interactive Skill Chips:** Technical skills and missing skill gaps displayed as interactive Material 3 `AssistChip` tags.
- 📋 **One-Tap Copy Feature:** Copy full analysis results or individual sections (Summary, Strengths, Skills, Suggestions) directly to clipboard.
- 💾 **Local History Persistence:** Save past evaluations locally using Room Database for offline review.
- 🌐 **Adaptive Edge-to-Edge Design:** Fully compliant with Android Edge-to-Edge insets, dynamic system bars, and soft keyboard IME padding.

---

## 🏗️ App Architecture & Tech Stack

ResuAI adheres strictly to **Clean Architecture** principles with clear separation of concerns across three layers:

```mermaid
graph TD
    subgraph Presentation Layer
        UI["Jetpack Compose UI (ResuAI Screens)"]
        VM["ViewModels (ResumeAnalyzerViewModel, HistoryViewModel)"]
    end

    subgraph Domain Layer
        UC["Use Cases (AnalyzeResume, ExtractText, GetHistory)"]
        DM["Domain Models (Resume, ResumeAnalysis, ResumeHistory)"]
        RI["Repository Interfaces (ResumeRepository, HistoryRepository)"]
    end

    subgraph Data Layer
        RP["Repository Implementations"]
        API["Remote API / Retrofit (Gemini AI Backend Service)"]
        PDF["PDF Extractor (PDFBox Android)"]
        DB["Local Room Database (ResumeHistoryDao & Entity)"]
    end

    UI --> VM
    VM --> UC
    UC --> DM
    UC --> RI
    RP --> RI
    RP --> API
    RP --> PDF
    RP --> DB
```

### 🛠️ Technology Stack

| Component | Library / Framework | Description |
|---|---|---|
| **Language** | Kotlin 2.0+ | Modern, concise, and type-safe language |
| **UI Framework** | Jetpack Compose (Material 3) | Declarative UI with adaptive Edge-to-Edge support |
| **Architecture** | MVVM + Clean Architecture | Unidirectional data flow and clear layer boundaries |
| **Database** | Room Database + KSP | Local offline persistence for evaluation history |
| **Networking** | Retrofit 2 + OkHttp 4 | RESTful API integration with retry helper logic |
| **Async Operations** | Kotlin Coroutines & StateFlow | Reactive state management and asynchronous processing |
| **PDF Extraction** | PDFBox Android | On-device PDF document parsing and text extraction |
| **AI Integration** | Google Gemini AI | Natural language processing and resume scoring |

---

## 🔄 Data Flow & Sequence

1. **PDF Pick & Parse:** User selects a PDF resume $\rightarrow$ `PDFBox Android` extracts raw resume text.
2. **Optional Role Match:** User optionally inputs a target job description for comparison.
3. **AI Processing:** Extracted content is sent via Retrofit REST API to Gemini AI backend.
4. **Evaluation Display:** UI displays the score badge, summary, strength bullets, skill chips, and improvement suggestions.
5. **Local Persistence:** Result is automatically saved to Room Database (`resume_history` table).
6. **History Review:** Users can view, inspect full details, open source PDF, or copy results at any time.

---

## 💻 Installation & Setup

### Prerequisites
- Android Studio Ladybug (2024.2.1+) or newer
- JDK 11 or higher
- Android SDK 35 (Android 15)

### Running the App
1. Clone the repository:
   ```bash
   git clone https://github.com/Ak3436/ResuAI-Android.git
   cd ResuAI-Android
   ```
2. Open the project in Android Studio.
3. Sync Gradle and build the project:
   ```bash
   ./gradlew assembleDebug
   ```
4. Run on an Android emulator or physical device (Android 8.0+ / API 28+).

### Connecting to the local backend

- Start the backend on your development PC on port `5000`.
- The Android Studio emulator connects through `10.0.2.2`.
- For a USB-connected physical phone, enable USB debugging and run
  `adb reverse tcp:5000 tcp:5000` after connecting the phone. Run this again
  after reconnecting the device.

---

## 🌟 GitHub Repository Profile Recommendations

To optimize the repository presentation on GitHub, set the following repository configuration:

### 📝 About Section
> **Description:** 🤖 ResuAI – Production-ready AI-powered Android App for Resume Analysis, Skill Gap Evaluation & Job Matching built with Kotlin, Jetpack Compose, Clean Architecture, Room & Gemini AI.  
> **Website:** `https://github.com/Ak3436/ResuAI-Android`  

### 🏷️ Repository Topics
`android` • `kotlin` • `jetpack-compose` • `clean-architecture` • `mvvm` • `gemini-ai` • `resume-analyzer` • `room-database` • `material3` • `pdfbox` • `android-app`

---

## 👨‍💻 Developer & License

**Developed by:** [Alok Kumar](https://github.com/Ak3436)  
**License:** Distributed under the MIT License. See `LICENSE` for more information.

---

<p align="center">
  <i>ResuAI – Analyze Your Resume. Understand Your Skills. Elevate Your Career.</i>
</p>
