# ResuAI-Android
An AI-powered Android application that analyzes resumes, evaluates skills, provides improvement suggestions, and helps users improve their career opportunities.


# ResuAI – AI-Powered Resume Analyzer

ResuAI is an AI-powered Android application designed to help job seekers analyze and improve their resumes. It evaluates resume content using Google's Gemini AI and provides actionable insights, skill analysis, resume scoring, and personalized improvement suggestions.

The application follows **MVVM and Clean Architecture** principles, with Jetpack Compose for the user interface and Room Database for storing resume analysis history.

## 🚀 Features

### 1. Resume Upload & PDF Text Extraction
- Select PDF resumes directly from device storage.
- Extract resume content using PDFBox.
- Display extracted text before analysis.

### 2. AI-Powered Resume Analysis
- Analyze resume content using Google Gemini AI.
- Generate an overall resume score.
- Get an AI-generated resume summary.
- Identify strengths and technical skills.
- Detect missing or relevant skills.
- Receive actionable resume improvement suggestions.

### 3. Job Description Matching
- Enter a target job description.
- Compare resume content against job requirements.
- Identify missing skills and areas for improvement.

### 4. Resume Analysis History
- Automatically save successful resume analyses.
- Store analysis results locally using Room Database.
- View previously analyzed resumes.
- Open complete saved analysis details.
- Track resume scores and previous results.

### 5. Network & Error Handling
- Monitor internet connectivity.
- Handle API and HTTP errors.
- Display meaningful error messages.
- Implement retry logic for temporary network failures.
- Manage loading and error states.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Modern declarative UI |
| MVVM | Presentation architecture |
| Clean Architecture | Separation of concerns |
| Room Database | Local data persistence |
| Kotlin Coroutines | Asynchronous operations |
| Kotlin Flow | Reactive data streams |
| Retrofit | REST API integration |
| Gson | JSON serialization and deserialization |
| PDFBox Android | PDF text extraction |
| Google Gemini AI | AI-powered resume analysis |
| Node.js & Express | Backend API |

## 🏗️ Architecture

The application follows Clean Architecture with three main layers:

- **Presentation Layer:** Jetpack Compose screens, ViewModels, and UI state management.
- **Domain Layer:** Business models, repository interfaces, and use cases.
- **Data Layer:** Room Database, DAO, entities, repository implementations, and API integration.

Manual dependency injection is used to manage application dependencies.

## 🔄 Application Workflow

1. User selects a PDF resume.
2. The application extracts text from the PDF.
3. Extracted resume content is sent to the backend API.
4. The backend processes the content using Gemini AI.
5. AI-generated analysis is returned to the Android application.
6. The application displays the score, summary, skills, and suggestions.
7. Successful analysis results are saved locally using Room Database.
8. Users can revisit previous analyses through Resume History.

## 🔐 Security

- Gemini API credentials are maintained on the backend.
- The Android application communicates with the backend through REST APIs.
- Resume content and personal information should not be exposed in application logs.

## 📱 Future Enhancements

- AI-powered interview preparation.
- AI-generated interview questions based on resume content.
- Personalized interview feedback.
- Career guidance and skill recommendations.
- Resume improvement and optimization tools.

## 🎯 Project Goal

The goal of ResuAI is to build an intelligent career assistance platform that helps job seekers analyze their resumes, identify skill gaps, prepare for interviews, and improve their professional opportunities.

## 👨‍💻 Developer

**Alok Kumar**  
Android & Flutter Developer

---

*ResuAI – Analyze Your Resume. Understand Your Skills. Improve Your Career.*
