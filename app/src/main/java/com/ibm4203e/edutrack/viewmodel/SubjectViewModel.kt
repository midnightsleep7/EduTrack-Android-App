package com.ibm4203e.edutrack.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ibm4203e.edutrack.data.AppDatabase
import com.ibm4203e.edutrack.data.Subject
import com.ibm4203e.edutrack.data.SubjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SubjectViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SubjectRepository(AppDatabase.getInstance(application).subjectDao())

    val subjects: StateFlow<List<Subject>> = repository.subjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSubject(name: String, colorTag: Int, weeklyGoalHours: Float) {
        viewModelScope.launch {
            repository.insert(Subject(name = name, colorTag = colorTag, weeklyGoalHours = weeklyGoalHours))
        }
    }

    fun updateSubject(subject: Subject) {
        viewModelScope.launch { repository.update(subject) }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch { repository.delete(subject) }
    }
}
