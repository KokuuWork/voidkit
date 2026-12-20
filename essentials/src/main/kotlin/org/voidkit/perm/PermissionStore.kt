package org.voidkit.perm

import org.voidkit.core.VoidkitCore
import org.voidkit.core.data.DataStore
import org.voidkit.core.util.ConfigFiles
import java.util.UUID

/** `permissions/groups.json` 的顶层结构。包一层是为了有地方放注释，也省掉 Gson 泛型 Type 的麻烦。 */
class PermissionGroupFile {
    /** key = 组名。 */
    var groups: MutableMap<String, PermissionGroupData> = linkedMapOf()

    fun normalize() {
        if (groups == null) groups = linkedMapOf()
    }
}

/** `permissions/users.json` 的顶层结构。 */
class PermissionUserFile {
    /** key = 玩家 UUID 字符串。 */
    var users: MutableMap<String, UserPermissionData> = linkedMapOf()

    fun normalize() {
        if (users == null) users = linkedMapOf()
    }
}

/**
 * 权限数据的读写入口。三份文件都在 `voidkit/perm/` 下。
 *
 * 两处刻意的设计：
 *  - **懒迁移**：旧版把玩家所属组存在玩家档案（`players/<uuid>.json`）里，
 *    这里不遍历所有档案，而是**读到某个玩家时才把他的旧数据搬过来** —— 服务器有几千个
 *    历史玩家时，遍历一次的代价没必要付。
 *  - **写盘按需**：权限检查会被高频调用（每次 `/home`、每条聊天），
 *    所以查询路径**绝不创建也不落盘**；只有真正修改时才置脏标记，由周期任务统一写。
 */
object PermissionStore {

    const val GROUPS_FILE = "perm/groups.json"
    const val USERS_FILE = "perm/users.json"
    const val SETTINGS_FILE = "perm/settings.json"

    private lateinit var groupFile: PermissionGroupFile
    private lateinit var userFile: PermissionUserFile

    @Volatile
    private var usersDirty = false

    lateinit var settings: PermissionSettings
        private set

    val groups: MutableMap<String, PermissionGroupData> get() = groupFile.groups

    val users: MutableMap<String, UserPermissionData> get() = userFile.users

    // ---------- 加载 ----------

    private val gson = com.google.gson.GsonBuilder().disableHtmlEscaping().create()
    private lateinit var savedGroups: com.google.gson.JsonObject
    private lateinit var savedSettings: com.google.gson.JsonObject

    private var baseline = com.google.gson.JsonObject()
    private var loadedPath: java.nio.file.Path? = null
    private var lastRecovery: String? = null

    private fun readUsers(): PermissionUserFile {
        val file = ConfigFiles.readExisting(USERS_FILE, PermissionUserFile::class.java) ?: PermissionUserFile()
        file.normalize()
        file.users.values.forEach { it.normalize() }
        return file
    }

    @Synchronized
    fun load() {
        val path = ConfigFiles.resolve(USERS_FILE)
        val oldSettings = ConfigFiles.readExisting(SETTINGS_FILE, PermissionSettings::class.java)
        val nextSettings = oldSettings ?: PermissionSettings()
        nextSettings.normalize()
        val oldGroups = ConfigFiles.readExisting(GROUPS_FILE, PermissionGroupFile::class.java)
        val nextGroups = oldGroups ?: PermissionGroupFile().apply { groups = builtinGroups() }
        nextGroups.normalize()
        nextGroups.groups.forEach { (name, group) ->
            group.normalize()
            if (group.name.isBlank()) group.name = name
        }
        if (usersDirty && loadedPath == path) saveUsers()
        val missingUsers = java.nio.file.Files.notExists(path)
        val nextUsers = readUsers()
        val snapshot = gson.toJsonTree(nextUsers.users).asJsonObject
        // 三份配置都成功读取后才创建缺失文件。空组表也不补管理员或默认授权。
        if (oldSettings == null) ConfigFiles.createMissing(SETTINGS_FILE, nextSettings, PermComments.PERM_SETTINGS)
        if (oldGroups == null) ConfigFiles.createMissing(GROUPS_FILE, nextGroups, PermComments.PERM_GROUPS)
        if (missingUsers) ConfigFiles.createMissing(USERS_FILE, nextUsers, PermComments.PERM_USERS)
        settings = nextSettings
        groupFile = nextGroups
        userFile = nextUsers
        baseline = snapshot
        loadedPath = path
        usersDirty = false
        savedGroups = gson.toJsonTree(groupFile).asJsonObject
        savedSettings = gson.toJsonTree(settings).asJsonObject
        VoidkitCore.LOG.info(
            "权限数据就绪：{} 个组 / {} 个玩家覆盖 / OP 绕过={}",
            groups.size,
            users.size,
            settings.opBypass,
        )
    }

    private fun builtinGroups(): MutableMap<String, PermissionGroupData> = linkedMapOf(
        "default" to PermissionGroupData(
            name = "default",
            prefix = "&7[玩家]&r",
            weight = 0,
            permissions = mutableListOf(
                "voidkit.command.spawn",
                "voidkit.command.home",
                "voidkit.command.tpa",
                "voidkit.command.back",
                "voidkit.command.warp",
                "voidkit.command.info",
                "voidkit.menu.use",
                "voidkit.command.title",
                "voidkit.economy.balance",
                "voidkit.clearlag.trash",
            ),
        ),
        "vip" to PermissionGroupData(
            name = "vip",
            prefix = "&6[会员]&r",
            weight = 10,
            permissions = mutableListOf("voidkit.homes.limit.10"),
            parents = mutableListOf("default"),
        ),
        "admin" to PermissionGroupData(
            name = "admin",
            prefix = "&c[管理]&r",
            weight = 100,
            permissions = mutableListOf("*"),
        ),
    )

