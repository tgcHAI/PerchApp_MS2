Perch — Android Project Management App

Build Requirements
------------------
- Android Studio (Giraffe or newer recommended)
- JDK 11+
- Android SDK 37 (compileSdk), minSdk 26
- Gradle 9.6.0 (via the included wrapper, ./gradlew)
- Android Gradle Plugin 9.4.1, Kotlin 2.2.10, Compose BOM 2026.02.01

Update Logs
-----------
- 2026-11-06: Addressed Milestone 2 feedback ahead of Terminal Assessment. Added debounce guards to save and navigation actions so a fast double-tap can’t double-submit a form or fire a navigation event twice. Replaced the binary done/not-done toggle with full task   status management (Not Started, Scheduled, In Progress, Done); unchecking a task from the dashboard now restores whichever status it had before being marked Done, instead of resetting it to Not Started. Made Add Task and New Project form input (including dates and status) survive configuration changes such as screen rotation.
- 2026-10-31: Repository structure scanned and documented. README created with Overview, Build Requirements, Update Logs, Architecture, UI Layer, Data Layer, State Management, Key Design Decisions, Screens, Credits, and Group Members sections.
- Initial setup: Project scaffolding with Gradle, Android SDK configuration, and package namespace `com.perch.app`.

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
PerchViewModel holds all projects in a StateFlow. Screens are stateless — they receive data as parameters and report user actions back via callbacks (e.g., onToggleDone, onSave, onDelete). Compose recomposes automatically when the flow emits a new project list. Because the data is in-memory only, navigation away and back resets the state unless the process has not been killed. Form screens (Add Task, New Project) hold their input in state that survives configuration changes [confirm: rememberSaveable vs. ViewModel-held state] so rotating the device does not clear a partially filled form.

Key Design Decisions
--------------------
- ViewModel as single source of truth shared by all screens. Ensures one consistent view of project data, avoids conflicting state, and makes it easy to eventually add persistence in a later milestone.
- Screens receive data via parameters; no local data ownership. If each screen owned its own copy of the task list, they would quickly diverge (e.g., marking a task done on the dashboard would not update the project list screen).
- No persistence layer yet. Intentional scope boundary — prototype functionality with in-memory data. A future milestone would add Room/DataStore or a network backend.
- Jetpack Compose + Navigation Compose for UI and routing. Deep links, argument passing, and screen lifecycle are handled by the navigation graph in PerchApp.kt.
- Status changes preserve prior state. Marking a task Done via the dashboard checkbox and then unchecking it restores the status it held before (e.g., In Progress), rather than resetting to Not Started, so a misclick doesn’t erase real progress.
- Save and navigation actions are guarded against duplicate taps. A short client-side cooldown prevents a fast double-tap from double-submitting a form or double-firing a navigation event, appropriate given there’s no backend to dedupe a request against.

Screens
-------
1. ProjectListScreen — Workspace home; list of project cards with progress bars and “done of total tasks” text.
2. DashboardScreen — Per-project task board. Each task row has a Checkbox; tapping it calls onToggleDone(taskId), which marks the task Done and updates the progress bar and “% Complete” text in real time. Unchecking it restores the task’s previous status instead of resetting it.
3. TaskDetailScreen — Single-task view with status chip, assignee, name, soft/hard deadlines, and Edit/Delete buttons.
4. TaskFormScreen — Form with name, assignee dropdown, status dropdown (Not Started, Scheduled, In Progress, Done), and soft/hard date pickers. Validates “soft must be on or before hard.” Retains entered values across configuration changes like screen rotation. Saves via callback onSave, guarded against duplicate taps.
5. CreateProjectScreen — New project creation. Name input + member lookup from the sample roster by username or email. Creates project via vm.createProject() and navigates to the new dashboard. Guarded against duplicate taps.

Credits
-------
Sample data uses real classmate names and university emails (MS1 use case: existing account lookup against a fixed sample roster).

Group Members
-------------
- Mico Angelo Uy
- Jhaersn Fen Castaneda
- Retchele Dumaguing
- Jace Dhyn De Villa
