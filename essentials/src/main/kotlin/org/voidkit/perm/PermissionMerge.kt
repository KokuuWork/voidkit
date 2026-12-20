package org.voidkit.perm

import com.google.gson.JsonObject

// 同一个字段（含有序节点列表）被双方改动时拒绝覆盖，保留两份供管理员处理。
internal fun mergeUsers(base: JsonObject, memory: JsonObject, disk: JsonObject): JsonObject {
    val result = disk.deepCopy()
    for (id in base.keySet() + memory.keySet()) {
        val before = base.get(id)
        val local = memory.get(id)
        val remote = disk.get(id)
        if (local == before || local == remote) continue
        if (remote == before) {
            if (local == null) result.remove(id) else result.add(id, local)
            continue
        }
        check(before != null && local != null && remote != null) { "玩家 $id 的权限记录存在新增或删除冲突" }
        val row = result.getAsJsonObject(id)
        for ((key, value) in local.asJsonObject.entrySet()) {
            val old = before.asJsonObject.get(key)
            if (value == old) continue
            check(row.get(key) == old || row.get(key) == value) { "玩家 $id 的 $key 存在冲突" }
            row.add(key, value)
        }
    }
    return result
}
