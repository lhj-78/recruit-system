<template>
  <div class="resume-page">
    <div class="page-head">
      <h2 class="page-title">我的简历</h2>
      <el-button type="primary" @click="openCreate">
        <el-icon style="margin-right:4px"><Plus /></el-icon>创建新简历
      </el-button>
    </div>

    <div v-loading="loading" class="card-grid">
      <div v-for="r in list" :key="r.id" class="resume-card">
        <div v-if="r.defaultFlag === 1" class="ribbon">默认</div>
        <div class="card-body">
          <div class="avatar">{{ r.name || r.realName || '简' }}</div>
          <div class="identity">
            <div class="name">{{ r.realName || '未命名' }}</div>
            <div class="contact">{{ r.email || '未填写邮箱' }}</div>
            <div class="contact">{{ r.phone || '未填写电话' }}</div>
          </div>
          <div class="status-line">
            最近更新：{{ r.updatedAt || r.createdAt || '-' }}
          </div>
        </div>
        <div class="card-actions">
          <el-button size="small" type="primary" plain @click="openPreview(r)">预览</el-button>
          <el-button size="small" type="success" plain @click="openEdit(r)">编辑</el-button>
          <el-button v-if="r.defaultFlag !== 1" size="small" @click="setDefault(r)">设为默认</el-button>
          <el-button size="small" type="danger" plain @click="remove(r)">删除</el-button>
        </div>
      </div>

      <div class="resume-card add-card" @click="openCreate">
        <div class="add-inner">
          <div class="add-icon"><el-icon><Plus /></el-icon></div>
          <div class="add-text">创建新简历</div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && !list.length" description="还没有简历，点击右上角创建" />

    <!-- 编辑弹窗 -->
    <el-dialog
      v-model="editorVisible"
      :title="editingId ? '编辑简历' : '创建简历'"
      width="760px"
      top="4vh"
      destroy-on-close
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-form label-width="90px">
            <el-row :gutter="16">
              <el-col :span="24"><el-form-item label="简历名称"><el-input v-model="form.name" placeholder="如：校招-后端开发" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="真实姓名"><el-input v-model="form.realName" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="性别"><el-input v-model="form.gender" placeholder="男 / 女" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="联系邮箱"><el-input v-model="form.email" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="现居城市"><el-input v-model="form.currentCity" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="最高学历"><el-input v-model="form.educationLevel" placeholder="如：本科" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="毕业院校"><el-input v-model="form.school" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="专业"><el-input v-model="form.major" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="毕业年份"><el-input v-model="form.graduationYear" placeholder="如：2026" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="工作年限"><el-input-number v-model="form.workYears" :min="0" style="width:100%" /></el-form-item></el-col>
            </el-row>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="求职意向" name="intention">
          <el-form label-width="90px">
            <el-row :gutter="16">
              <el-col :span="8"><el-form-item label="意向岗位"><el-input v-model="form.intention.jobType" /></el-form-item></el-col>
              <el-col :span="8"><el-form-item label="意向城市"><el-input v-model="form.intention.city" /></el-form-item></el-col>
              <el-col :span="8"><el-form-item label="意向薪资"><el-input v-model="form.intention.salary" placeholder="如：10-15K" /></el-form-item></el-col>
            </el-row>
            <el-form-item label="技能特长">
              <el-input v-model="form.skills" placeholder="如：Java、Spring Boot、MySQL" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="工作经历" name="work">
          <div v-for="(t, i) in form.workExperiences" :key="'w' + i" class="exp-block">
            <div class="exp-head">
              <span>工作经历 {{ i + 1 }}</span>
              <el-button type="danger" link @click="form.workExperiences.splice(i, 1)">删除</el-button>
            </div>
            <el-row :gutter="16">
              <el-col :span="12"><el-form-item label="公司"><el-input v-model="t.company" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="岗位"><el-input v-model="t.role" /></el-form-item></el-col>
            </el-row>
            <el-form-item label="描述"><el-input v-model="t.desc" type="textarea" :rows="2" /></el-form-item>
          </div>
          <el-button type="primary" link @click="addWork">+ 添加工作经历</el-button>
        </el-tab-pane>

        <el-tab-pane label="项目经历" name="project">
          <div v-for="(p, i) in form.projects" :key="'p' + i" class="exp-block">
            <div class="exp-head">
              <span>项目经历 {{ i + 1 }}</span>
              <el-button type="danger" link @click="form.projects.splice(i, 1)">删除</el-button>
            </div>
            <el-row :gutter="16">
              <el-col :span="12"><el-form-item label="项目名称"><el-input v-model="p.name" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="项目角色"><el-input v-model="p.role" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="开始时间"><el-input v-model="p.start" placeholder="如：2022-03" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="结束时间"><el-input v-model="p.end" placeholder="如：2023-12" /></el-form-item></el-col>
            </el-row>
            <el-form-item label="项目描述"><el-input v-model="p.desc" type="textarea" :rows="3" /></el-form-item>
          </div>
          <el-button type="primary" link @click="addProject">+ 添加项目经历</el-button>
        </el-tab-pane>

        <el-tab-pane label="教育经历" name="education">
          <div v-for="(e, i) in form.education" :key="'e' + i" class="exp-block">
            <div class="exp-head">
              <span>教育经历 {{ i + 1 }}</span>
              <el-button type="danger" link @click="form.education.splice(i, 1)">删除</el-button>
            </div>
            <el-row :gutter="16">
              <el-col :span="12"><el-form-item label="学校"><el-input v-model="e.school" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="专业"><el-input v-model="e.major" /></el-form-item></el-col>
              <el-col :span="8"><el-form-item label="学历"><el-input v-model="e.degree" placeholder="如：本科" /></el-form-item></el-col>
              <el-col :span="8"><el-form-item label="开始"><el-input v-model="e.start" placeholder="如：2022-09" /></el-form-item></el-col>
              <el-col :span="8"><el-form-item label="结束"><el-input v-model="e.end" placeholder="如：2026-06" /></el-form-item></el-col>
            </el-row>
          </div>
          <el-button type="primary" link @click="addEducation">+ 添加教育经历</el-button>
        </el-tab-pane>

        <el-tab-pane label="自我评价" name="evaluation">
          <el-form label-width="90px">
            <el-form-item label="自我评价">
              <el-input v-model="form.selfEvaluation" type="textarea" :rows="6" placeholder="介绍一下你的优势与特点" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <template #footer>
        <el-button @click="editorVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 预览弹窗 -->
    <el-dialog v-model="previewVisible" title="简历预览" width="640px">
      <template v-if="preview">
        <div class="preview-head">
          <div class="preview-name">{{ preview.realName || '未命名' }}</div>
          <div class="preview-contact">{{ preview.phone || '-' }} · {{ preview.email || '-' }} · {{ preview.currentCity || '' }}</div>
        </div>
        <h4>基本信息</h4>
        <p>{{ preview.gender || '-' }} / {{ preview.educationLevel || '-' }} / {{ preview.school || '-' }} / {{ preview.major || '-' }} / {{ preview.graduationYear || '-' }}</p>
        <h4>求职意向</h4>
        <p>{{ preview.intention?.jobType || '-' }} · {{ preview.intention?.city || '-' }} · {{ preview.intention?.salary || '-' }}</p>
        <h4>技能特长</h4>
        <p>{{ preview.skills || '-' }}</p>
        <h4>工作经历</h4>
        <p v-for="(t, i) in preview.workExperiences || []" :key="'w' + i">
          <b>{{ t.company }} {{ t.role }}</b>：{{ t.desc }}
        </p>
        <p v-if="!(preview.workExperiences || []).length">-</p>
        <h4>项目经历</h4>
        <p v-for="(p, i) in preview.projects || []" :key="'p' + i">
          <b>{{ p.name }}（{{ p.role }}）</b>：{{ p.desc }}
        </p>
        <p v-if="!(preview.projects || []).length">-</p>
        <h4>教育经历</h4>
        <p v-for="(e, i) in preview.education || []" :key="'e' + i">
          {{ e.school }} · {{ e.major }} · {{ e.degree }} · {{ e.start }}~{{ e.end }}
        </p>
        <p v-if="!(preview.education || []).length">-</p>
        <h4>自我评价</h4>
        <p>{{ preview.selfEvaluation || '-' }}</p>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'
