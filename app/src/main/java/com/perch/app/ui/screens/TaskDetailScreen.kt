@file:OptIn(ExperimentalMaterial3Api::class)

package com.perch.app.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.perch.app.data.Member
import com.perch.app.data.Project
import com.perch.app.data.Task
import com.perch.app.ui.components.Avatar
import com.perch.app.ui.components.Chip
import com.perch.app.ui.components.OutlineButton
import com.perch.app.ui.components.PerchTopBar
import com.perch.app.ui.components.chipColors
import com.perch.app.ui.components.full
import com.perch.app.ui.theme.PerchColors

@Composable
fun TaskDetailScreen(
    project: Project,
    task: Task,
    currentUser: Member,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDelete by remember { mutableStateOf(false) }
    val assignee = project.members.find { it.id == task.assigneeId }
    val (chipBg, chipFg) = task.status.chipColors()

    Column(
        Modifier
            .fillMaxSize()
            .background(PerchColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        PerchTopBar("Task Details", onBack)

        Column(Modifier.weight(1f)) {
            Chip(task.status.label.uppercase(), chipBg, chipFg)
            Spacer(Modifier.height(8.dp))
            Text(task.name, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = PerchColors.Ink)
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = PerchColors.Border)
            Spacer(Modifier.height(8.dp))

            DetailRow("Assigned to") {
                if (assignee != null) {
                    Avatar(assignee, 24.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (assignee.id == currentUser.id) "${assignee.firstName} (you)" else assignee.firstName,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PerchColors.Ink
                    )
                } else {
                    Text("Unassigned", fontSize = 14.sp, color = PerchColors.Muted)
                }
            }
            DetailRow("Soft Deadline") {
                Icon(Icons.Outlined.CalendarToday, null, tint = PerchColors.Orange, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(task.softDeadline.full(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PerchColors.Ink)
            }
            DetailRow("Hard Deadline") {
                Icon(Icons.Outlined.CalendarToday, null, tint = PerchColors.Red, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(task.hardDeadline.full(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PerchColors.Ink)
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = PerchColors.Border)
        }

        OutlineButton("Edit Task", onEdit, PerchColors.Green)
        Spacer(Modifier.height(12.dp))
        OutlineButton("Delete Task", { showDelete = true }, PerchColors.Red, container = PerchColors.RedTint)
        Spacer(Modifier.height(16.dp))
    }

    if (showDelete) {
        DeleteTaskDialog(
            taskName = task.name,
            projectName = project.name,
            onCancel = { showDelete = false },
            onConfirm = { showDelete = false; onDelete() }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PerchColors.Muted)
        Row(verticalAlignment = Alignment.CenterVertically) { value() }
    }
}

@Composable
private fun DeleteTaskDialog(
    taskName: String,
    projectName: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onCancel) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).background(PerchColors.RedTint, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ErrorOutline, null, tint = PerchColors.Red)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Delete Task?", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PerchColors.Ink)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    buildAnnotatedString {
                        append("Are you sure you want to delete ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = PerchColors.Ink)) {
                            append("\"$taskName\"")
                        }
                        append("? This will permanently remove it from the $projectName task board.")
                    },
                    fontSize = 14.sp, color = PerchColors.Muted, lineHeight = 20.sp
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlineButton("Cancel", onCancel, PerchColors.Muted, modifier = Modifier.weight(1f))
                    androidx.compose.material3.Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = PerchColors.Red, contentColor = Color.White
                        )
                    ) {
                        Text("Confirm Delete", fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}
