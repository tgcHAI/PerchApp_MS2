package com.perch.app.data

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

/** Dummy data so every screen has something to show. Nothing is persisted. */
object SampleData {
    val mico = Member("m1", "Mico Angelo Uy", "lr.mauy@mmdc", Color(0xFF3B82F6), isOwner = true)
    val retchele = Member("m2", "Retchele Dumaguing", "lr.rdumaguing@mmdc", Color(0xFFD98B3A))
    val jace = Member("m3", "Jace Dhyn De Villa", "lr.jddevilla@mmdc", Color(0xFFEF4444))
    val jhaersn = Member("m4", "Jhaersn Fen Castañeda", "lr.jfcastaneda@mmdc", Color(0xFF8B5CF6))

    /** The signed-in user (the wireframes show "Retchele (you)"). */
    val currentUser = retchele

    private val team = listOf(mico, retchele, jace, jhaersn)

    // Other students in the fixed sample roster (MS1 Use Case 1: "existing account"
    // means a match in this list, since there is no real user database).
    private val emily = Member("m5", "Emily Reyes", "emily@uni.edu", Color(0xFF10B981))
    private val paolo = Member("m6", "Paolo Santos", "lr.psantos@mmdc", Color(0xFFF59E0B))
    private val bea = Member("m7", "Bea Lim", "lr.blim@mmdc", Color(0xFFEC4899))

    val roster: List<Member> = team + listOf(emily, paolo, bea)

    /** Matches a full email ("emily@uni.edu") or just its username part ("emily"). */
    fun findInRoster(input: String): Member? {
        val q = input.trim().lowercase()
        return roster.firstOrNull {
            val email = it.contact.lowercase()
            q == email || q == email.substringBefore("@")
        }?.copy(isOwner = false)
    }

    fun projects(): List<Project> = listOf(
        Project(
            id = "p1",
            name = "Milestone 1",
            tag = "PROTOTYPING",
            members = team,
            tasks = listOf(
                Task("t1", "User Persona Draft", mico.id, TaskStatus.DONE,
                    LocalDate.of(2026, 8, 30), LocalDate.of(2026, 9, 5)),
                Task("t2", "Wireframing", retchele.id, TaskStatus.IN_PROGRESS,
                    LocalDate.of(2026, 9, 15), LocalDate.of(2026, 10, 9)),
                Task("t3", "Usability Testing", jhaersn.id, TaskStatus.NOT_STARTED,
                    LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 6)),
                Task("t4", "High-Fidelity Interactivity", jace.id, TaskStatus.SCHEDULED,
                    LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 8))
            )
        ),
        Project(
            id = "p2",
            name = "Milestone 2",
            tag = "INTERACTIVITY",
            members = team,
            tasks = listOf(
                Task("t5", "Navigation Flow", mico.id, TaskStatus.DONE,
                    LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 14)),
                Task("t6", "Component Library", retchele.id, TaskStatus.DONE,
                    LocalDate.of(2026, 11, 12), LocalDate.of(2026, 11, 16)),
                Task("t7", "Form Validation", jace.id, TaskStatus.DONE,
                    LocalDate.of(2026, 11, 15), LocalDate.of(2026, 11, 20)),
                Task("t8", "Final Walkthrough", jhaersn.id, TaskStatus.IN_PROGRESS,
                    LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 28))
            )
        )
    )
}
