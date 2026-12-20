# 版本与加载器

主力版本为 Forge 1.20.1 和 NeoForge 1.21.1。其余两个已发布的 Forge / NeoForge 组合继续获得兼容性修复。

| Minecraft | NeoForge | Forge | Fabric |
|---|---|---|---|
| 1.21.1 | 主力 `main` | 兼容维护 `mc/1.21.1-forge` | 暂停维护 `feat/fabric` |
| 1.20.1 | 兼容维护 `mc/1.20.1` | 主力 `mc/1.20.1` | 暂无计划 |

Hub 和 Fabric 保留在 [历史发布 0.1.0-beta.4](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.4)。Inspector 和 Guard 独立发布，只提供 Forge 1.20.1、NeoForge 1.21.1 和 Forge 1.21.1。

**1.20.1 为什么 Forge 与 NeoForge 共用一份 jar？**

NeoForge 在 2023 年从 Forge 分裂，**1.20.1 时期的构建与 Forge 几乎完全相同**：
沿用 Forge 的版本号（47.1.x）、相同的 API 包名（`net.minecraftforge.*`）、相同的
`mods.toml` 格式与 `javafml` 加载器。更关键的一点是 —— NeoForge 1.20.1 自身
**以 `forge` 这个 modId 注册**（`displayName` 才是 "NeoForge"，版本 47.1.106 等），
所以声明依赖 `modId = "forge"`（区间 `[47,)`）的 Forge mod，在两个加载器上都能解析。
1.20.2 起两者彻底分家（包名改 `net.neoforged.*`、清单改 `neoforge.mods.toml`），
同一份 jar 不再通用。

> ✅ **已实测**：同一份 `mc/1.20.1` 发布包分别在 **Forge 47.4.20** 与
> **NeoForge 1.20.1（47.1.106）** 真机服务端上加载成功、23 个模块全部注册、
> 管理 API 全部返回 200（含历史上最易因映射差异出错的接口）。

## 怎么选

| 你的服务器 | 装哪个 |
|---|---|
| 1.21.1 NeoForge | `main` 分支的产物 |
| 1.20.1（Forge 或 NeoForge） | `mc/1.20.1` 分支的产物 |
| 1.21.1 Forge 52.x | `mc/1.21.1-forge` 分支的产物 |
| 1.21.1 Fabric（需 Fabric API） | 历史版本，暂停维护 |

产物文件名里带版本线与加载器，**一眼能看出属于哪条线**：

```
voidkit_core-0.1.0-beta.5+mc1.21.1-neoforge.jar
voidkit_core-0.1.0-beta.5+mc1.20.1-forge.jar
```

不想自己构建？[Releases](https://github.com/KokuuWork/voidkit/releases) 里每个版本线各有一个整版 zip。

## 为什么能做到「代码只有一份」

套件的分层把「跨平台」收口到了极小的范围：

```
插件业务代码（跨版本/跨加载器基本不改）
   ↓ 只用 core.api
core.api       契约层：Feature / VoidkitServices / VEvents / VItem / …
   ↓
core.platform  适配层：Platform 接口 + platforms/{neoforge,forge,fabric}
   ↓
net.minecraft.*（各平台同包同名）/ 加载器 API（要收口）
```

**关键认知**：`net.minecraft.*` 是 Mojang 原版类，各加载器**同包同名，不用抽象**；
真正要收口的只有加载器 API（`net.neoforged.*` / `net.minecraftforge.*` / `net.fabricmc.*`）
和版本差异（例如 1.20.1 的 NBT vs 1.21.1 的 DataComponent）。

详见 [跨平台与跨版本移植](../dev/porting.md)。

## 分支纪律

- 每个版本线一个分支：`mc/<Minecraft 版本>`（1.20.1 那份 jar 两边通用，故加载器不进分支名；
  1.21.1 的 Forge 与 NeoForge **是两套加载器、各需一份**，所以用 `mc/1.21.1-forge` 区分）
- 各线的构建栈可以不同：1.21.1 Forge 线用 **ForgeGradle 7 + Gradle 9.3.1 + Kotlin 2.4.21**，
  其余线是 ModDevGradle + Gradle 8.12.1 + Kotlin 2.1.0（详见 `PORTING-1.21.1-FORGE.md`）
- **`main` 永远是最新主线**，不要合回低于它的版本线
- 修 bug 时优先修 `main`，同步到仍在维护的 Forge 和 NeoForge 版本线
- `core.api` 的改动必须**同时满足在维护的版本线**，否则说明抽象漏了

> 各版本线的施工单与进度：仓库根的 `PORTING-1.20.1.md`、`MIGRATION.md`、`ROADMAP.md`。
