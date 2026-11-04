# Decision Journal App

An intelligent Android application built to help users make better choices, log predictions, conduct pre-mortems, and eliminate cognitive biases through data-driven retrospective analysis.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)
![Room Database](https://img.shields.io/badge/Database-Room%20SQLite-4285F4?logo=sqlite&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2F%20Single%20Activity-blue)
![API Level](https://img.shields.io/badge/API-24%2B%20(Android%207.0%2B)-success)

---

## 📌 Overview

Most decision-making errors stem from cognitive biases such as **hindsight bias** (believing you knew it all along) and the **planning fallacy** (consistently underestimating how long tasks will take).

**Decision Journal App** solves this problem by enforcing structured decision tracking:
1. **At the moment of decision**: Record your expectation, confidence score, estimated timeline, and conduct a **Pre-Mortem** ("If this fails, why did it?").
2. **At review time**: Compare your recorded expectations with the actual reality, score the outcome, and capture explicit lessons learned.
3. **Statistical Insights**: An integrated heuristic analytics engine (**`InsightEngine`**) measures your calibration curve, planning ratio, and optimism index to give you personalized feedback on how you make choices.

---

## ✨ Features

- 📝 **Structured Decision Logging**:
  - Decision title and categorization (Career, Finance, Personal, Health, Projects, etc.).
  - Expected satisfaction / outcome score (1–10).
  - Subjective confidence score (1–10).
  - Estimated days to complete or review.
  - **Pre-Mortem Analysis**: Formulate risk scenarios before committing to a decision.

- 🔄 **Outcome Review & Calibration**:
  - Automated review tracking with scheduled reminders via Android `WorkManager`.
  - Record actual outcome scores and actual days taken.
  - Retrospective reflection with key takeaways and lessons learned.

- 📊 **Insight Engine & Analytics**:
  - **Time Estimation Accuracy**: Calculates your ratio of $(\text{Actual Days} / \text{Estimated Days})$ per category to uncover planning fallacies.
  - **Optimism vs. Pessimism Index**: Compares predicted satisfaction against actual outcome scores.
  - **Confidence Calibration**: Analyzes whether your high-confidence decisions actually yield higher success rates or reflect overconfidence.

- 🗄️ **Offline-First Persistence**:
  - Built with Android Jetpack Room SQLite database with full offline capability.
  - Reactive UI updates via DAO query observation.

- 🎨 **Modern Material UI**:
  - Clean Material Design 3 theme with support for Dark Mode.
  - Seamless navigation using `BottomNavigationView` with `List`, `Add`, and `Insights` fragments.

---

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| **Language** | Java (Java 11 compatibility) |
| **Minimum SDK** | API 24 (Android 7.0 Nougat) |
| **Target SDK** | API 36 |
| **UI & Layout** | Material Components for Android, ViewBinding, ConstraintLayout, RecyclerView |
| **Local Storage** | Jetpack Room ORM (`2.6.1`) with SQLite |
| **Background Tasks** | Android Jetpack `WorkManager` (`2.9.0`) |
| **Build System** | Gradle (Kotlin DSL - `build.gradle.kts`) with Version Catalogs |

---

## 📁 Project Structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/priyanshi/mad_project_priyanshi/
│   ├── MainActivity.java                # Main entry hosting fragment navigation
│   ├── data/
│   │   ├── AppDatabase.java             # Room database configuration & singleton instance
│   │   ├── Decision.java                # Entity model representing decisions and review metrics
│   │   ├── DecisionDao.java             # Data Access Object (CRUD operations & queries)
│   │   └── InsightEngine.java           # Heuristic engine computing biases, ratios & calibration
│   ├── ui/
│   │   ├── AddFragment.java             # Interface for recording decisions & pre-mortems
│   │   ├── ListFragment.java            # Overview list of pending and reviewed decisions
│   │   ├── ReviewFragment.java          # Review interface for closing out decisions
│   │   ├── DecisionAdapter.java         # RecyclerView adapter for decision cards
│   │   └── InsightsFragment.java        # Visual dashboard displaying analytics & heuristics
│   └── worker/
│       └── ReminderWorker.java          # Background worker for scheduling review reminders
└── res/
    ├── layout/                          # XML layout resources
    ├── menu/                            # Bottom navigation menu specifications
    ├── values/                          # Colors, styles, strings, and theme definitions
    └── values-night/                    # Dark theme variant resources
```

---

## 🚀 Getting Started

### Prerequisites

- [Android Studio Ladybug / Koala](https://developer.android.com/studio) or newer
- JDK 11 or higher
- Android SDK API 34+ installed
- An Android device or emulator running Android 7.0 (API 24) or higher

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/priyanshipanja/Decision-Journal-App.git
   ```

2. **Open in Android Studio:**
   - Launch Android Studio.
   - Select **Open an Existing Project** and browse to the cloned folder.
   - Wait for Gradle sync to complete and download dependencies.

3. **Run the application:**
   - Connect your Android device via USB debugging or start an Android Virtual Device (AVD).
   - Click the green **Run ▶** button or press `Shift + F10`.

---

## 🔬 How the Insight Engine Works

The built-in `InsightEngine` monitors decision patterns to surface feedback:

$$\text{Time Ratio} = \frac{\text{Actual Days}}{\text{Estimated Days}}$$

- $\text{Time Ratio} > 1.15$: Indicates a recurring tendency to underestimate timelines in that category.
- $\text{Time Ratio} < 0.85$: Highlights faster execution than planned.
- **Calibration Analysis**: Groups decisions by confidence levels ($1\text{--}10$) and correlates them with actual success rates to expose blind spots and overconfidence.

---

## 👤 Author

**Priyanshi Panja**
- GitHub: [@priyanshipanja](https://github.com/priyanshipanja)

---

## 📄 License

This project is developed for educational purposes under the Mobile Application Development curriculum.
