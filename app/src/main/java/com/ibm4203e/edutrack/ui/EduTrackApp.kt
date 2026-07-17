package com.ibm4203e.edutrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ibm4203e.edutrack.data.SessionWithSubject
import com.ibm4203e.edutrack.data.Subject
import com.ibm4203e.edutrack.ui.screens.DashboardScreen
import com.ibm4203e.edutrack.ui.screens.FocusModeScreen
import com.ibm4203e.edutrack.ui.screens.ProfileScreen
import com.ibm4203e.edutrack.ui.screens.SessionDetailScreen
import com.ibm4203e.edutrack.ui.screens.SessionHistoryScreen
import com.ibm4203e.edutrack.ui.screens.StreakScreen
import com.ibm4203e.edutrack.ui.screens.StudySessionFormScreen
import com.ibm4203e.edutrack.ui.screens.SubjectFormScreen
import com.ibm4203e.edutrack.viewmodel.StudySessionViewModel
import com.ibm4203e.edutrack.viewmodel.SubjectViewModel

private val AppBackground = Color(0xFFF7F7F5)

private sealed interface EduTrackScreen {

    data object Dashboard : EduTrackScreen

    data object Streak : EduTrackScreen

    data object History : EduTrackScreen

    data object Profile : EduTrackScreen

    data class SubjectForm(
        val existingSubject: Subject? = null
    ) : EduTrackScreen

    data class SessionForm(
        val existingSession: SessionWithSubject? = null
    ) : EduTrackScreen

    data class SessionDetail(
        val sessionId: Long
    ) : EduTrackScreen

    data class FocusMode(
        val subject: Subject
    ) : EduTrackScreen
}

@Composable
fun EduTrackApp() {
    val subjectViewModel: SubjectViewModel = viewModel()
    val sessionViewModel: StudySessionViewModel = viewModel()

    val subjects by subjectViewModel.subjects.collectAsState()
    val sessions by sessionViewModel.recentSessions.collectAsState()
    val streak by sessionViewModel.currentStreak.collectAsState()

    var currentScreen by remember {
        mutableStateOf<EduTrackScreen>(
            EduTrackScreen.Dashboard
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackground,
        bottomBar = {
            if (currentScreen is EduTrackScreen.Dashboard ||
                currentScreen is EduTrackScreen.Streak ||
                currentScreen is EduTrackScreen.History ||
                currentScreen is EduTrackScreen.Profile
            ) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = Color(0xFF252525)
                ) {
                    NavigationBarItem(
                        selected = currentScreen is EduTrackScreen.Dashboard,
                        onClick = { currentScreen = EduTrackScreen.Dashboard },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentScreen is EduTrackScreen.Streak,
                        onClick = { currentScreen = EduTrackScreen.Streak },
                        icon = { Icon(Icons.Default.Whatshot, contentDescription = "Streak") },
                        label = { Text("Streak") }
                    )
                    NavigationBarItem(
                        selected = currentScreen is EduTrackScreen.History,
                        onClick = { currentScreen = EduTrackScreen.History },
                        icon = { Icon(Icons.Default.History, contentDescription = "History") },
                        label = { Text("History") }
                    )
                    NavigationBarItem(
                        selected = currentScreen is EduTrackScreen.Profile,
                        onClick = { currentScreen = EduTrackScreen.Profile },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AppBackground)
        ) {
            when (val screen = currentScreen) {
                EduTrackScreen.Dashboard -> {
                    DashboardScreen(
                        subjects = subjects,
                        sessions = sessions,
                        streak = streak,
                        onAddSubject = {
                            currentScreen =
                                EduTrackScreen.SubjectForm()
                        },
                        onEditSubject = { subject ->
                            currentScreen =
                                EduTrackScreen.SubjectForm(subject)
                        },
                        onDeleteSubject = { subject ->
                            subjectViewModel.deleteSubject(subject)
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
                            sessionViewModel.deleteSession(
                                com.ibm4203e.edutrack.data.StudySession(
                                    id = session.id,
                                    subjectId = session.subjectId,
                                    durationMinutes = session.durationMinutes,
                                    dateMillis = session.dateMillis,
                                    notes = session.notes
                                )
                            )
                        },
                        onStartSession = { subject ->
                            currentScreen = EduTrackScreen.FocusMode(subject)
                        },
                        onViewHistory = {
                            currentScreen = EduTrackScreen.History
                        }
                    )
                }

                EduTrackScreen.Streak -> {
                    StreakScreen(
                        subjects = subjects,
                        sessions = sessions,
                        streak = streak
                    )
                }

                EduTrackScreen.History -> {
                    SessionHistoryScreen(
                        onSessionClick = { sessionId ->
                            currentScreen = EduTrackScreen.SessionDetail(sessionId)
                        }
                    )
                }

                EduTrackScreen.Profile -> {
                    ProfileScreen(
                        subjects = subjects,
                        sessions = sessions,
                        streak = streak
                    )
                }

                is EduTrackScreen.SessionDetail -> {
                    SessionDetailScreen(
                        sessionId = screen.sessionId,
                        onBack = {
                            currentScreen = EduTrackScreen.History
                        },
                        onEdit = { sessionId ->
                            val session = sessions.find { it.id == sessionId }
                            if (session != null) {
                                currentScreen = EduTrackScreen.SessionForm(session)
                            }
                        }
                    )
                }

                is EduTrackScreen.FocusMode -> {
                    FocusModeScreen(
                        subject = screen.subject,
                        onClose = {
                            currentScreen = EduTrackScreen.Dashboard
                        },
                        onFinish = { durationMinutes ->
                            // Record the session
                            sessionViewModel.addSession(
                                subjectId = screen.subject.id,
                                durationMinutes = durationMinutes,
                                notes = "Focus mode session"
                            )
                            // Navigate back to Dashboard
                            currentScreen = EduTrackScreen.Dashboard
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
                                subjectViewModel.addSubject(
                                    name = name,
                                    colorTag = color.toInt(),
                                    weeklyGoalHours = goal
                                )
                            } else {
                                subjectViewModel.updateSubject(
                                    existing.copy(
                                        name = name,
                                        weeklyGoalHours = goal,
                                        colorTag = color.toInt()
                                    )
                                )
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
                                sessionViewModel.addSession(
                                    subjectId = subjectId,
                                    durationMinutes = durationMinutes,
                                    notes = notes
                                )
                            } else {
                                sessionViewModel.updateSession(
                                    com.ibm4203e.edutrack.data.StudySession(
                                        id = existing.id,
                                        subjectId = subjectId,
                                        durationMinutes = durationMinutes,
                                        dateMillis = existing.dateMillis,
                                        notes = notes
                                    )
                                )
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