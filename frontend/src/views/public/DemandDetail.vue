<template>
  <div class="page-container" v-loading="loading">
    <el-card v-if="data">
      <div style="display:flex;justify-content:space-between;align-items:flex-start;">
        <div>
          <h2 style="margin:0 0 8px;">{{ data.title }}</h2>
          <div class="muted">{{ data.category }} · {{ data.remote ? '远程' : '现场' }} · 期望 {{ data.expectedDeliveryDays || '-' }} 天</div>
        </div>
        <el-tag type="success">{{ demandStatusLabel(data.status) }}</el-tag>
      </div>
      <el-divider />
      <h3>需求描述</h3>
      <div style="white-space:pre-wrap;">{{ data.description }}</div>
      <h3>所需技能</h3>
      <div class="tag-list">
        <el-tag v-for="t in splitTags(data.skills)" :key="t" size="small">{{ t }}</el-tag>
      </div>
      <h3>预算</h3>
      <div class="price">{{ formatMoney(data.budgetMin) }} ~ {{ formatMoney(data.budgetMax) }}</div>
      <el-divider />
      <div style="display:flex;align-items:center;gap:12px;">
        <el-avatar :size="40">{{ (data.clientNickname || data.clientUsername || '?').slice(0,1) }}</el-avatar>
        <div style="flex:1;">
          <div style="font-weight:700;">{{ data.clientNickname || data.clientUsername }}</div>
          <div class="muted">发布时间：{{ formatDate(data.createdAt) }}</div>
        </div>
        <el-button v-if="canQuote" type="primary" @click="openQuote">提交报价</el-button>
        <el-button v-if="canQuote" @click="contact">联系需求方</el-button>
      </div>
    </el-card>

    <el-dialog v-model="quoteVisible" title="提交报价" width="540px">
      <el-form :model="quoteForm" label-position="top">
        <el-form-item label="报价金额（元）" required>
          <el-input-number v-model="quoteForm.amount" :min="0" :precision="2" style="width:100%;" />
        </el-form-item>
        <el-form-item label="交付天数" required>
          <el-input-number v-model="quoteForm.deliveryDays" :min="1" style="width:100%;" />
        </el-form-item>
        <el-form-item label="方案说明">
          <el-input v-model="quoteForm.solution" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="交付内容">
          <el-input v-model="quoteForm.deliverables" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="里程碑">
          <el-input v-model="quoteForm.milestones" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="quoteVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitQuote">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { demandApi } from '@/api/demand'
import { quoteApi } from '@/api/quote'
import { messageApi } from '@/api/message'
import { useAuthStore } from '@/stores/auth'
import { splitTags, formatMoney, formatDate, demandStatusLabel } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const data = ref<any>(null)
const loading = ref(false)
const quoteVisible = ref(false)
const submitting = ref(false)
const quoteForm = reactive({ amount: 0, deliveryDays: 7, solution: '', deliverables: '', milestones: '' })

const canQuote = computed(() => auth.role === 'DEVELOPER')

const load = async () => {
  loading.value = true
  try {
    data.value = await demandApi.detail(Number(route.params.id))
  } finally { loading.value = false }
}

const openQuote = () => { quoteVisible.value = true }

const submitQuote = async () => {
  if (!quoteForm.amount || !quoteForm.deliveryDays) { ElMessage.warning('请填写完整'); return }
  submitting.value = true
  try {
    await quoteApi.submit({ demandId: data.value.id, ...quoteForm })
    ElMessage.success('报价已提交')
    quoteVisible.value = false
  } finally { submitting.value = false }
}

const contact = async () => {
  if (!auth.isLoggedIn) { router.push('/login'); return }
  const conv = await messageApi.openConversation({
    clientUserId: data.value.clientUserId,
    developerUserId: auth.user!.id,
    demandId: data.value.id
  })
  router.push({ path: '/dev/messages', query: { id: conv.id } })
}

onMounted(load)
</script>
