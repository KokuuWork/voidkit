package org.voidkit.core.data

import java.nio.file.Files
import java.util.UUID
import kotlin.test.*

class DataStoreReadFailureTest {
    @Test fun unreadableDataSurvivesEverySavePath() {
        val root = Files.createTempDirectory("vk-protected")
        try {
            val players = Files.createDirectories(root.resolve("players"))
            val global = root.resolve("global.json")
            val broken = UUID.randomUUID()
            val file = players.resolve("$broken.json")
            val healthy = UUID.randomUUID()
            Files.writeString(global, "{")
            Files.writeString(file, "null")
            val store = DataStore.init(root)
            val late = UUID.randomUUID()
            val empty = Files.createFile(players.resolve("$late.json"))
            store.global.whitelistEnabled = true
            store.saveGlobal()
            store.save(store.profile(broken, "Temporary"))
            store.profile(late, "Late")
            store.profile(healthy, "Normal").joinCount = 7
            store.saveAll()
            assertEquals(setOf("players/$broken.json", "players/$late.json", "global.json"),
                store.saveSnapshot().toSet())
            assertTrue(store.isDirty())
            DataStore.shutdown()
            assertEquals("{", Files.readString(global))
            assertEquals("null", Files.readString(file))
            assertEquals(0L, Files.size(empty))

            Files.writeString(global, """{"whitelistEnabled":true}""")
            Files.writeString(file, """{"lastName":"Restored"}""")
            Files.delete(empty)
            val restored = DataStore.init(root)
            assertTrue(restored.global.whitelistEnabled)
            assertEquals("Restored", restored.profile(broken, null).lastName)
            assertEquals(7, restored.profile(healthy, null).joinCount)
            restored.profile(broken, null).joinCount = 8
            restored.global.whitelistEnabled = false
            assertTrue(restored.saveSnapshot().isEmpty())
            DataStore.shutdown()
            val reopened = DataStore.init(root)
            assertFalse(reopened.global.whitelistEnabled)
            assertEquals(8, reopened.profile(broken, null).joinCount)
        } finally {
            DataStore.shutdown()
            root.toFile().deleteRecursively()
        }
    }
}
