<template>
  <div>
    <h2>服务审核</h2>
    <el-radio-group v-model="auditStatus" @change="load(1)" style="margin-bottom:16px;">
      <el-radio-button label="">全部</el-radio-button>
      <el-radio-button label="PENDING">待审核</el-radio-button>
      <el-radio-button label="APPROVED">已通过</el-radio-button>
      <el-radio-button label="REJECTED">已驳回</el-radio-button>
    </el-radio-group>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column label="服务商" width="160">
        <template #default="{ row }">{{ row.developerNickname || row.developerUsername }}</template>
      </el-table-column>
      <el-table-column label="价格" width="120">
        <template #default="{ row }"><span class="price">{{ formatMoney(row.price) }}</span></template>
      </el-table-column>
      <el-table-column label="审核" width="100">
        <template #default="{ row }">
          <el-tag :type="row.auditStatus==='APPROVED'?'success':row.auditStatus==='REJECTED'?'danger':'warning'" size="small">{{ auditStatusLabel(row.auditStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="上下架" width="100" />
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button size="small" @click="view(row)">详情</el-button>
          <el-button v-if="row.auditStatus!=='APPROVED'" size="small" type="success" @click="approve(row.id)">通过</el-button>
          <el-button v-if="row.auditStatus!=='REJECTED'" size="small" type="danger" @click="reject(row.id)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-if="total>0" style="margin-top:16px;display:flex;justify-content:flex-end;"
      :current-page="page" :page-size="pageSize" :total="total" @current-change="load" background layout="prev, pager, next, total"
    />
    <el-dialog v-model="visible" title="服务详情" width="600px">
      <div v-if="current">
        <p><b>标题：</b>{{ current.title }}</p>
        <p><b>分类：</b>{{ current.category }}</p>
        <p><b>价格：</b><span class="price">{{ formatMoney(current.price) }}</span></p>
        <p><b>描述：</b></p><div style="white-space:pre-wrap;">{{ current.description }}</div>
        <p><b>交付内容：</b></p><div style="white-space:pre-wrap;">{{ current.deliverables }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import { auditStatusLabel, formatMoney } from '@/utils/format'

const auditStatus = ref('PENDING')
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(15)
const loading = ref(false)
const visible = ref(false)
const current = ref<any>(null)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await adminApi.services({ auditStatus: auditStatus.value, page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const view = (row: any) => { current.value = row; visible.value = true }
const approve = async (id: number) => { await adminApi.approveService(id); ElMessage.success('已通过'); load() }
const reject = async (id: number) => { await adminApi.rejectService(id); ElMessage.success('已驳回'); load() }

onMounted(() => load(1))
</script>
