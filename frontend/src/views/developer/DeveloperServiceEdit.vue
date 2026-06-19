<template>
  <div>
    <h2>编辑服务</h2>
    <el-card v-loading="loading">
      <ServiceForm v-model="form" />
      <div style="margin-top:16px;">
        <el-button @click="$router.back()">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { serviceApi } from '@/api/service'
import ServiceForm from '@/components/ServiceForm.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const form = reactive<any>({})

onMounted(async () => {
  loading.value = true
  try {
    Object.assign(form, await serviceApi.detail(Number(route.params.id)))
  } finally { loading.value = false }
})

const save = async () => {
  saving.value = true
  try {
    await serviceApi.update(Number(route.params.id), form)
    ElMessage.success('已保存，等待重新审核')
    router.push('/dev/services')
  } finally { saving.value = false }
}
</script>
