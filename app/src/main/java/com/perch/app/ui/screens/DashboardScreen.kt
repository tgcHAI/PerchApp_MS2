@file:OptIn(ExperimentalMaterial3Api::class)

package com.perch.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perch.app.data.Member
import com.perch.app.data.Project
import com.perch.app.data.Task
import com.perch.app.data.TaskStatus
import com.perch.app.ui.components.Avatar
import com.perch.app.ui.components.Chip
import com.perch.app.ui.components.PerchProgressBar
import com.perch.app.ui.components.PerchTextField
import com.perch.app.ui.components.PerchTopBar
import com.perch.app.ui.components.PrimaryButton
import com.perch.app.ui.components.short
import com.perch.app.ui.theme.PerchColors

@Composable
fun DashboardScreen(
    project: Project,
    onBack: () -> Unit,
    onAddTask: () -> Unit,
    onOpenTask: (String) -> Unit,
    onToggleDone: (String) -> Unit,
    onRename: (String) -> Unit,
    onDeleteProject: () -> Unit
) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var showRename by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(PerchColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        PerchTopBar(project.name, onBack, actions = {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Project options", tint = PerchColors.Ink)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Rename project") },
                        onClick = { menuOpen = false; showRename = true }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete project", color = PerchColors.Red) },
                        onClick = { menuOpen = false; showDelete = true }
                    )
                }
            }
        })

        val sortedTasks = project.tasks.sortedWith(compareBy<Task>({ it.softDeadline }, { it.hardDeadline }))
        Surface(shape = RoundedCornerShape(16.dp), color = PerchColors.GreenTint, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Accountability Progress", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PerchColors.Green)
                    Spacer(Modifier.weight(1f))
                    Text("${project.percent}% Complete", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = PerchColors.Green)
                }
                Spacer(Modifier.height(12.dp))
                PerchProgressBar(project.progress, trackColor = Color.White)
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("TASKS LIST", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PerchColors.Muted, letterSpacing = 0.6.sp)
            Spacer(Modifier.weight(1f))
            val n = project.tasks.size
            Chip(if (n == 1) "1 Task" else "$n Tasks", PerchColors.Slate, PerchColors.Ink)
        }
        Spacer(Modifier.height(12.dp))

        if (project.tasks.isEmpty()) {
            Text(
                "No tasks yet. Add your first task to get started.",
                fontSize = 13.sp, color = PerchColors.Muted,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sortedTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        assignee = project.members.find { it.id == task.assigneeId },
                        onClick = { onOpenTask(task.id) },
                        onToggle = { onToggleDone(task.id) }
                    )
                }
            }
        }

        PrimaryButton(
            text = "Add Task",
            onClick = onAddTask,
            icon = Icons.Filled.Add,
            modifier = Modifier.padding(vertical = 16.dp)
        )
    }

    if (showRename) {
        var text by rememberSaveable { mutableStateOf(project.name) }
        AlertDialog(
            onDismissRequest = { showRename = false },
            containerColor = Color.White,
            title = { Text("Rename project") },
            text = { PerchTextField(text, { text = it }, "Project name") },
            confirmButton = {
                TextButton(
                    enabled = text.isNotBlank(),
                    onClick = { onRename(text); showRename = false }
                ) {
                    Text("Save", color = PerchColors.Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRename = false }) {
                    Text("Cancel", color = PerchColors.Muted)
                }
            }
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            containerColor = Color.White,
            title = { Text("Delete project?") },
            text = {
                Text("Are you sure you want to delete \"${project.name}\"? This permanently removes the project and all of its tasks.")
            },
            confirmButton = {
                TextButton(onClick = { showDelete = false; onDeleteProject() }) {
                    Text("Confirm Delete", color = PerchColors.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) {
                    Text("Cancel", color = PerchColors.Muted)
                }
            }
        )
    }
}

@Composable
private fun TaskCard(task: Task, assignee: Member?, onClick: () -> Unit, onToggle: () -> Unit) {
    val done = task.status == TaskStatus.DONE
    val active = task.status == TaskStatus.IN_PROGRESS

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PerchColors.Surface),
        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) PerchColors.Orange else PerchColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 12.dp).alpha(if (done) 0.55f else 1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = done,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = PerchColors.Green, uncheckedColor = PerchColors.Ink)
            )
            Column(Modifier.weight(1f)) {
                Text(task.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PerchColors.Ink)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (assignee != null) {
                        Avatar(assignee, 18.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        "${assignee?.firstName ?: "Unassigned"} • ${task.status.label}",
                        fontSize = 12.sp, color = PerchColors.Muted
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (done) {
                    Chip("COMPLETED", PerchColors.Slate, PerchColors.Muted)
                } else {
                    Chip(
                        "SOFT: ${task.softDeadline.short()}",
                        if (active) PerchColors.OrangeTint else PerchColors.Slate,
                        if (active) PerchColors.Orange else PerchColors.Muted
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "HARD: ${task.hardDeadline.short()}",
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        color = if (active) PerchColors.Red else PerchColors.Muted
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
        }
    }
}