package org.voidkit.perm

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.voidkit.core.util.CommentedJson
import org.voidkit.core.util.ConfigFiles
import java.nio.file.Files
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

/** 只把管理员实际修改的字段写到原始树，保留其他插件的扩展字段。 */
internal object PermissionJson {
    private fun applyChanges(raw: JsonObject, before: JsonObject, after: JsonObject) {
        for (key in before.keySet() + after.keySet()) {
            val old = before.get(key)
            val next = after.get(key)
            if (old == next) continue
            val original = raw.get(key)
            when {
                next == null -> raw.remove(key)
                old != null && old.isJsonObject && next.isJsonObject && original?.isJsonObject == true ->
                    applyChanges(original.asJsonObject, old.asJsonObject, next.asJsonObject)
                else -> raw.add(key, next)
            }
        }
    }

    // 跳过字符串里的 URL 和转义引号。主动写入时将原注释按顺序保存在文件头。
    private val token = Regex(""""(?:[^"\\]++|\\.)*+"|//[^\r\n]*|/\*[\s\S]*?\*/""")

    fun update(file: String, text: String, before: JsonObject, after: JsonObject) {
        if (before == after) return
        val path = ConfigFiles.resolve(file)
        val raw = JsonParser.parseString(CommentedJson.stripComments(text)).asJsonObject
        applyChanges(raw, before, after)
        val output = buildString {
            for (match in token.findAll(text)) {
                if (match.value.startsWith('/')) appendLine(match.value)
            }
            append(CommentedJson.write(raw, emptyMap()))
        }
        val tmp = Files.createTempFile(path.parent, "perm-", ".tmp")
        try {
            Files.writeString(tmp, output)
            check(Files.readString(path) == text) { "$file 正在被外部修改" }
            Files.move(tmp, path, REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(tmp)
        }
    }
}
