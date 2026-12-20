# 管理 API 与面板连接

`voidkit_web` 依赖 `voidkit_core`，功能 ID 为 `remote-api`。它提供 HTTP 接口，供[管理面板](../panel/)或监控程序访问。仅使用游戏内命令的服务器可以不安装这个包。

## 在服务器本机验证

1. 用服务端控制台执行 `vk features`，确认 `remote-api` 已启用。执行 `vk api` 查看实际监听地址和端口。游戏内执行这些命令需要 `voidkit.admin`。
2. 在服务端所在机器运行下列 PowerShell 命令。默认地址只允许本机连接，健康检查无需令牌。

```powershell
Invoke-RestMethod -Uri 'http://127.0.0.1:8765/api/health'
```

返回 `ok` 为真且包含 `mod`、`version`、`api` 时，说明已连到服务。接着用受保护的接口验证鉴权。

3. 从受信任的控制台执行 `vk token`，妥善保管显示的令牌。使用 PowerShell 7 时可通过隐藏输入传入令牌。

```powershell
$vkToken = Read-Host '输入 Voidkit 令牌' -AsSecureString
Invoke-RestMethod -Uri 'http://127.0.0.1:8765/api/features' -Authentication Bearer -Token $vkToken -AllowUnencryptedAuthentication
Remove-Variable vkToken
```

上例仅用于回环地址。跨机器连接应通过受保护的网络或带 HTTPS 的反向代理，使用请求头 `Authorization: Bearer <令牌>`。避免把令牌写进网址、截图或公开日志。持有令牌可调用管理操作，请勿发给普通玩家。

## 配置监听与访问

`voidkit/web/config.json` 在首次加载时生成。保留已经生成的令牌，调整需要的字段即可。

| 字段 | 默认值 | 如何使用 |
| --- | --- | --- |
| `enabled` | `true` | 控制默认启用状态。内核 `features` 中显式设置的 `remote-api` 优先 |
| `bind` | `127.0.0.1` | 面板和游戏服同机时保留默认值 |
| `port` | `8765` | 同一主机运行多服时分别分配端口 |
| `token` | 空值时生成 | 令牌泄露后更换，并同步更新面板连接 |
| `rateLimitPerSecond` | `30` | 每个来源 IP 的每秒请求限制 |

需要暂时关闭时执行 `/vk features remote-api off`，恢复用 `/vk features remote-api on`。改动监听地址或端口后重启服务端，再用 `/vk api` 和健康检查确认。不要直接把管理端口开放给公网。

## 常用接口

| 请求 | 用途 |
| --- | --- |
| `GET /api/stats` | 查看服务器概况 |
| `GET /api/features`、`GET /api/placeholders` | 核实功能和占位符 |
| `GET /api/players`、`GET /api/players/{key}` | 查玩家列表和单人档案，将 `{key}` 替换成玩家名或 UUID |
| `GET /api/players/{key}/ips`、`GET /api/logs/joins` | 查看敏感登录记录，限制访问范围 |
| `GET /api/config`、`GET /api/config/plugins` | 查看配置和模块信息 |
| `POST /api/reload` | 触发重载，会影响在线服务 |

其他接口由对应功能提供。健康检查成功但查不到某个模块时，先看 `/vk features`，再检查请求方法与路径。`401` 通常需要更新令牌，`404` 表示没有匹配的路由，`429` 表示请求过密。若整台面板共用一个来源 IP，请先降低轮询频率。
