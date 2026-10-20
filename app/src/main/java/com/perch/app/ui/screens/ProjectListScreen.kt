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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perch.app.data.Member
import com.perch.app.data.Project
import com.perch.app.ui.components.Avatar
import com.perch.app.ui.components.AvatarStack
import com.perch.app.ui.components.PerchProgressBar
import com.perch.app.ui.components.PrimaryButton
import com.perch.app.ui.theme.PerchColors

@Composable
fun ProjectListScreen(
    projects: List<Project>,
    currentUser: Member,
    onOpenProject: (String) -> Unit,
    onNewProject: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(PerchColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Placeholder logo tile; swap for the real Perch bird icon asset.
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(PerchColors.Green),
                contentAlignment = Alignment.Center
            ) {
                Text("P", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text("Perch", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PerchColors.Ink)
            Spacer(Modifier.weight(1f))
            Avatar(currentUser, 36.dp)
        }

        Spacer(Modifier.height(24.dp))
        Text("MY WORKSPACE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PerchColors.Muted, letterSpacing = 0.6.sp)
        Text("Active Projects", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = PerchColors.Ink)
        Spacer(Modifier.height(16.dp))

        if (projects.isEmpty()) {
            Text(
                "No projects yet. Create your first project to get started.",
                color = PerchColors.Muted,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(projects, key = { it.id }) { project ->
                    ProjectCard(project) { onOpenProject(project.id) }
                }
            }
        }

        PrimaryButton(
            text = "New Project",
            onClick = onNewProject,
            icon = Icons.Filled.Add,
            modifier = Modifier.padding(vertical = 16.dp)
        )
    }
}

@Composable
private fun ProjectCard(project: Project, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PerchColors.Surface),
        border = BorderStroke(1.dp, PerchColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${project.tag} · ${project.members.size} ${if (project.members.size == 1) "MEMBER" else "MEMBERS"}",
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PerchColors.Orange, letterSpacing = 0.5.sp)
                    Text(project.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PerchColors.Ink)
                }
                AvatarStack(project.members)
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${project.doneCount} of ${project.tasks.size} Tasks Done",
                    fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PerchColors.Muted
                )
                Text("${project.percent}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PerchColors.Green)
            }
            Spacer(Modifier.height(8.dp))
            PerchProgressBar(project.progress)
        }
    }
}
