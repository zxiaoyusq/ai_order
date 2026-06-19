<template>
  <div class="page-container" v-loading="loading">
    <el-card v-if="data">
      <div style="display:flex;gap:16px;align-items:center;">
        <el-avatar :size="80" :src="data.avatarUrl">{{ (data.nickname || data.username || '?').slice(0,1) }}</el-avatar>
        <div style="flex:1;">
          <h2 style="margin:0 0 4px;">{{ data.nickname || data.username }}</h2>
          <div class="muted">{{ data.title }}</div>
          <div style="margin-top:8px;" class="tag-list">
            <el-tag v-for="t in splitTags(data.skills)" :key="t" size="small">{{ t }}</el-tag>
          </div>
          <div class="muted" style="margin-top:8px;">
            {{ data.location || '远程' }} · {{ data.yearsOfExperience || 0 }} 年经验
            <span v-if="data.priceMin != null"> · 报价区间 {{ formatMoney(data.priceMin) }} ~ {{ formatMoney(data.priceMax) }}</span>
          </div>
        </div>
        <el-button v-if="canContact" type="primary" @click="contact">立即联系</el-button>
      </div>
      <el-divider />
      <h3>简介</h3>
      <div style="white-space:pre-wrap;">{{ data.bio || '暂无' }}</div>
      <h3>服务方向</h3>
      <div class="tag-list">
        <el-tag v-for="t in splitTags(data.serviceCategories)" :key="t" type="warning" size="small">{{ t }}</el-tag>
      </div>
      <h3>典型案例</h3>
      <div style="white-space:pre-wrap;">{{ data.caseDescription || '暂无' }}</div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { developerApi } from '@/api/developer'
import { messageApi } from '@/api/message'
import { useAuthStore } from '@/stores/auth'
import { splitTags, formatMoney } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const data = ref<any>(null)
const loading = ref(false)

const canContact = computed(() => auth.role === 'CLIENT')

const load = async () => {
  loading.value = true
  try {
    data.value = await developerApi.detail(Number(route.params.id))
  } finally { loading.value = false }
}

const contact = async () => {
  if (!auth.isLoggedIn) { router.push('/login'); return }
  if (auth.role !== 'CLIENT') { ElMessage.warning('只有需求方可发起会话'); return }
  const conv = await messageApi.openConversation({
    clientUserId: auth.user!.id,
    developerUserId: data.value.userId
  })
  router.push({ path: '/client/messages', query: { id: conv.id } })
}

onMounted(load)
</script>
