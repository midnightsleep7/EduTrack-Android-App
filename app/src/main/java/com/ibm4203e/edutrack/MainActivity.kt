package com.ibm4203e.edutrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ibm4203e.edutrack.ui.EduTrackApp
import com.ibm4203e.edutrack.ui.theme.EduTrackTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            EduTrackTheme {
                EduTrackApp()
            }
        }
    }
}