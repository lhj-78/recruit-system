<template>
  <div class="job-page">
    <div class="job-main">
      <!-- 搜索栏 -->
      <el-card class="search-card" shadow="never">
        <div class="search-hint">试试搜索：职位名称、企业名称或关键词</div>
        <div class="search-row">
          <el-input
            v-model="filters.query"
            size="large"
            placeholder="搜索职位名称 / 企业名称"
            clearable
            @keyup.enter="search"
            @clear="search"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" @click="search">
            <el-icon style="margin-right:4px"><Search /></el-icon>搜索
          </el-button>
        </div>
      </el-card>

      <!-- 筛选栏 -->
      <el-card class="filter-card" shadow="never">
        <div class="filter-grid">
          <div class="filter-field">
            <label>工作地点</label>
            <el-select v-model="filters.location" placeholder="不限" clearable @change="search">
              <el-option v-for="l in options.locations" :key="l" :label="l" :value="l" />
            </el-select>
          </div>
          <div class="filter-field">
            <label>职位类型</label>
            <el-select v-model="filters.category" placeholder="不限" clearable @change="search">
              <el-option v-for="c in options.categories" :key="c" :label="c" :value="c" />
            </el-select>
          </div>
          <div class="filter-field">
            <label>学历要求</label>
            <el-select v-model="filters.education" placeholder="不限" clearable @change="search">
              <el-option v-for="e in options.educations" :key="e" :label="e" :value="e" />
            </el-select>
          </div>
          <div class="filter-field">
            <label>薪资待遇</label>
            <el-select v-model="filters.salary" placeholder="不限" clearable @change="search">
              <el-option v-for="s in options.salaries" :key="s" :label="s" :value="s" />
            </el-select>
          </div>
        </div>
      </el-card>

      <!-- 结果 -->
      <div class="result-wrap">
        <div class="result-head">
          <span class="result-title">找到 <b>{{ total }}</b> 个符合条件的职位</span>
          <el-button link type="primary" @click="reset">
            <el-icon style="margin-right:4px"><RefreshRight /></el-icon>重置筛选
          </el-button>
        </div>

        <div class="job-grid" v-loading="loading">
          <el-empty v-if="!loading && !list.length" description="暂无符合条件的职位" />
          <div v-for="j in list" :key="j.id" class="job-card" @click="openDetail(j)">
            <div class="job-card-head">
              <span class="job-title">{{ j.title }}</span>
              <span class="job-company-inline">{{ j.companyName }}</span>
            </div>
            <div class="job-chips">
              <span v-if="j.category">{{ j.category }}</span>
              <span v-if="j.experience">{{ j.experience }}</span>
              <span>{{ j.education || '学历不限' }}</span>
              <span>招 {{ j.headcount }} 人</span>
            </div>
            <div class="job-salary">{{ j.salary || '面议' }}</div>
            <div class="job-meta">
              <el-icon><Location /></el-icon>
              <span>{{ j.location || '地点不限' }}</span>
            </div>
            <div class="job-meta">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ j.companyName }}</span>
            </div>
          </div>
        </div>

        <div class="pager">
          <el-pagination
            background
            layout="total, prev, pager, next"
            :current-page="page"
            :page-size="size"
            :total="total"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <!-- 右侧栏 -->
    <aside class="job-side">
      <el-card shadow="never" class="side-card">
        <template #header>热门标签</template>
        <div class="tag-cloud">
          <span v-for="c in options.categories" :key="'c' + c" class="tag-chip" @click="pickCategory(c)">{{ c }}</span>
          <span v-for="l in options.locations" :key="'l' + l" class="tag-chip" @click="pickLocation(l)">{{ l }}</span>
          <span v-if="!options.categories.length && !options.locations.length" class="text-muted">暂无标签</span>
        </div>
      </el-card>

      <el-card shadow="never" class="side-card">
        <template #header>推荐企业</template>
        <div v-for="c in companies" :key="c.name" class="company-row">
          <div class="company-logo">{{ c.name.slice(0, 1) }}</div>
          <div>
            <div class="company-name">{{ c.name }}</div>
            <div class="company-sub">{{ c.count }} 个在招职位</div>
          </div>
        </div>
        <div v-if="!companies.length" class="text-muted" style="font-size:13px">暂无企业</div>
      </el-card>
    </aside>

    <el-dialog v-model="detailVisible" :title="current?.title" width="640px">
      <template v-if="current">
        <div class="text-muted">{{ current.companyName }}</div>
        <div class="salary" style="font-size:20px;margin:6px 0">{{ current.salary || '面议' }}</div>
        <el-descriptions :column="2" border class="mt16">
          <el-descriptions-item label="类别">{{ current.category || '-' }}</el-descriptions-item>
          <el-descriptions-item label="地点">{{ current.location || '-' }}</el-descriptions-item>
          <el-descriptions-item label="学历要求">{{ current.education || '不限' }}</el-descriptions-item>
          <el-descriptions-item label="招聘人数">{{ current.headcount }} 人</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ current.createdAt }}</el-descriptions-item>
        </el-descriptions>
        <h4>岗位职责</h4>
        <p style="line-height:1.8;color:#444">{{ current.responsibilities || '-' }}</p>
        <h4>任职要求</h4>
        <p style="line-height:1.8;color:#444">{{ current.requirements || '-' }}</p>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="openApply">立即投递</el-button>
      </template>
    </el-dialog>

    <!-- 选择简历投递 -->
    <el-dialog v-model="resumeVisible" title="选择要投递的简历" width="520px">
      <el-radio-group v-model="selectedResumeId" class="resume-select">
        <el-radio
          v-for="r in resumes"
          :key="r.id"
          :value="r.id"
          class="resume-option"
        >
          <div class="resume-option-main">
            <span class="resume-option-name">{{ r.realName || '未命名简历' }}</span>
            <span class="resume-option-meta">{{ r.school || '未填写学校' }} · {{ r.major || '未填写专业' }}</span>
            <span class="resume-option-time">更新于 {{ r.updatedAt || r.createdAt || '-' }}</span>
          </div>
          <el-tag v-if="r.defaultFlag === 1" size="small" type="success" effect="plain">默认</el-tag>
        </el-radio>
      </el-radio-group>
      <el-empty v-if="!resumes.length" description="暂无简历，请先创建简历" />
      <template #footer>
        <el-button @click="resumeVisible = false">取消</el-button>
        <el-button v-if="!resumes.length" type="primary" @click="goCreateResume">去创建简历</el-button>
        <el-button v-else type="primary" :loading="applying" @click="submitApply">确认投递</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { useUiStore } from '../../store/ui'

