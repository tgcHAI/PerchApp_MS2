Perch — Android Project Management App (Milestone 2)

Build Requirements
------------------
- Android Studio (Giraffe or newer recommended)
- JDK 11+
- Android SDK 37 (compileSdk), minSdk 26
- Gradle wrapper included (`./gradlew`)

Update Logs
-----------
- **2026-10-31**: Repository structure scanned and documented. README created with Overview, Build Requirements, Update Logs, Architecture, UI Layer, Data Layer, State Management, Key Design Decisions, Screens, Credits, and Group Members sections.
- **Initial setup**: Project scaffolding with Gradle, Android SDK configuration, and package namespace `com.perch.app`.

Architecture
------------
Package: `com.perch.app`

The codebase is organized into two main layers:

UI Layer (Compose screens + shared components)
- `MainActivity.kt` — Entry point; hosts `PerchTheme { PerchApp() }`
- `PerchApp.kt` — Navigation host; owns the one `PerchViewModel` instance
- `ui/screens/` — Five screens: ProjectList, Dashboard, TaskDetail, TaskForm, CreateProject
- `ui/components/` — PerchProgressBar, PerchTopBar, Avatars, Chips, form fields, theme
- `ui/theme/PerchColors` — Color palette: Background #FAF8F4, Surface #White, Green #1B4332, Track #E3EAE6, Ink #1A1F1C, Muted #5B6472, Border #E5E7EB, Orange #D98B3A, Data Layer (ViewModel + models)
- `PerchViewModel.kt` — Single in-memory source of truth (`MutableStateFlow<List<Project>>`). Provides `toggleDone()`, `addTask()`, `updateTask()`, `deleteTask()`. Data resets when the app process dies — no database, no DataStore, no file I/O.
- `Models.kt` — Data models: `Member`, `Task`, `Project`, `TaskStatus` enum. Computed: `progress` (= doneCount / totalTasks), `percent` (= (progress * 100).toInt%)
- `SampleData.kt` — Hardcoded seed: 7 members with university emails, 2 projects with 8 tasks total. MS1 "existing account" lookup against fixed roster.

State Management
----------------
`PerchViewModel` holds all projects in a `StateFlow`. Screens are stateless — they receive data as parameters and report user actions back via callbacks (e.g., `onToggleDone`, `onSave`, `onDelete`). Compose recomposes automatically when the flow emits a new project list. Because the data is in-memory only, navigation away and back resets the state unless the process has not been killed.

Key Design Decisions
--------------------
- **ViewModel as single source of truth** shared by all screens. Ensures one consistent view of project data, avoids conflicting state, and makes it easy to eventually add persistence in a later milestone.
- **Screens receive data via parameters; no local data ownership.** If each screen owned its own copy of the task list, they would quickly diverge (e.g., marking a task done on the dashboard would not update the project list screen).
- **No persistence layer yet.** Intentional for Milestone 2 — prototype scope is UI functionality with in-memory data. A future milestone would add Room/DataStore or a network backend.
- **Jetpack Compose + Navigation Compose for UI and routing.** Deep links, argument passing, and screen lifecycle are handled by the navigation graph in `PerchApp.kt`.

Screens
-------
1. **ProjectListScreen** — Workspace home; list of project cards with progress bars and "done of total tasks" text.
2. **DashboardScreen** — Per-project task board. Each task row has a Checkbox; tapping it calls `onToggleDone(taskId)` which flips status and updates the progress bar and "% Complete" text in real time.
3. **TaskDetailScreen** — Single-task view with status chip, assignee, name, soft/hard deadlines, and Edit/Delete buttons.
4. **TaskFormScreen** — Form with name, assignee dropdown, soft/hard date pickers. Validates "soft must be on or before hard." Saves via callback `onSave`.
5. **CreateProjectScreen** — New project creation. Name input + member lookup from the sample roster by username or email. Creates project via `vm.createProject()` and navigates to the new dashboard.

Credits
-------
Sample data uses real classmate names and university emails (MS1 use case:
existing account lookup against a fixed sample roster).

Group Members
-------------
- Mico Angelo Uy
- Jhaersn Fen Castaneda
- Retchele Dumaguing
- Jace Dhyn De Villa