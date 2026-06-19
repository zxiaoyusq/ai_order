<template>
  <div>
    <h2>工程师工作台</h2>
    <el-row :gutter="16">
      <el-col :span="6"><el-card><div class="muted">我的服务</div><div style="font-size:28px;font-weight:700;">{{ stats.service }}</div></el-card></el-col>
      <el-col :span="6"><el-card><div class="muted">我的报价</div><div style="font-size:28px;font-weight:700;">{{ stats.quote }}</div></el-card></el-col>
      <el-col :span="6"><el-card><div class="muted">我的订单</div><div style="font-size:28px;font-weight:700;">{{ stats.order }}</div></el-card></el-col>
      <el-col :span="6">
        <el-card>
          <div class="muted">快速操作</div>
          <el-button type="primary" style="margin-top:8px;" @click="$router.push('/dev/services/create')">发布服务</el-button>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:16px;">
      <h3>欢迎使用</h3>
      <p>从左侧导航开始：完善个人主页 → 发布服务包 → 浏览需求大厅 → 提交报价 → 等待需求方接受 → 开发交付。</p>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { serviceApi } from '@/api/service'
import { quoteApi } from '@/api/quote'
import { orderApi } from '@/api/order'

const stats = reactive({ service: 0, quote: 0, order: 0 })

onMounted(async () => {
  const [s, q, o] = await Promise.all([
    serviceApi.listMine({ page: 1, pageSize: 1 }),
    quoteApi.listForDeveloper({ page: 1, pageSize: 1 }),
    orderApi.listDeveloper({ page: 1, pageSize: 1 })
  ])
  stats.service = s.total
  stats.quote = q.total
  stats.order = o.total
})
</script>
