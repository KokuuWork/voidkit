package org.voidkit.core.config

import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConfigEditorTest {
    @Test fun missingAndNullKeepOriginalPrefix() {
        for (json in listOf("{}", """{"messagePrefix":null}""")) {
            val config = Gson().fromJson(json, VoidkitConfig::class.java)
            config.normalize()
            assertEquals("&3[&bVoidkit&3] ", config.messagePrefix)
        }
    }

    @Test fun explicitEmptyAndCustomPrefixSurviveRoundTrip() {
        val gson = Gson()
        for (prefix in listOf("", "&6[&e星屿工坊&6] ", "§b提示 » ")) {
            val config = VoidkitConfig()
            val body = JsonParser.parseString("""{"messagePrefix":"$prefix"}""").asJsonObject
            assertEquals(listOf("messagePrefix"), ConfigEditor.applyTo(body, config))
            val restored = gson.fromJson(gson.toJson(config), VoidkitConfig::class.java)
            restored.normalize()
            assertEquals(prefix, restored.messagePrefix)
        }
    }

    @Test fun invalidPrefixDoesNotReplaceCurrentValue() {
        val config = VoidkitConfig().apply { messagePrefix = "自定义 " }
        for (value in listOf("true", "null", "42", "[]", "{}", "\"bad\\nline\"", "\"xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx\"")) {
            val body = JsonParser.parseString("""{"messagePrefix":$value}""").asJsonObject
            assertTrue(ConfigEditor.applyTo(body, config).isEmpty())
            assertEquals("自定义 ", config.messagePrefix)
        }
    }
}
