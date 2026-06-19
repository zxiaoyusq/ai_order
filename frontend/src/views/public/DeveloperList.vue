<template>
  <div class="page-container">
    <h2>AI 工程师</h2>
    <div style="display:flex;gap:12px;margin-bottom:16px;">
      <el-input v-model="keyword" placeholder="关键词搜索" style="width:280px;" clearable @keyup.enter="load(1)" />
      <el-input v-model="category" placeholder="服务方向" style="width:200px;" clearable @keyup.enter="load(1)" />
      <el-button type="primary" @click="load(1)">搜索</el-button>
    </div>
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="8" v-for="d in list" :key="d.id" style="margin-bottom:16px;">
        <el-card shadow="hover" @click="$router.push('/developers/' + d.userId)" style="cursor:pointer;">
          <div style="display:flex;gap:12px;">
            <el-avatar :size="56" :src="d.avatarUrl">{{ (d.nickname || d.username || '?').slice(0,1) }}</el-avatar>
            <div style="flex:1;">
              <div style="font-weight:700;">{{ d.nickname || d.username }}</div>
              <div class="muted">{{ d.title || '-' }}</div>
            </div>
          </div>
          <div style="margin-top:8px;" class="tag-list">
            <el-tag v-for="t in splitTags(d.skills).slice(0,6)" :key="t" size="small" type="info">{{ t }}</el-tag>
          </div>
          <div class="muted" style="margin-top:8px;">{{ d.location || '远程' }} · {{ d.yearsOfExperience || 0 }} 年经验</div>
        </el-card>
      </el-col>
      <el-empty v-if="!loading && list.length === 0" description="暂无工程师" />
    </el-row>
    <el-pagination
      v-if="total > 0"
      style="margin-top:16px;text-align:right;justify-content:flex-end;display:flex;"
      :current-page="page"
      :page-size="pageSize"
      :total="total"
      @current-change="load"
      background
      layout="prev, pager, next, total"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { developerApi } from '@/api/developer'
import { splitTags } from '@/utils/format'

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
    const r = await developerApi.list({ keyword: keyword.value, category: category.value, page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

onMounted(() => load(1))
</script>
