package com.dekukoi.pomozone.data

import com.dekukoi.pomozone.domain.SessionRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class DemoSessionRemovalTest {
    @Test
    fun `unloading existing demo history preserves matching real rows and lets demo history reload once`() = runTest {
        val start = Instant.parse("2026-06-15T05:00:00Z")
        val real = SessionEntity(id = 7L, startEpochMilli = start.toEpochMilli(), durationMinutes = 25L)
        val oldDemo = listOf(real.copy(id = -1L), real.copy(id = -2L, durationMinutes = 50L))
        val dao = InMemorySessionDao(listOf(real) + oldDemo)
        val store = RoomSessionStore(dao)
        val realRecord = SessionRecord(start, 25L)
        val demo = listOf(realRecord, SessionRecord(start.plusSeconds(1800), 25L))

        store.deleteDemoSessions()
        assertEquals(listOf(real), dao.getAllSessions().first())
        assertEquals(listOf(realRecord), store.sessions().first())

        store.deleteDemoSessions()
        assertEquals(listOf(real), dao.getAllSessions().first())

        store.saveDemoSessions(demo)
        assertEquals(listOf(realRecord) + demo, store.sessions().first())
        store.saveDemoSessions(demo)
        assertEquals(listOf(realRecord) + demo, store.sessions().first())

        store.deleteDemoSessions()
        assertEquals(listOf(real), dao.getAllSessions().first())
    }

    private class InMemorySessionDao(initialRows: List<SessionEntity>) : SessionDao() {
        private val rows = MutableStateFlow(initialRows)

        override suspend fun insert(session: SessionEntity): Long {
            error("The test starts with an already saved real session")
        }

        override suspend fun insertDemoSessions(sessions: List<SessionEntity>) {
            rows.value = (rows.value + sessions).sortedBy { it.startEpochMilli }
        }

        override suspend fun hasDemoSessions(): Boolean = rows.value.any { it.id < 0L }

        override suspend fun deleteDemoSessions() {
            rows.value = rows.value.filter { it.id >= 0L }
        }

        override fun getAllSessions() = rows
    }
}
