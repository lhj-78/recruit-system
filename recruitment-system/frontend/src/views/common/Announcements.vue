<template>
  <el-card>
    <template #header>公告</template>
    <el-empty v-if="!list.length" description="暂无公告" />
    <div v-for="(a, i) in list" :key="a.id">
      <h3 style="margin:0">{{ a.title }}</h3>
      <div class="text-muted" style="font-size:12px;margin:4px 0">{{ a.createdAt }}</div>
      <p style="line-height:1.8;color:#444">{{ a.content }}</p>
      <el-divider v-if="i < list.length - 1" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'

const list = ref([])

onMounted(async () => {
  list.value = await request.get('/announcements')
})
</script>
