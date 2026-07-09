package com.ibm4203e.edutrack.data

data class SessionWithSubject(
    val id: Long,
    val subjectId: Long,
    val durationMinutes: Int,
    val dateMillis: Long,
    val notes: String,
    val subjectName: String,
    val subjectColorTag: Int
)
