# StudyPlanner — Android App

A Material Design 3 study planning app built with MVVM, Room, and Jetpack Navigation.

## Features
- **Subject Manager** — Add / edit / delete color-coded subjects
- **Study Scheduler** — Create sessions with date, time & duration; horizontal date strip
- **Task Tracker** — Per-subject tasks with completion progress
- **Dashboard** — Today's schedule, weekly stats, upcoming deadlines
- **Settings** — Dark / light mode toggle, notification preferences

## Tech Stack
| Concern | Library |
|---|---|
| Language | Kotlin 1.9 |
| Architecture | MVVM + LiveData |
| Database | Room 2.6 |
| Navigation | Jetpack Navigation 2.7 |
| UI | Material Design 3 |
| Async | Coroutines + Flow |
| Notifications | WorkManager 2.9 |
| Preferences | DataStore |

## Setup (Android Studio)

1. **Clone / copy** this folder anywhere on your machine
2. Open **Android Studio → File → Open** → select the `StudyPlanner` folder
3. Wait for Gradle sync to finish (first sync downloads ~200 MB)
4. Run on an emulator or device with **API 26+** (Android 8.0+)

### Minimum requirements
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 (bundled with Studio)
- Android SDK 34 + build tools 34

## Project Structure
```
app/src/main/
├── java/com/studyplanner/
│   ├── data/
│   │   ├── entity/          # Room entities (Subject, StudySession, Task)
│   │   ├── dao/             # Room DAOs
│   │   └── db/              # AppDatabase singleton
│   ├── repository/          # Single source of truth
│   ├── ui/
│   │   ├── home/            # Dashboard
│   │   ├── subjects/        # Subject list + add/edit
│   │   ├── schedule/        # Calendar + sessions
│   │   ├── tasks/           # Task tracker
│   │   └── settings/        # Preferences
│   ├── worker/              # WorkManager for reminders
│   └── util/                # DateUtils, extensions
└── res/
    ├── layout/              # All XML layouts
    ├── navigation/          # nav_graph.xml
    ├── menu/                # bottom_nav_menu.xml
    └── values/              # colors, strings, themes
```
