package com.ibm4203e.edutrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibm4203e.edutrack.data.Subject

private val FormBackground = Color(0xFFF7F7F5)
private val FormSurface = Color.White
private val FormText = Color(0xFF252525)
private val FormSecondary = Color(0xFF787774)
private val FormBorder = Color(0xFFE7E7E5)
private val FormDanger = Color(0xFFB42318)

private val SubjectColours = listOf(
    0xFF9186D7,
    0xFF76A89B,
    0xFFE07A67,
    0xFFD0A24C,
    0xFFC06A9B,
    0xFF559AB7
)

@Composable
fun SubjectFormScreen(
    existingSubject: Subject?,
    onBack: () -> Unit,
    onSave: (
        name: String,
        weeklyGoalHours: Float,
        colorValue: Long
    ) -> Unit
) {
    var name by rememberSaveable(existingSubject?.id) {
        mutableStateOf(existingSubject?.name.orEmpty())
    }

    var goalText by rememberSaveable(existingSubject?.id) {
        mutableStateOf(
            existingSubject
                ?.weeklyGoalHours
                ?.let(::formatEditableHours)
                .orEmpty()
        )
    }

    var selectedColour by rememberSaveable(
        existingSubject?.id
    ) {
        mutableStateOf(
            existingSubject?.colorTag?.toLong()?.and(0xFFFFFFFFL)
                ?: SubjectColours.first()
        )
    }

    var nameError by remember {
        mutableStateOf<String?>(null)
    }

    var goalError by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FormBackground)
    ) {
        FormHeader(
            editing = existingSubject != null,
            onBack = onBack
        )

        HorizontalDivider(
            color = FormBorder,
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
                text = if (existingSubject == null) {
                    "Create a new subject"
                } else {
                    "Update your subject"
                },
                color = FormText,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Add a name, choose a colour and set your weekly goal.",
                color = FormSecondary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            Text(
                text = "Subject name",
                color = FormText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("e.g. Biology")
                },
                singleLine = true,
                isError = nameError != null,
                supportingText = {
                    nameError?.let {
                        Text(it)
                    }
                },
                shape = RoundedCornerShape(9.dp),
                colors = formTextFieldColours()
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "Weekly goal",
                color = FormText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            OutlinedTextField(
                value = goalText,
                onValueChange = {
                    goalText = it
                    goalError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("e.g. 10")
                },
                suffix = {
                    Text("hours")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                isError = goalError != null,
                supportingText = {
                    goalError?.let {
                        Text(it)
                    }
                },
                shape = RoundedCornerShape(9.dp),
                colors = formTextFieldColours()
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "Colour",
                color = FormText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {
                SubjectColours.forEach { colour ->
                    ColourSelector(
                        colour = colour,
                        selected =
                            selectedColour == colour,
                        onClick = {
                            selectedColour = colour
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    val goal =
                        goalText.toFloatOrNull()

                    var valid = true

                    if (name.isBlank()) {
                        nameError =
                            "Enter a subject name"
                        valid = false
                    }

                    if (goal == null || goal <= 0f) {
                        goalError =
                            "Enter a goal greater than 0"
                        valid = false
                    }

                    if (valid && goal != null) {
                        onSave(
                            name.trim(),
                            goal,
                            selectedColour
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FormText,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp
                )
            ) {
                Text(
                    text = if (existingSubject == null) {
                        "Create subject"
                    } else {
                        "Save changes"
                    },
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }
    }
}

@Composable
private fun FormHeader(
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
                contentColor = FormSecondary
            )
        ) {
            Text("‹ Back")
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        Text(
            text = if (editing) {
                "Edit subject"
            } else {
                "New subject"
            },
            color = FormText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
        )

        Spacer(
            modifier = Modifier.width(64.dp)
        )
    }
}

@Composable
private fun ColourSelector(
    colour: Long,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) {
                    FormText
                } else {
                    FormBorder
                },
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(colour))
        )
    }
}

@Composable
private fun formTextFieldColours() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = FormText,
        unfocusedTextColor = FormText,
        focusedBorderColor = FormText,
        unfocusedBorderColor = FormBorder,
        focusedLabelColor = FormText,
        unfocusedLabelColor = FormSecondary,
        cursorColor = FormText,
        focusedContainerColor = FormSurface,
        unfocusedContainerColor = FormSurface,
        errorBorderColor = FormDanger,
        errorCursorColor = FormDanger
    )

private fun formatEditableHours(
    hours: Float
): String {
    return if (hours % 1f == 0f) {
        hours.toInt().toString()
    } else {
        hours.toString()
    }
}