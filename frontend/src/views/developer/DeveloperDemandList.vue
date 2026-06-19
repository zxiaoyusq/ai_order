<template>
  <div>
    <h2>可接需求</h2>
    <div style="display:flex;gap:12px;margin-bottom:16px;">
      <el-input v-model="keyword" placeholder="关键词" style="width:260px;" clearable @keyup.enter="load(1)" />
      <el-input v-model="category" placeholder="分类" style="width:200px;" clearable @keyup.enter="load(1)" />
      <el-button type="primary" @click="load(1)">搜索</el-button>
    </div>
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="12" v-for="d in list" :key="d.id" style="margin-bottom:16px;">
        <el-card shadow="hover" @click="$router.push('/demands/'+d.id)" style="cursor:pointer;">
          <div style="font-weight:700;">{{ d.title }}</div>
          <div class="muted">{{ d.category }} · {{ d.remote ? '远程' : '现场' }}</div>
          <div style="margin:8px 0;">{{ truncate(d.description) }}</div>
          <div class="price">{{ formatMoney(d.budgetMin) }} ~ {{ formatMoney(d.budgetMax) }}</div>
        </el-card>
      </el-col>
      <el-empty v-if="!loading && list.length === 0" description="暂无需求" />
    </el-row>
    <el-pagination
      v-if="total>0" style="margin-top:16px;display:flex;justify-content:flex-end;"
      :current-page="page" :page-size="pageSize" :total="total" @current-change="load" background layout="prev, pager, next, total"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { demandApi } from '@/api/demand'
import { formatMoney } from '@/utils/format'

const keyword = ref('')
const category = ref('')
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const truncate = (s: string) => s && s.length > 100 ? s.substring(0,100)+'...' : s

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await demandApi.listPublic({ keyword: keyword.value, category: category.value, page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

onMounted(() => load(1))
</script>
