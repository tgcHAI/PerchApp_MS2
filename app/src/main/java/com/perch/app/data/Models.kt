package com.perch.app.data

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

enum class TaskStatus(val label: String) {
    NOT_STARTED("Not Started"),
    SCHEDULED("Scheduled"),
    IN_PROGRESS("In Progress"),
    DONE("Done")
}

data class Member(
    val id: String,
    val name: String,
    val contact: String,
    val color: Color,
    val isOwner: Boolean = false
) {
    val firstName: String get() = name.substringBefore(" ")
    val initial: String get() = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
}

data class Task(
    val id: String,
    val name: String,
    val assigneeId: String,
    val status: TaskStatus,
    val softDeadline: LocalDate,
    val hardDeadline: LocalDate,
    val statusBeforeDone: TaskStatus = TaskStatus.NOT_STARTED
)

data class Project(
    val id: String,
    val name: String,
    val tag: String,
    val members: List<Member>,
    val tasks: List<Task>
) {
    val doneCount: Int get() = tasks.count { it.status == TaskStatus.DONE }
    val progress: Float get() = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size
    val percent: Int get() = (progress * 100).toInt()
}
