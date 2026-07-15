package com.ibm4203e.edutrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibm4203e.edutrack.ui.StudySessionUiModel
import com.ibm4203e.edutrack.ui.SubjectUiModel

private val NotionBackground = Color(0xFFF7F7F5)
private val NotionSurface = Color.White
private val NotionText = Color(0xFF252525)
private val NotionSecondary = Color(0xFF787774)
private val NotionBorder = Color(0xFFE7E7E5)
private val NotionDanger = Color(0xFFB42318)

@Composable
fun DashboardScreen(
    subjects: List<SubjectUiModel>,
    sessions: List<StudySessionUiModel>,
    onAddSubject: () -> Unit,
    onEditSubject: (SubjectUiModel) -> Unit,
    onDeleteSubject: (SubjectUiModel) -> Unit,
    onAddSession: () -> Unit,
    onEditSession: (StudySessionUiModel) -> Unit,
    onDeleteSession: (StudySessionUiModel) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NotionBackground),
        contentPadding = PaddingValues(
            bottom = 32.dp
        )
    ) {
        item {
            DashboardHeader(
                subjectCount = subjects.size,
                onAddSubject = onAddSubject
            )

            HorizontalDivider(
                color = NotionBorder
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 18.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Study sessions",
                        color = NotionText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${sessions.size} recorded",
                        color = NotionSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = onAddSession,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NotionText,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Text("+ Log session")
                }
            }
        }

        if (sessions.isEmpty()) {
            item {
                Text(
                    text = "No study sessions recorded yet.",
                    color = NotionSecondary,
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    )
                )
            }
        } else {
            items(
                items = sessions,
                key = { it.id }
            ) { session ->
                val subject = subjects.find {
                    it.id == session.subjectId
                }

                SessionCard(
                    session = session,
                    subject = subject,
                    onEdit = {
                        onEditSession(session)
                    },
                    onDelete = {
                        onDeleteSession(session)
                    }
                )
            }
        }

        item {
            Text(
                text = "Your subjects",
                color = NotionSecondary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 30.dp,
                    bottom = 10.dp
                )
            )
        }

        items(
            items = subjects,
            key = { it.id }
        ) { subject ->
            SubjectCard(
                subject = subject,
                onEdit = {
                    onEditSubject(subject)
                },
                onDelete = {
                    onDeleteSubject(subject)
                }
            )
        }
    }
}

@Composable
private fun DashboardHeader(
    subjectCount: Int,
    onAddSubject: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
                vertical = 18.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "EduTrack",
                color = NotionText,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = "$subjectCount active subjects",
                color = NotionSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        TextButton(
            onClick = onAddSubject,
            colors = ButtonDefaults.textButtonColors(
                contentColor = NotionText
            )
        ) {
            Text(
                text = "+ New subject",
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SessionCard(
    session: StudySessionUiModel,
    subject: SubjectUiModel?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 18.dp,
                vertical = 5.dp
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onEdit),
        color = NotionSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            NotionBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        subject?.let {
                            Color(it.colorValue).copy(
                                alpha = 0.15f
                            )
                        } ?: Color(0xFFEDEDEB)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${session.durationMinutes}",
                    color = NotionText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(
                modifier = Modifier.width(14.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = subject?.name
                        ?: "Unknown subject",
                    color = NotionText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "${session.durationMinutes} minutes",
                    color = NotionSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (session.notes.isNotBlank()) {
                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        text = session.notes,
                        color = NotionSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1
                    )
                }
            }

            Box {
                TextButton(
                    onClick = {
                        menuExpanded = true
                    }
                ) {
                    Text(
                        text = "•••",
                        color = NotionSecondary
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Edit")
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Delete",
                                color = NotionDanger
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectUiModel,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 18.dp,
                vertical = 5.dp
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(12.dp),
        color = NotionSurface,
        border = BorderStroke(
            1.dp,
            NotionBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Color(subject.colorValue)
                            .copy(alpha = 0.15f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            Color(subject.colorValue)
                        )
                )
            }

            Spacer(
                modifier = Modifier.width(14.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = subject.name,
                    color = NotionText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "${formatHours(subject.weeklyGoalHours)} hours per week",
                    color = NotionSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Box {
                TextButton(
                    onClick = {
                        menuExpanded = true
                    }
                ) {
                    Text(
                        text = "•••",
                        color = NotionSecondary
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Edit")
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Delete",
                                color = NotionDanger
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

private fun formatHours(hours: Float): String {
    return if (hours % 1f == 0f) {
        hours.toInt().toString()
    } else {
        hours.toString()
    }
}