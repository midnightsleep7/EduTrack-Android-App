package com.ibm4203e.edutrack.data

import kotlinx.coroutines.flow.Flow

class StudySessionRepository(private val dao: StudySessionDao) {
    fun getAllWithSubject(subjectId: Long?): Flow<List<SessionWithSubject>> =
        dao.getAllWithSubject(subjectId)

    fun getByIdWithSubject(sessionId: Long): Flow<SessionWithSubject?> =
        dao.getByIdWithSubject(sessionId)

    suspend fun insert(session: StudySession) = dao.insert(session)
    suspend fun update(session: StudySession) = dao.update(session)
    suspend fun delete(session: StudySession) = dao.delete(session)
}
