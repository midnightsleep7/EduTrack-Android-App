package com.ibm4203e.edutrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ibm4203e.edutrack.ui.screens.SessionDetailScreen
import com.ibm4203e.edutrack.ui.screens.SessionHistoryScreen
import com.ibm4203e.edutrack.ui.screens.SubjectManagerScreen
import com.ibm4203e.edutrack.ui.theme.EduTrackTheme

// Temporary stand-in for Member 1's NavHost/NavController, so Member 2's
// screens (Subjects, History, Detail) can be tested on-device today.
// Delete this and wire the real screens into the real NavHost once it exists.
private sealed class DevScreen {
    object Subjects : DevScreen()
    object History : DevScreen()
    data class Detail(val sessionId: Long) : DevScreen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduTrackTheme {
                DevScreenSwitcher()
            }
        }
    }
}

@Composable
private fun DevScreenSwitcher() {
    var screen by remember { mutableStateOf<DevScreen>(DevScreen.Subjects) }

    Column(Modifier.fillMaxSize()) {
        Row {
            TextButton(onClick = { screen = DevScreen.Subjects }) { Text("Subjects") }
            TextButton(onClick = { screen = DevScreen.History }) { Text("History") }
        }
        Box(Modifier.weight(1f)) {
            when (val current = screen) {
                is DevScreen.Subjects -> SubjectManagerScreen()
                is DevScreen.History -> SessionHistoryScreen(
                    onSessionClick = { id -> screen = DevScreen.Detail(id) }
                )
                is DevScreen.Detail -> SessionDetailScreen(
                    sessionId = current.sessionId,
                    onBack = { screen = DevScreen.History },
                    onEdit = { }
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EduTrackTheme {
        Greeting("Android")
    }
}