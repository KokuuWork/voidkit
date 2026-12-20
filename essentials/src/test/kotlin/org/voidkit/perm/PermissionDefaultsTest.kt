package org.voidkit.perm

import org.voidkit.core.util.ConfigFiles
import java.nio.file.Files
import java.nio.file.attribute.FileTime
import java.util.UUID
import kotlin.test.*

class PermissionDefaultsTest {
    private val groups = PermissionStore.GROUPS_FILE
    private val users = PermissionStore.USERS_FILE
    private val settings = PermissionStore.SETTINGS_FILE
    private val id = UUID.fromString("11111111-1111-4111-8111-111111111111")

    private fun fixture(block: () -> Unit) {
        val root = Files.createTempDirectory("vk-perm-defaults")
        try {
            ConfigFiles.init(root)
            Files.createDirectories(root.resolve("perm"))
            block()
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    private fun write(file: String, text: String) {
        Files.writeString(ConfigFiles.resolve(file), text)
    }

    private fun read(file: String) = Files.readString(ConfigFiles.resolve(file))

    @Test fun freshFilesGrantOnlyTheTenPublicEntries() = fixture {
        PermissionStore.load()
        PermissionStore.load()
        val expected = listOf(
            "voidkit.command.spawn", "voidkit.command.home", "voidkit.command.tpa",
            "voidkit.command.back", "voidkit.command.warp", "voidkit.command.info",
            "voidkit.menu.use", "voidkit.command.title", "voidkit.economy.balance",
            "voidkit.clearlag.trash"
        )
        val group = PermissionStore.groups.getValue("default")
        assertEquals(expected, group.permissions)
        assertTrue(group.parents.isEmpty())
        assertEquals("&7[玩家]&r", group.prefix)
        assertEquals("&6[会员]&r", PermissionStore.groups.getValue("vip").prefix)
        for (node in expected) assertTrue(PermissionManager.evaluate(id, node, false), node)
        for (node in listOf("voidkit.admin", "voidkit.command.whois", "voidkit.command.setwarp",
            "voidkit.command.setspawn", "voidkit.economy.balance.others", "voidkit.economy.admin",
            "voidkit.clearlag", "voidkit.menu", "voidkit.title.admin", "voidkit.inspector.rollback")) {
            assertFalse(PermissionManager.evaluate(id, node, false), node)
        }
        for (file in listOf(groups, users, settings)) assertTrue(read(file).contains("//"))
    }

    @Test fun passiveLoadReloadSaveAndStopFlushDoNotRewriteAnything() = fixture {
        val old = mapOf(
            groups to """// 旧组
                {"groups":{"staff":{"name":"staff","prefix":"旧","permissions":["-voidkit.command.home"],"ext":true}}}""",
            users to """{"users":{"$id":{"group":"staff","extra":12,"tempPermissions":[{"node":"expired","until":1}]}}}""",
            settings to """/* 保留 */ {"defaultGroup":"staff","opBypass":false,"unknown":"v"}"""
        )
        old.forEach { (file, text) ->
            write(file, text)
            Files.setLastModifiedTime(ConfigFiles.resolve(file), FileTime.fromMillis(1500000000000L))
        }
        repeat(2) { PermissionStore.load() }
        PermissionStore.saveAll()
        PermissionStore.flushIfDirty()
        assertEquals(setOf("staff"), PermissionStore.groups.keys.toSet())
        assertEquals("staff", PermissionStore.settings.defaultGroup)
        assertFalse(PermissionStore.settings.opBypass)
        assertFalse(PermissionManager.evaluate(id, "voidkit.command.home", false))
        assertFalse(PermissionManager.evaluate(id, "expired", false))
        old.forEach { (file, text) ->
            assertEquals(text, read(file))
            assertEquals(1500000000000L, Files.getLastModifiedTime(ConfigFiles.resolve(file)).toMillis())
        }
    }

    @Test fun missingFilesOnlyAndIntentionallyEmptyGroups() = fixture {
        val original = """{"groups":{},"extra":true}"""
        write(groups, original)
        PermissionStore.load()
        assertTrue(PermissionStore.groups.isEmpty())
        assertEquals(original, read(groups))
        assertTrue(read(settings).contains("defaultGroup"))
        assertTrue(read(users).contains("users"))
    }

    @Test fun emptyOrBrokenFilesNeverBecomeDefaults() = fixture {
        PermissionStore.load()
        for (file in listOf(groups, settings, users)) {
            val good = read(file)
            for (broken in listOf("", " // comment only", "null", "{")) {
                write(file, broken)
                assertFails { PermissionStore.load() }
                PermissionStore.saveAll()
                assertEquals(broken, read(file))
            }
            write(file, good)
        }
    }

    @Test fun explicitEditsKeepExtensionsAndComments() = fixture {
        write(groups, """// 自定义组
            {"groups":{"old":{"name":"old","prefix":"a","ext":{"key":"https://example.org/"}}}}""")
        write(settings, """/* 自定义设置 */ {"defaultGroup":"old","extra":8}""")
        write(users, """// 自定义玩家
            {"users":{"$id":{"group":"old","thirdParty":true}}}""")
        PermissionStore.load()
        PermissionStore.groups.getValue("old").prefix = "b"
        assertTrue(PermissionStore.persistGroups())
        PermissionStore.settings.opBypass = false
        PermissionManager.setNode(id, "test.node", true)
        PermissionStore.flushIfDirty()
        PermissionStore.saveAll()
        PermissionStore.load()
        assertEquals("b", PermissionStore.groups.getValue("old").prefix)
        assertFalse(PermissionStore.settings.opBypass)
        assertTrue("test.node" in PermissionStore.find(id)!!.permissions)
        assertTrue(read(groups).contains("https://example.org/"))
        assertTrue(read(settings).contains("extra"))
        assertTrue(read(users).contains("thirdParty"))
        for (file in listOf(groups, settings, users)) assertTrue(read(file).contains("自定义"))
    }
}
