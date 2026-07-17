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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibm4203e.edutrack.data.SessionWithSubject
import com.ibm4203e.edutrack.data.Subject

private val NotionBackground = Color(0xFFF7F7F5)
private val NotionSurface = Color.White
private val NotionText = Color(0xFF252525)
private val NotionSecondary = Color(0xFF787774)
private val NotionBorder = Color(0xFFE7E7E5)
private val NotionDanger = Color(0xFFB42318)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    subjects: List<Subject>,
    sessions: List<SessionWithSubject>,
    streak: Int,
    onAddSubject: () -> Unit,
    onEditSubject: (Subject) -> Unit,
    onDeleteSubject: (Subject) -> Unit,
    onAddSession: () -> Unit,
    onEditSession: (SessionWithSubject) -> Unit,
    onDeleteSession: (SessionWithSubject) -> Unit,
    onStartSession: (Subject) -> Unit,
    onViewHistory: () -> Unit = {}
) {
    var showSubjectPicker by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    if (showSubjectPicker) {
        ModalBottomSheet(
            onDismissRequest = { showSubjectPicker = false },
            sheetState = sheetState,
            containerColor = NotionBackground
        ) {
            SubjectPickerContent(
                subjects = subjects,
                onSubjectSelected = { subject ->
                    showSubjectPicker = false
                    onStartSession(subject)
                }
            )
        }
    }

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
                subjectCount = subjects.size
            )

            HorizontalDivider(
                color = NotionBorder
            )
        }

        // Summary Cards
        item {
            val now = System.currentTimeMillis()
            val calendar = java.util.Calendar.getInstance()
            
            // Today start
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)
            val todayStart = calendar.timeInMillis
            
            // Week start (Monday)
            calendar.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
            if (calendar.timeInMillis > now) {
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -7)
            }
            val weekStart = calendar.timeInMillis

            val totalTodayMinutes = sessions
                .filter { it.dateMillis >= todayStart }
                .sumOf { it.durationMinutes }
                
            val totalWeeklyGoal = subjects.sumOf { it.weeklyGoalHours.toInt() }
            
            val currentWeeklyHours = sessions
                .filter { it.dateMillis >= weekStart }
                .sumOf { it.durationMinutes } / 60

            val streakDisplay = if (streak == 1) "1 day" else "$streak days"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Today",
                    value = formatMinutesToHours(totalTodayMinutes),
                    icon = Icons.Default.AccessTime,
                    iconColor = Color(0xFF559AB7)
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Weekly",
                    value = "${currentWeeklyHours}/${totalWeeklyGoal}h",
                    icon = Icons.Default.EmojiEvents,
                    iconColor = Color(0xFFFFC107)
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Streak",
                    value = streakDisplay,
                    icon = Icons.Default.Whatshot,
                    iconColor = Color(0xFFFF9800)
                )
            }
        }

        // Recent Study Sessions Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 12.dp,
                        top = 18.dp,
                        bottom = 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Study Sessions",
                    color = NotionText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = onViewHistory,
                    colors = ButtonDefaults.textButtonColors(contentColor = NotionSecondary)
                ) {
                    Text("View all")
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = onAddSession,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NotionText,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text("+ Log", fontSize = 13.sp)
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
            // Take only the 3 most recent sessions for the dashboard
            items(
                items = sessions.take(3),
                key = { "session_${it.id}" }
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

        // Start Study Session Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Button(
                    onClick = { showSubjectPicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NotionText,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start a Study Session",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Subject Progress Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 12.dp,
                        top = 30.dp,
                        bottom = 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Subject Progress",
                    color = NotionText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = onAddSubject,
                    colors = ButtonDefaults.textButtonColors(contentColor = NotionSecondary)
                ) {
                    Text("Manage")
                }
            }
        }

        items(
            items = subjects,
            key = { "subject_${it.id}" }
        ) { subject ->
            // Calculate progress for each subject (this week only)
            val calendar = java.util.Calendar.getInstance()
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)
            calendar.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
            if (calendar.timeInMillis > System.currentTimeMillis()) {
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -7)
            }
            val weekStart = calendar.timeInMillis

            val subjectSessions = sessions.filter { 
                it.subjectId == subject.id && it.dateMillis >= weekStart 
            }
            val totalMinutes = subjectSessions.sumOf { it.durationMinutes }
            val totalHours = totalMinutes / 60f

            SubjectCard(
                subject = subject,
                currentHours = totalHours,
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
    subjectCount: Int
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
    }
}

@Composable
private fun SessionCard(
    session: SessionWithSubject,
    subject: Subject?,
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
                            Color(it.colorTag).copy(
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = session.subjectName,
                        color = NotionText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = formatRelativeDate(session.dateMillis),
                        color = NotionSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                Text(
                    text = "${session.durationMinutes} minutes",
                    color = NotionSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (session.notes.isNotBlank()) {
                    Text(
                        text = session.notes,
                        color = NotionSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                TextButton(
                    onClick = {
                        menuExpanded = true
                    },
                    modifier = Modifier.padding(start = 8.dp)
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
    subject: Subject,
    currentHours: Float,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color(subject.colorTag))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        color = NotionText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${formatHours(currentHours)}h / ${formatHours(subject.weeklyGoalHours)}h this week",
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
                            text = { Text("Edit") },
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

            Spacer(modifier = Modifier.height(12.dp))

            val progress = if (subject.weeklyGoalHours > 0) {
                (currentHours / subject.weeklyGoalHours).coerceIn(0f, 1f)
            } else {
                0f
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(subject.colorTag),
                trackColor = NotionBorder
            )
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

private fun formatMinutesToHours(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

private fun formatRelativeDate(millis: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - millis
    return when {
        diff < 24 * 60 * 60 * 1000 -> "Today"
        diff < 48 * 60 * 60 * 1000 -> "Yesterday"
        else -> java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(java.util.Date(millis))
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color
) {
    Surface(
        modifier = modifier,
        color = NotionSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, NotionBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = iconColor
            )
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall, color = NotionSecondary)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SubjectPickerContent(
    subjects: List<Subject>,
    onSubjectSelected: (Subject) -> Unit
) {
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "What are you studying?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = NotionText
        )
        Text(
            text = "Pick a subject, then start focus mode.",
            style = MaterialTheme.typography.bodyMedium,
            color = NotionSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            subjects.forEach { subject ->
                Surface(
                    onClick = { selectedSubject = subject },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedSubject == subject) Color(subject.colorTag).copy(alpha = 0.1f) else NotionSurface,
                    border = BorderStroke(
                        width = if (selectedSubject == subject) 2.dp else 1.dp,
                        color = if (selectedSubject == subject) Color(subject.colorTag) else NotionBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(subject.colorTag))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = NotionText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { selectedSubject?.let { onSubjectSelected(it) } },
            enabled = selectedSubject != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NotionText,
                contentColor = Color.White,
                disabledContainerColor = NotionBorder,
                disabledContentColor = NotionSecondary
            )
        ) {
            Text("Start session", fontWeight = FontWeight.Bold)
        }
    }
}
