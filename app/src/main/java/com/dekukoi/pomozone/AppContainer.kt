package com.dekukoi.pomozone

import android.content.Context
import android.content.pm.ApplicationInfo
import com.dekukoi.pomozone.data.AppDatabase
import com.dekukoi.pomozone.data.InMemorySessionStore
import com.dekukoi.pomozone.data.RoomSessionStore
import com.dekukoi.pomozone.debug.generateDemoSessions
import com.dekukoi.pomozone.domain.SessionStore
import com.dekukoi.pomozone.domain.TimerEngine
import com.dekukoi.pomozone.notify.CompletionNotifier
import java.time.Clock

class AppContainer(
    val clock: Clock = Clock.systemDefaultZone(),
    val sessionStore: SessionStore = InMemorySessionStore(),
    val timerEngine: TimerEngine = TimerEngine(clock = clock, sessionStore = sessionStore),
    val completionNotifier: CompletionNotifier? = null,
    val loadDemoData: (suspend () -> Unit)? = null,
    val unloadDemoData: (suspend () -> Unit)? = null,
) {
    companion object {
        fun create(context: Context, clock: Clock = Clock.systemDefaultZone()): AppContainer {
            val database = AppDatabase.build(context)
            val sessionStore = RoomSessionStore(database.sessionDao())
            val timerEngine = TimerEngine(clock = clock, sessionStore = sessionStore)
            val completionNotifier = CompletionNotifier(context)
            val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            val loadDemoData: (suspend () -> Unit)? =
                if (isDebuggable) {
                    { sessionStore.saveDemoSessions(generateDemoSessions(clock)) }
                } else {
                    null
                }
            return AppContainer(
                clock = clock,
                sessionStore = sessionStore,
                timerEngine = timerEngine,
                completionNotifier = completionNotifier,
                loadDemoData = loadDemoData,
                unloadDemoData = if (isDebuggable) sessionStore::deleteDemoSessions else null,
            )
        }
    }
}
