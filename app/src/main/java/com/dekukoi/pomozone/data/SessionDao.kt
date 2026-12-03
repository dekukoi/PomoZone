package com.dekukoi.pomozone.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SessionDao {
    @Insert
    abstract suspend fun insert(session: SessionEntity): Long

    @Insert
    protected abstract suspend fun insertDemoSessions(sessions: List<SessionEntity>)

    @Query("SELECT EXISTS(SELECT 1 FROM sessions WHERE id < 0)")
    protected abstract suspend fun hasDemoSessions(): Boolean

    @Transaction
    open suspend fun insertDemoSessionsOnce(sessions: List<SessionEntity>) {
        if (!hasDemoSessions()) {
            insertDemoSessions(sessions)
        }
    }

    @Query("DELETE FROM sessions WHERE id < 0")
    abstract suspend fun deleteDemoSessions()

    @Query("SELECT * FROM sessions ORDER BY startEpochMilli ASC")
    abstract fun getAllSessions(): Flow<List<SessionEntity>>
}
