<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;">
      <h2>我的服务包</h2>
      <el-button type="primary" @click="$router.push('/dev/services/create')">+ 发布服务</el-button>
    </div>
    <el-table :data="list" v-loading="loading" style="margin-top:16px;">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column label="价格" width="120">
        <template #default="{ row }"><span class="price">{{ formatMoney(row.price) }}</span></template>
      </el-table-column>
      <el-table-column prop="deliveryDays" label="交付天数" width="100" />
      <el-table-column label="审核" width="100">
        <template #default="{ row }">
          <el-tag :type="row.auditStatus==='APPROVED'?'success':(row.auditStatus==='REJECTED'?'danger':'warning')" size="small">
            {{ auditStatusLabel(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="上下架" width="100">
        <template #default="{ row }"><el-tag size="small">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="320">
        <template #default="{ row }">
          <el-button size="small" @click="$router.push('/services/'+row.id)">查看</el-button>
          <el-button size="small" @click="$router.push('/dev/services/'+row.id+'/edit')">编辑</el-button>
          <el-button v-if="row.status!=='ONLINE'" size="small" type="primary" @click="publish(row.id)">上架</el-button>
          <el-button v-if="row.status==='ONLINE'" size="small" type="warning" @click="offline(row.id)">下架</el-button>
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
import { serviceApi } from '@/api/service'
import { formatMoney, auditStatusLabel } from '@/utils/format'

const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const load = async (p?: number) => {
  if (p) page.value = p
  loading.value = true
  try {
    const r = await serviceApi.listMine({ page: page.value, pageSize: pageSize.value })
    list.value = r.list || []
    total.value = r.total || 0
  } finally { loading.value = false }
}

const publish = async (id: number) => { await serviceApi.publish(id); ElMessage.success('已上架'); load() }
const offline = async (id: number) => { await serviceApi.offline(id); ElMessage.success('已下架'); load() }
const remove = async (id: number) => {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await serviceApi.remove(id); ElMessage.success('已删除'); load()
}

onMounted(() => load(1))
</script>
