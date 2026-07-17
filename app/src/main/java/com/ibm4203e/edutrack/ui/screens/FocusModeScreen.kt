package com.ibm4203e.edutrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibm4203e.edutrack.data.Subject

private val NotionBackground = Color(0xFFF7F7F5)
private val NotionSurface = Color.White
private val NotionText = Color(0xFF252525)
private val NotionSecondary = Color(0xFF787774)
private val NotionBorder = Color(0xFFE7E7E5)

@Composable
fun FocusModeScreen(
    subject: Subject,
    onClose: () -> Unit,
    onFinish: (Int) -> Unit
) {
    var selectedMode by remember { mutableStateOf(0) } // 0 for Stopwatch, 1 for Pomodoro

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NotionBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = NotionText)
                }
                
                Text(
                    text = "FOCUS MODE",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = NotionSecondary
                )
                
                Spacer(modifier = Modifier.width(48.dp)) // To balance the close button
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Selected Subject Pill
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(subject.colorTag).copy(alpha = 0.15f))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(subject.colorTag))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subject.name,
                        color = NotionText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Mode Selection Tabs
            TabRow(
                selectedTabIndex = selectedMode,
                containerColor = Color.Transparent,
                contentColor = NotionText,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedMode]),
                        color = NotionText
                    )
                },
                divider = { HorizontalDivider(color = NotionBorder) }
            ) {
                Tab(
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 },
                    text = { Text("Stopwatch") }
                )
                Tab(
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 },
                    text = { Text("Pomodoro") }
                )
            }

            Spacer(modifier = Modifier.height(60.dp))

            // Main Content Area
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (selectedMode == 0) {
                    StopwatchUI(onFinish = onFinish)
                } else {
                    PomodoroUI(onFinish = onFinish)
                }
            }
        }
    }
}

@Composable
private fun StopwatchUI(onFinish: (Int) -> Unit) {
    var elapsedTimeSeconds by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var showStopConfirmDialog by remember { mutableStateOf(false) }

    // Timer Logic
    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (true) {
                kotlinx.coroutines.delay(1000L)
                if (isRunning) {
                    elapsedTimeSeconds++
                }
            }
        }
    }

    val minutes = elapsedTimeSeconds / 60
    val seconds = elapsedTimeSeconds % 60
    val timerText = "%02d:%02d".format(minutes, seconds)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = timerText,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Light,
            fontSize = 80.sp,
            color = NotionText
        )

        Spacer(modifier = Modifier.height(60.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Stop/Reset Button
            OutlinedButton(
                onClick = {
                    if (elapsedTimeSeconds > 0) {
                        isRunning = false
                        showStopConfirmDialog = true
                    } else {
                        isRunning = false
                        elapsedTimeSeconds = 0
                    }
                },
                modifier = Modifier
                    .size(64.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.Stop, contentDescription = "Stop", tint = NotionText)
            }

            // Play/Pause Button
            Button(
                onClick = { isRunning = !isRunning },
                modifier = Modifier
                    .height(64.dp)
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NotionText,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause" else "Start"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
            }
            
            // Finish Button
            val isStarted = elapsedTimeSeconds > 0 || isRunning
            if (isStarted) {
                Button(
                    onClick = {
                        isRunning = false
                        val duration = if (elapsedTimeSeconds < 60) 1 else elapsedTimeSeconds / 60
                        onFinish(duration)
                    },
                    modifier = Modifier
                        .height(64.dp)
                        .weight(1.2f),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        contentColor = Color.White
                    )
                ) {
                    Text("Finish", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showStopConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showStopConfirmDialog = false },
            title = { Text("Stop study session?") },
            text = {
                val displayMinutes = if (elapsedTimeSeconds < 60) 1 else elapsedTimeSeconds / 60
                Text("Do you want to save the recorded time (${displayMinutes}m) or discard it?")
            },
            confirmButton = {
                TextButton(onClick = {
                    showStopConfirmDialog = false
                    val duration = if (elapsedTimeSeconds < 60) 1 else elapsedTimeSeconds / 60
                    onFinish(duration)
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showStopConfirmDialog = false
                    elapsedTimeSeconds = 0
                }) {
                    Text("Discard")
                }
            }
        )
    }
}

@Composable
private fun PomodoroUI(onFinish: (Int) -> Unit) {
    var selectedTime by remember { mutableIntStateOf(25) }
    val times = listOf(25, 30, 45, 60)

    var timeLeftSeconds by remember { mutableIntStateOf(selectedTime * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }

    // Sync timeLeft when selectedTime changes and timer isn't running
    LaunchedEffect(selectedTime) {
        if (!isRunning) {
            timeLeftSeconds = selectedTime * 60
        }
    }

    // Timer Logic
    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (timeLeftSeconds > 0) {
                kotlinx.coroutines.delay(1000L)
                if (isRunning) { // Check again in case it was paused during delay
                    timeLeftSeconds--
                }
            }
            if (timeLeftSeconds == 0) {
                isRunning = false
                showCompletionDialog = true
            }
        }
    }

    val minutes = timeLeftSeconds / 60
    val seconds = timeLeftSeconds % 60
    val timerText = "%02d:%02d".format(minutes, seconds)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isRunning) "Focusing..." else "Choose your focus time",
            style = MaterialTheme.typography.titleMedium,
            color = NotionSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = timerText,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.SemiBold,
            color = NotionText
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            times.forEach { time ->
                FilterChip(
                    enabled = !isRunning,
                    selected = selectedTime == time,
                    onClick = { selectedTime = time },
                    label = { Text(time.toString()) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NotionText,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Break: 5 min",
            style = MaterialTheme.typography.bodyLarge,
            color = NotionSecondary
        )

        Spacer(modifier = Modifier.height(60.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val isStarted = timeLeftSeconds < selectedTime * 60
            
            if (isStarted) {
                OutlinedButton(
                    onClick = {
                        isRunning = false
                        timeLeftSeconds = selectedTime * 60
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop", tint = NotionText)
                }
            }

            Button(
                onClick = { isRunning = !isRunning },
                modifier = Modifier
                    .weight(if (isStarted) 2f else 1f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NotionText,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isRunning -> "Pause Focus"
                        isStarted -> "Resume Focus"
                        else -> "Start Focus"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showCompletionDialog) {
        AlertDialog(
            onDismissRequest = { 
                showCompletionDialog = false 
                onFinish(selectedTime)
            },
            title = { Text("Focus session complete") },
            text = { Text("Good job! Your study session has ended.") },
            confirmButton = {
                TextButton(onClick = {
                    showCompletionDialog = false
                    onFinish(selectedTime)
                }) {
                    Text("OK")
                }
            }
        )
    }
}
