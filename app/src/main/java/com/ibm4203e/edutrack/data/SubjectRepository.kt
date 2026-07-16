package com.ibm4203e.edutrack.data

import kotlinx.coroutines.flow.Flow

class SubjectRepository(private val dao: SubjectDao) {
    val subjects: Flow<List<Subject>> = dao.getAll()

    suspend fun insert(subject: Subject) = dao.insert(subject)
    suspend fun update(subject: Subject) = dao.update(subject)
    suspend fun delete(subject: Subject) = dao.delete(subject)
}
