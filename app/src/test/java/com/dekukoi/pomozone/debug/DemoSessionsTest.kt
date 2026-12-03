package com.dekukoi.pomozone.debug

import com.dekukoi.pomozone.domain.MutableFakeClock
import com.dekukoi.pomozone.domain.StatsProjection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class DemoSessionsTest {
    @Test
    fun `demo history fills the dashboard with repeatable sessions inside the twelve calendar weeks`() {
        val clock = MutableFakeClock(
            currentInstant = Instant.parse("2026-06-15T05:00:00Z"),
            zone = ZoneId.of("Asia/Ho_Chi_Minh"),
        )
        val sessions = generateDemoSessions(clock)
        val stats = StatsProjection.project(sessions, clock)

        assertEquals(sessions, generateDemoSessions(clock))
        assertTrue(sessions.all { session ->
            val day = session.startInstant.atZone(clock.zone).toLocalDate()
            day in LocalDate.parse("2026-03-30")..LocalDate.parse("2026-06-15") &&
                session.startInstant.plusSeconds(session.durationMinutes * 60) <= clock.instant()
        })
        assertTrue(sessions.sortedBy { it.startInstant }.zipWithNext().all { (earlier, later) ->
            earlier.startInstant.plusSeconds(earlier.durationMinutes * 60) <= later.startInstant
        })
        assertTrue(stats.goalFraction > 0f)
        assertTrue(stats.weeklyBars.any { it.minutes > 0L })
        assertTrue(stats.heatmapWeeks.all { week -> week.days.any { it.minutes > 0L } })
        assertEquals(
            setOf(0, 1, 2, 3, 4),
            stats.heatmapWeeks.flatMap { it.days }.filterNot { it.isFuture }.map { it.level }.toSet(),
        )
    }

    @Test
    fun `demo history has no completed session in the first minutes of a new local day`() {
        val clock = MutableFakeClock(
            currentInstant = Instant.parse("2026-06-14T17:05:00Z"),
            zone = ZoneId.of("Asia/Ho_Chi_Minh"),
        )
        val sessions = generateDemoSessions(clock)
        val stats = StatsProjection.project(sessions, clock)

        assertEquals(0, stats.todaySessions)
        assertTrue(stats.thisWeekMinutes > 0L)
        assertTrue(sessions.all { it.startInstant.plusSeconds(it.durationMinutes * 60) <= clock.instant() })
    }
}
