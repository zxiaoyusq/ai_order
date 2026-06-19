<template>
  <div>
    <h2>收到的报价</h2>
    <el-table :data="list" v-loading="loading" style="margin-top:16px;">
      <el-table-column label="需求" min-width="180">
        <template #default="{ row }">
          <a @click.prevent="$router.push('/demands/' + row.demandId)" style="color:#409eff;cursor:pointer;">
            {{ row.demand?.title || ('#' + row.demandId) }}
          </a>
        </template>
      </el-table-column>
      <el-table-column label="工程师" width="160">
        <template #default="{ row }">{{ row.developerNickname || row.developerUsername }}</template>
      </el-table-column>
      <el-table-column label="报价" width="120">
        <template #default="{ row }"><span class="price">{{ formatMoney(row.amount) }}</span></template>
      </el-table-column>
      <el-table-column label="交付天数" prop="deliveryDays" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)" size="small">{{ quoteStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button size="small" @click="view(row)">详情</el-button>
          <el-button v-if="canAct(row)" size="small" type="primary" @click="accept(row)">接受</el-button>
          <el-button v-if="canAct(row)" size="small" type="danger" @click="reject(row)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-if="total>0" style="margin-top:16px;display:flex;justify-content:flex-end;"
      :current-page="page" :page-size="pageSize" :total="total" @current-change="load" background layout="prev, pager, next, total"
    />

    <el-dialog v-model="visible" title="报价详情" width="540px">
      <div v-if="current">
        <p><b>报价金额：</b><span class="price">{{ formatMoney(current.amount) }}</span></p>
        <p><b>交付天数：</b>{{ current.deliveryDays }}</p>
        <p><b>方案：</b></p>
        <div style="white-space:pre-wrap;">{{ current.solution || '-' }}</div>
        <p><b>交付内容：</b></p>
        <div style="white-space:pre-wrap;">{{ current.deliverables || '-' }}</div>
        <p><b>里程碑：</b></p>
        <div style="white-space:pre-wrap;">{{ current.milestones || '-' }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { quoteApi } from '@/api/quote'
import { formatDate, formatMoney, quoteStatusLabel } from '@/utils/format'

const router = useRouter()
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const visible = ref(false)
const current = ref<any>(null)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await quoteApi.listForClient({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const view = (row: any) => { current.value = row; visible.value = true }

const canAct = (row: any) => row.status === 'PENDING' || row.status === 'VIEWED'

const accept = async (row: any) => {
  await ElMessageBox.confirm('接受报价后系统将生成订单，其它报价将被自动拒绝。确认继续？', '提示', { type: 'warning' })
  await quoteApi.accept(row.id)
  ElMessage.success('已接受报价，订单已生成')
  router.push('/client/orders')
}

const reject = async (row: any) => {
  await ElMessageBox.confirm('确认拒绝该报价？', '提示', { type: 'warning' })
  await quoteApi.reject(row.id)
  ElMessage.success('已拒绝')
  load()
}

const tagType = (s: string) => s === 'ACCEPTED' ? 'success' : s === 'REJECTED' || s === 'WITHDRAWN' ? 'danger' : 'warning'

onMounted(() => load(1))
</script>
