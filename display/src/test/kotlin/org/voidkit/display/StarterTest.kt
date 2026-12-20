package org.voidkit.display

import org.voidkit.core.util.ConfigFiles
import java.nio.file.Files
import kotlin.test.*

class StarterTest {
    @Test fun defaultsOnlyForMissingFiles() {
        val root = Files.createTempDirectory("vk-starter")
        try {
            ConfigFiles.init(root)
            DisplayStore.load()
            assertTrue(DisplayStore.tab.header.first().contains("我的服务器"))
            assertEquals("&b&l我的服务器", DisplayStore.scoreboard.boards.single().title)
            val tab = root.resolve(DisplayStore.TAB_FILE)
            val board = root.resolve(DisplayStore.SCOREBOARD_FILE)
            val custom = """{ // 自定义说明
                "header":["旧服"], "enabled":false, "unknown":123
            }"""
            val prior = """{"boards":[{"title":"原有标题","lines":["原有内容"]}]}"""
            Files.writeString(tab, custom)
            Files.writeString(board, prior)
            DisplayStore.load()
            assertFalse(DisplayStore.tab.enabled)
            assertEquals(listOf("旧服"), DisplayStore.tab.header)
            assertEquals(custom, Files.readString(tab))
            assertEquals(prior, Files.readString(board))
            Files.writeString(tab, """{"header":["未完成"]}""")
            for (broken in listOf("", "{", "null", "[]")) {
                Files.writeString(board, broken)
                assertFails { DisplayStore.load() }
                assertEquals(broken, Files.readString(board))
                assertEquals("原有标题", DisplayStore.scoreboard.boards.single().title)
                assertEquals(listOf("旧服"), DisplayStore.tab.header)
            }
        } finally {
            root.toFile().deleteRecursively()
        }
    }
}
