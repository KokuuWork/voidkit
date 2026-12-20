<script setup>
import { ref, computed } from 'vue'

const title = ref('我的服务器')
const color = ref('b')
const colors = { b: ['天蓝', '#55ffff'], a: ['浅绿', '#55ff55'], e: ['淡黄', '#ffff55'], '6': ['金色', '#ffaa00'] }
const fields = [
  ['玩家', 'player', 'Alex', 'f'],
  ['世界', 'world', '主世界', 'a'],
  ['等级', 'level', '18', 'e'],
  ['在线', 'online', '3 / 20', 'f'],
  ['延迟', 'ping', '32 毫秒', 'f'],
  ['余额', 'balance', '120 金币', '6'],
  ['游玩时长', 'playtime', '2 小时', 'f']
]
const chosen = ref(fields.slice(0,5).map(f => f[1]))
const shown = computed(() => fields.filter(f => chosen.value.includes(f[1])))
const invalid = computed(() => !title.value.trim() || /[&§%]/.test(title.value) || !shown.value.length)
const output = computed(() => JSON.stringify({
  enabled: true,
  updateSeconds: 2,
  boards: [{
    id: 'default',
    title: '&' + color.value + '&l' + title.value.trim(),
    lines: shown.value.map(([label, key, , shade]) => {
      const tail = key === 'ping' ? ' 毫秒' : key === 'online' ? ' &7/ &f%max%' : ''
      return '&7' + label + '  &' + shade + '%' + key + '%' + tail
    }),
    permission: '',
    priority: 0
  }]
}, null, 2))
function download() {
  if (invalid.value) return
  const file = URL.createObjectURL(new Blob([output.value + '\n'], { type:'application/json' }))
  const a = document.createElement('a')
  a.href = file
  a.download = 'scoreboard.json'
  a.click()
  setTimeout(() => URL.revokeObjectURL(file), 30000)
}
</script>

<template>
  <section class="vk-builder" aria-label="记分板配置生成器">
    <div class="edit-board">
      <label>服名<input v-model="title" type="text" maxlength="24" placeholder="请输入服名"></label>
      <label>标题颜色<select v-model="color"><option v-for="(opt, key) in colors" :key="key" :value="key">{{ opt[0] }}</option></select></label>
      <fieldset>
        <legend>显示哪些内容</legend>
        <label v-for="[label,key] in fields" :key="key">
          <input v-model="chosen" type="checkbox" :value="key">{{ label }}
        </label>
      </fieldset>
    </div>
    <div class="preview-board">
      <div class="board-title" :style="{color: colors[color][1]}">{{ title.trim() || '请填写服名' }}</div>
      <div v-for="[label,key,demo,shade] in shown" :key="key" class="board-row">
        <span>{{ label }}</span><span :style="{color: colors[shade]?.[1] || '#fff'}">{{ demo }}</span>
      </div>
    </div>
    <div class="board-actions">
      <small>预览使用示例数据，游戏中的内容会随玩家变化。</small>
      <p v-if="chosen.includes('balance')">显示余额还需要安装基础命令包并开启经济功能。</p>
      <p v-if="invalid" role="alert">请输入服名，避开 &amp;、§、% 这三个符号，至少保留一行。</p>
      <button type="button" :disabled="invalid" @click="download">下载记分板配置</button>
      <details v-if="!invalid"><summary>查看生成的文件内容</summary><pre><code>{{ output }}</code></pre></details>
    </div>
  </section>
</template>

<style scoped>
.vk-builder {display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,240px),1fr));align-items:center;gap:1.25rem;border:1px solid var(--vp-c-border,#b4bcce);border-radius:14px;padding:1.25rem;margin-block:1rem}
.edit-board,.preview-board,.board-actions {min-width:0}
.edit-board>label {display:grid;grid-template-columns:5em 1fr;align-items:center;gap:.35rem;margin:.5rem 0}
input[type=text],select {min-width:0;padding:.45rem .6rem;color:inherit;font:inherit;background:var(--vp-c-bg,#fff);border:1px solid var(--vp-c-border,#a5adbe);border-radius:6px}
fieldset {border:0;padding:0;margin:1rem 0 0;min-width:0}
legend {margin-bottom:.5rem;padding:0}
fieldset label {display:inline-flex;align-items:center;gap:.25rem;margin:0 .8rem .45rem 0;cursor:pointer}
input[type=checkbox] {width:1rem;height:1rem;accent-color:#4f46e5}
.preview-board {background:#182135;color:#c0c8d7;border-radius:10px;text-shadow:1px 2px #101422;overflow-wrap:anywhere;padding:0 0 .8rem;font-variant-numeric:tabular-nums}
.board-title {text-align:center;background:#0f1625;padding:.75rem;border-radius:10px 10px 0 0;font-weight:700;margin-bottom:.6rem}
.board-row {display:flex;justify-content:space-between;padding:.25rem 1.1rem;gap:.5rem}
.board-actions {grid-column:1/-1}
.board-actions small {display:block;line-height:1.6}
button {margin:.65rem 0;background:#4941b9;color:white;padding:.65rem 1rem;font:inherit;cursor:pointer;border-radius:8px;border:0}
button:disabled {opacity:.55;cursor:default}
summary {cursor:pointer}
pre {overflow:auto;padding:.6rem;background:#172034;color:#e0e7ff;border-radius:6px}
</style>
