<template>
  <el-card>
    <template #header>Offer 管理</template>
    <el-table :data="list" v-loading="loading" empty-text="暂无已发放的 Offer">
      <el-table-column prop="studentName" label="候选人" width="120" />
      <el-table-column prop="jobTitle" label="职位" min-width="160" />
      <el-table-column label="薪资" width="120">
        <template #default="{ row }">{{ row.salary || '面议' }}</template>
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

onMounted(async () => {
  loading.value = true
  try {
    list.value = await request.get('/enterprise/offers')
  } finally {
    loading.value = false
  }
})
</script>
