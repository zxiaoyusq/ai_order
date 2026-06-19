<template>
  <div class="page-container">
    <h2>服务市场</h2>
    <div style="display:flex;gap:12px;margin-bottom:16px;">
      <el-input v-model="keyword" placeholder="关键词" style="width:280px;" clearable @keyup.enter="load(1)" />
      <el-input v-model="category" placeholder="分类" style="width:200px;" clearable @keyup.enter="load(1)" />
      <el-button type="primary" @click="load(1)">搜索</el-button>
    </div>
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="8" v-for="s in list" :key="s.id" style="margin-bottom:16px;">
        <el-card shadow="hover" @click="$router.push('/services/'+s.id)" style="cursor:pointer;">
          <div style="font-weight:700;margin-bottom:4px;">{{ s.title }}</div>
          <div class="muted">{{ s.category }} · 交付 {{ s.deliveryDays }} 天</div>
          <div class="price" style="margin-top:8px;">{{ formatMoney(s.price) }} 起</div>
          <div class="muted" style="margin-top:8px;">服务商：{{ s.developerNickname || s.developerUsername }}</div>
        </el-card>
      </el-col>
      <el-empty v-if="!loading && list.length === 0" description="暂无服务" />
    </el-row>
    <el-pagination
      v-if="total > 0"
      style="margin-top:16px;display:flex;justify-content:flex-end;"
      :current-page="page" :page-size="pageSize" :total="total" @current-change="load" background layout="prev, pager, next, total"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { serviceApi } from '@/api/service'
import { formatMoney } from '@/utils/format'

const keyword = ref('')
const category = ref('')
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await serviceApi.listPublic({ keyword: keyword.value, category: category.value, page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

onMounted(() => load(1))
</script>