const list = ref([])
const allJobs = ref([])
const loading = ref(false)
const applying = ref(false)
const detailVisible = ref(false)
const current = ref(null)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const ui = useUiStore()
const resumeVisible = ref(false)
const resumes = ref([])
const selectedResumeId = ref(null)

const filters = reactive({ query: '', location: '', category: '', education: '', salary: '' })
const options = reactive({ locations: [], categories: [], educations: ['不限', '大专', '本科', '硕士', '博士'], salaries: [] })

const companies = computed(() => {
  const map = new Map()
  allJobs.value.forEach((j) => {
    if (!j.companyName) return
    map.set(j.companyName, (map.get(j.companyName) || 0) + 1)
  })
  return [...map.entries()].map(([name, count]) => ({ name, count })).slice(0, 4)
})

function buildParams() {
  const p = new URLSearchParams()
  if (filters.query) p.set('query', filters.query)
  if (filters.location) p.set('location', filters.location)
  if (filters.category) p.set('category', filters.category)
  if (filters.education) p.set('education', filters.education)
  if (filters.salary) p.set('salary', filters.salary)
  p.set('page', page.value)
  p.set('size', size.value)
  const s = p.toString()
  return s ? '?' + s : ''
}

async function load() {
  loading.value = true
  try {
    const data = await request.get('/jobs' + buildParams())
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

function handlePageChange(p) {
  page.value = p
  load()
}

function reset() {
  Object.assign(filters, { query: '', location: '', category: '', education: '', salary: '' })
  page.value = 1
  load()
}

function pickCategory(c) {
  filters.category = filters.category === c ? '' : c
  search()
}

function pickLocation(l) {
  filters.location = filters.location === l ? '' : l
  search()
}

function openDetail(j) {
  current.value = j
  detailVisible.value = true
}

async function openApply() {
  try {
    resumes.value = await request.get('/resumes')
  } catch (e) {
    resumes.value = []
  }
  const def = resumes.value.find((r) => r.defaultFlag === 1) || resumes.value[0]
  selectedResumeId.value = def ? def.id : null
  detailVisible.value = false
  resumeVisible.value = true
}

async function submitApply() {
  if (!selectedResumeId.value) {
    ElMessage.warning('请先选择一份简历')
    return
  }
  applying.value = true
  try {
    await request.post(`/jobs/${current.value.id}/apply`, { resumeId: selectedResumeId.value })
    ElMessage.success('投递成功')
    resumeVisible.value = false
  } finally {
    applying.value = false
  }
}

function goCreateResume() {
  resumeVisible.value = false
  ui.setActive('resume')
}

onMounted(async () => {
  const all = await request.get('/jobs?page=1&size=1000')
  allJobs.value = all.records || []
  options.locations = [...new Set(allJobs.value.map((j) => j.location).filter(Boolean))]
  options.categories = [...new Set(allJobs.value.map((j) => j.category).filter(Boolean))]
  options.salaries = [...new Set(allJobs.value.map((j) => j.salary).filter(Boolean))]
  const edu = [...new Set(allJobs.value.map((j) => j.education).filter(Boolean))]
  options.educations = [...new Set([...options.educations, ...edu])]
  await load()
})
</script>

<style scoped>
.job-page { display: flex; gap: 20px; align-items: flex-start; }
.job-main { flex: 1; min-width: 0; }

.search-card { margin-bottom: 20px; }
.search-hint { font-size: 12px; color: #8a94a6; margin-bottom: 12px; }
.search-row { display: flex; gap: 12px; }
.search-row :deep(.el-input) { flex: 1; }
.search-row :deep(.el-input__wrapper) { background: #f7f9fc; box-shadow: none; border: 1px solid #e8edf5; }
.search-row :deep(.el-input__wrapper.is-focus) { background: #fff; border-color: #2f6bff; box-shadow: 0 0 0 3px rgba(47, 107, 255, 0.12); }

.filter-card { margin-bottom: 20px; }
.filter-grid { display: flex; flex-wrap: wrap; gap: 18px; }
.filter-field { display: flex; flex-direction: column; gap: 8px; width: 200px; }
.filter-field label { font-size: 13px; color: #8a94a6; }
.filter-field :deep(.el-select) { width: 100%; }
.filter-field :deep(.el-select__selection) { flex-wrap: nowrap; min-width: 0; }
.filter-field :deep(.el-select__selected-item) {
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}
.filter-field :deep(.el-select__wrapper) { background: #f7f9fc; box-shadow: none; border: 1px solid #e8edf5; }
.filter-field :deep(.el-select__wrapper.is-focused) { background: #fff; border-color: #2f6bff; box-shadow: 0 0 0 3px rgba(47, 107, 255, 0.12); }

.result-head {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 14px; font-size: 14px; color: #5a6577;
}
.result-title {
  display: flex; align-items: center; font-size: 16px; font-weight: 700; color: #1f2733;
}
.result-title::before {
  content: ''; width: 3px; height: 16px; border-radius: 2px;
  background: #2f6bff; margin-right: 10px;
}
.result-head b { color: #2f6bff; font-size: 18px; margin: 0 3px; }

.job-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  min-height: 320px;
}
.job-card {
  background: #fff; border: 1px solid #eef0f4; border-radius: 8px;
  padding: 16px 18px; cursor: pointer; transition: box-shadow 0.18s, transform 0.18s, border-color 0.18s;
}
.job-card:hover {
  border-color: #dfe6f3; box-shadow: 0 6px 18px rgba(23, 43, 84, 0.08);
  transform: translateY(-2px);
}
.job-card-head {
  display: flex; align-items: center; justify-content: space-between; gap: 10px;
}
.job-title {
  font-size: 15px; font-weight: 700; color: #1a9c5b;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.job-company-inline {
  font-size: 12px; color: #9aa3b2; flex-shrink: 0; max-width: 45%;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.job-chips { display: flex; flex-wrap: wrap; gap: 6px; margin: 10px 0 12px; }
.job-chips span {
  font-size: 12px; line-height: 20px; color: #3b7bfa;
  background: #f2f7ff; border: 1px solid #e5eeff;
  padding: 0 8px; border-radius: 4px;
}
.job-salary { font-size: 16px; font-weight: 700; color: #fa5151; }
.job-meta {
  display: flex; align-items: center; gap: 6px;
  margin-top: 8px; font-size: 12px; color: #8a94a6;
}
.job-meta .el-icon { font-size: 13px; color: #b3bccb; flex-shrink: 0; }
.job-meta span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.pager { display: flex; justify-content: center; margin-top: 20px; }

.job-side { width: 264px; flex-shrink: 0; }
.side-card { margin-bottom: 20px; }
.side-card :deep(.el-card__body) { padding: 16px 20px; }
.tag-cloud { display: flex; flex-wrap: wrap; gap: 8px; }
.tag-chip {
  font-size: 12px; color: #2f6bff; background: #eef4ff;
  padding: 5px 10px; border-radius: 6px; cursor: pointer; transition: 0.15s;
}
.tag-chip:hover { background: #2f6bff; color: #fff; }

.company-row { display: flex; align-items: center; gap: 12px; padding: 12px 0; }
.company-row + .company-row { border-top: 1px solid #f4f6fa; }
.company-logo {
  width: 40px; height: 40px; border-radius: 50%; flex-shrink: 0;
  background: #e64340; color: #fff; font-weight: 700; font-size: 16px;
  display: flex; align-items: center; justify-content: center;
}
.company-name {
  font-size: 13px; font-weight: 600; color: #1f2733;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.company-sub { font-size: 12px; color: #8a94a6; margin-top: 3px; }

.resume-select {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.resume-select :deep(.el-radio) {
  height: auto;
  align-items: flex-start;
  padding: 12px 14px;
  border: 1px solid #edf1f7;
  border-radius: 10px;
  margin-right: 0;
  white-space: normal;
}
.resume-select :deep(.el-radio.is-checked) {
  border-color: #2f6bff;
  background: #f6f9ff;
}
.resume-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  width: 100%;
}
.resume-option-main {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.resume-option-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2733;
}
.resume-option-meta {
  font-size: 13px;
  color: #5a6577;
}
.resume-option-time {
  font-size: 12px;
  color: #a0a8b8;
}

@media (max-width: 960px) {
  .job-side { display: none; }
}
</style>
