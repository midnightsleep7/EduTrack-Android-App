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
import com.ibm4203e.edutrack.ui.SubjectUiModel

private val NotionBackground = Color(0xFFF7F7F5)
private val NotionSurface = Color.White
private val NotionText = Color(0xFF252525)
private val NotionSecondary = Color(0xFF787774)
private val NotionBorder = Color(0xFFE7E7E5)
private val NotionSoft = Color(0xFFF1F1EF)
private val NotionDanger = Color(0xFFB42318)

@Composable
fun DashboardScreen(
    subjects: List<SubjectUiModel>,
    onAddSubject: () -> Unit,
    onEditSubject: (SubjectUiModel) -> Unit,
    onDeleteSubject: (SubjectUiModel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NotionBackground)
    ) {
        DashboardHeader(
            subjectCount = subjects.size,
            onAddSubject = onAddSubject
        )

        HorizontalDivider(
            color = NotionBorder,
            thickness = 1.dp
        )

        if (subjects.isEmpty()) {
            EmptyDashboard(
                onAddSubject = onAddSubject
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 18.dp,
                    bottom = 32.dp
                ),
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Your subjects",
                        color = NotionSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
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
                text = when (subjectCount) {
                    0 -> "Plan your study week"
                    1 -> "1 active subject"
                    else -> "$subjectCount active subjects"
                },
                color = NotionSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        TextButton(
            onClick = onAddSubject,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = NotionText
            )
        ) {
            Text(
                text = "+ New",
                fontWeight = FontWeight.Medium
            )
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
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(12.dp),
        color = NotionSurface,
        border = BorderStroke(
            width = 1.dp,
            color = NotionBorder
        ),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 16.dp
                ),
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

                Spacer(
                    modifier = Modifier.height(4.dp)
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
                    },
                    contentPadding = PaddingValues(
                        horizontal = 10.dp,
                        vertical = 4.dp
                    ),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = NotionSecondary
                    )
                ) {
                    Text(
                        text = "•••",
                        fontSize = 17.sp
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    },
                    containerColor = NotionSurface
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Edit",
                                color = NotionText
                            )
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
private fun EmptyDashboard(
    onAddSubject: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(NotionSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aa",
                color = NotionSecondary,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = "Start with a subject",
            color = NotionText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "Create a subject and set a weekly study goal.",
            color = NotionSecondary,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        TextButton(
            onClick = onAddSubject,
            colors = ButtonDefaults.textButtonColors(
                contentColor = NotionText
            )
        ) {
            Text(
                text = "+ Create subject",
                fontWeight = FontWeight.Medium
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