@file:OptIn(ExperimentalMaterial3Api::class)

package com.perch.app.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perch.app.data.Member
import com.perch.app.data.SampleData
import com.perch.app.ui.components.Avatar
import com.perch.app.ui.components.FieldLabel
import com.perch.app.ui.components.PerchTextField
import com.perch.app.ui.components.PerchTopBar
import com.perch.app.ui.components.PrimaryButton
import com.perch.app.ui.theme.PerchColors
import androidx.compose.runtime.saveable.rememberSaveable

private val usernameRegex = Regex("^[A-Za-z0-9._-]{3,}$")

private fun isWellFormed(input: String): Boolean =
    if ('@' in input) Patterns.EMAIL_ADDRESS.matcher(input).matches() else usernameRegex.matches(input)

@Composable
fun CreateProjectScreen(
    currentUser: Member,
    onBack: () -> Unit,
    onCreate: (name: String, members: List<Member>) -> Unit
) {

    var projectName by rememberSaveable { mutableStateOf("") }
    var memberInput by rememberSaveable { mutableStateOf("") }
    var inputError by rememberSaveable { mutableStateOf<String?>(null) }
    // Only the contact strings are saved. Members are rebuilt from the roster.
    var addedContacts by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val members = listOf(currentUser.copy(isOwner = true)) +
            addedContacts.mapNotNull { SampleData.findInRoster(it) }

    fun addMember() {
        val query = memberInput.trim()
        if (!isWellFormed(query)) {
            inputError = "Please enter a valid email or student username"
            return
        }
        val match = SampleData.findInRoster(query)
        when {
            match == null -> inputError = "No account found for \"$query\". Check the spelling or clear the field."
            members.any { it.id == match.id } -> inputError = "${match.firstName} is already in this project."
            else -> {
                addedContacts = addedContacts + match.contact
                memberInput = ""
                inputError = null
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(PerchColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
    ) {
        PerchTopBar("Create Project", onBack, centered = false)

        LazyColumn(Modifier.weight(1f)) {
            item {
                FieldLabel("Project Name")
                Spacer(Modifier.height(8.dp))
                PerchTextField(projectName, { projectName = it }, "e.g. Terminal Assessment")
                Spacer(Modifier.height(24.dp))

                FieldLabel("Add Team Members")
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PerchTextField(
                        value = memberInput,
                        onValueChange = { memberInput = it; inputError = null },
                        placeholder = "Email or student username",
                        isError = inputError != null,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(PerchColors.GreenTint),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = ::addMember) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = "Add member", tint = PerchColors.Green)
                        }
                    }
                }
                inputError?.let {
                    Text(it, color = PerchColors.Red, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                }
                Spacer(Modifier.height(24.dp))
                FieldLabel("Added Members (${members.size})")
                Spacer(Modifier.height(12.dp))
            }
            items(members, key = { it.id }) { member ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(member, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(member.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PerchColors.Ink)
                        Text(
                            if (member.isOwner) "Project Owner" else member.contact,
                            fontSize = 13.sp, color = PerchColors.Muted
                        )
                    }
                    if (!member.isOwner) {
                        IconButton(onClick = { addedContacts = addedContacts.filterNot { it == member.contact } }) {
                            Icon(Icons.Filled.Cancel, contentDescription = "Remove ${member.name}", tint = PerchColors.Red)
                        }
                    }
                }
            }
        }

        PrimaryButton(
            text = "Create Project",
            onClick = { onCreate(projectName, members) },
            enabled = projectName.isNotBlank(),
            modifier = Modifier.padding(vertical = 16.dp)
        )
    }
}
