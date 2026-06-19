<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;">
      <h2>我的需求</h2>
      <el-button type="primary" @click="$router.push('/client/demands/create')">+ 发布需求</el-button>
    </div>
    <el-table :data="list" v-loading="loading" style="margin-top:16px;">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column label="预算" width="180">
        <template #default="{ row }">{{ formatMoney(row.budgetMin) }} ~ {{ formatMoney(row.budgetMax) }}</template>
      </el-table-column>
      <el-table-column label="审核" width="100">
        <template #default="{ row }">
          <el-tag :type="row.auditStatus==='APPROVED'?'success':(row.auditStatus==='REJECTED'?'danger':'warning')" size="small">
            {{ auditStatusLabel(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag size="small">{{ demandStatusLabel(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="创建时间" width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="320">
        <template #default="{ row }">
          <el-button size="small" @click="$router.push('/demands/'+row.id)">查看</el-button>
          <el-button size="small" @click="$router.push('/client/demands/'+row.id+'/edit')">编辑</el-button>
          <el-button v-if="row.status==='DRAFT' || row.status==='PUBLISHED'" size="small" type="primary" @click="publish(row.id)">发布</el-button>
          <el-button v-if="row.status!=='CLOSED' && row.status!=='COMPLETED'" size="small" type="warning" @click="close(row.id)">关闭</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">删除</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { demandApi } from '@/api/demand'
import { formatMoney, formatDate, demandStatusLabel, auditStatusLabel } from '@/utils/format'

const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await demandApi.listMine({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const publish = async (id: number) => {
  await demandApi.publish(id)
  ElMessage.success('已发布，等待审核')
  load()
}

const close = async (id: number) => {
  await ElMessageBox.confirm('确认关闭该需求？', '提示', { type: 'warning' })
  await demandApi.close(id)
  ElMessage.success('已关闭')
  load()
}

const remove = async (id: number) => {
  await ElMessageBox.confirm('确认删除该需求？此操作不可撤销', '提示', { type: 'warning' })
  await demandApi.remove(id)
  ElMessage.success('已删除')
  load()
}

onMounted(() => load(1))
</script>
