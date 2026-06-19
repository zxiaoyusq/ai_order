<template>
  <div>
    <h2>评价管理</h2>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="orderId" label="订单ID" width="100" />
      <el-table-column label="评价人" width="160">
        <template #default="{ row }">{{ row.reviewerNickname || row.reviewerUserId }}</template>
      </el-table-column>
      <el-table-column label="被评价人" width="160">
        <template #default="{ row }">{{ row.revieweeNickname || row.revieweeUserId }}</template>
      </el-table-column>
      <el-table-column prop="rating" label="评分" width="90" />
      <el-table-column prop="content" label="内容" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag>{{ row.visible ? '展示中' : '已隐藏' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="时间" width="170">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.visible" size="small" type="danger" @click="hide(row)">隐藏</el-button>
          <el-button v-else size="small" @click="show(row)">恢复</el-button>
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
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import { formatDate } from '@/utils/format'

const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await adminApi.reviews({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const hide = async (row: any) => { await adminApi.hideReview(row.id); ElMessage.success('已隐藏'); load() }
const show = async (row: any) => { await adminApi.showReview(row.id); ElMessage.success('已恢复'); load() }

onMounted(() => load(1))
</script>