import { useUserStore } from '../../store/user'

const store = useUserStore()
const list = ref([])
const loading = ref(false)
const saving = ref(false)

const editorVisible = ref(false)
const previewVisible = ref(false)
const activeTab = ref('basic')
const editingId = ref(null)
const preview = ref(null)

const form = reactive(emptyForm())

function emptyForm() {
  const u = store.user || {}
  return {
    name: '',
    publicFlag: 1,
    realName: u.name || '',
    gender: '',
    phone: u.phone || '',
    email: u.email || '',
    currentCity: '',
    educationLevel: '',
    school: '',
    major: '',
    graduationYear: '',
    workYears: 0,
    intention: { jobType: '', city: '', salary: '' },
    skills: '',
    selfEvaluation: '',
    education: [],
    projects: [],
    workExperiences: [],
  }
}

function resetForm() {
  Object.assign(form, emptyForm())
}

function fillForm(r) {
  form.name = r.name || ''
  form.publicFlag = r.publicFlag === 1 ? 1 : 0
  form.realName = r.realName || ''
  form.gender = r.gender || ''
  form.phone = r.phone || ''
  form.email = r.email || ''
  form.currentCity = r.currentCity || ''
  form.educationLevel = r.educationLevel || ''
  form.school = r.school || ''
  form.major = r.major || ''
  form.graduationYear = r.graduationYear || ''
  form.workYears = r.workYears || 0
  form.intention = {
    jobType: r.intention?.jobType || '',
    city: r.intention?.city || '',
    salary: r.intention?.salary || '',
  }
  form.skills = r.skills || ''
  form.selfEvaluation = r.selfEvaluation || ''
  form.education = (r.education || []).map((x) => ({ ...x }))
  form.projects = (r.projects || []).map((x) => ({ ...x }))
  form.workExperiences = (r.workExperiences || []).map((x) => ({ ...x }))
}

