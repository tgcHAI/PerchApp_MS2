Perch
Task accountability for student group projects. 
An Android app built with Kotlin and Jetpack Compose. 

MO-IT114 Mobile Development Fundamentals, Section H3101, Group 13.

Overview
All data held in memory.
no database, backend, or login in this milestone, as stated in our Milestone 1 design document.

Group Members:
- Mico Angelo Uy
- Jhaersn Fen Castañeda
- Jace Dhyn De Villa
- Retchele Dumaguing

Build Requirements
- A recent Android Studio release that supports Android Gradle Plugin 9.4 (do Help > About)
- JDK 17 or newer (the JetBrains Runtime bundled with Android Studio is fine)
- Android SDK 37 (compileSdk and targetSdk), minSdk 26 (Android 8.0)
- Gradle wrapper included (./gradlew)
- Kotlin 2.2.10, Android Gradle Plugin 9.4.1, Compose BOM 2026.02.01

How to Run
1. Open the project folder (the one containing settings.gradle.kts) in Android Studio.
2. Wait for the Gradle sync to finish. The first sync downloads dependencies and can take several minutes.
3. Choose an emulator (Device Manager, API 26 or higher) or a connected phone with USB debugging.
4. Press Run. The app opens on the Active Projects screen with two sample projects.

Architecture
Package: `com.perch.app`

MainActivity.kt          Entry point. Hosts PerchTheme { PerchApp() }
data/
  Models.kt              Member, Task, Project, TaskStatus
  SampleData.kt          Hardcoded sample roster and projects
  PerchViewModel.kt      Single in-memory source of truth
ui/
  nav/PerchApp.kt        Navigation graph and the double-tap guard
  screens/               ProjectList, Dashboard, TaskDetail, TaskForm, CreateProject
  components/            Shared pieces: top bar, avatars, chips, buttons, fields, progress bar
  theme/Theme.kt         PerchColors and PerchTheme

State Management
PerchViewModel owns all project data. 
Screens do not own project data. 
They receive it as parameters and report user actions through callbacks such as onToggleDone and onSave.
When the ViewModel changes the list, the new StateFlow value flows down and Compose redraws.
The progress bar and percentage are computed from the task list every time, never stored.

Navigating between screens keeps the data.
Closing the app (the process ending) resets it to the sample data.
Screens do keep small amounts of their own UI state, such as text typed into a form, which is saved with rememberSaveable so it survives screen rotation.

Key Design Decisions
- ViewModel as the single source of truth, shared by all screens. One consistent view of the data, so for example the project list and the dashboard can never disagree about progress.
- Screens receive data through parameters and do not own it. If each screen kept its own copy of the task list, copies would drift apart.
- No persistence yet. Intentional for this milestone. Saving to a database is a possible later addition.
- Jetpack Compose and Navigation Compose for the UI and routing. Navigation uses internal route strings with arguments (for example dashboard/{projectId}). The app does not use deep links, it is a mistake on my end.

Screens
- ProjectListScreen: workspace home with project cards, progress bars, member avatars, and "done of total tasks" text. New Project opens the create form.
-DashboardScreen: the project's progress card and task list, sorted by soft deadline. Each task has a checkbox. Ticking it marks the task Done and updates the progress bar and percentage immediately. Unticking restores the status the task had before.
- TaskDetailScreen: status chip, assignee, soft and hard deadlines, with Edit and Delete buttons. Delete asks for confirmation first.
- TaskFormScreen: used for adding and editing. Fields are name, assignee, status, and soft and hard dates. It blocks saving when the soft deadline is after the hard deadline.
- CreateProjectScreen: project name and members. Entries are checked for a valid email or username format, matched against the sample roster, and checked for duplicates.

Double-Tap Protection
Navigation, save, create, and delete actions only run while the current screen is the active one (its lifecycle state is RESUMED).
After the first tap the screen is no longer active, so a second tap is ignored. This is implemented in PerchApp.kt with the helpers guardedNavigate and guardedBack, and by wrapping the save, create, and delete handlers in the same check, because those change data before navigating.

There is no timer or cooldown. The task checkbox is intentionally not guarded, so an accidental tap can be undone with a second tap (MS1 Use Case 3).
Pressing the system Back gesture twice very quickly is not guarded.

Known Limitations
- Data is in memory only, so closing the app resets everything.
- Members must come from the sample roster, because there is no account database.
- Members cannot be changed after a project is created.
- Projects cannot be renamed or deleted.
- The logo is a placeholder tile and the font is the system default.

