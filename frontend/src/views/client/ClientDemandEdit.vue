<template>
  <div>
    <h2>编辑需求</h2>
    <el-card v-loading="loading">
      <DemandForm v-model="form" />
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
import { demandApi } from '@/api/demand'
import DemandForm from '@/components/DemandForm.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const form = reactive<any>({})

onMounted(async () => {
  loading.value = true
  try {
    const r = await demandApi.detail(Number(route.params.id))
    Object.assign(form, r)
  } finally { loading.value = false }
})

const save = async () => {
  saving.value = true
  try {
    await demandApi.update(Number(route.params.id), form)
    ElMessage.success('已保存，等待重新审核')
    router.push('/client/demands')
  } finally { saving.value = false }
}
</script>
