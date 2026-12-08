<template>
  <div class="app-page">
    <div class="main-col">
      <div class="stat-row">
        <div
          v-for="s in stats"
          :key="s.key"
          class="stat-card"
          :class="{ active: active === s.key }"
          @click="active = s.key"
        >
          <div class="stat-num">{{ s.count }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
      </div>

      <div class="tabs">
        <button
          v-for="t in tabs"
          :key="t.key"
          class="tab"
          :class="{ active: active === t.key }"
          @click="active = t.key"
        >
          {{ t.label }}<span class="tab-count">{{ t.count }}</span>
        </button>
      </div>

      <div v-if="filtered.length" class="list">
        <div v-for="a in filtered" :key="a.id" class="app-card">
          <div class="logo">{{ (a.companyName || '企')[0] }}</div>
          <div class="info">
            <div class="title-row">
              <span class="job-title">{{ a.jobTitle || '岗位' }}</span>
              <el-tag :type="applicantStatusType(a.status)" effect="light" size="small">
                {{ applicantStatusText(a.status) }}
              </el-tag>
            </div>
            <div class="meta">
              <span>{{ a.companyName }}</span>
              <span v-if="a.salary" class="salary">{{ a.salary }}</span>
              <span v-if="a.location">{{ a.location }}</span>
              <span v-if="a.category" class="tag-text">{{ a.category }}</span>
            </div>
            <div class="time">投递时间：{{ a.createdAt || '-' }}</div>
          </div>
          <div class="actions">
            <el-button size="small" @click="openDetail(a)">查看详情</el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无投递记录" />
    </div>

    <aside class="side-col">
      <div class="side-card">
        <div class="side-title">投递进度</div>
        <div class="flow">
          <div class="flow-item"><span class="dot"></span><div><b>待查看</b><p>简历已送达企业</p></div></div>
          <div class="flow-item"><span class="dot"></span><div><b>已查看</b><p>企业已打开你的简历</p></div></div>
          <div class="flow-item"><span class="dot"></span><div><b>面试邀约</b><p>企业邀请你参加面试</p></div></div>
          <div class="flow-item"><span class="dot"></span><div><b>已录用 / 已拒绝</b><p>面试结果通知</p></div></div>
        </div>
      </div>
      <div class="side-card">
        <div class="side-title">快捷功能</div>
        <el-button type="primary" plain style="width: 100%" @click="goJobs">去职位大厅</el-button>
      </div>
    </aside>
  </div>

  <el-dialog v-model="dialogVisible" title="投递详情" width="520px">
    <div v-if="current" class="detail">
      <div class="detail-head">
        <div class="logo big">{{ (current.companyName || '企')[0] }}</div>
        <div>
          <div class="job-title">{{ current.jobTitle }}</div>
          <div class="meta">
            <span>{{ current.companyName }}</span>
            <span v-if="current.salary" class="salary">{{ current.salary }}</span>
            <span v-if="current.location">{{ current.location }}</span>
          </div>
        </div>
        <el-tag :type="applicantStatusType(current.status)" effect="light">
          {{ applicantStatusText(current.status) }}
        </el-tag>
      </div>
      <div class="detail-row"><span>投递时间</span><b>{{ current.createdAt || '-' }}</b></div>
      <div class="detail-row"><span>职位类别</span><b>{{ current.category || '-' }}</b></div>
      <div class="detail-row"><span>当前状态</span><b>{{ applicantStatusText(current.status) }}</b></div>
      <div class="detail-tip">企业查看简历、发起面试或给出结果后，状态会实时更新。</div>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import request from '../../utils/request'
import { useUiStore } from '../../store/ui'
import { applicantStatusText, applicantStatusType } from '../../utils/status'

const ui = useUiStore()
const list = ref([])
const active = ref('all')
const dialogVisible = ref(false)
const current = ref(null)

const inViewed = (s) => s === 'viewed' || s === 'shortlisted'

const tabs = computed(() => [
  { key: 'all', label: '全部', count: list.value.length },
  { key: 'pending', label: '待查看', count: list.value.filter((a) => a.status === 'pending').length },
  { key: 'viewed', label: '已查看', count: list.value.filter((a) => inViewed(a.status)).length },
  { key: 'interview', label: '面试邀约', count: list.value.filter((a) => a.status === 'interview').length },
  { key: 'hired', label: '已录用', count: list.value.filter((a) => a.status === 'hired').length },
  { key: 'rejected', label: '已拒绝', count: list.value.filter((a) => a.status === 'rejected').length },
])

const stats = computed(() =>
  tabs.value.filter((t) => t.key !== 'all').slice(0, 4).map((t) => ({ ...t }))
)

const filtered = computed(() => {
  if (active.value === 'all') return list.value
  if (active.value === 'viewed') return list.value.filter((a) => inViewed(a.status))
  return list.value.filter((a) => a.status === active.value)
})

function openDetail(a) {
  current.value = a
  dialogVisible.value = true
}

function goJobs() {
  ui.setActive('jobs')
}

async function load() {
  list.value = await request.get('/student/applications')
}

onMounted(load)
</script>

<style scoped>
.app-page {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 16px;
}
.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 14px;
}
.stat-card {
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 12px;
  padding: 16px 18px;
  cursor: pointer;
  transition: all 0.2s;
}
.stat-card:hover,
.stat-card.active {
  border-color: var(--el-color-primary);
  box-shadow: 0 6px 18px rgba(47, 107, 255, 0.08);
}
.stat-num {
  font-size: 24px;
  font-weight: 700;
  color: #1f2d3d;
}
.stat-label {
  margin-top: 4px;
  font-size: 13px;
  color: #8a94a6;
}
.tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 12px;
  padding: 8px;
  margin-bottom: 14px;
}
.tab {
  border: none;
  background: transparent;
  padding: 8px 14px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #5b6577;
}
.tab.active {
  background: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
  font-weight: 600;
}
.tab-count {
  margin-left: 4px;
  font-size: 12px;
  color: #a0a8b8;
}
.list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.app-card {
  display: flex;
  align-items: center;
  gap: 14px;
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 12px;
  padding: 16px 18px;
}
.app-card:hover {
  box-shadow: 0 6px 18px rgba(31, 45, 61, 0.06);
}
.logo {
  width: 46px;
  height: 46px;
  border-radius: 10px;
  background: linear-gradient(135deg, #e8f0ff, #dbe7ff);
  color: var(--el-color-primary);
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.logo.big {
  width: 54px;
  height: 54px;
  font-size: 20px;
}
.info {
  flex: 1;
  min-width: 0;
}
.title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}
.job-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
}
.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 6px;
  font-size: 13px;
  color: #7b8496;
}
.salary {
  color: #f56c6c;
  font-weight: 600;
}
.tag-text {
  color: var(--el-color-primary);
}
.time {
  margin-top: 6px;
  font-size: 12px;
  color: #a0a8b8;
}
.actions {
  flex-shrink: 0;
}
.side-col {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.side-card {
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 12px;
  padding: 16px;
}
.side-title {
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 12px;
}
.flow {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.flow-item {
  display: flex;
  gap: 10px;
  font-size: 13px;
  color: #7b8496;
}
.flow-item b {
  color: #3a4457;
}
.flow-item p {
  margin: 2px 0 0;
  font-size: 12px;
  color: #a0a8b8;
}
.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--el-color-primary);
  margin-top: 6px;
  flex-shrink: 0;
}
.detail-head {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f0f2f7;
  margin-bottom: 12px;
}
.detail-head > div:nth-child(2) {
  flex: 1;
}
.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #7b8496;
}
.detail-row b {
  color: #3a4457;
}
.detail-tip {
  margin-top: 12px;
  font-size: 12px;
  color: #a0a8b8;
}
@media (max-width: 960px) {
  .app-page {
    grid-template-columns: 1fr;
  }
  .stat-row {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
