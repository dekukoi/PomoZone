package com.dekukoi.pomozone.debug

import com.dekukoi.pomozone.domain.PomodoroConfig
import com.dekukoi.pomozone.domain.SessionRecord
import com.dekukoi.pomozone.domain.StatsProjection
import java.time.Clock
import java.time.Duration
import java.time.temporal.ChronoUnit
import kotlin.random.Random

fun generateDemoSessions(clock: Clock): List<SessionRecord> {
    val now = clock.instant()
    val zone = clock.zone
    val today = now.atZone(zone).toLocalDate()
    val firstDay = StatsProjection.heatmapStart(today)
    val recentSessionCounts = listOf(3, 2, 4, 0, 1, 5, 2)
    val random = Random(0)
    val focusDuration = PomodoroConfig.FOCUS_DURATION

    return buildList {
        val daysInWindow = ChronoUnit.DAYS.between(firstDay, today)
        for (daysAgo in 0..daysInWindow) {
            val day = today.minusDays(daysAgo)
            val dayStart = day.atStartOfDay(zone).toInstant()
            if (dayStart.atZone(zone).toLocalDate() != day) continue

            val desiredCount = recentSessionCounts.getOrNull(daysAgo.toInt()) ?: random.nextInt(6)
            val latestEnd = minOf(
                now,
                day.atTime(15, 0).atZone(zone).toInstant(),
                day.plusDays(1).atStartOfDay(zone).toInstant(),
            )
            val firstStart = maxOf(dayStart, latestEnd.minus(Duration.ofHours(6)))
            val available = Duration.between(firstStart, latestEnd)
            val count = minOf(desiredCount.toLong(), available.toMinutes() / focusDuration.toMinutes()).toInt()
            if (count == 0) continue

            val latestStart = latestEnd.minus(focusDuration)
            val spacingMillis = (available - focusDuration).toMillis() / (count - 1).coerceAtLeast(1)
            repeat(count) { sessionIndex ->
                add(
                    SessionRecord(
                        startInstant = latestStart.minusMillis(spacingMillis * sessionIndex),
                        durationMinutes = focusDuration.toMinutes(),
                    ),
                )
            }
        }
    }
}
