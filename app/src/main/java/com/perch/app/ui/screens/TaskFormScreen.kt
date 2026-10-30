@file:OptIn(ExperimentalMaterial3Api::class)

package com.perch.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perch.app.data.Project
import com.perch.app.data.Task
import com.perch.app.ui.components.Avatar
import com.perch.app.ui.components.FieldLabel
import com.perch.app.ui.components.PerchTextField
import com.perch.app.ui.components.PerchTopBar
import com.perch.app.ui.components.PrimaryButton
import com.perch.app.ui.components.full
import com.perch.app.ui.components.perchFieldColors
import com.perch.app.ui.theme.PerchColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import androidx.compose.runtime.saveable.rememberSaveable
import com.perch.app.data.TaskStatus


@Composable
fun TaskFormScreen(
    project: Project,
    existing: Task?,
    onBack: () -> Unit,
    onSave: (name: String, assigneeId: String, status: TaskStatus, soft: LocalDate, hard: LocalDate) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var assigneeId by rememberSaveable { mutableStateOf(existing?.assigneeId) }
    var soft by rememberSaveable { mutableStateOf(existing?.softDeadline ?: LocalDate.now().plusDays(7)) }
    var hard by rememberSaveable { mutableStateOf(existing?.hardDeadline ?: LocalDate.now().plusDays(14)) }
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var pickingSoft by rememberSaveable { mutableStateOf(false) }
    var pickingHard by rememberSaveable { mutableStateOf(false) }

    val assignee = project.members.find { it.id == assigneeId }
    val datesOk = !soft.isAfter(hard)
    val canSave = name.isNotBlank() && assignee != null && datesOk

    var status by rememberSaveable { mutableStateOf(existing?.status ?: TaskStatus.NOT_STARTED) }
    var statusMenuOpen by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(PerchColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
    ) {
        PerchTopBar(if (existing == null) "New Task" else "Edit Task", onBack, centered = false)

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            FieldLabel("Task Name")
            Spacer(Modifier.height(8.dp))
            PerchTextField(name, { name = it }, "e.g. Usability Testing")

            Spacer(Modifier.height(20.dp))
            FieldLabel("Assignee")
            Spacer(Modifier.height(8.dp))
            ExposedDropdownMenuBox(expanded = menuOpen, onExpandedChange = { menuOpen = it }) {
                OutlinedTextField(
                    value = assignee?.firstName ?: "",
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Select assignee", color = PerchColors.Muted) },
                    leadingIcon = if (assignee != null) {
                        { Avatar(assignee, 26.dp) }
                    } else null,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOpen) },
                    shape = RoundedCornerShape(12.dp),
                    colors = perchFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    project.members.forEach { member ->
                        DropdownMenuItem(
                            text = { Text(member.firstName) },
                            leadingIcon = { Avatar(member, 26.dp) },
                            onClick = { assigneeId = member.id; menuOpen = false }
                        )
                    }
                }
            }

            //savestate
            Spacer(Modifier.height(20.dp))
            FieldLabel("Status")
            Spacer(Modifier.height(8.dp))
            ExposedDropdownMenuBox(expanded = statusMenuOpen, onExpandedChange = { statusMenuOpen = it }) {
                OutlinedTextField(
                    value = status.label,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusMenuOpen) },
                    shape = RoundedCornerShape(12.dp),
                    colors = perchFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = statusMenuOpen, onDismissRequest = { statusMenuOpen = false }) {
                    TaskStatus.values().forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = { status = option; statusMenuOpen = false }
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            FieldLabel("Soft Deadline (Internal)")

            Spacer(Modifier.height(8.dp))
            DateField(soft) { pickingSoft = true }

            Spacer(Modifier.height(20.dp))
            FieldLabel("Hard Deadline (Final Submission)")
            Spacer(Modifier.height(8.dp))
            DateField(hard) { pickingHard = true }

            if (!datesOk) {
                Text(
                    "The soft deadline must be on or before the hard deadline.",
                    color = PerchColors.Red, fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        PrimaryButton(
            text = "Save Task",
            onClick = { onSave(name, assignee!!.id, status, soft, hard) },
            enabled = canSave,
            modifier = Modifier.padding(vertical = 16.dp)
        )
    }

    if (pickingSoft) {
        PerchDatePicker(soft, onPick = { soft = it }, onDismiss = { pickingSoft = false })
    }
    if (pickingHard) {
        PerchDatePicker(hard, onPick = { hard = it }, onDismiss = { pickingHard = false })
    }
}

@Composable
private fun DateField(date: LocalDate, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = PerchColors.RedTint,
        border = BorderStroke(1.dp, PerchColors.Border),
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(date.full(), modifier = Modifier.weight(1f), fontSize = 16.sp, color = PerchColors.Ink)
            Icon(Icons.Outlined.CalendarToday, contentDescription = "Pick date", tint = PerchColors.Muted)
        }
    }
}

@Composable
private fun PerchDatePicker(initial: LocalDate, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let {
                    onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                }
                onDismiss()
            }) { Text("OK", color = PerchColors.Green, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = PerchColors.Muted) }
        }
    ) {
        DatePicker(state = state)
    }
}
