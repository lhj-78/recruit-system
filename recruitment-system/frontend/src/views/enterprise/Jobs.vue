<template>
  <div>
    <el-alert v-if="!isApproved" title="企业尚未通过认证，认证通过后才能发布职位。" type="warning" show-icon :closable="false" class="mb16" />
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>职位管理</span>
          <el-button type="primary" size="small" @click="openForm()">+ 新建职位</el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading" empty-text="暂无职位">
        <el-table-column prop="title" label="职位" min-width="160" />
        <el-table-column label="薪资" width="110">
          <template #default="{ row }">{{ row.salary || '面议' }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="120" />
        <el-table-column label="学历" width="100">
          <template #default="{ row }">{{ row.education || '不限' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="applyCount" label="投递数" width="90" />
        <el-table-column label="操作" width="230">
          <template #default="{ row }">
            <el-button size="small" @click="openForm(row)">编辑</el-button>
            <el-button v-if="row.status === 'published'" size="small" type="warning" @click="setStatus(row, 'unpublished')">下架</el-button>
            <el-button v-if="['draft', 'unpublished'].includes(row.status)" size="small" type="success" @click="setStatus(row, 'pending')">提交审核</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑职位' : '新建职位'" width="560px">
      <el-form label-width="90px">
        <el-form-item label="职位标题" required><el-input v-model="form.title" /></el-form-item>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="类别"><el-input v-model="form.category" placeholder="如：技术研发" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="薪资"><el-input v-model="form.salary" placeholder="如：10-15K" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="地点"><el-input v-model="form.location" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学历要求">
            <el-select v-model="form.education" placeholder="不限" clearable style="width:100%">
              <el-option v-for="e in ['不限', '大专', '本科', '硕士', '博士']" :key="e" :label="e" :value="e" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="招聘人数"><el-input-number v-model="form.headcount" :min="1" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="岗位职责"><el-input v-model="form.responsibilities" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="任职要求"><el-input v-model="form.requirements" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button v-if="!form.id" @click="save('draft')">存为草稿</el-button>
        <el-button type="primary" @click="save('pending')">{{ form.id ? '保存并提交审核' : '提交审核' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { statusText, statusType } from '../../utils/status'
import { useUserStore } from '../../store/user'

const store = useUserStore()
const isApproved = computed(() => store.user?.company?.verified === 'approved')
const list = ref([])
const loading = ref(false)
const formVisible = ref(false)
const form = reactive({ id: null, title: '', category: '', salary: '', location: '', education: '', headcount: 1, responsibilities: '', requirements: '' })

function openForm(row) {
  Object.assign(form, {
    id: row?.id || null,
    title: row?.title || '',
    category: row?.category || '',
    salary: row?.salary || '',
    location: row?.location || '',
    education: row?.education || '',
    headcount: row?.headcount || 1,
    responsibilities: row?.responsibilities || '',
    requirements: row?.requirements || '',
  })
  formVisible.value = true
}

async function load() {
  loading.value = true
  try {
    list.value = await request.get('/enterprise/jobs')
  } finally {
    loading.value = false
  }
}

async function save(status) {
  const payload = {
    title: form.title, category: form.category, salary: form.salary, location: form.location, education: form.education,
    headcount: form.headcount, responsibilities: form.responsibilities, requirements: form.requirements, status,
  }
  if (form.id) await request.put(`/jobs/${form.id}`, payload)
  else await request.post('/jobs', payload)
  ElMessage.success('已保存')
  formVisible.value = false
  load()
}

async function setStatus(row, status) {
  await request.put(`/jobs/${row.id}/status`, { status })
  ElMessage.success('操作成功')
  load()
}

onMounted(load)
</script>
