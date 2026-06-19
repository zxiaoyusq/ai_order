<template>
  <div>
    <h2>财务管理</h2>
    <el-tabs v-model="tab" @tab-change="load(1)">
      <el-tab-pane label="支付单" name="payments" />
      <el-tab-pane label="支付流水" name="transactions" />
      <el-tab-pane label="佣金记录" name="commissions" />
      <el-tab-pane label="提现申请" name="withdraws" />
    </el-tabs>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="paymentNo" label="支付单号" width="210" v-if="tab==='payments'" />
      <el-table-column prop="transactionNo" label="流水号" width="210" v-if="tab==='transactions'" />
      <el-table-column prop="orderId" label="订单ID" width="100" />
      <el-table-column label="金额" width="140">
        <template #default="{ row }">{{ formatMoney(row.amount || row.orderAmount || row.commissionAmount) }}</template>
      </el-table-column>
      <el-table-column prop="channel" label="渠道" width="100" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column label="用户">
        <template #default="{ row }">{{ row.clientNickname || row.developerNickname || row.userId || '-' }}</template>
      </el-table-column>
      <el-table-column label="时间" width="170">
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
import { formatDate, formatMoney } from '@/utils/format'

const tab = ref('payments')
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const params = { page: page.value, pageSize: pageSize.value }
    const r = tab.value === 'payments' ? await adminApi.paymentOrders(params)
      : tab.value === 'transactions' ? await adminApi.transactions(params)
      : tab.value === 'commissions' ? await adminApi.commissions(params)
      : await adminApi.withdraws(params)
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

onMounted(() => load(1))
</script>
