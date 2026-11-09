package com.perch.app.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.perch.app.data.PerchViewModel
import com.perch.app.ui.screens.CreateProjectScreen
import com.perch.app.ui.screens.DashboardScreen
import com.perch.app.ui.screens.ProjectListScreen
import com.perch.app.ui.screens.TaskDetailScreen
import com.perch.app.ui.screens.TaskFormScreen

private object Routes {
    const val LIST = "projects"
    const val CREATE = "projects/new"
    const val DASHBOARD = "dashboard/{projectId}"
    const val TASK = "task/{projectId}/{taskId}"
    const val TASK_FORM = "taskForm/{projectId}?taskId={taskId}"

    fun dashboard(projectId: String) = "dashboard/$projectId"
    fun task(projectId: String, taskId: String) = "task/$projectId/$taskId"
    fun taskForm(projectId: String, taskId: String? = null) =
        "taskForm/$projectId" + if (taskId != null) "?taskId=$taskId" else ""
}

/** True only while this screen is the one on top. Extra taps during a transition are ignored. */
private fun NavBackStackEntry.isActive() = lifecycle.currentState == Lifecycle.State.RESUMED

private fun NavController.guardedNavigate(
    from: NavBackStackEntry,
    route: String,
    builder: NavOptionsBuilder.() -> Unit = {}
) {
    if (from.isActive()) navigate(route, builder)
}

private fun NavController.guardedBack(from: NavBackStackEntry) {
    if (from.isActive()) popBackStack()
}

@Composable
fun PerchApp(vm: PerchViewModel = viewModel()) {
    val nav = rememberNavController()
    val projects by vm.projects.collectAsStateWithLifecycle()

    NavHost(navController = nav, startDestination = Routes.LIST) {

        composable(Routes.LIST) { entry ->
            ProjectListScreen(
                projects = projects,
                currentUser = vm.currentUser,
                onOpenProject = { nav.guardedNavigate(entry, Routes.dashboard(it)) },
                onNewProject = { nav.guardedNavigate(entry, Routes.CREATE) }
            )
        }

        composable(Routes.CREATE) { entry ->
            CreateProjectScreen(
                currentUser = vm.currentUser,
                onBack = { nav.guardedBack(entry) },
                onCreate = { name, members ->
                    if (entry.isActive()) {
                        val id = vm.createProject(name, members)
                        nav.navigate(Routes.dashboard(id)) { popUpTo(Routes.LIST) }
                    }
                }
            )
        }

        composable(
            Routes.DASHBOARD,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId").orEmpty()
            val project = projects.find { it.id == projectId } ?: return@composable
            DashboardScreen(
                project = project,
                onBack = { nav.guardedBack(entry) },
                onAddTask = { nav.guardedNavigate(entry, Routes.taskForm(projectId)) },
                onOpenTask = { nav.guardedNavigate(entry, Routes.task(projectId, it)) },
                onToggleDone = { vm.toggleDone(projectId, it) }, // not guarded on purpose
                onRename = { vm.renameProject(projectId, it) },
                onDeleteProject = {
                    if (entry.isActive()){
                        nav.popBackStack()
                        vm.deleteProject(projectId)
                    }
                }
            )
        }

        composable(
            Routes.TASK,
            arguments = listOf(
                navArgument("projectId") { type = NavType.StringType },
                navArgument("taskId") { type = NavType.StringType }
            )
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId").orEmpty()
            val taskId = entry.arguments?.getString("taskId").orEmpty()
            val project = projects.find { it.id == projectId } ?: return@composable
            val task = project.tasks.find { it.id == taskId } ?: return@composable
            TaskDetailScreen(
                project = project,
                task = task,
                currentUser = vm.currentUser,
                onBack = { nav.guardedBack(entry) },
                onEdit = { nav.guardedNavigate(entry, Routes.taskForm(projectId, taskId)) },
                onDelete = {
                    if (entry.isActive()) {
                        vm.deleteTask(projectId, taskId)
                        nav.popBackStack()
                    }
                }
            )
        }

        composable(
            Routes.TASK_FORM,
            arguments = listOf(
                navArgument("projectId") { type = NavType.StringType },
                navArgument("taskId") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId").orEmpty()
            val taskId = entry.arguments?.getString("taskId")
            val project = projects.find { it.id == projectId } ?: return@composable
            val existing = project.tasks.find { it.id == taskId }
            TaskFormScreen(
                project = project,
                existing = existing,
                onBack = { nav.guardedBack(entry) },
                onSave = { name, assigneeId, status, soft, hard ->
                    if (entry.isActive()) {
                        if (existing == null) vm.addTask(projectId, name, assigneeId, status, soft, hard)
                        else vm.updateTask(projectId, existing.id, name, assigneeId, status, soft, hard)
                        nav.popBackStack()
                    }
                }
            )
        }
    }
}