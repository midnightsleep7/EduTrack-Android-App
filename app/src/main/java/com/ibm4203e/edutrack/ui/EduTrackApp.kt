package com.ibm4203e.edutrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.ibm4203e.edutrack.ui.screens.DashboardScreen
import com.ibm4203e.edutrack.ui.screens.StudySessionFormScreen
import com.ibm4203e.edutrack.ui.screens.SubjectFormScreen

private val AppBackground = Color(0xFFF7F7F5)

data class SubjectUiModel(
    val id: Long,
    val name: String,
    val weeklyGoalHours: Float,
    val colorValue: Long
)

data class StudySessionUiModel(
    val id: Long,
    val subjectId: Long,
    val durationMinutes: Int,
    val notes: String
)

private sealed interface EduTrackScreen {

    data object Dashboard : EduTrackScreen

    data class SubjectForm(
        val existingSubject: SubjectUiModel? = null
    ) : EduTrackScreen

    data class SessionForm(
        val existingSession: StudySessionUiModel? = null
    ) : EduTrackScreen
}

@Composable
fun EduTrackApp() {
    val subjects = remember {
        mutableStateListOf(
            SubjectUiModel(
                id = 1L,
                name = "Biology",
                weeklyGoalHours = 20f,
                colorValue = 0xFF9186D7
            ),
            SubjectUiModel(
                id = 2L,
                name = "IBM",
                weeklyGoalHours = 15f,
                colorValue = 0xFF76A89B
            ),
            SubjectUiModel(
                id = 3L,
                name = "English",
                weeklyGoalHours = 10f,
                colorValue = 0xFF559AB7
            )
        )
    }

    val sessions = remember {
        mutableStateListOf(
            StudySessionUiModel(
                id = 101L,
                subjectId = 1L,
                durationMinutes = 60,
                notes = "Reviewed biology notes"
            ),
            StudySessionUiModel(
                id = 102L,
                subjectId = 2L,
                durationMinutes = 90,
                notes = "Worked on Android assignment"
            )
        )
    }

    var currentScreen by remember {
        mutableStateOf<EduTrackScreen>(
            EduTrackScreen.Dashboard
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AppBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            when (val screen = currentScreen) {
                EduTrackScreen.Dashboard -> {
                    DashboardScreen(
                        subjects = subjects,
                        sessions = sessions,
                        onAddSubject = {
                            currentScreen =
                                EduTrackScreen.SubjectForm()
                        },
                        onEditSubject = { subject ->
                            currentScreen =
                                EduTrackScreen.SubjectForm(subject)
                        },
                        onDeleteSubject = { subject ->
                            subjects.remove(subject)
                        },
                        onAddSession = {
                            currentScreen =
                                EduTrackScreen.SessionForm()
                        },
                        onEditSession = { session ->
                            currentScreen =
                                EduTrackScreen.SessionForm(session)
                        },
                        onDeleteSession = { session ->
                            sessions.remove(session)
                        }
                    )
                }

                is EduTrackScreen.SubjectForm -> {
                    SubjectFormScreen(
                        existingSubject = screen.existingSubject,
                        onBack = {
                            currentScreen =
                                EduTrackScreen.Dashboard
                        },
                        onSave = { name, goal, color ->
                            val existing =
                                screen.existingSubject

                            if (existing == null) {
                                subjects.add(
                                    SubjectUiModel(
                                        id = System.currentTimeMillis(),
                                        name = name,
                                        weeklyGoalHours = goal,
                                        colorValue = color
                                    )
                                )
                            } else {
                                val index =
                                    subjects.indexOfFirst {
                                        it.id == existing.id
                                    }

                                if (index != -1) {
                                    subjects[index] =
                                        existing.copy(
                                            name = name,
                                            weeklyGoalHours = goal,
                                            colorValue = color
                                        )
                                }
                            }

                            currentScreen =
                                EduTrackScreen.Dashboard
                        }
                    )
                }

                is EduTrackScreen.SessionForm -> {
                    StudySessionFormScreen(
                        subjects = subjects,
                        existingSession =
                            screen.existingSession,
                        onBack = {
                            currentScreen =
                                EduTrackScreen.Dashboard
                        },
                        onSave = {
                                subjectId,
                                durationMinutes,
                                notes ->

                            val existing =
                                screen.existingSession

                            if (existing == null) {
                                sessions.add(
                                    0,
                                    StudySessionUiModel(
                                        id = System.currentTimeMillis(),
                                        subjectId = subjectId,
                                        durationMinutes =
                                            durationMinutes,
                                        notes = notes
                                    )
                                )
                            } else {
                                val index =
                                    sessions.indexOfFirst {
                                        it.id == existing.id
                                    }

                                if (index != -1) {
                                    sessions[index] =
                                        existing.copy(
                                            subjectId = subjectId,
                                            durationMinutes =
                                                durationMinutes,
                                            notes = notes
                                        )
                                }
                            }

                            currentScreen =
                                EduTrackScreen.Dashboard
                        }
                    )
                }
            }
        }
    }
}