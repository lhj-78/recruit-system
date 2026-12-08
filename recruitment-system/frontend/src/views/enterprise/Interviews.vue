<template>
  <el-card>
    <template #header>面试管理</template>
    <el-table :data="list" v-loading="loading" empty-text="暂无面试安排">
      <el-table-column prop="studentName" label="候选人" width="120" />
      <el-table-column prop="jobTitle" label="职位" min-width="160" />
      <el-table-column label="时间" width="170">
        <template #default="{ row }">{{ row.interviewTime || '-' }}</template>
      </el-table-column>
      <el-table-column label="方式" width="90">
        <template #default="{ row }">{{ typeText(row.type) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'
import { statusText, statusType } from '../../utils/status'

const list = ref([])
const loading = ref(false)

function typeText(t) {
  return { online: '线上', offline: '线下' }[t] || t || '-'
}

onMounted(async () => {
  loading.value = true
  try {
    list.value = await request.get('/enterprise/interviews')
  } finally {
    loading.value = false
  }
})
</script>
