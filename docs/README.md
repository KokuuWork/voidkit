---
home: true
heroImage: /images/icon.png
heroText: Voidkit
tagline: 无界套件 · Forge 与 NeoForge 模组服管理工具
actions:
  - text: 第一次开服
    link: /guide/starter.html
    type: primary
  - text: 自定义记分板
    link: /guide/scoreboard.html
    type: secondary
  - text: 查容器记录
    link: /audit/
    type: secondary
footer: MIT Licensed · 文档站由 VuePress 构建并部署于 GitHub Pages
---

<div class="vk-home">

<div class="vk-intro">
  <strong>优先维护 Forge 1.20.1 和 NeoForge 1.21.1</strong>
  <div class="sub">主套件 0.1.0-beta.8 · Inspector 0.1.0-beta.3 · Guard 0.1.0-beta.2</div>
  <div class="sub"><a href="/voidkit/guide/versions.html">按平台下载</a> · <a href="/voidkit/release/mcmod-publish.html">查看发布说明</a> · <a href="/voidkit/guide/config.html#换掉消息前面的名字">把消息前缀换成服名</a></div>
</div>

<div class="vk-features">
  <div class="vk-feature">
    <span class="vk-ico vk-ico-essentials"></span>
    <h3><a href="/voidkit/modules/">管理日常玩法</a></h3>
    <p>从设家和传送开始，给玩家组分配权限，配置余额、菜单、称号和清扫。</p>
  </div>
  <div class="vk-feature">
    <span class="vk-ico vk-ico-audit"></span>
    <h3><a href="/voidkit/audit/containers.html">核对容器存取</a></h3>
    <p>按玩家、位置和时间查记录。查看精妙存储、农夫乐事、Iron Chests 和 Mekanism 的实测清单。</p>
  </div>
  <div class="vk-feature">
    <span class="vk-ico vk-ico-anticheat"></span>
    <h3><a href="/voidkit/anticheat/">核查进服异常</a></h3>
    <p>为客户端配对校验版本，审核白名单，按权限复查报告。部署前先告知玩家检查范围。</p>
  </div>
</div>

<h2 class="vk-title">第一次开服</h2>

<div class="vk-start">
  <ol class="vk-startsteps">
    <li>
      <h3>选择平台</h3>
      <p>核对 Minecraft 和加载器，下载匹配的主套件 ZIP。升级前先备份世界和玩家数据。</p>
      <code>1.20.1 · Java 17</code>
      <code>1.21.1 · Java 21</code>
    </li>
    <li>
      <h3>安装模块</h3>
      <p>把核心包和需要的模块放进服务端 mods 目录。开服后在游戏内查看已加载的功能。</p>
      <code>/vk features</code>
    </li>
    <li>
      <h3>验证权限</h3>
      <p>安装基础命令包后，用普通账号检查设家的权限，再实际设置一个家。</p>
      <code>/perm check voidkit.command.home</code>
    </li>
  </ol>
</div>

<div class="vk-explore">
  <a href="/voidkit/modules/"><span class="vk-ico vk-ico-core"></span>模块</a>
  <a href="/voidkit/guide/tab.html"><span class="vk-ico vk-ico-display"></span>玩家列表</a>
  <a href="/voidkit/guide/permissions.html"><span class="vk-ico vk-ico-perm"></span>权限</a>
  <a href="/voidkit/guide/versions.html"><span class="vk-ico vk-ico-download"></span>版本</a>
  <a href="/voidkit/anticheat/"><span class="vk-ico vk-ico-anticheat"></span>反作弊</a>
  <a href="/voidkit/audit/"><span class="vk-ico vk-ico-audit"></span>操作审计</a>
  <a href="/voidkit/panel/"><span class="vk-ico vk-ico-panel"></span>网页面板</a>
  <a href="/voidkit/dev/"><span class="vk-ico vk-ico-guide"></span>开发</a>
  <a href="/voidkit/guide/faq.html"><span class="vk-ico vk-ico-spark"></span>常见问题</a>
</div>

<div class="vk-end">
  MIT Licensed · 反馈与建议去 <a href="https://github.com/KokuuWork/voidkit/issues" target="_blank" rel="noopener">GitHub Issues</a>
</div>

</div>
