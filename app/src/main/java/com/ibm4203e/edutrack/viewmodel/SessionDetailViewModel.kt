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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionDetailViewModel(
    private val sessionId: Long,
    application: Application
) : AndroidViewModel(application) {
    private val repository =
        StudySessionRepository(AppDatabase.getInstance(application).studySessionDao())

    val session: StateFlow<SessionWithSubject?> = repository.getByIdWithSubject(sessionId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun delete(onDeleted: () -> Unit) {
        val current = session.value ?: return
        viewModelScope.launch {
            repository.delete(
                StudySession(
                    id = current.id,
                    subjectId = current.subjectId,
                    durationMinutes = current.durationMinutes,
                    dateMillis = current.dateMillis,
                    notes = current.notes
                )
            )
            onDeleted()
        }
    }
}
