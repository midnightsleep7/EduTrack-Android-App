package com.ibm4203e.edutrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibm4203e.edutrack.ui.StudySessionUiModel
import com.ibm4203e.edutrack.ui.SubjectUiModel

private val SessionBackground = Color(0xFFF7F7F5)
private val SessionSurface = Color.White
private val SessionText = Color(0xFF252525)
private val SessionSecondary = Color(0xFF787774)
private val SessionBorder = Color(0xFFE7E7E5)
private val SessionDanger = Color(0xFFB42318)

@Composable
fun StudySessionFormScreen(
    subjects: List<SubjectUiModel>,
    existingSession: StudySessionUiModel?,
    onBack: () -> Unit,
    onSave: (
        subjectId: Long,
        durationMinutes: Int,
        notes: String
    ) -> Unit
) {
    var selectedSubjectId by rememberSaveable(existingSession?.id) {
        mutableStateOf(
            existingSession?.subjectId ?: subjects.firstOrNull()?.id
        )
    }

    var durationText by rememberSaveable(existingSession?.id) {
        mutableStateOf(
            existingSession
                ?.durationMinutes
                ?.toString()
                .orEmpty()
        )
    }

    var notes by rememberSaveable(existingSession?.id) {
        mutableStateOf(existingSession?.notes.orEmpty())
    }

    var subjectMenuExpanded by remember {
        mutableStateOf(false)
    }

    var subjectError by remember {
        mutableStateOf<String?>(null)
    }

    var durationError by remember {
        mutableStateOf<String?>(null)
    }

    val selectedSubject = subjects.find {
        it.id == selectedSubjectId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SessionBackground)
    ) {
        SessionFormHeader(
            editing = existingSession != null,
            onBack = onBack
        )

        HorizontalDivider(
            color = SessionBorder,
            thickness = 1.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 20.dp,
                    vertical = 24.dp
                )
        ) {
            Text(
                text = if (existingSession == null) {
                    "Log study session"
                } else {
                    "Edit study session"
                },
                color = SessionText,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Record what you studied and how long you worked.",
                color = SessionSecondary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            Text(
                text = "Subject",
                color = SessionText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Box {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            SessionSurface,
                            RoundedCornerShape(9.dp)
                        )
                        .clickable {
                            subjectMenuExpanded = true
                            subjectError = null
                        }
                        .padding(
                            horizontal = 16.dp,
                            vertical = 17.dp
                        )
                ) {
                    Text(
                        text = selectedSubject?.name
                            ?: "Select a subject",
                        color = if (selectedSubject == null) {
                            SessionSecondary
                        } else {
                            SessionText
                        }
                    )
                }

                DropdownMenu(
                    expanded = subjectMenuExpanded,
                    onDismissRequest = {
                        subjectMenuExpanded = false
                    },
                    containerColor = SessionSurface
                ) {
                    subjects.forEach { subject ->
                        DropdownMenuItem(
                            text = {
                                Text(subject.name)
                            },
                            onClick = {
                                selectedSubjectId = subject.id
                                subjectMenuExpanded = false
                                subjectError = null
                            }
                        )
                    }
                }
            }

            subjectError?.let { error ->
                Text(
                    text = error,
                    color = SessionDanger,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(
                        start = 16.dp,
                        top = 4.dp
                    )
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "Duration",
                color = SessionText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            OutlinedTextField(
                value = durationText,
                onValueChange = {
                    durationText = it.filter(Char::isDigit)
                    durationError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("e.g. 60")
                },
                suffix = {
                    Text("minutes")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                isError = durationError != null,
                supportingText = {
                    durationError?.let {
                        Text(it)
                    }
                },
                shape = RoundedCornerShape(9.dp),
                colors = sessionTextFieldColors()
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "Notes",
                color = SessionText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = {
                    notes = it
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                placeholder = {
                    Text(
                        "What did you study? Add an optional note."
                    )
                },
                shape = RoundedCornerShape(9.dp),
                colors = sessionTextFieldColors()
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    val duration = durationText.toIntOrNull()

                    var isValid = true

                    if (selectedSubjectId == null) {
                        subjectError = "Select a subject"
                        isValid = false
                    }

                    if (duration == null || duration <= 0) {
                        durationError =
                            "Enter a duration greater than 0"
                        isValid = false
                    }

                    if (
                        isValid &&
                        selectedSubjectId != null &&
                        duration != null
                    ) {
                        onSave(
                            selectedSubjectId!!,
                            duration,
                            notes.trim()
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SessionText,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp
                )
            ) {
                Text(
                    text = if (existingSession == null) {
                        "Save session"
                    } else {
                        "Save changes"
                    },
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SessionFormHeader(
    editing: Boolean,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onBack,
            colors = ButtonDefaults.textButtonColors(
                contentColor = SessionSecondary
            )
        ) {
            Text("‹ Back")
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        Text(
            text = if (editing) {
                "Edit session"
            } else {
                "New session"
            },
            color = SessionText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
        )

        Spacer(
            modifier = Modifier.width(64.dp)
        )
    }
}

@Composable
private fun sessionTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = SessionText,
        unfocusedTextColor = SessionText,
        focusedBorderColor = SessionText,
        unfocusedBorderColor = SessionBorder,
        focusedLabelColor = SessionText,
        unfocusedLabelColor = SessionSecondary,
        cursorColor = SessionText,
        focusedContainerColor = SessionSurface,
        unfocusedContainerColor = SessionSurface,
        errorBorderColor = SessionDanger,
        errorCursorColor = SessionDanger
    )