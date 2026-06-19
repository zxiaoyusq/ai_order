<template>
  <div>
    <h2>用户管理</h2>
    <div style="display:flex;gap:8px;margin-bottom:16px;">
      <el-select v-model="role" clearable placeholder="角色" style="width:160px;" @change="load(1)">
        <el-option value="CLIENT" label="需求方" />
        <el-option value="DEVELOPER" label="工程师" />
        <el-option value="ADMIN" label="管理员" />
      </el-select>
      <el-input v-model="keyword" placeholder="搜索用户名/昵称" style="width:240px;" clearable @keyup.enter="load(1)" />
      <el-button type="primary" @click="load(1)">搜索</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="140" />
      <el-table-column prop="nickname" label="昵称" width="140" />
      <el-table-column prop="role" label="角色" width="100" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status==='ACTIVE'?'success':'danger'" size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button v-if="row.status==='ACTIVE' && row.role!=='ADMIN'" size="small" type="danger" @click="disable(row.id)">禁用</el-button>
          <el-button v-if="row.status!=='ACTIVE'" size="small" type="success" @click="enable(row.id)">启用</el-button>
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

const role = ref('')
const keyword = ref('')
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await adminApi.users({ role: role.value, keyword: keyword.value, page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const enable = async (id: number) => { await adminApi.enableUser(id); ElMessage.success('已启用'); load() }
const disable = async (id: number) => { await adminApi.disableUser(id); ElMessage.success('已禁用'); load() }

onMounted(() => load(1))
</script>
