<template>
  <div>
    <h2>我的订单</h2>
    <el-table :data="list" v-loading="loading" style="margin-top:16px;">
      <el-table-column label="订单号" prop="orderNo" width="220" />
      <el-table-column label="需求">
        <template #default="{ row }">
          <a @click.prevent="$router.push('/demands/'+row.demandId)" style="color:#409eff;cursor:pointer;">
            {{ row.demand?.title || ('#'+row.demandId) }}
          </a>
        </template>
      </el-table-column>
      <el-table-column label="客户" width="160">
        <template #default="{ row }">{{ row.clientNickname || row.clientUsername }}</template>
      </el-table-column>
      <el-table-column label="金额" width="120">
        <template #default="{ row }"><span class="price">{{ formatMoney(row.amount) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)" size="small">{{ orderStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button size="small" @click="view(row)">详情</el-button>
          <el-button v-if="row.status==='PAID_ESCROW' || row.status==='IN_PROGRESS'" size="small" type="primary" @click="view(row)">提交交付</el-button>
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
        <p><b>里程碑：</b></p>
        <el-table :data="milestones" size="small">
          <el-table-column prop="title" label="标题" />
          <el-table-column label="金额" width="110">
            <template #default="{ row }">{{ formatMoney(row.amount) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">{{ milestoneStatusLabel(row.status) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button v-if="canSubmitMilestone(row)" size="small" type="primary" @click="openDeliver(row)">提交</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="current.status==='COMPLETED'" style="margin-top:16px;">
          <el-button type="primary" @click="openReview">评价需求方</el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="deliverVisible" title="提交里程碑交付" width="540px">
      <el-input v-model="deliverNote" type="textarea" :rows="6" placeholder="请描述交付内容，如：仓库地址、部署地址、文档链接、说明等" />
      <template #footer>
        <el-button @click="deliverVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitDeliver">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewVisible" title="评价需求方" width="520px">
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
import { ElMessage } from 'element-plus'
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
const deliverVisible = ref(false)
const deliverNote = ref('')
const submitting = ref(false)
const deliverTarget = ref<any>(null)
const reviewVisible = ref(false)
const reviewForm = ref({ rating: 5, content: '' })

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await orderApi.listDeveloper({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const view = async (row: any) => {
  current.value = await orderApi.detail(row.id)
  milestones.value = current.value.milestones || []
  visible.value = true
}

const openDeliver = (row: any) => { deliverTarget.value = row; deliverNote.value = ''; deliverVisible.value = true }

const submitDeliver = async () => {
  if (!deliverNote.value.trim()) { ElMessage.warning('请填写交付说明'); return }
  submitting.value = true
  try {
    await orderApi.submitMilestone(deliverTarget.value.id, deliverNote.value)
    ElMessage.success('已提交，等待客户验收')
    deliverVisible.value = false
    await view(current.value)
    load()
  } finally { submitting.value = false }
}

const canSubmitMilestone = (row: any) =>
  current.value && ['PAID_ESCROW', 'IN_PROGRESS'].includes(current.value.status) && ['PENDING', 'REJECTED', 'IN_PROGRESS'].includes(row.status)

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
