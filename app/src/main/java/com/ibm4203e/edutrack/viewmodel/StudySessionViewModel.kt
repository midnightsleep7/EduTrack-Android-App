package com.ibm4203e.edutrack.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ibm4203e.edutrack.data.AppDatabase
import com.ibm4203e.edutrack.data.SessionWithSubject
import com.ibm4203e.edutrack.data.StudySession
import com.ibm4203e.edutrack.data.StudySessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StudySessionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudySessionRepository(AppDatabase.getInstance(application).studySessionDao())

    val recentSessions: StateFlow<List<SessionWithSubject>> = repository.getAllWithSubject(null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentStreak: StateFlow<Int> = recentSessions.map { sessions ->
        calculateCurrentStreakValue(sessions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun addSession(subjectId: Long, durationMinutes: Int, notes: String, dateMillis: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.insert(
                StudySession(
                    subjectId = subjectId,
                    durationMinutes = durationMinutes,
                    notes = notes,
                    dateMillis = dateMillis
                )
            )
        }
    }

    fun updateSession(session: StudySession) {
        viewModelScope.launch {
            repository.update(session)
        }
    }

    fun deleteSession(session: StudySession) {
        viewModelScope.launch {
            repository.delete(session)
        }
    }

    private fun calculateCurrentStreakValue(sessions: List<SessionWithSubject>): Int {
        if (sessions.isEmpty()) return 0

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        // Get all unique study dates in YYYY-MM-DD format, sorted newest first
        val studyDates = sessions.map { 
            dateFormat.format(Date(it.dateMillis)) 
        }.distinct().sortedDescending()

        if (studyDates.isEmpty()) return 0

        val cal = Calendar.getInstance()
        val todayStr = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = dateFormat.format(cal.time)

        var currentStreak = 0
        val latestStudyDate = studyDates.first()
        
        // A streak is valid if the last study session was today OR yesterday
        if (latestStudyDate == todayStr || latestStudyDate == yesterdayStr) {
            currentStreak = 0
            val dateSet = studyDates.toSet()
            val counter = Calendar.getInstance()
            
            // Start checking from the most recent study date found
            if (latestStudyDate == todayStr) {
                counter.time = dateFormat.parse(todayStr) ?: Date()
            } else {
                counter.time = dateFormat.parse(yesterdayStr) ?: Date()
            }

            while (dateSet.contains(dateFormat.format(counter.time))) {
                currentStreak++
                counter.add(Calendar.DAY_OF_YEAR, -1)
            }
        }

        return currentStreak
    }
}
