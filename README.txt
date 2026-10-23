Perch — Android Project Management App (Milestone 2)
====================================================

OVERVIEW
--------
Perch is a student project management app built with Kotlin and Jetpack Compose.
It lets users create projects, add team members, create tasks with soft/hard
deadlines, mark tasks as done, and view per-project progress.

BUILD REQUIREMENTS
------------------
- Android Studio (Giraffe or newer recommended)
- JDK 11+
- Android SDK 37 (compileSdk), minSdk 26
- Gradle wrapper included (`./gradlew`)

BUILD & RUN
-----------
./gradlew assembleDebug
./gradlew installDebug   # or run from Android Studio

ARCHITECTURE
------------
Package: com.perch.app

Layers:
  * UI (Compose screens + shared components)
      - MainActivity.kt            Entry point, hosts PerchTheme + PerchApp
      - PerchApp.kt                Navigation host; owns PerchViewModel instance
      - ui/screens/                Dashboard, ProjectList, TaskDetail, TaskForm, CreateProject
      - ui/components/             PerchProgressBar, PerchTopBar, Avatars, Chips, fields, theme
      - ui/theme/                  PerchColors palette + Material3 theme wrapper
  * Data (ViewModel + models)
      - PerchViewModel.kt          Single in-memory source of truth (MutableStateFlow<List<Project>>)
      - Models.kt                  Member, Task, Project, TaskStatus enums/data classes
      - SampleData.kt              Hardcoded seed data (7 members, 2 projects, 8 tasks)

STATE MANAGEMENT
----------------
PerchViewModel holds all projects in a Kotlin StateFlow. Screens are stateless:
they receive data as parameters and report user actions back via callbacks
(e.g., onToggleDone, onSave, onDelete). Compose recomposes automatically when
the flow emits a new project list.

IMPORTANT: Data is in-memory only. There is no database, DataStore, or file I/O.
Everything resets when the app process dies. This is intentional for the
prototype milestone.

SCREENS
-------
1. ProjectListScreen   Workspace home; list of project cards with progress bars
2. DashboardScreen     Per-project task board; checkboxes toggle task status
3. TaskDetailScreen    Single-task view with assignee, deadlines, edit/delete
4. TaskFormScreen      Create/edit task with name, assignee dropdown, date pickers
5. CreateProjectScreen New project creation with member lookup from sample roster

DATA MODELS
-----------
TaskStatus: NOT_STARTED, SCHEDULED, IN_PROGRESS, DONE
Project.progress = doneCount / totalTasks   (computed, not stored)
Project.percent  = (progress * 100).toInt()

KEY DESIGN DECISIONS
--------------------
- ViewModel as single source of truth shared by all screens.
- Screens receive data via parameters; no local data ownership.
- No persistence layer yet (milestone scope).
- Jetpack Compose + Navigation Compose for UI and routing.

Milestone 2: Functional Mobile App UI Implementation Documentation
------------------------------------------------------------------
- What Perch App is About
- How to Set up and Run
- Quick Tour
- Testing, Future Additions, Known Limitations and Bugs
- References
- Link: https://docs.google.com/document/d/1c7VKQr0wuDaoxoypfEL5bjsiNRQldkpdhHk-MIuV7HQ/edit?usp=sharing

CREDITS
-------
Sample data uses real classmate names and university emails (MS1 use case:
existing account lookup against a fixed sample roster).

Group Members
-------------
- Mico Angelo Uy
- Jhaersn Fen Castaneda
- Retchele Dumaguing
- Jace Dhyn De Villa
