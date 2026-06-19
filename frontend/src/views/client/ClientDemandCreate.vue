<template>
  <div>
    <h2>发布需求</h2>
    <el-card>
      <DemandForm v-model="form" />
      <div style="margin-top:16px;">
        <el-button @click="$router.back()">取消</el-button>
        <el-button type="primary" :loading="loading" @click="save">保存草稿</el-button>
        <el-button type="success" :loading="loading" @click="saveAndPublish">保存并发布</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { demandApi } from '@/api/demand'
import DemandForm from '@/components/DemandForm.vue'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  title: '', category: '', description: '', skills: '',
  budgetMin: undefined, budgetMax: undefined, expectedDeliveryDays: 7, remote: true
})

const validate = () => {
  if (!form.title || !form.category || !form.description) {
    ElMessage.warning('请填写标题/分类/描述')
    return false
  }
  return true
}

const save = async () => {
  if (!validate()) return
  loading.value = true
  try {
    const d = await demandApi.create(form)
    ElMessage.success('已保存为草稿')
    router.push('/client/demands')
  } finally { loading.value = false }
}

const saveAndPublish = async () => {
  if (!validate()) return
  loading.value = true
  try {
    const d = await demandApi.create(form)
    await demandApi.publish(d.id)
    ElMessage.success('已发布，等待审核')
    router.push('/client/demands')
  } finally { loading.value = false }
}
</script>
