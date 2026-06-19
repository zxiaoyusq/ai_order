<template>
  <div>
    <h2>个人资料</h2>
    <el-card v-loading="loading">
      <el-form label-width="120px" :model="form">
        <el-form-item label="用户名"><el-input v-model="form.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" disabled /></el-form-item>
        <el-form-item label="角色"><el-input :model-value="'需求方'" disabled /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" disabled /></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" disabled /></el-form-item>
      </el-form>
      <div class="muted">第一阶段暂不开放个人资料编辑接口。</div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { authApi } from '@/api/auth'
const form = ref<any>({})
const loading = ref(false)
onMounted(async () => {
  loading.value = true
  try { form.value = await authApi.me() } finally { loading.value = false }
})
</script>
