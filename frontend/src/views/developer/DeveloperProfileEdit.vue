<template>
  <div>
    <h2>我的资料</h2>
    <el-card v-loading="loading">
      <el-alert v-if="form.auditStatus === 'PENDING'" type="warning" :closable="false" show-icon style="margin-bottom:12px;">
        资料保存后默认进入待审核状态，审核通过前不会出现在公开列表。
      </el-alert>
      <el-alert v-else-if="form.auditStatus === 'REJECTED'" type="error" :closable="false" show-icon style="margin-bottom:12px;">
        资料已被驳回，请补充修改后重新保存。
      </el-alert>
      <el-alert v-else-if="form.auditStatus === 'APPROVED'" type="success" :closable="false" show-icon style="margin-bottom:12px;">
        资料已审核通过，已对外可见。
      </el-alert>

      <el-form :model="form" label-width="120px">
        <el-form-item label="一句话头衔">
          <el-input v-model="form.title" placeholder="例：LLM 应用工程师" />
        </el-form-item>
        <el-form-item label="自我介绍">
          <el-input v-model="form.bio" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="技能标签">
          <el-input v-model="form.skills" placeholder="逗号分隔，例：LangChain, RAG, PyTorch" />
        </el-form-item>
        <el-form-item label="服务方向">
          <el-input v-model="form.serviceCategories" placeholder="逗号分隔，例：RAG 知识库, Agent, 大模型部署" />
        </el-form-item>
        <el-form-item label="从业年限">
          <el-input-number v-model="form.yearsOfExperience" :min="0" />
        </el-form-item>
        <el-form-item label="参考报价区间">
          <el-input-number v-model="form.priceMin" :min="0" :precision="2" />
          <span style="margin:0 8px;">~</span>
          <el-input-number v-model="form.priceMax" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="所在地">
          <el-input v-model="form.location" placeholder="例：北京 / 全球远程" />
        </el-form-item>
        <el-form-item label="当前状态">
          <el-select v-model="form.availableStatus" style="width:200px;">
            <el-option value="AVAILABLE" label="接单中" />
            <el-option value="BUSY" label="繁忙" />
            <el-option value="UNAVAILABLE" label="暂不接单" />
          </el-select>
        </el-form-item>
        <el-form-item label="典型案例">
          <el-input v-model="form.caseDescription" type="textarea" :rows="4" placeholder="一行一个案例最好" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存资料</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { developerApi } from '@/api/developer'

const loading = ref(false)
const saving = ref(false)
const form = reactive<any>({
  title: '', bio: '', skills: '', serviceCategories: '',
  yearsOfExperience: 0, priceMin: undefined, priceMax: undefined,
  location: '', availableStatus: 'AVAILABLE', caseDescription: ''
})

onMounted(async () => {
  loading.value = true
  try {
    const r = await developerApi.myProfile()
    if (r) Object.assign(form, r)
  } finally { loading.value = false }
})

const save = async () => {
  saving.value = true
  try {
    const has = !!form.id
    if (has) await developerApi.saveProfile(form)
    else await developerApi.createProfile(form)
    ElMessage.success('已保存，等待审核')
    const r = await developerApi.myProfile()
    if (r) Object.assign(form, r)
  } finally { saving.value = false }
}
</script>
