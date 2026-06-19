<template>
  <div class="auth-page">
    <el-card class="auth-card auth-card--wide">
      <h2 style="text-align:center;margin-top:0;">注册</h2>
      <el-form :model="form" ref="formRef" :rules="rules" label-position="top">
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio-button value="CLIENT">我是需求方</el-radio-button>
            <el-radio-button value="DEVELOPER">我是 AI 工程师</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-32 字符" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="可选" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="可选" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%;" @click="submit">注册并登录</el-button>
        </el-form-item>
      </el-form>
      <div class="auth-link">
        已有账号？<router-link to="/login">登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { authApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  role: 'CLIENT' as 'CLIENT' | 'DEVELOPER'
})
const rules: FormRules = {
  username: [{ required: true, min: 3, max: 32, message: '用户名 3-32 字符' }],
  password: [{ required: true, min: 6, message: '密码至少 6 位' }],
  role: [{ required: true, message: '请选择角色' }]
}

const submit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const resp = await authApi.register({ ...form })
      auth.setLogin(resp)
      ElMessage.success('注册成功')
      if (resp.role === 'CLIENT') router.push('/client/dashboard')
      else router.push('/dev/dashboard')
    } finally { loading.value = false }
  })
}
</script>
