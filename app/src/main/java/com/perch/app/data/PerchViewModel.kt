package com.perch.app.data

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.util.UUID

/**
 * Single in-memory source of truth shared by all screens.
 * Everything resets when the process dies, which is fine for the prototype.
 */
class PerchViewModel : ViewModel() {

    val currentUser: Member = SampleData.currentUser

    private val _projects = MutableStateFlow(SampleData.projects())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private fun newId() = UUID.randomUUID().toString()

    private fun updateProject(projectId: String, transform: (Project) -> Project) {
        _projects.update { list -> list.map { if (it.id == projectId) transform(it) else it } }
    }

    fun createProject(name: String, members: List<Member>): String {
        val project = Project(
            id = newId(),
            name = name.trim(),
            tag = "ACTIVE",
            members = members,
            tasks = emptyList()
        )
        _projects.update { it + project }
        return project.id
    }

    fun addTask(
        projectId: String, name: String, assigneeId: String,
        status: TaskStatus, soft: LocalDate, hard: LocalDate) {
        val task = Task(newId(), name.trim(), assigneeId, status, soft, hard)
        updateProject(projectId) { it.copy(tasks = it.tasks + task) }
    }

    fun updateTask(
        projectId: String, taskId: String, name: String, assigneeId: String,
        status: TaskStatus, soft: LocalDate, hard: LocalDate) {
        updateProject(projectId) { project ->
            project.copy(tasks = project.tasks.map {
                if (it.id == taskId) {
                    it.copy(name = name.trim(), assigneeId = assigneeId,
                        softDeadline = soft, hardDeadline = hard).withStatus(status)
                } else it
            })
        }
    }

    fun deleteTask(projectId: String, taskId: String) {
        updateProject(projectId) { project ->
            project.copy(tasks = project.tasks.filterNot { it.id == taskId })
        }
    }

    fun toggleDone(projectId: String, taskId: String) {
        updateProject(projectId) { project ->
            project.copy(tasks = project.tasks.map {
                if (it.id == taskId) {
                    it.withStatus(if (it.status == TaskStatus.DONE) it.statusBeforeDone else TaskStatus.DONE)
                } else it
            })
        }
    }

    fun renameProject(projectId: String, newName: String) {
        updateProject(projectId) { it.copy(name = newName.trim()) }
    }

    fun deleteProject(projectId: String) {
        _projects.update { list -> list.filterNot { it.id == projectId } }
    }

    private fun Task.withStatus(new: TaskStatus): Task = when {
        new == status -> this
        new == TaskStatus.DONE -> copy(status = new, statusBeforeDone = status)
        else -> copy(status = new)
    }
}
