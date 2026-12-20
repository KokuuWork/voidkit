package org.voidkit.utility

import java.nio.file.Files
import java.util.UUID
import kotlin.test.*

class RecoveryTest {
    @Test fun privateAndPublicAccess() {
        val owner = UUID.randomUUID()
        val other = UUID.randomUUID()
        val box = TrashBin(owner)
        assertTrue(box.accessibleBy(owner))
        assertFalse(box.accessibleBy(other))
        assertTrue(TrashBin().accessibleBy(other))
        val revision = box.revision
        box.invalidateMenus()
        assertNotEquals(revision, box.revision)
        val round = box.rounds
        box.clear()
        assertNotEquals(round, box.rounds)
    }

    @Test fun heavyLoadRetainsLiveCooldowns() {
        val times = (0..9000).associate { it.toString() to 1001L }.toMutableMap()
        times["expired"] = 1000L
        pruneCooldowns(times, 2000L, 1000L)
        assertEquals(9001, times.size)
        assertFalse("expired" in times)
        pruneCooldowns(times, 2001L, 1000L)
        assertTrue(times.isEmpty())
    }

    @Test fun invalidSnapshotIsPreservedAndValidSnapshotConsumedOnce() {
        val dir = Files.createTempDirectory("voidkit-recovery")
        val file = dir.resolve("voidkit-trash.dat")
        try {
            Files.write(file, byteArrayOf(42))
            assertFailsWith<java.io.EOFException> { consumeSnapshot(file) { it.readLong() } }
            assertTrue(Files.exists(file))
            assertEquals(42, consumeSnapshot(file) { it.read() })
            assertNull(consumeSnapshot(file) { it.read() })
            Files.write(file, byteArrayOf(7))
            assertEquals(7, consumeSnapshot(file) { it.read() })
        } finally {
            Files.deleteIfExists(file)
            Files.deleteIfExists(dir.resolve("voidkit-trash.consumed"))
            Files.deleteIfExists(dir)
        }
    }
}
