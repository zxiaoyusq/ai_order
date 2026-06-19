<template>
  <div class="page-container" v-loading="loading">
    <el-card v-if="data">
      <h2 style="margin-top:0;">{{ data.title }}</h2>
      <div class="muted">{{ data.category }} · 交付周期 {{ data.deliveryDays }} 天</div>
      <div class="price" style="margin-top:8px;font-size:24px;">{{ formatMoney(data.price) }}</div>
      <el-divider />
      <h3>服务描述</h3>
      <div style="white-space:pre-wrap;">{{ data.description || '-' }}</div>
      <h3>交付内容</h3>
      <div style="white-space:pre-wrap;">{{ data.deliverables || '-' }}</div>
      <h3>不包含</h3>
      <div style="white-space:pre-wrap;">{{ data.exclusions || '-' }}</div>
      <h3>售后说明</h3>
      <div style="white-space:pre-wrap;">{{ data.afterSales || '-' }}</div>
      <el-divider />
      <div style="display:flex;align-items:center;gap:12px;">
        <el-avatar :size="48" :src="data.developerAvatarUrl">{{ (data.developerNickname || data.developerUsername || '?').slice(0,1) }}</el-avatar>
        <div style="flex:1;">
          <div style="font-weight:700;">{{ data.developerNickname || data.developerUsername }}</div>
          <div class="muted">{{ data.developerTitle || '-' }}</div>
        </div>
        <el-button @click="$router.push('/developers/'+data.developerUserId)">查看主页</el-button>
        <el-button v-if="canContact" type="primary" @click="contact">立即咨询</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { serviceApi } from '@/api/service'
import { messageApi } from '@/api/message'
import { useAuthStore } from '@/stores/auth'
import { formatMoney } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const data = ref<any>(null)
const loading = ref(false)

const canContact = computed(() => auth.role === 'CLIENT')

const load = async () => {
  loading.value = true
  try {
    data.value = await serviceApi.detail(Number(route.params.id))
  } finally { loading.value = false }
}

const contact = async () => {
  if (!auth.isLoggedIn) { router.push('/login'); return }
  if (auth.role !== 'CLIENT') { ElMessage.warning('只有需求方可发起咨询'); return }
  const conv = await messageApi.openConversation({
    clientUserId: auth.user!.id,
    developerUserId: data.value.developerUserId,
    servicePackageId: data.value.id
  })
  router.push({ path: '/client/messages', query: { id: conv.id } })
}

onMounted(load)
</script>
