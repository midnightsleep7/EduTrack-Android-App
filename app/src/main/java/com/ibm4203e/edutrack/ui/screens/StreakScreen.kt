package com.ibm4203e.edutrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.ibm4203e.edutrack.data.SessionWithSubject
import com.ibm4203e.edutrack.data.Subject
import java.util.Calendar
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NotionBackground = Color(0xFFF7F7F5)
private val NotionSurface = Color.White
private val NotionText = Color(0xFF252525)
private val NotionSecondary = Color(0xFF787774)
private val NotionBorder = Color(0xFFE7E7E5)
private val StreakGreenDark = Color(0xFF4CAF50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakScreen(
    subjects: List<Subject>,
    sessions: List<SessionWithSubject>,
    streak: Int
) {
    val totalMinutes = sessions.sumOf { it.durationMinutes }
    
    // Streak Calculation
    val currentStreak = streak
    
    // Champions Calculation (Weekly)
    val now = System.currentTimeMillis()
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    if (calendar.timeInMillis > now) {
        calendar.add(Calendar.DAY_OF_YEAR, -7)
    }
    val weekStart = calendar.timeInMillis
    
    var totalChampions = 0
    subjects.forEach { subject ->
        val subjectMinutes = sessions
            .filter { it.subjectId == subject.id && it.dateMillis >= weekStart }
            .sumOf { it.durationMinutes }
        val subjectHours = subjectMinutes / 60f
        if (subjectHours >= subject.weeklyGoalHours && subject.weeklyGoalHours > 0) {
            totalChampions += subject.weeklyGoalHours.toInt()
        }
    }

    val bestDisplay = if (totalChampions > 0) "$totalChampions Champions" else "—"
    val thisWeekMinutes = sessions.filter { it.dateMillis >= weekStart }.sumOf { it.durationMinutes }
    val lastWeekMinutes = sessions.filter { it.dateMillis >= weekStart - 7 * 24 * 60 * 60 * 1000 && it.dateMillis < weekStart }.sumOf { it.durationMinutes }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Consistency",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Your 12-week study footprint.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NotionSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NotionBackground
                )
            )
        },
        containerColor = NotionBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Total",
                    value = "${totalMinutes}m",
                    icon = Icons.Default.AccessTime,
                    iconColor = Color(0xFF559AB7)
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Streak",
                    value = "$currentStreak",
                    icon = Icons.Default.Whatshot,
                    iconColor = Color(0xFFFF9800)
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Best",
                    value = bestDisplay,
                    icon = Icons.Default.EmojiEvents,
                    iconColor = Color(0xFF4CAF50)
                )
            }

            // Activity Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    color = NotionSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Month Labels
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp), // Space for weekday labels
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Apr", style = MaterialTheme.typography.bodySmall, color = NotionSecondary)
                            Text("May", style = MaterialTheme.typography.bodySmall, color = NotionSecondary)
                            Text("Jun", style = MaterialTheme.typography.bodySmall, color = NotionSecondary)
                            Text("Jul", style = MaterialTheme.typography.bodySmall, color = NotionSecondary)
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Weekday Labels
                            Column(
                                modifier = Modifier.width(24.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Spacer(Modifier.height(4.dp)) // Alignment with grid
                                Text("M", style = MaterialTheme.typography.labelSmall, color = NotionSecondary, fontSize = 9.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("W", style = MaterialTheme.typography.labelSmall, color = NotionSecondary, fontSize = 9.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("F", style = MaterialTheme.typography.labelSmall, color = NotionSecondary, fontSize = 9.sp)
                            }

                            // Activity Grid
                            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                                val squareSize = (maxWidth - (12 * 4).dp) / 13
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    repeat(7) { rowIndex ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            repeat(12) { colIndex ->
                                                val isCurrentDay = rowIndex == 3 && colIndex == 11
                                                Box(
                                                    modifier = Modifier
                                                        .size(squareSize)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(
                                                            when {
                                                                isCurrentDay -> StreakGreenDark
                                                                rowIndex % 2 == 0 && colIndex % 3 == 0 -> StreakGreenDark.copy(alpha = 0.2f)
                                                                else -> Color(0xFFEDEDEB)
                                                            }
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Legend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Less", style = MaterialTheme.typography.bodySmall, color = NotionSecondary)
                            Spacer(Modifier.width(6.dp))
                            LegendBox(Color(0xFFEDEDEB))
                            LegendBox(StreakGreenDark.copy(alpha = 0.2f))
                            LegendBox(StreakGreenDark.copy(alpha = 0.4f))
                            LegendBox(StreakGreenDark.copy(alpha = 0.7f))
                            LegendBox(StreakGreenDark)
                            Spacer(Modifier.width(6.dp))
                            Text("Goal", style = MaterialTheme.typography.bodySmall, color = NotionSecondary)
                        }
                    }
                }
            }

            // This Week vs Last Week Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "This Week vs Last Week",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                WeekProgressItem(label = "This Week", minutes = thisWeekMinutes)
                WeekProgressItem(label = "Last Week", minutes = lastWeekMinutes)
            }
        }
    }
}

@Composable
private fun LegendBox(color: Color) {
    Box(
        Modifier
            .padding(horizontal = 1.dp)
            .size(10.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
    )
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
        border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = iconColor
            )
            Column {
                Text(title, style = MaterialTheme.typography.labelMedium, color = NotionSecondary)
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WeekProgressItem(label: String, minutes: Int, goal: Int = 0) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("${minutes}m", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
        LinearProgressIndicator(
            progress = { if (goal > 0) (minutes / 60f / goal).coerceIn(0f, 1f) else if (minutes > 0) 0.1f else 0f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = NotionText,
            trackColor = NotionBorder
        )
    }
}
