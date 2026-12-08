<template>
  <el-card>
    <template #header>职位审核</template>
    <el-table :data="list" v-loading="loading" empty-text="暂无职位">
      <el-table-column prop="title" label="职位" min-width="160" />
      <el-table-column prop="companyName" label="企业" min-width="160" />
      <el-table-column label="薪资" width="110">
        <template #default="{ row }">{{ row.salary || '面议' }}</template>
      </el-table-column>
      <el-table-column prop="location" label="地点" width="120" />
      <el-table-column prop="applyCount" label="投递数" width="90" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button v-if="row.status === 'pending'" size="small" type="success" @click="verify(row.id, 'published')">通过</el-button>
          <el-button v-if="row.status === 'pending'" size="small" type="danger" @click="verify(row.id, 'rejected')">拒绝</el-button>
          <el-button v-if="row.status === 'published'" size="small" type="warning" @click="verify(row.id, 'unpublished')">下架</el-button>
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
    list.value = await request.get('/admin/jobs')
  } finally {
    loading.value = false
  }
}

async function verify(id, status) {
  await request.put(`/admin/jobs/${id}/status`, { status })
  ElMessage.success('已处理')
  load()
}

onMounted(load)
</script>
