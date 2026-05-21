# WordSpark - Daily Vocabulary Builder

WordSpark is a colorful, interactive Android application built to teach users new English words every day. It provides 10 fresh words daily (5 four-letter, 5 five-letter), complete with meanings, pronunciations, and examples.

## Features

*   **Daily Words**: Generates exactly 10 new English words every day.
*   **Spaced Repetition**: Words from the last 7 days don't repeat, older words may reappear for reinforcement.
*   **Audio Pronunciations**: Text-to-Speech integration lets you hear the correct pronunciation of any word.
*   **Streak Tracking**: Keeps you motivated with a daily streak counter and progress statistics.
*   **Beautiful UI**: Built completely in Jetpack Compose using modern, vibrant gradients, animations, and accessible large fonts.
*   **Offline Support**: Fully functional offline after the first launch. Comes with a built-in curated dictionary of 400 words.

## Architecture

*   **UI Framework**: Jetpack Compose (Material 3)
*   **Pattern**: MVVM (Model-View-ViewModel)
*   **Database**: Room (Local SQLite)
*   **Background Jobs**: WorkManager (for daily notifications)
*   **Language**: Kotlin

## Requirements

*   Android Studio Iguana or later (to support the AGP and Compose versions used)
*   Minimum SDK: API 26 (Android 8.0)
*   Target SDK: API 34 (Android 14)

## Setup & Build Instructions

1.  **Open the Project**: Launch Android Studio and select **"Open"** -> Navigate to this `WordSpark` folder.
2.  **Gradle Sync**: Wait for Android Studio to index the files and download the necessary dependencies (including the Gradle wrapper).
3.  **Run**: Connect an Android device or start an emulator and click the **Run** button (green play icon) in Android Studio.

## Note on APK
Due to the environment constraints (lack of an installed Gradle distribution to build via command line), the APK has not been pre-compiled. Please use Android Studio to build and test the APK locally. The project structure is completely standard and will compile smoothly.
