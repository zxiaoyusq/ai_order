<template>
  <div>
    <h2>发布服务</h2>
    <el-card>
      <ServiceForm v-model="form" />
      <div style="margin-top:16px;">
        <el-button @click="$router.back()">取消</el-button>
        <el-button type="primary" :loading="loading" @click="save">保存</el-button>
        <el-button type="success" :loading="loading" @click="saveAndPublish">保存并上架</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { serviceApi } from '@/api/service'
import ServiceForm from '@/components/ServiceForm.vue'

const router = useRouter()
const loading = ref(false)
const form = reactive<any>({
  title: '', category: '', description: '', deliverables: '', exclusions: '',
  price: 0, deliveryDays: 7, afterSales: ''
})

const validate = () => {
  if (!form.title || !form.category || !form.price || !form.deliveryDays) {
    ElMessage.warning('请填写完整')
    return false
  }
  return true
}

const save = async () => {
  if (!validate()) return
  loading.value = true
  try {
    await serviceApi.create(form)
    ElMessage.success('已保存，等待审核')
    router.push('/dev/services')
  } finally { loading.value = false }
}

const saveAndPublish = async () => {
  if (!validate()) return
  loading.value = true
  try {
    const s = await serviceApi.create(form)
    await serviceApi.publish(s.id)
    ElMessage.success('已上架，等待审核')
    router.push('/dev/services')
  } finally { loading.value = false }
}
</script>
