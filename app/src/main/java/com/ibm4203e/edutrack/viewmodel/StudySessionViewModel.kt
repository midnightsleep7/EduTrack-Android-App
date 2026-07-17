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
import java.util.Calendar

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

        val dates = sessions.map {
            val cal = Calendar.getInstance()
            cal.timeInMillis = it.dateMillis
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        if (dates.isEmpty()) return 0

        val now = Calendar.getInstance()
        now.set(Calendar.HOUR_OF_DAY, 0)
        now.set(Calendar.MINUTE, 0)
        now.set(Calendar.SECOND, 0)
        now.set(Calendar.MILLISECOND, 0)
        val today = now.timeInMillis

        now.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = now.timeInMillis

        var currentStreak = 0
        val latestStudyDate = dates.first()
        if (latestStudyDate == today || latestStudyDate == yesterday) {
            currentStreak = 1
            var lastDate = latestStudyDate
            for (i in 1 until dates.size) {
                val prevDate = Calendar.getInstance()
                prevDate.timeInMillis = lastDate
                prevDate.add(Calendar.DAY_OF_YEAR, -1)

                if (dates[i] == prevDate.timeInMillis) {
                    currentStreak++
                    lastDate = dates[i]
                } else {
                    break
                }
            }
        }
        return currentStreak
    }
}
