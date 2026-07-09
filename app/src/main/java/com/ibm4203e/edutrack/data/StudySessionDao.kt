package com.ibm4203e.edutrack.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query(
        """
        SELECT ss.id AS id, ss.subjectId AS subjectId, ss.durationMinutes AS durationMinutes,
               ss.dateMillis AS dateMillis, ss.notes AS notes,
               s.name AS subjectName, s.colorTag AS subjectColorTag
        FROM study_sessions ss
        INNER JOIN subjects s ON s.id = ss.subjectId
        WHERE (:subjectId IS NULL OR ss.subjectId = :subjectId)
        ORDER BY ss.dateMillis DESC
        """
    )
    fun getAllWithSubject(subjectId: Long?): Flow<List<SessionWithSubject>>

    @Query(
        """
        SELECT ss.id AS id, ss.subjectId AS subjectId, ss.durationMinutes AS durationMinutes,
               ss.dateMillis AS dateMillis, ss.notes AS notes,
               s.name AS subjectName, s.colorTag AS subjectColorTag
        FROM study_sessions ss
        INNER JOIN subjects s ON s.id = ss.subjectId
        WHERE ss.id = :sessionId
        """
    )
    fun getByIdWithSubject(sessionId: Long): Flow<SessionWithSubject?>

    @Insert
    suspend fun insert(session: StudySession): Long

    @Update
    suspend fun update(session: StudySession)

    @Delete
    suspend fun delete(session: StudySession)
}
