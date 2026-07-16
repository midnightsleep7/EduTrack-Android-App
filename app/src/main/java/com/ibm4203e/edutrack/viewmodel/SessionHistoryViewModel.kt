package com.ibm4203e.edutrack.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ibm4203e.edutrack.data.AppDatabase
import com.ibm4203e.edutrack.data.SessionWithSubject
import com.ibm4203e.edutrack.data.Subject
import com.ibm4203e.edutrack.data.SubjectRepository
import com.ibm4203e.edutrack.data.StudySessionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class SessionHistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionRepository =
        StudySessionRepository(AppDatabase.getInstance(application).studySessionDao())
    private val subjectRepository =
        SubjectRepository(AppDatabase.getInstance(application).subjectDao())

    val subjects: StateFlow<List<Subject>> = subjectRepository.subjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSubjectId = MutableStateFlow<Long?>(null)
    val selectedSubjectId: StateFlow<Long?> = _selectedSubjectId

    val sessions: StateFlow<List<SessionWithSubject>> = _selectedSubjectId
        .flatMapLatest { subjectId -> sessionRepository.getAllWithSubject(subjectId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSubject(subjectId: Long?) {
        _selectedSubjectId.value = subjectId
    }
}
