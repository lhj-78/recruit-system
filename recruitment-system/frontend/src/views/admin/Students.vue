<template>
  <el-card>
    <template #header>求职者管理（{{ list.length }}）</template>
    <el-table :data="list" v-loading="loading" empty-text="暂无求职者">
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column label="学校" width="160">
        <template #default="{ row }">{{ row.jobseeker?.school || '-' }}</template>
      </el-table-column>
      <el-table-column label="专业" min-width="150">
        <template #default="{ row }">{{ row.jobseeker?.major || '-' }}</template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="160" />
      <el-table-column prop="applyCount" label="投递数" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button :type="row.status === 'active' ? 'danger' : 'success'" size="small" @click="toggle(row)">
            {{ row.status === 'active' ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { statusText, statusType } from '../../utils/status'

const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    list.value = await request.get('/admin/students')
  } finally {
    loading.value = false
  }
}

async function toggle(row) {
  const status = row.status === 'active' ? 'disabled' : 'active'
  await request.put(`/admin/students/${row.id}/status`, { status })
  ElMessage.success('已更新')
  load()
}

onMounted(load)
</script>
