package com.ibm4203e.edutrack.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ibm4203e.edutrack.data.SessionWithSubject
import com.ibm4203e.edutrack.data.Subject
import com.ibm4203e.edutrack.notifications.ReminderReceiver
import java.util.Calendar
import java.util.Locale

private val NotionBackground = Color(0xFFF7F7F5)
private val NotionSurface = Color.White
private val NotionText = Color(0xFF252525)
private val NotionSecondary = Color(0xFF787774)
private val NotionBorder = Color(0xFFE7E7E5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    subjects: List<Subject>,
    sessions: List<SessionWithSubject>,
    streak: Int
) {
    val context = LocalContext.current
    var reminderEnabled by remember { mutableStateOf(true) }
    var userName by remember { mutableStateOf("Student") }
    var showNameDialog by remember { mutableStateOf(false) }
    
    var reminderHour by remember { mutableIntStateOf(17) } // 5 PM
    var reminderMinute by remember { mutableIntStateOf(0) }
    
    val timeDisplay = remember(reminderHour, reminderMinute) {
        val hour = if (reminderHour % 12 == 0) 12 else reminderHour % 12
        val amPm = if (reminderHour < 12) "AM" else "PM"
        String.format(Locale.getDefault(), "%d:%02d %s", hour, reminderMinute, amPm)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scheduleReminder(context, true, reminderHour, reminderMinute)
        } else {
            reminderEnabled = false
        }
    }

    LaunchedEffect(reminderEnabled, reminderHour, reminderMinute) {
        if (reminderEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    scheduleReminder(context, true, reminderHour, reminderMinute)
                } else {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                scheduleReminder(context, true, reminderHour, reminderMinute)
            }
        } else {
            scheduleReminder(context, false, reminderHour, reminderMinute)
        }
    }

    val totalMinutes = sessions.sumOf { it.durationMinutes }
    val totalSessions = sessions.size
    val activeSubjects = subjects.size
    val currentStreak = streak

    val totalTimeDisplay = if (totalMinutes < 60) "${totalMinutes}m" else "${totalMinutes / 60}h ${totalMinutes % 60}m"
    val streakDisplay = if (currentStreak == 1) "1 day" else "$currentStreak days"

    if (showNameDialog) {
        var tempName by remember { mutableStateOf(userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Edit Name") },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    userName = tempName
                    showNameDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NotionBackground
                )
            )
        },
        containerColor = NotionBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Top Profile Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NotionSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE7E7E5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userName.take(1).uppercase(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = NotionText
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = userName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = NotionText
                            )
                            IconButton(onClick = { showNameDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Name",
                                    modifier = Modifier.size(20.dp),
                                    tint = NotionSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 2. Statistics Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Statistics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NotionText
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NotionSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            StatRow(label = "Total Study Time", value = totalTimeDisplay)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = NotionBorder)
                            StatRow(label = "Total Sessions", value = totalSessions.toString())
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = NotionBorder)
                            StatRow(label = "Active Subjects", value = activeSubjects.toString())
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = NotionBorder)
                            StatRow(label = "Current Streak", value = streakDisplay)
                        }
                    }
                }
            }

            // 3. Daily Reminder Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Daily Reminder",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NotionText
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NotionSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Enable daily reminder",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = NotionText
                                )
                                Switch(
                                    checked = reminderEnabled,
                                    onCheckedChange = { reminderEnabled = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = NotionText,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = NotionBorder,
                                        uncheckedBorderColor = NotionBorder
                                    )
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Reminder time",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = NotionText
                                )
                                Surface(
                                    color = Color(0xFFF0F0F0),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.clickable {
                                        val timePicker = android.app.TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->
                                                reminderHour = hourOfDay
                                                reminderMinute = minute
                                            },
                                            reminderHour,
                                            reminderMinute,
                                            false
                                        )
                                        timePicker.show()
                                    }
                                ) {
                                    Text(
                                        text = timeDisplay,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = NotionText
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = "We'll send you a gentle nudge at this time every day to keep your streak alive.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NotionSecondary
                            )
                        }
                    }
                }
            }

            // 4. About Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "About EduTrack",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NotionText
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NotionSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NotionBorder)
                    ) {
                        Text(
                            text = "EduTrack helps students track study sessions, subject goals, weekly progress, and study consistency.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NotionSecondary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = NotionSecondary)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = NotionText)
    }
}

private fun scheduleReminder(context: Context, isEnabled: Boolean, hour: Int, minute: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, ReminderReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context, 0, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (!isEnabled) {
        alarmManager.cancel(pendingIntent)
        return
    }

    val calendar = Calendar.getInstance().apply {
        timeInMillis = System.currentTimeMillis()
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        // If time has passed, schedule for tomorrow
        if (timeInMillis <= System.currentTimeMillis()) {
            add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    } else {
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }
}