function addWork() { form.workExperiences.push({ company: '', role: '', desc: '' }) }
function addProject() { form.projects.push({ name: '', role: '', start: '', end: '', desc: '' }) }
function addEducation() { form.education.push({ school: '', major: '', degree: '', start: '', end: '' }) }

async function load() {
  loading.value = true
  try {
    list.value = await request.get('/resumes')
  } finally {
    loading.value = false
  }
}

function nextName() {
  const nums = list.value
    .map((r) => (r.name || '').match(/^简历(\d+)$/))
    .filter(Boolean)
    .map((m) => parseInt(m[1], 10))
  const max = nums.length ? Math.max(...nums) : 0
  return '简历' + (max + 1)
}

function openCreate() {
  editingId.value = null
  resetForm()
  form.name = nextName()
  activeTab.value = 'basic'
  editorVisible.value = true
}

function openEdit(r) {
  editingId.value = r.id
  resetForm()
  fillForm(r)
  activeTab.value = 'basic'
  editorVisible.value = true
}

function openPreview(r) {
  preview.value = r
  previewVisible.value = true
}

async function save() {
  saving.value = true
  try {
    const payload = {
      name: form.name,
      publicFlag: form.publicFlag,
      realName: form.realName,
      gender: form.gender,
      phone: form.phone,
      email: form.email,
      currentCity: form.currentCity,
      educationLevel: form.educationLevel,
      school: form.school,
      major: form.major,
      graduationYear: form.graduationYear,
      workYears: form.workYears,
      intention: form.intention,
      skills: form.skills,
      selfEvaluation: form.selfEvaluation,
      education: form.education,
      projects: form.projects,
      workExperiences: form.workExperiences,
    }
    if (editingId.value) {
      await request.put(`/resumes/${editingId.value}`, payload)
    } else {
      await request.post('/resumes', payload)
    }
    ElMessage.success('简历已保存')
    editorVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(r) {
  await ElMessageBox.confirm('确认删除该简历？此操作不可恢复。', '提示', { type: 'warning' })
  await request.delete(`/resumes/${r.id}`)
  ElMessage.success('已删除')
  load()
}

async function setDefault(r) {
  await request.put(`/resumes/${r.id}/default`)
  ElMessage.success('已设为默认简历')
  load()
}

onMounted(load)
</script>

<style scoped>
.resume-page {
  padding: 4px 0;
}
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}
.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #1f2733;
}
.card-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  min-height: 120px;
}
.resume-card {
  position: relative;
  background: #fff;
  border: 1px solid #edf1f7;
  border-radius: 14px;
  padding: 18px;
  display: flex;
  flex-direction: column;
  transition: box-shadow 0.2s, transform 0.2s;
}
.resume-card:hover {
  box-shadow: 0 10px 24px rgba(31, 39, 51, 0.08);
  transform: translateY(-2px);
}
.ribbon {
  position: absolute;
  top: 12px;
  right: 12px;
  font-size: 12px;
  color: #fff;
  background: #2f6bff;
  padding: 3px 10px;
  border-radius: 10px;
}
.card-body {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  padding-top: 8px;
}
.avatar {
  width: 100%;
  height: 48px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #fff;
  color: #2f6bff;
  font-size: 17px;
  font-weight: 600;
  line-height: 1.15;
  word-break: break-all;
  text-align: center;
  padding: 4px 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}
.identity .name {
  font-size: 17px;
  font-weight: 700;
  color: #1f2733;
  display: flex;
  align-items: center;
  gap: 8px;
}
.contact {
  font-size: 13px;
  color: #8a94a6;
  margin-top: 3px;
}
.status-line {
  margin-top: 12px;
  font-size: 12px;
  color: #a0a8b8;
}
.card-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #f2f4f9;
}
.add-card {
  border: 1.5px dashed #c4cbd8;
  background: #fafbfd;
  cursor: pointer;
  align-items: center;
  justify-content: center;
}
.add-card:hover {
  border-color: #2f6bff;
  background: #f6f9ff;
}
.add-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #8a94a6;
}
.add-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: #eef4ff;
  color: #2f6bff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  margin-bottom: 10px;
}
.add-text {
  font-size: 14px;
}
.exp-block {
  border: 1px solid #edf1f7;
  border-radius: 10px;
  padding: 14px;
  margin-bottom: 12px;
}
.exp-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  font-weight: 600;
  color: #3a4457;
}
.preview-head {
  border-bottom: 1px solid #f0f2f7;
  padding-bottom: 12px;
  margin-bottom: 12px;
}
.preview-name {
  font-size: 20px;
  font-weight: 700;
  color: #1f2733;
}
.preview-contact {
  font-size: 13px;
  color: #8a94a6;
  margin-top: 4px;
}
h4 {
  margin: 14px 0 6px;
  color: #3a4457;
  font-size: 14px;
}
@media (max-width: 1100px) {
  .card-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 640px) {
  .card-grid {
    grid-template-columns: 1fr;
  }
}
</style>