    // ---------- 查询 ----------

    /** **只读**查询：没有条目就返回 null，绝不创建、绝不落盘。权限检查走这条。 */
    fun find(uuid: UUID): UserPermissionData? = users[uuid.toString()]

    /** 取（必要时创建）玩家权限数据。会把旧档案里的组/节点懒迁移过来。 */
    fun user(uuid: UUID, name: String? = null): UserPermissionData {
        val key = uuid.toString()
        users[key]?.let { existing ->
            if (!name.isNullOrBlank() && existing.name != name) existing.name = name
            return existing
        }
        val created = UserPermissionData().apply {
            this.name = name ?: ""
            migrateFromProfile(uuid, this)
            normalize()
        }
        users[key] = created
        markUsersDirty()
        return created
    }

    /** 旧版把 group 与 permissions 存在玩家档案里，读到就搬过来。 */
    private fun migrateFromProfile(uuid: UUID, target: UserPermissionData) {
        val profile = DataStore.get()?.profile(uuid, null) ?: return
        val group = profile.group
        if (!group.isNullOrBlank() && group != settings.defaultGroup) target.group = group
        profile.permissions?.takeIf { it.isNotEmpty() }?.let { target.permissions = it.toMutableList() }
    }

    fun group(name: String?): PermissionGroupData? {
        if (name.isNullOrBlank()) return null
        return groups[name]
    }

    /** 解析玩家的组继承链：该组 + 其所有祖先。用于收集节点、判断前缀。 */
    fun groupChain(name: String?): List<PermissionGroupData> {
        if (name.isNullOrBlank()) return emptyList()
        val visited = LinkedHashSet<String>()
        val result = ArrayList<PermissionGroupData>()
        fun walk(current: String?) {
            if (current.isNullOrBlank() || !visited.add(current)) return
            val group = groups[current] ?: return
            group.normalize()
            result += group
            group.parents.forEach { walk(it) }
        }
        walk(name)
        return result
    }

    // ---------- 修改 ----------

    fun markUsersDirty() {
        usersDirty = true
    }

    /** 有改动才落盘。由周期任务调用。 */
    fun flushIfDirty() {
        if (usersDirty) saveUsers()
    }

    fun saveGroups() {
        check(persistGroups()) { "groups.json 写入失败" }
    }

    internal fun persistGroups(): Boolean {
        val next = gson.toJsonTree(groupFile).asJsonObject
        if (next == savedGroups) return true
        if (!persistConfig(GROUPS_FILE, savedGroups, next, PermissionGroupFile::class.java)) return false
        savedGroups = next
        return true
    }

    private fun <T : Any> persistConfig(file: String, before: com.google.gson.JsonObject,
                                        next: com.google.gson.JsonObject, type: Class<T>): Boolean =
        runCatching {
            val text = java.nio.file.Files.readString(ConfigFiles.resolve(file))
            val disk = requireNotNull(ConfigFiles.readExisting(file, type))
            if (disk is PermissionGroupFile) {
                disk.normalize()
                disk.groups.forEach { (name, group) ->
                    group.normalize()
                    if (group.name.isBlank()) group.name = name
                }
            }
            if (disk is PermissionSettings) disk.normalize()
            check(gson.toJsonTree(disk) == before) { "$file 已在外部修改，请先重载" }
            PermissionJson.update(file, text, before, next)
        }.onFailure { VoidkitCore.LOG.error("保存权限配置失败：{}", file, it) }.isSuccess

    @Synchronized
    fun saveUsers() {
        usersDirty = true
        val path = ConfigFiles.resolve(USERS_FILE)
        check(path == loadedPath)
        val memory = gson.toJsonTree(users).asJsonObject
        try {
            val original = java.nio.file.Files.readString(path)
            val disk = gson.toJsonTree(readUsers().users).asJsonObject
            val merged = if (disk == baseline) memory else mergeUsers(baseline, memory, disk)
            val next = if (merged === memory) userFile else
                gson.fromJson(com.google.gson.JsonObject().apply { add("users", merged) }, PermissionUserFile::class.java)
            PermissionJson.update(USERS_FILE, original,
                com.google.gson.JsonObject().apply { add("users", disk) },
                com.google.gson.JsonObject().apply { add("users", merged) })
            if (memory != merged) userFile = next
            baseline = merged
            usersDirty = false
            lastRecovery = null
        } catch (e: Exception) {
            val pending = gson.toJson(userFile)
            if (pending != lastRecovery) {
                val backup = java.nio.file.Files.createTempFile(path.parent, "users-pending-", ".json.bak")
                java.nio.file.Files.writeString(backup, pending)
                lastRecovery = pending
                VoidkitCore.LOG.error("权限写回失败，保留磁盘与内存，待合并副本：{}", backup, e)
            }
            throw e
        }
    }

    internal fun detachGroup(name: String, fallback: String) {
        for (data in users.values) {
            if (data.group == name) {
                data.group = fallback
                markUsersDirty()
            }
            if (data.groups.removeAll { it == name }) markUsersDirty()
        }
    }

    fun saveSettings() {
        val next = gson.toJsonTree(settings).asJsonObject
        if (next == savedSettings) return
        check(persistConfig(SETTINGS_FILE, savedSettings, next, PermissionSettings::class.java))
        savedSettings = next
    }

    fun saveAll() {
        if (usersDirty || gson.toJsonTree(users) != baseline) saveUsers()
        saveGroups()
        saveSettings()
    }
}
