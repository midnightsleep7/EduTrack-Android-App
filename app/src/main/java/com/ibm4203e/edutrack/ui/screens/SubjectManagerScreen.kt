package com.ibm4203e.edutrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ibm4203e.edutrack.data.Subject
import com.ibm4203e.edutrack.viewmodel.SubjectViewModel
import kotlinx.coroutines.launch

// Provisional palette from the shared mockup — swap once the subject-tag
// colors are confirmed with Member 1.
private val TagPalette = listOf(
    0xFF6C63B5.toInt(), // math
    0xFF2F8E77.toInt(), // science
    0xFFD9634F.toInt(), // language
    0xFFB08339.toInt(), // history
    0xFF9C4A78.toInt(), // art
    0xFF2F86A8.toInt()  // physics
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectManagerScreen(viewModel: SubjectViewModel = viewModel()) {
    val subjects by viewModel.subjects.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by rememberSaveable { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<Subject?>(null) }
    var pendingDelete by remember { mutableStateOf<Subject?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Subjects") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingSubject = null
                showDialog = true
            }) { Text("+") }
        }
    ) { padding ->
        if (subjects.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No subjects yet. Tap + to add one.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(subjects, key = { it.id }) { subject ->
                    SubjectRow(
                        subject = subject,
                        onEdit = {
                            editingSubject = subject
                            showDialog = true
                        },
                        onDelete = { pendingDelete = subject }
                    )
                }
            }
        }
    }

    if (showDialog) {
        SubjectFormDialog(
            existing = editingSubject,
            onDismiss = { showDialog = false },
            onSave = { name, colorTag, goal ->
                val current = editingSubject
                if (current == null) {
                    viewModel.addSubject(name, colorTag, goal)
                } else {
                    viewModel.updateSubject(current.copy(name = name, colorTag = colorTag, weeklyGoalHours = goal))
                }
                showDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar(if (current == null) "Subject added" else "Subject updated")
                }
            }
        )
    }

    pendingDelete?.let { subject ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete ${subject.name}?") },
            text = { Text("This won't delete existing study sessions for this subject.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSubject(subject)
                    pendingDelete = null
                    scope.launch { snackbarHostState.showSnackbar("Subject deleted") }
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SubjectRow(subject: Subject, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onEdit() }) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier
                    .size(34.dp)
                    .background(Color(subject.colorTag), RoundedCornerShape(10.dp))
            )
            Column(Modifier.weight(1f)) {
                Text(subject.name)
                Text("Goal: ${subject.weeklyGoalHours} hrs/week")
            }
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}

@Composable
private fun SubjectFormDialog(
    existing: Subject?,
    onDismiss: () -> Unit,
    onSave: (name: String, colorTag: Int, weeklyGoalHours: Float) -> Unit
) {
    var name by rememberSaveable(existing) { mutableStateOf(existing?.name ?: "") }
    var goalText by rememberSaveable(existing) { mutableStateOf(existing?.weeklyGoalHours?.toString() ?: "") }
    var selectedColor by rememberSaveable(existing) { mutableStateOf(existing?.colorTag ?: TagPalette.first()) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var goalError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Subject" else "Edit Subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = null },
                    label = { Text("Subject name") },
                    isError = nameError != null,
                    supportingText = { nameError?.let { Text(it) } }
                )
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it; goalError = null },
                    label = { Text("Weekly goal (hours)") },
                    isError = goalError != null,
                    supportingText = { goalError?.let { Text(it) } }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPalette.forEach { color ->
                        Box(
                            Modifier
                                .size(28.dp)
                                .clickable { selectedColor = color }
                                .background(
                                    Color(color),
                                    CircleShape
                                )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val goal = goalText.toFloatOrNull()
                var valid = true
                if (name.isBlank()) {
                    nameError = "Subject name is required"
                    valid = false
                }
                if (goal == null || goal <= 0f) {
                    goalError = "Enter a weekly goal greater than 0"
                    valid = false
                }
                if (valid) onSave(name.trim(), selectedColor, goal!!)
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
