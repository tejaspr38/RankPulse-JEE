# RankPulse JEE

**RankPulse JEE** is an offline-first, tablet-adaptive native Android productivity suite built specifically for **JEE Main & JEE Advanced** aspirants. Designed with an **OLED Dark Academia** aesthetic, it unifies focus timers, real-time distraction blocking, backlog & spaced-repetition tracking, formula drills, and study analytics into one distraction-free app.

---

## Key Features

### 1. Today — Unified Home Dashboard
- **Live Exam Countdowns:** Editable countdown badges for **JEE Main** and **JEE Advanced** alongside your daily study target.
- **Daily Discipline Protocol:** Curated daily focus quote with one-tap copy/share and a scheduled **7:00 AM** morning motivation notification via `WorkManager`.
- **Today's Focus Ring:** Segmented circular progress gauge tracking hours studied today across **Physics**, **Chemistry**, and **Mathematics**, plus a one-tap **Resume Last Subject** button.
- **Quick Cards:** Instant access to **5-Min Formula Drill** and upcoming **Due Backlogs**.

### 2. Focus — Subject-Linked Timer & Distraction Shield
- **4 Study Modes:**
  - **Deep 50/10** (50m focus / 10m break)
  - **Sprint 25/5** (25m focus / 5m break)
  - **Open Stopwatch** (count-up flow)
  - **3-Hr JEE CBT** (180-minute full exam simulation)
- **Background Persistence:** Runs as an Android Foreground Service with a persistent notification so timers stay accurate even when the screen is off.
- **Built-in App Blocker:** Uses `AccessibilityService` + `UsageStatsManager` + `SYSTEM_ALERT_WINDOW` to block selected distracting apps (YouTube, Instagram, Reddit, etc.) during active focus sessions with a full-screen *"Stay Locked In — JEE Won't Wait"* lock screen.
- **Strict Mode:** Locks the blocker and disables pausing or early cancellation until the timer finishes.

### 3. Backlogs — Chapter Tracker & Spaced Repetition
- Filterable by **Subject** (`All`, `Physics`, `Chemistry`, `Mathematics`) and **Status** (`Pending`, `In Progress`, `Mastered`).
- Tracks chapter name, task type (`Lecture`, `DPP / Module`, `PYQs`), priority (`High`, `Medium`, `Low`), target date, and estimated hours.
- **Auto-Revision Loop:** Marking a chapter **Mastered** automatically schedules **Day +1, Day +7, and Day +21** revision reminders in the **Revision Due** section.

### 4. Quiz — Formula & Concept Drill + Mistake Log
- Offline MCQ engine with **JEE marking (`+4` / `-1`)** and a per-question stopwatch.
- Instant step-by-step explanations after locking an answer.
- **Auto-Mistake Log:** Incorrect answers are automatically flagged under **Review Mistakes** for targeted re-attempts.

### 5. Stats — PCM Analytics & Consistency
- **PCM Donut Chart:** Toggleable **Today / This Week / All Time** breakdown of hours and percentage split.
- **7-Day Study Volume:** Stacked bar chart of daily Physics, Chemistry, and Math hours.
- **90-Day Consistency Heatmap:** GitHub-style activity grid and active study streak counter.

---

## Tablet & Phone Adaptive Design
- **Phones (`< 600dp`):** Bottom `NavigationBar` with single-column scrollable cards.
- **Tablets (`>= 600dp` / `>= 700dp`):** Left-side `NavigationRail`, 2-column dashboard & focus split panes, 2-column backlog grid, 2×2 MCQ option grid, and side-by-side analytics charts.

---

## Tech Stack
- **Language & UI:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, Compose Canvas
- **Architecture:** Clean Architecture + MVVM, Hilt DI
- **Persistence:** Room Database (SQLite), Jetpack DataStore Preferences
- **Background & System APIs:** Foreground Service, WorkManager, AccessibilityService, UsageStatsManager

---

## Download & Install (APK)
1. Go to the [**Releases**](../../releases) tab.
2. Download **`RankPulse-JEE-v1.0.0.apk`**.
3. Open the `.apk` on your Android phone or tablet and allow *"Install unknown apps"* if prompted.
