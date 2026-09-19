package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.temporal.Dragon9ClockEngine
import com.example.temporal.Dragon9Time
import com.example.data.SecurityLogs
import com.example.data.SuperPuffDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Super Puff Guardian", appName)
    }

    @Test
    fun `test dragon 9 clock calculation and 36 nodes`() {
        val d9Time = Dragon9ClockEngine.calculateDragon9Time(Instant.now())
        assertTrue("Dragon hour should be within 0..26", d9Time.dragonHour in 0..26)
        assertTrue("Dragon minute should be within 0..53", d9Time.dragonMinute in 0..53)

        val nodes = Dragon9ClockEngine.computeGlobalNodes(Instant.now())
        assertEquals(36, nodes.size)
        val anchorNode = nodes.first()
        assertTrue(anchorNode.isAnchor)
        assertEquals("Port Waikato ('pee dub')", anchorNode.city)
    }

    @Test
    fun `test security logs room persistence`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = SuperPuffDatabase.getDatabase(context)
        val dao = db.securityLogsDao()

        val log = SecurityLogs(
            eventType = "GUARD_VERIFICATION",
            actor = "SUPER_PUFF",
            summary = "Bodyguard Test Pulse",
            details = "Verification of persistent security log entity.",
            securityLevel = "GUARD_SECURE",
            d9Timestamp = "D9 10:20:00 [pee dub]"
        )

        val id = dao.insertLog(log)
        assertTrue(id > 0)

        val logs = dao.getAllSecurityLogs().first()
        assertTrue(logs.any { it.eventType == "GUARD_VERIFICATION" && it.actor == "SUPER_PUFF" })
    }

    @Test
    fun `test security logs retrieval ordered by dragon 9 temporal timestamp`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = SuperPuffDatabase.getDatabase(context)
        val dao = db.securityLogsDao()
        dao.clearAllLogs()

        val log1 = SecurityLogs(
            eventType = "EVENT_A",
            actor = "SUPER_PUFF",
            summary = "Morning scan",
            details = "details A",
            d9Timestamp = "D9 02:10:00 [pee dub]",
            timestampMs = 1000L
        )
        val log2 = SecurityLogs(
            eventType = "EVENT_B",
            actor = "TIM",
            summary = "Afternoon directive",
            details = "details B",
            d9Timestamp = "D9 14:30:00 [pee dub]",
            timestampMs = 2000L
        )
        val log3 = SecurityLogs(
            eventType = "EVENT_C",
            actor = "SECURITY_CORE",
            summary = "Evening perimeter reset",
            details = "details C",
            d9Timestamp = "D9 22:45:00 [pee dub]",
            timestampMs = 3000L
        )

        dao.insertLogs(listOf(log1, log2, log3))

        // Descending order (newest first)
        val descLogs = dao.getLogsOrderedByDragon9Timestamp().first()
        assertEquals(3, descLogs.size)
        assertEquals("D9 22:45:00 [pee dub]", descLogs[0].d9Timestamp)
        assertEquals("D9 14:30:00 [pee dub]", descLogs[1].d9Timestamp)
        assertEquals("D9 02:10:00 [pee dub]", descLogs[2].d9Timestamp)

        // Ascending order (oldest first)
        val ascLogs = dao.getLogsOrderedByDragon9TimestampAsc().first()
        assertEquals(3, ascLogs.size)
        assertEquals("D9 02:10:00 [pee dub]", ascLogs[0].d9Timestamp)
        assertEquals("D9 14:30:00 [pee dub]", ascLogs[1].d9Timestamp)
        assertEquals("D9 22:45:00 [pee dub]", ascLogs[2].d9Timestamp)
    }

    @Test
    fun `test delete older logs to manage database size`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = SuperPuffDatabase.getDatabase(context)
        val dao = db.securityLogsDao()
        dao.clearAllLogs()

        val logs = (1..10).map { i ->
            SecurityLogs(
                eventType = "TEST_EVENT_$i",
                actor = "SYSTEM",
                summary = "Log iteration $i",
                details = "Buffer check",
                d9Timestamp = String.format(java.util.Locale.US, "D9 %02d:00:00 [pee dub]", i),
                timestampMs = 1000L * i
            )
        }
        dao.insertLogs(logs)
        assertEquals(10, dao.getLogCount())

        // Trim database size keeping only 4 newest logs
        val deletedCount = dao.trimOlderLogs(maxLogsToKeep = 4)
        assertEquals(6, deletedCount)
        assertEquals(4, dao.getLogCount())

        // The remaining 4 must be the newest ones (iterations 10, 9, 8, 7)
        val remaining = dao.getLogsOrderedByDragon9TimestampList()
        assertEquals(4, remaining.size)
        assertEquals("D9 10:00:00 [pee dub]", remaining[0].d9Timestamp)
        assertEquals("D9 07:00:00 [pee dub]", remaining[3].d9Timestamp)

        // Delete the oldest 2 logs
        dao.deleteOldestLogs(2)
        assertEquals(2, dao.getLogCount())

        // Delete logs older than specific timestamp
        dao.deleteLogsOlderThan(cutoffTimestampMs = 15000L)
        assertEquals(0, dao.getLogCount())
    }
}
