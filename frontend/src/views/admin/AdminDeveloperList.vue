<template>
  <div>
    <h2>工程师审核</h2>
    <div style="display:flex;gap:8px;margin-bottom:16px;">
      <el-radio-group v-model="auditStatus" @change="load(1)">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="PENDING">待审核</el-radio-button>
        <el-radio-button label="APPROVED">已通过</el-radio-button>
        <el-radio-button label="REJECTED">已驳回</el-radio-button>
      </el-radio-group>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="用户" width="160">
        <template #default="{ row }">{{ row.nickname || row.username }}</template>
      </el-table-column>
      <el-table-column prop="title" label="头衔" />
      <el-table-column prop="skills" label="技能" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.auditStatus==='APPROVED'?'success':row.auditStatus==='REJECTED'?'danger':'warning'" size="small">{{ auditStatusLabel(row.auditStatus) }}</el-tag>
        </template>
      </el-table-column>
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
    <el-dialog v-model="visible" title="工程师详情" width="600px">
      <div v-if="current">
        <p><b>用户名：</b>{{ current.username }}</p>
        <p><b>昵称：</b>{{ current.nickname }}</p>
        <p><b>头衔：</b>{{ current.title }}</p>
        <p><b>简介：</b></p>
        <div style="white-space:pre-wrap;">{{ current.bio }}</div>
        <p><b>技能：</b>{{ current.skills }}</p>
        <p><b>服务方向：</b>{{ current.serviceCategories }}</p>
        <p><b>从业年限：</b>{{ current.yearsOfExperience }}</p>
        <p><b>典型案例：</b></p>
        <div style="white-space:pre-wrap;">{{ current.caseDescription }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import { auditStatusLabel } from '@/utils/format'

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
    const r = await adminApi.developers({ auditStatus: auditStatus.value, page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const view = (row: any) => { current.value = row; visible.value = true }
const approve = async (id: number) => { await adminApi.approveDeveloper(id); ElMessage.success('已通过'); load() }
const reject = async (id: number) => { await adminApi.rejectDeveloper(id); ElMessage.success('已驳回'); load() }

onMounted(() => load(1))
</script>
