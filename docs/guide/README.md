# 快速开始

Voidkit 为 Forge 与 NeoForge 模组服提供游戏内管理。主套件部署在服务端。整合包的客户端模组与可选 Guard 仍需按要求安装。

## 三步跑起来

### 1. 构建（或下载 Release）

1.20.1 使用 Java 17，1.21.1 使用 Java 21。请按[版本与加载器](./versions.md)选择对应源码分支，或从 [GitHub Releases](https://github.com/KokuuWork/voidkit/releases) 下载预发布版。

| 服务端 | 发布附件 |
|---|---|
| Forge 1.20.1 | `voidkit-0.1.0-beta.6+mc1.20.1-forge.zip` |
| NeoForge 1.21.1 | `voidkit-0.1.0-beta.6+mc1.21.1-neoforge.zip` |
| Forge 1.21.1 | `voidkit-0.1.0-beta.6+mc1.21.1-forge.zip` |
| NeoForge 1.20.1 | `voidkit-0.1.0-beta.6+mc1.20.1-neoforge.zip` |
| Fabric 1.21.1 | `voidkit-0.1.0-beta.6+mc1.21.1-fabric.zip` |

Fabric 1.21.1 已完成最后维护并随 beta.6 发布。Hub 已完成最后一次接口与前端收尾，随后暂停开发。

### 发布包命名规格

每个版本线（MC 版本 × 加载器）打一个 zip，里面是这一版全部 jar：

```
voidkit-0.1.0-beta.6+mc1.21.1-neoforge.zip
├── voidkit_core-0.1.0-beta.6+mc1.21.1-neoforge.jar          ← 内核（必需）
├── voidkit_essentials-0.1.0-beta.6+mc1.21.1-neoforge.jar    ← 基础指令，含权限 + 经济
├── voidkit_display-0.1.0-beta.6+mc1.21.1-neoforge.jar       ← 展示层，含称号
├── voidkit_utility-0.1.0-beta.6+mc1.21.1-neoforge.jar
└── voidkit_web-0.1.0-beta.6+mc1.21.1-neoforge.jar
```

> 共 **5 个 jar**。原来 8 个 jar 已在 2026-10-13 做「一 jar 一 modId」的真源码合并：
> `perm` + `economy` 并入 `voidkit_essentials`，`title` 并入 `voidkit_display`，
> 因此 `voidkit_perm` / `voidkit_economy` / `voidkit_title` 三个 modId 不再存在
> （详见 [安装与部署](./install.md)）。

文件名格式为 **`模组名-模组版本+mc版本-加载器`** ——
多版本多加载器并存时，一眼就能看出一个 jar 属于哪条版本线。

> 1.20.1 线会同时产出 `+mc1.20.1-forge.zip` 与 `+mc1.20.1-neoforge.zip` 两份 —— **内容完全相同**，
> 只是后缀不同，方便只认「neoforge」字样的服主找到对的包（NeoForge 1.20.1 就是 Forge 47.1.x
> 的分支，同一个 jar 两种加载器都能用）。

构建发布包：

```bash
./build.sh bundleZip -PmcVersion=1.21.1   # → build/dist/voidkit-0.1.0-beta.6+mc1.21.1-neoforge.zip
./build.sh bundleZip -PmcVersion=1.20.1   # → 同时产出 +mc1.20.1-forge.zip 与 +mc1.20.1-neoforge.zip（内容相同）
```

### 2. 安装

把要用到的 jar 丢进服务端 `mods/` 目录。

**最少只需要 `voidkit_core`**，其余按需添加。例如只要基础指令：

```
mods/
├── voidkit_core-0.1.0-beta.6+mc1.21.1-neoforge.jar        ← 必需
├── voidkit_essentials-0.1.0-beta.6+mc1.21.1-neoforge.jar  ← 家 / 传送 / 管理工具
└── voidkit_display-0.1.0-beta.6+mc1.21.1-neoforge.jar     ← MOTD / TAB / 记分牌 / 聊天栏
```

> 只有 `voidkit_core` 打包了 Kotlin 运行时，其余插件共享它，插件本体都只有几十 KB。

### 3. 配置

首次启动会在**服务端根目录**下生成 `voidkit/` 配置目录（不是存档目录里 ——
存档可以随便删掉重开，玩家档案和 IP 记录不该跟着没）。

**所有配置文件都带中文注释**（JSONC：写入时按字段插 `// 说明`，读取时先剥注释再解析），
打开就能看懂每个字段是干什么的。

详细说明见 [安装与部署](./install.md) 与 [配置文件](./config.md)。

## 下一步

- [安装与部署](./install.md) —— 目录结构、可选模块、卸载行为
- [配置文件](./config.md) —— 每个文件的字段说明
- [命令速查](./commands.md) —— 全部命令与所属权限节点
- [权限节点参考](./permissions.md) —— 哪些默认开放、哪些要授权
- [文本语法](./text.md) —— 颜色码 / 变量 / 可点击
- [架构](./architecture.md) —— 内核/插件怎么分层，为什么这么设计
- [常见问题](./faq.md)
