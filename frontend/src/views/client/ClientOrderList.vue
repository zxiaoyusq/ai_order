<template>
  <div>
    <h2>我的订单</h2>
    <el-table :data="list" v-loading="loading" style="margin-top:16px;">
      <el-table-column label="订单号" prop="orderNo" width="220" />
      <el-table-column label="需求">
        <template #default="{ row }">
          <a @click.prevent="$router.push('/demands/' + row.demandId)" style="color:#409eff;cursor:pointer;">
            {{ row.demand?.title || ('#' + row.demandId) }}
          </a>
        </template>
      </el-table-column>
      <el-table-column label="工程师" width="160">
        <template #default="{ row }">{{ row.developerNickname || row.developerUsername }}</template>
      </el-table-column>
      <el-table-column label="金额" width="120">
        <template #default="{ row }"><span class="price">{{ formatMoney(row.amount) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)" size="small">{{ orderStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="320">
        <template #default="{ row }">
          <el-button size="small" @click="view(row)">详情</el-button>
          <el-button v-if="row.status==='WAIT_PAY'" size="small" type="primary" @click="pay(row)">模拟支付</el-button>
          <el-button v-if="row.status==='WAIT_PAY'" size="small" type="danger" @click="cancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-if="total>0" style="margin-top:16px;display:flex;justify-content:flex-end;"
      :current-page="page" :page-size="pageSize" :total="total" @current-change="load" background layout="prev, pager, next, total"
    />

    <el-dialog v-model="visible" title="订单详情" width="600px">
      <div v-if="current">
        <p><b>订单号：</b>{{ current.orderNo }}</p>
        <p><b>金额：</b><span class="price">{{ formatMoney(current.amount) }}</span></p>
        <p><b>状态：</b>{{ orderStatusLabel(current.status) }}</p>
        <p><b>支付时间：</b>{{ formatDate(current.paidAt) }}</p>
        <p><b>完成时间：</b>{{ formatDate(current.completedAt) }}</p>
        <div style="display:flex;justify-content:space-between;align-items:center;margin:16px 0 8px;">
          <b>里程碑</b>
          <el-button v-if="current.status==='WAIT_PAY'" size="small" @click="openMilestoneConfig">配置里程碑</el-button>
        </div>
        <el-table :data="milestones" size="small">
          <el-table-column prop="title" label="标题" />
          <el-table-column label="金额" width="110">
            <template #default="{ row }">{{ formatMoney(row.amount) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">{{ milestoneStatusLabel(row.status) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="170">
            <template #default="{ row }">
              <el-button v-if="row.status==='WAIT_ACCEPTANCE'" size="small" type="success" @click="acceptMilestone(row)">通过</el-button>
              <el-button v-if="row.status==='WAIT_ACCEPTANCE'" size="small" type="danger" @click="rejectMilestone(row)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="current.status==='COMPLETED'" style="margin-top:16px;">
          <el-button type="primary" @click="openReview">评价工程师</el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="milestoneVisible" title="配置里程碑" width="720px">
      <el-table :data="milestoneDraft" size="small">
        <el-table-column label="标题">
          <template #default="{ row }"><el-input v-model="row.title" /></template>
        </el-table-column>
        <el-table-column label="说明">
          <template #default="{ row }"><el-input v-model="row.description" /></template>
        </el-table-column>
        <el-table-column label="金额" width="140">
          <template #default="{ row }"><el-input-number v-model="row.amount" :min="0" :precision="2" /></template>
        </el-table-column>
        <el-table-column width="80">
          <template #default="{ $index }"><el-button size="small" type="danger" @click="milestoneDraft.splice($index, 1)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-button style="margin-top:12px;" @click="addMilestone">新增里程碑</el-button>
      <template #footer>
        <el-button @click="milestoneVisible=false">取消</el-button>
        <el-button type="primary" @click="saveMilestones">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewVisible" title="评价工程师" width="520px">
      <el-rate v-model="reviewForm.rating" />
      <el-input v-model="reviewForm.content" style="margin-top:12px;" type="textarea" :rows="4" placeholder="写下本次合作体验" />
      <template #footer>
        <el-button @click="reviewVisible=false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api/order'
import { formatDate, formatMoney, orderStatusLabel } from '@/utils/format'

const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const visible = ref(false)
const current = ref<any>(null)
const milestones = ref<any[]>([])
const milestoneVisible = ref(false)
const milestoneDraft = ref<any[]>([])
const reviewVisible = ref(false)
const reviewForm = ref({ rating: 5, content: '' })

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await orderApi.listClient({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const view = async (row: any) => {
  current.value = await orderApi.detail(row.id)
  milestones.value = current.value.milestones || []
  visible.value = true
}

const pay = async (row: any) => {
  await ElMessageBox.confirm('确认模拟支付？仅用于演示，不会真实扣款。', '提示', { type: 'info' })
  await orderApi.createPaymentOrder(row.id)
  await orderApi.mockPay(row.id)
  ElMessage.success('支付成功')
  load()
}

const cancel = async (row: any) => {
  await ElMessageBox.confirm('确认取消订单？', '提示', { type: 'warning' })
  await orderApi.cancel(row.id)
  ElMessage.success('已取消')
  load()
}

const openMilestoneConfig = () => {
  milestoneDraft.value = milestones.value.map((m: any) => ({ title: m.title, description: m.description, amount: Number(m.amount), sortOrder: m.sortOrder }))
  milestoneVisible.value = true
}

const addMilestone = () => {
  milestoneDraft.value.push({ title: `里程碑 ${milestoneDraft.value.length + 1}`, description: '', amount: 0, sortOrder: milestoneDraft.value.length + 1 })
}

const saveMilestones = async () => {
  await orderApi.replaceMilestones(current.value.id, milestoneDraft.value)
  ElMessage.success('里程碑已保存')
  milestoneVisible.value = false
  await view(current.value)
}

const acceptMilestone = async (row: any) => {
  await orderApi.acceptMilestone(row.id)
  ElMessage.success('已确认里程碑')
  await view(current.value)
  load()
}

const rejectMilestone = async (row: any) => {
  const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回里程碑')
  await orderApi.rejectMilestone(row.id, value)
  ElMessage.success('已驳回')
  await view(current.value)
}

const openReview = () => { reviewVisible.value = true }

const submitReview = async () => {
  await orderApi.createReview(current.value.id, reviewForm.value)
  ElMessage.success('评价已提交')
  reviewVisible.value = false
}

const tagType = (s: string) =>
  s === 'COMPLETED' ? 'success' :
  s === 'CANCELLED' ? 'info' :
  s === 'WAIT_PAY' ? 'warning' : 'primary'

const milestoneStatusLabel = (s: string) => ({
  PENDING: '待开始',
  IN_PROGRESS: '进行中',
  WAIT_ACCEPTANCE: '待验收',
  ACCEPTED: '已通过',
  REJECTED: '已驳回',
  CANCELLED: '已取消'
} as any)[s] || s

onMounted(() => load(1))
</script>
