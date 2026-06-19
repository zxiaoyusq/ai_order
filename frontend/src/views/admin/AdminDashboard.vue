<template>
  <div>
    <h2>管理后台 · 总览</h2>
    <el-row :gutter="16">
      <el-col :span="6" v-for="item in cards" :key="item.label">
        <el-card><div class="muted">{{ item.label }}</div><div style="font-size:28px;font-weight:700;">{{ item.value }}</div></el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:16px;">
      <h3>系统说明</h3>
      <p>从左侧导航进入审核、订单、财务、评价等页面。二期看板已覆盖注册、供需、交易、GMV 和佣金。</p>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive } from 'vue'
import { adminApi } from '@/api/admin'
import { formatMoney } from '@/utils/format'

const stats = reactive<any>({})

const cards = computed(() => [
  { label: '用户总数', value: stats.userCount || 0 },
  { label: '工程师数', value: stats.developerCount || 0 },
  { label: '需求方数', value: stats.clientCount || 0 },
  { label: '发布需求', value: stats.demandCount || 0 },
  { label: '发布服务', value: stats.serviceCount || 0 },
  { label: '报价数', value: stats.quoteCount || 0 },
  { label: '订单数', value: stats.orderCount || 0 },
  { label: '完成订单', value: stats.completedOrderCount || 0 },
  { label: 'GMV', value: formatMoney(stats.gmv || 0) },
  { label: '平台佣金', value: formatMoney(stats.platformCommission || 0) }
])

onMounted(async () => {
  Object.assign(stats, await adminApi.dashboard())
})
</script>
