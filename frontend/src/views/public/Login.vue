<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 style="text-align:center;margin-top:0;">登录</h2>
      <el-form :model="form" ref="formRef" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%;" @click="submit">登录</el-button>
        </el-form-item>
      </el-form>
      <div class="auth-link">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
      <div class="auth-demo">
        <div style="margin-bottom:4px;">测试账号</div>
        <div>管理员：admin / admin123456</div>
        <div>工程师：dev_demo / dev123456</div>
        <div>需求方：client_demo / client123456</div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { authApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const loading = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ username: '', password: '' })
const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ required: true, message: '请输入密码' }]
}

const submit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const resp = await authApi.login({ username: form.username, password: form.password })
      auth.setLogin(resp)
      ElMessage.success('登录成功')
      const redirect = (route.query.redirect as string) || defaultPath(resp.role)
      router.push(redirect)
    } finally { loading.value = false }
  })
}

function defaultPath(role: string) {
  if (role === 'CLIENT') return '/client/dashboard'
  if (role === 'DEVELOPER') return '/dev/dashboard'
  if (role === 'ADMIN') return '/admin/dashboard'
  return '/'
}
</script>
