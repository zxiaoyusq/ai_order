<template>
  <div>
    <h2>订单管理</h2>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="220" />
      <el-table-column label="需求">
        <template #default="{ row }">{{ row.demand?.title || ('#' + row.demandId) }}</template>
      </el-table-column>
      <el-table-column label="需求方" width="160">
        <template #default="{ row }">{{ row.clientNickname || row.clientUsername }}</template>
      </el-table-column>
      <el-table-column label="工程师" width="160">
        <template #default="{ row }">{{ row.developerNickname || row.developerUsername }}</template>
      </el-table-column>
      <el-table-column label="金额" width="120">
        <template #default="{ row }"><span class="price">{{ formatMoney(row.amount) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag size="small">{{ orderStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-if="total>0" style="margin-top:16px;display:flex;justify-content:flex-end;"
      :current-page="page" :page-size="pageSize" :total="total" @current-change="load" background layout="prev, pager, next, total"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { formatDate, formatMoney, orderStatusLabel } from '@/utils/format'

const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await adminApi.orders({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

onMounted(() => load(1))
</script>
