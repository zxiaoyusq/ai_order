<template>
  <div>
    <h2>需求方工作台</h2>
    <el-row :gutter="16">
      <el-col :span="6"><el-card><div class="muted">我的需求</div><div style="font-size:28px;font-weight:700;">{{ stats.demand }}</div></el-card></el-col>
      <el-col :span="6"><el-card><div class="muted">收到的报价</div><div style="font-size:28px;font-weight:700;">{{ stats.quote }}</div></el-card></el-col>
      <el-col :span="6"><el-card><div class="muted">我的订单</div><div style="font-size:28px;font-weight:700;">{{ stats.order }}</div></el-card></el-col>
      <el-col :span="6">
        <el-card>
          <div class="muted">快速操作</div>
          <el-button type="primary" style="margin-top:8px;" @click="$router.push('/client/demands/create')">发布需求</el-button>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:16px;">
      <h3>欢迎使用</h3>
      <p>从左侧导航开始：发布需求，等待 AI 工程师报价，接受报价后系统自动生成订单，模拟支付后工程师即可开始开发。</p>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { demandApi } from '@/api/demand'
import { quoteApi } from '@/api/quote'
import { orderApi } from '@/api/order'

const stats = reactive({ demand: 0, quote: 0, order: 0 })

onMounted(async () => {
  const [d, q, o] = await Promise.all([
    demandApi.listMine({ page: 1, pageSize: 1 }),
    quoteApi.listForClient({ page: 1, pageSize: 1 }),
    orderApi.listClient({ page: 1, pageSize: 1 })
  ])
  stats.demand = d.total
  stats.quote = q.total
  stats.order = o.total
})
</script>
