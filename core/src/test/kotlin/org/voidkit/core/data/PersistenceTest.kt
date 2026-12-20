package org.voidkit.core.data

import com.google.gson.JsonObject
import org.voidkit.core.VoidkitCore
import org.voidkit.core.util.ConfigFiles
import java.nio.file.Files
import java.util.UUID
import kotlin.test.*

class PersistenceTest {
    @Test fun invalidOrConcurrentFilesCannotBeReplacedByDefaults() {
        val root = Files.createTempDirectory("vk-keep")
        try {
            ConfigFiles.init(root)
            val file = root.resolve("custom.json")
            for (bad in listOf("", "null", "{", "[]", "// 留给服主修复")) {
                Files.writeString(file, bad)
                assertFails { ConfigFiles.load("custom.json") { JsonObject() } }
                assertEquals(bad, Files.readString(file))
            }
            Files.writeString(file, "{}")
            assertFails { ConfigFiles.createMissing("custom.json", mapOf("x" to 1), emptyMap()) }
            assertEquals("{}", Files.readString(file))
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    @Test fun failedFilesRemainDirtyUntilRetry() {
        val root = Files.createTempDirectory("vk-save")
        val store = DataStore.init(root)
        try {
            val id = UUID.randomUUID()
            store.profile(id, "player")
            val blocked = listOf("players/$id.json", "global.json")
            blocked.forEach { Files.createDirectory(root.resolve("$it.tmp")) }
            assertEquals(blocked, store.saveSnapshot())
            assertTrue(store.isDirty())
            blocked.forEach { Files.delete(root.resolve("$it.tmp")) }
            assertTrue(store.saveSnapshot().isEmpty())
            assertFalse(store.isDirty())
        } finally {
            DataStore.shutdown()
            root.toFile().deleteRecursively()
        }
    }

    @Test fun legacyFieldsSurviveAndSplitFilesWin() {
        val root = Files.createTempDirectory("vk-legacy")
        try {
            ConfigFiles.init(root)
            val file = ConfigFiles.resolve(VoidkitCore.CORE_FILE)
            Files.createDirectories(file.parent)
            Files.writeString(file, """{"chatFormat":"old","motdLines":["hello"],"tab":{"enabled":false},"scoreboardTitle":"Board","unknown":42}""")
            assertTrue(VoidkitCore.tryLoadConfig())
            fun load(name: String) = ConfigFiles.load("display/$name.json") { JsonObject() }
            assertEquals("old", load("chat")["format"].asString)
            assertEquals("hello", load("motd")["variants"].asJsonArray[0].asJsonObject["lines"].asJsonArray[0].asString)
            assertFalse(load("tab")["enabled"].asBoolean)
            assertEquals("Board", load("scoreboard")["boards"].asJsonArray[0].asJsonObject["title"].asString)
            Files.writeString(root.resolve("display/chat.json"), """{"format":"new"}""")
            assertEquals("new", load("chat")["format"].asString)
            assertEquals(42, (ConfigFiles.readRaw(VoidkitCore.CORE_FILE)!!["unknown"] as Number).toInt())
            Files.writeString(file, "{")
            assertFalse(VoidkitCore.tryLoadConfig())
            assertEquals("{", Files.readString(file))
        } finally {
            root.toFile().deleteRecursively()
        }
    }
}
