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

      <div v-if="filtered.length" class="list" v-loading="loading">
        <div v-for="row in filtered" :key="row.id" class="app-card">
          <div class="avatar">{{ (row.jobseekerName || '候')[0] }}</div>
          <div class="info">
            <div class="title-row">
              <span class="name">{{ row.jobseekerName || '候选人' }}</span>
              <el-tag :type="recruiterStatusType(row.status)" effect="light" size="small">
                {{ recruiterStatusText(row.status) }}
              </el-tag>
            </div>
            <div class="meta">
              <span class="job">{{ row.jobTitle }}</span>
              <span v-if="row.jobseekerMajor">{{ row.jobseekerMajor }}</span>
              <span v-if="row.salary" class="salary">{{ row.salary }}</span>
              <span v-if="row.location">{{ row.location }}</span>
            </div>
            <div class="time">投递时间：{{ row.createdAt || '-' }}</div>
          </div>
          <div class="actions">
            <el-button size="small" @click="viewResume(row)">查看简历</el-button>
            <el-button
              v-if="['pending', 'viewed'].includes(row.status)"
              size="small"
              type="success"
              @click="setStatus(row, 'shortlisted')"
            >初选通过</el-button>
            <el-button
              v-if="['shortlisted', 'viewed'].includes(row.status)"
              size="small"
              type="primary"
              @click="openInterview(row)"
            >安排面试</el-button>
            <el-button
              v-if="row.status === 'interview'"
              size="small"
              type="success"
              @click="setStatus(row, 'hired')"
            >录用</el-button>
            <el-button
              v-if="['pending', 'viewed', 'shortlisted', 'interview'].includes(row.status)"
              size="small"
              type="danger"
              @click="setStatus(row, 'rejected')"
            >{{ row.status === 'interview' ? '未录用' : '淘汰' }}</el-button>
            <el-button
              v-if="row.status === 'interview'"
              size="small"
              type="warning"
              @click="openOffer(row)"
            >发 Offer</el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无收到的简历" />
    </div>

    <aside class="side-col">
      <div class="side-card">
        <div class="side-title">简历处理流程</div>
        <div class="flow">
          <div class="flow-item"><span class="dot"></span><div><b>待查看</b><p>新投递的简历</p></div></div>
          <div class="flow-item"><span class="dot"></span><div><b>已查看</b><p>已打开候选人简历</p></div></div>
          <div class="flow-item"><span class="dot"></span><div><b>初选通过</b><p>进入面试候选</p></div></div>
          <div class="flow-item"><span class="dot"></span><div><b>面试邀约</b><p>已安排面试</p></div></div>
          <div class="flow-item"><span class="dot"></span><div><b>已录用 / 未录用</b><p>面试结果</p></div></div>
        </div>
      </div>
      <div class="side-card">
        <div class="side-title">快捷功能</div>
        <el-button type="primary" plain style="width: 100%" @click="goJobs">去职位管理</el-button>
      </div>
    </aside>
  </div>

  <!-- 查看简历 -->
  <el-dialog v-model="resumeVisible" :title="`候选人：${resume?.name || ''}`" width="600px">
    <template v-if="resume">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="专业">{{ resume.jobseeker?.major || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ resume.resume?.gender || '-' }}</el-descriptions-item>
        <el-descriptions-item label="期望岗位">{{ resume.resume?.intention?.jobType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="期望城市">{{ resume.resume?.intention?.city || '-' }}</el-descriptions-item>
      </el-descriptions>
      <h4>技能特长</h4>
      <p>{{ resume.resume?.skills || '-' }}</p>
      <h4>教育经历</h4>
      <p v-for="(e, i) in resume.resume?.education || []" :key="'e' + i" class="text-muted">
        {{ e.school }} · {{ e.major }} · {{ e.degree }} · {{ e.start }}~{{ e.end }}
      </p>
      <h4>项目经历</h4>
      <p v-for="(p, i) in resume.resume?.projects || []" :key="'p' + i" class="text-muted">
        <b>{{ p.name }}</b>：{{ p.desc }}
      </p>
      <h4>工作经历</h4>
      <p v-for="(t, i) in resume.resume?.workExperiences || []" :key="'t' + i" class="text-muted">
        <b>{{ t.company }} {{ t.role }}</b>：{{ t.desc }}
      </p>
    </template>
    <template #footer>
      <el-button @click="resumeVisible = false">关闭</el-button>
    </template>
  </el-dialog>

  <!-- 安排面试 -->
  <el-dialog v-model="interviewVisible" title="安排面试" width="480px">
    <el-form label-width="90px">
      <el-form-item label="面试时间">
        <el-date-picker v-model="interviewForm.time" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择时间" style="width:100%" />
      </el-form-item>
      <el-form-item label="方式">
        <el-select v-model="interviewForm.type" style="width:100%">
          <el-option label="线上" value="online" />
          <el-option label="线下" value="offline" />
        </el-select>
      </el-form-item>
      <el-form-item label="轮次"><el-input v-model="interviewForm.round" /></el-form-item>
      <el-form-item label="地址/链接"><el-input v-model="interviewForm.address" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="interviewVisible = false">取消</el-button>
      <el-button type="primary" @click="submitInterview">确认安排</el-button>
    </template>
  </el-dialog>

  <!-- 发放 Offer -->
  <el-dialog v-model="offerVisible" title="发放 Offer" width="480px">
    <el-form label-width="90px">
      <el-form-item label="薪资"><el-input v-model="offerForm.salary" placeholder="如：12K * 14薪" /></el-form-item>
      <el-form-item label="说明"><el-input v-model="offerForm.description" type="textarea" :rows="3" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="offerVisible = false">取消</el-button>
      <el-button type="primary" @click="submitOffer">发放 Offer</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { useUiStore } from '../../store/ui'
import { recruiterStatusText, recruiterStatusType } from '../../utils/status'

const ui = useUiStore()
const list = ref([])
const loading = ref(false)
const active = ref('all')

const resumeVisible = ref(false)
const resume = ref(null)

const interviewVisible = ref(false)
const interviewForm = reactive({ applicationId: null, time: '', type: 'online', round: '第一轮', address: '' })

const offerVisible = ref(false)
const offerForm = reactive({ applicationId: null, salary: '', description: '' })

const tabs = computed(() => [
  { key: 'all', label: '全部', count: list.value.length },
  { key: 'pending', label: '待查看', count: list.value.filter((a) => a.status === 'pending').length },
  { key: 'viewed', label: '已查看', count: list.value.filter((a) => a.status === 'viewed').length },
  { key: 'shortlisted', label: '初选通过', count: list.value.filter((a) => a.status === 'shortlisted').length },
  { key: 'interview', label: '面试邀约', count: list.value.filter((a) => a.status === 'interview').length },
  { key: 'hired', label: '已录用', count: list.value.filter((a) => a.status === 'hired').length },
  { key: 'rejected', label: '未录用', count: list.value.filter((a) => a.status === 'rejected').length },
])

const stats = computed(() =>
  tabs.value.filter((t) => ['pending', 'shortlisted', 'interview', 'hired'].includes(t.key))
)

const filtered = computed(() => {
  if (active.value === 'all') return list.value
  return list.value.filter((a) => a.status === active.value)
})

async function load() {
  loading.value = true
  try {
    list.value = await request.get('/enterprise/applications')
  } finally {
    loading.value = false
  }
}

async function viewResume(row) {
  resume.value = await request.get(`/enterprise/students/${row.jobseekerId}/resume`)
  resumeVisible.value = true
  if (row.status === 'pending') {
    await request.put(`/enterprise/applications/${row.id}/status`, { status: 'viewed' })
    load()
  }
}

async function setStatus(row, status) {
  await request.put(`/enterprise/applications/${row.id}/status`, { status })
  ElMessage.success('已更新')
  load()
}

function openInterview(row) {
  interviewForm.applicationId = row.id
  interviewForm.time = ''
  interviewForm.type = 'online'
  interviewForm.round = '第一轮'
  interviewForm.address = ''
  interviewVisible.value = true
}

async function submitInterview() {
  await request.post('/enterprise/interviews', {
    applicationId: interviewForm.applicationId,
    time: interviewForm.time,
    type: interviewForm.type,
    round: interviewForm.round,
    address: interviewForm.address,
  })
  ElMessage.success('面试已安排，将通知求职者')
  interviewVisible.value = false
  load()
}

function openOffer(row) {
  offerForm.applicationId = row.id
  offerForm.salary = ''
  offerForm.description = ''
  offerVisible.value = true
}

async function submitOffer() {
  await request.post('/enterprise/offers', {
    applicationId: offerForm.applicationId,
    salary: offerForm.salary,
    description: offerForm.description,
  })
  ElMessage.success('Offer 已发放')
  offerVisible.value = false
  load()
}

function goJobs() {
  ui.setActive('jobs')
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
.avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  background: linear-gradient(135deg, #e8f0ff, #dbe7ff);
  color: var(--el-color-primary);
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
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
.name {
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
.meta .job {
  color: #3a4457;
  font-weight: 500;
}
.salary {
  color: #f56c6c;
  font-weight: 600;
}
.time {
  margin-top: 6px;
  font-size: 12px;
  color: #a0a8b8;
}
.actions {
  flex-shrink: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  justify-content: flex-end;
  max-width: 380px;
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
.text-muted {
  color: #7b8496;
}
@media (max-width: 1100px) {
  .app-page {
    grid-template-columns: 1fr;
  }
  .stat-row {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
