<template>
  <div>
    <div class="stat-cards">
      <div class="stat-card"><div class="num" style="color:#3b6ef5">{{ stats.enterprises }}</div><div class="lbl">入驻企业</div></div>
      <div class="stat-card"><div class="num" style="color:#3b6ef5">{{ stats.students }}</div><div class="lbl">注册求职者</div></div>
      <div class="stat-card"><div class="num">{{ stats.publishedJobs }}</div><div class="lbl">在招职位</div></div>
      <div class="stat-card"><div class="num">{{ stats.applications }}</div><div class="lbl">累计投递</div></div>
      <div class="stat-card"><div class="num" style="color:#16a34a">{{ stats.interviews }}</div><div class="lbl">面试安排</div></div>
      <div class="stat-card"><div class="num" style="color:#16a34a">{{ stats.hired }}</div><div class="lbl">已录用</div></div>
      <div class="stat-card"><div class="num" style="color:#f59e0b">{{ stats.pendingEnterprises }}</div><div class="lbl">待认证企业</div></div>
      <div class="stat-card"><div class="num" style="color:#f59e0b">{{ stats.pendingJobs }}</div><div class="lbl">待审核职位</div></div>
    </div>

    <el-card>
      <template #header>快捷入口</template>
      <el-space wrap>
        <el-button v-if="stats.pendingEnterprises" type="warning" @click="ui.setActive('enterprises')">处理企业认证（{{ stats.pendingEnterprises }}）</el-button>
        <el-button v-if="stats.pendingJobs" type="warning" @click="ui.setActive('jobs')">审核职位（{{ stats.pendingJobs }}）</el-button>
        <el-button type="primary" @click="ui.setActive('announcements')">发布公告</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'
import { useUiStore } from '../../store/ui'

const ui = useUiStore()
const stats = ref({})

onMounted(async () => {
  stats.value = await request.get('/admin/stats')
})
</script>
