import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layouts/PublicLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/views/public/Home.vue') },
      { path: 'login', name: 'Login', component: () => import('@/views/public/Login.vue') },
      { path: 'register', name: 'Register', component: () => import('@/views/public/Register.vue') },
      { path: 'developers', name: 'DeveloperList', component: () => import('@/views/public/DeveloperList.vue') },
      { path: 'developers/:id', name: 'DeveloperDetail', component: () => import('@/views/public/DeveloperDetail.vue') },
      { path: 'services', name: 'ServiceList', component: () => import('@/views/public/ServiceList.vue') },
      { path: 'services/:id', name: 'ServiceDetail', component: () => import('@/views/public/ServiceDetail.vue') },
      { path: 'demands', name: 'DemandList', component: () => import('@/views/public/DemandList.vue') },
      { path: 'demands/:id', name: 'DemandDetail', component: () => import('@/views/public/DemandDetail.vue') }
    ]
  },
  {
    path: '/client',
    component: () => import('@/layouts/ClientLayout.vue'),
    meta: { role: 'CLIENT' },
    children: [
      { path: '', redirect: '/client/dashboard' },
      { path: 'dashboard', component: () => import('@/views/client/ClientDashboard.vue') },
      { path: 'profile', component: () => import('@/views/client/ClientProfile.vue') },
      { path: 'demands', component: () => import('@/views/client/ClientDemandList.vue') },
      { path: 'demands/create', component: () => import('@/views/client/ClientDemandCreate.vue') },
      { path: 'demands/:id/edit', component: () => import('@/views/client/ClientDemandEdit.vue') },
      { path: 'quotes', component: () => import('@/views/client/ClientQuoteList.vue') },
      { path: 'orders', component: () => import('@/views/client/ClientOrderList.vue') },
      { path: 'messages', component: () => import('@/views/client/ClientMessages.vue') }
    ]
  },
  {
    path: '/dev',
    component: () => import('@/layouts/DeveloperLayout.vue'),
    meta: { role: 'DEVELOPER' },
    children: [
      { path: '', redirect: '/dev/dashboard' },
      { path: 'dashboard', component: () => import('@/views/developer/DeveloperDashboard.vue') },
      { path: 'profile', component: () => import('@/views/developer/DeveloperProfileEdit.vue') },
      { path: 'services', component: () => import('@/views/developer/DeveloperServiceList.vue') },
      { path: 'services/create', component: () => import('@/views/developer/DeveloperServiceCreate.vue') },
      { path: 'services/:id/edit', component: () => import('@/views/developer/DeveloperServiceEdit.vue') },
      { path: 'demands', component: () => import('@/views/developer/DeveloperDemandList.vue') },
      { path: 'quotes', component: () => import('@/views/developer/DeveloperQuoteList.vue') },
      { path: 'orders', component: () => import('@/views/developer/DeveloperOrderList.vue') },
      { path: 'messages', component: () => import('@/views/developer/DeveloperMessages.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { role: 'ADMIN' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('@/views/admin/AdminDashboard.vue') },
      { path: 'users', component: () => import('@/views/admin/AdminUserList.vue') },
      { path: 'developers', component: () => import('@/views/admin/AdminDeveloperList.vue') },
      { path: 'services', component: () => import('@/views/admin/AdminServiceList.vue') },
      { path: 'demands', component: () => import('@/views/admin/AdminDemandList.vue') },
      { path: 'orders', component: () => import('@/views/admin/AdminOrderList.vue') },
      { path: 'finance', component: () => import('@/views/admin/AdminFinance.vue') },
      { path: 'reviews', component: () => import('@/views/admin/AdminReviewList.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  const required = (to.matched.find(r => r.meta?.role)?.meta as any)?.role as string | undefined
  if (required) {
    if (!auth.isLoggedIn) {
      ElMessage.warning('请先登录')
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (auth.role !== required) {
      ElMessage.error('当前账号无权限访问该页面')
      return false
    }
  }
  return true
})

export default router
