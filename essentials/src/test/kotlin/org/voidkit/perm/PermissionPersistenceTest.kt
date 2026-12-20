package org.voidkit.perm

import org.voidkit.core.api.PublicNodes
import org.voidkit.core.util.ConfigFiles
import java.nio.file.Files
import java.util.UUID
import kotlin.test.*

class PermissionPersistenceTest {
    private fun fixture(block: (UUID) -> Unit) {
        val root = Files.createTempDirectory("vk-perm")
        try {
            ConfigFiles.init(root)
            PermissionStore.load()
            val id = UUID.randomUUID()
            PermissionStore.user(id).groups.add("vip")
            PermissionStore.flushIfDirty()
            block(id)
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    @Test fun mergeAndDetachSecondaryOnly() = fixture { id ->
        PermissionManager.setNode(id, "test.x", true)
        val path = ConfigFiles.resolve(PermissionStore.USERS_FILE)
        Files.writeString(path, """{"users":{"$id":{"name":"edited","groups":["vip"]}}}""")
        PermissionStore.load()
        assertEquals("edited", PermissionStore.find(id)!!.name)
        assertTrue("test.x" in PermissionStore.find(id)!!.permissions)
        PermissionStore.detachGroup("vip", "default")
        PermissionStore.load()
        assertTrue(PermissionStore.find(id)!!.groups.isEmpty())
    }

    @Test fun conflictKeepsBothCopiesAndAllowsRetry() = fixture { id ->
        PermissionManager.setGroup(id, "vip")
        val path = ConfigFiles.resolve(PermissionStore.USERS_FILE)
        val before = Files.readString(path)
        val edit = """{"users":{"$id":{"group":"admin"}}}"""
        Files.writeString(path, edit)
        assertFails { PermissionStore.load() }
        assertEquals(edit, Files.readString(path))
        assertEquals("vip", PermissionStore.find(id)!!.group)
        assertTrue(Files.list(path.parent).use { files -> files.anyMatch { it.toString().endsWith(".json.bak") } })
        Files.writeString(path, before)
        PermissionStore.flushIfDirty()
        PermissionStore.load()
        assertEquals("vip", PermissionStore.find(id)!!.group)
    }

    @Test fun publicNodeAndDenialUseSameTrace() = fixture { id ->
        val node = "test.public"
        PublicNodes.registerFor("perm-test", node)
        try {
            val trace = mutableListOf<String>()
            assertTrue(PermissionManager.evaluate(id, node, false, trace))
            assertTrue(trace.last().contains("公开节点"))
            PermissionManager.setNode(id, "-$node", true)
            assertFalse(PermissionManager.evaluate(id, node, false, trace))
            assertTrue(trace.last().contains("拒绝"))
            assertFalse(PermissionManager.evaluate(id, "", false, trace))
            assertTrue(PermissionManager.evaluate(id, node, true, trace))
        } finally {
            PublicNodes.registerFor("perm-test")
        }
    }
}
