# 连接管理面板和排查连接问题

想用[管理面板](../panel/)查看服务器状态，先在运行服务端的电脑上测试连接。默认只有这台电脑可以访问管理接口。平时只在游戏里输入命令，可以跳过这个模块。

使用面板或监控程序时，安装内核 `voidkit_core` 和管理接口包 `voidkit_web`。在功能列表中查找 `remote-api`，面板通过 HTTP 接口与服务端通信。

## 在服务器本机验证

### 确认地址和端口

在服务端控制台输入 `vk features`，确认管理接口 `remote-api` 已开启。再输入 `vk api` 查看实际监听地址和端口。在游戏内执行这两条命令需要加上斜杠并拥有 `voidkit.admin`。
### 检查本机能否连上

在服务端所在的电脑上打开 PowerShell，执行下面的命令。健康检查无需令牌。如果改过端口，请把两段示例中的 `8765` 换成实际端口。

```powershell
Invoke-RestMethod -Uri 'http://127.0.0.1:8765/api/health'
```

返回 `ok` 为真且包含 `mod`、`version`、`api` 时，说明已连到服务。接着用受保护的接口验证鉴权。

### 验证管理令牌

在只有可信管理员能看到的控制台执行 `vk token`，妥善保管显示的令牌。在 PowerShell 7 里运行下面的命令，按提示输入令牌，输入内容会隐藏。成功后应能看到功能清单。

```powershell
$vkToken = Read-Host '输入 Voidkit 令牌' -AsSecureString
Invoke-RestMethod -Uri 'http://127.0.0.1:8765/api/features' -Authentication Bearer -Token $vkToken -AllowUnencryptedAuthentication
Remove-Variable vkToken
```

上例仅用于回环地址。跨机器连接应通过受保护的网络或带 HTTPS 的反向代理，使用请求头 `Authorization: Bearer <令牌>`。避免把令牌写进网址、截图或公开日志。持有令牌可调用管理操作，请勿发给普通玩家。

## 配置监听与访问

首次加载时，服务端会生成 `voidkit/web/config.json`。保留已经生成的令牌，只调整需要的字段。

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

健康检查通过却查不到某个功能时，先用 `/vk features` 确认对应功能已启用，再核对请求方法和路径。其他接口由各功能分别提供。遇到以下返回码时可以这样排查。

- 收到 `401` 时，核对请求头中的令牌是否与服务端一致。
- 收到 `404` 时，请求没有匹配到接口，核对路径与功能开关。
- 收到 `429` 时，请求过密。如果整个面板共用一个来源地址，请先降低自动刷新频率。
