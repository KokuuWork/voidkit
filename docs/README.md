---
home: true
heroImage: /images/icon.png
heroText: Voidkit
tagline: 无界套件 · Forge 与 NeoForge 模组服管理工具
actions:
  - text: 快速开始
    link: /guide/
    type: primary
  - text: 查看文档
    link: /modules/
    type: secondary
footer: MIT Licensed · 文档站由 VuePress 构建并部署于 GitHub Pages
---

<div class="vk-home">

<div class="vk-intro">
  <strong>优先维护 Forge 1.20.1 与 NeoForge 1.21.1。</strong> 在游戏内管理权限、传送、经济与物品，按需安装操作审计与反作弊。
  <div class="sub">0.1.0-beta.6 为预发布版。升级前请备份世界和数据目录，先在副本上验证。</div>
  <div class="sub">Fabric 1.21.1 已随 beta.6 完成最后维护。Hub 也完成最后一次前端与接口收尾，二者随后暂停开发。</div>
</div>

<div class="vk-features">
  <div class="vk-feature">
    <span class="vk-ico vk-ico-essentials"></span>
    <h3>基础服务器功能</h3>
    <p>家、传送、TPA、记分牌、聊天栏、清扫、经济、权限、称号。内核必装，其余按需安装。</p>
  </div>
  <div class="vk-feature">
    <span class="vk-ico vk-ico-anticheat"></span>
    <h3>反作弊</h3>
    <p>客户端 Agent + 服务端校验。支持白名单审核、会话复检与管理员手动检查。</p>
  </div>
  <div class="vk-feature">
    <span class="vk-ico vk-ico-audit"></span>
    <h3>操作审计</h3>
    <p>查询破坏、开箱与物品变化。先预览再确认，跳过机器和不确定的库存。</p>
  </div>
</div>

<h2 class="vk-title">三步跑起来</h2>

<div class="vk-start">
  <ol class="vk-startsteps">
    <li>
      <h3>构建</h3>
      <p>1.20.1 使用 JDK 17，1.21.1 使用 JDK 21。也可直接下载对应的预发布整包。</p>
      <code>./build.sh build --continue</code>
    </li>
    <li>
      <h3>安装</h3>
      <p>把 jar 丢进服务端 <code>mods/</code>。最少只需 <code>voidkit_core</code>，其余按需。</p>
      <code>voidkit_core-0.1.0-beta.6+mc1.21.1-neoforge.jar</code>
    </li>
    <li>
      <h3>配置</h3>
      <p>首次启动生成 <code>voidkit/</code>，配置文件全带中文注释。</p>
      <code>/vk reload</code>
    </li>
  </ol>
</div>

<div class="vk-explore">
  <a href="/voidkit/modules/"><span class="vk-ico vk-ico-core"></span>模块</a>
  <a href="/voidkit/guide/permissions.html"><span class="vk-ico vk-ico-perm"></span>权限</a>
  <a href="/voidkit/guide/versions.html"><span class="vk-ico vk-ico-download"></span>版本</a>
  <a href="/voidkit/anticheat/"><span class="vk-ico vk-ico-anticheat"></span>反作弊</a>
  <a href="/voidkit/audit/"><span class="vk-ico vk-ico-audit"></span>操作审计</a>
  <a href="/voidkit/panel/"><span class="vk-ico vk-ico-panel"></span>旧版面板</a>
  <a href="/voidkit/dev/"><span class="vk-ico vk-ico-guide"></span>开发</a>
  <a href="/voidkit/guide/faq.html"><span class="vk-ico vk-ico-spark"></span>常见问题</a>
</div>

<div class="vk-end">
  MIT Licensed · 反馈与建议去 <a href="https://github.com/KokuuWork/voidkit/issues" target="_blank" rel="noopener">GitHub Issues</a>
</div>

</div>
