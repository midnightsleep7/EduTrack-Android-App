package com.ibm4203e.edutrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.padding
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
import com.ibm4203e.edutrack.ui.screens.SubjectFormScreen

private val AppBackground = Color(0xFFF7F7F5)

data class SubjectUiModel(
    val id: Long,
    val name: String,
    val weeklyGoalHours: Float,
    val colorValue: Long
)

private sealed interface EduTrackScreen {
    data object Dashboard : EduTrackScreen

    data class AddSubject(
        val existingSubject: SubjectUiModel? = null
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
                        onAddSubject = {
                            currentScreen =
                                EduTrackScreen.AddSubject()
                        },
                        onEditSubject = { subject ->
                            currentScreen =
                                EduTrackScreen.AddSubject(subject)
                        },
                        onDeleteSubject = { subject ->
                            subjects.remove(subject)
                        }
                    )
                }

                is EduTrackScreen.AddSubject -> {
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
            }
        }
    }
}