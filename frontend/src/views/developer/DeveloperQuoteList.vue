<template>
  <div>
    <h2>我的报价</h2>
    <el-table :data="list" v-loading="loading" style="margin-top:16px;">
      <el-table-column label="需求" min-width="200">
        <template #default="{ row }">
          <a @click.prevent="$router.push('/demands/'+row.demandId)" style="color:#409eff;cursor:pointer;">
            {{ row.demand?.title || ('#'+row.demandId) }}
          </a>
        </template>
      </el-table-column>
      <el-table-column label="客户" width="160">
        <template #default="{ row }">{{ row.clientNickname || row.clientUsername }}</template>
      </el-table-column>
      <el-table-column label="报价" width="120">
        <template #default="{ row }"><span class="price">{{ formatMoney(row.amount) }}</span></template>
      </el-table-column>
      <el-table-column prop="deliveryDays" label="交付天数" width="100" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)" size="small">{{ quoteStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="canWithdraw(row)" size="small" type="danger" @click="withdraw(row.id)">撤回</el-button>
        </template>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { quoteApi } from '@/api/quote'
import { formatDate, formatMoney, quoteStatusLabel } from '@/utils/format'

const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await quoteApi.listForDeveloper({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const canWithdraw = (row: any) => row.status === 'PENDING' || row.status === 'VIEWED'

const withdraw = async (id: number) => {
  await ElMessageBox.confirm('确认撤回报价？', '提示', { type: 'warning' })
  await quoteApi.withdraw(id)
  ElMessage.success('已撤回')
  load()
}

const tagType = (s: string) => s === 'ACCEPTED' ? 'success' : s === 'REJECTED' || s === 'WITHDRAWN' ? 'danger' : 'warning'

onMounted(() => load(1))
</script>
