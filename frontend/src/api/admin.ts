import request from '@/utils/request'
import type { PageResult } from '@/types/common'

export const adminApi = {
  users: (params: { role?: string; keyword?: string; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/users', { params }),
  enableUser: (id: number) => request.put<any, void>(`/api/admin/users/${id}/enable`),
  disableUser: (id: number) => request.put<any, void>(`/api/admin/users/${id}/disable`),

  developers: (params: { auditStatus?: string; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/developers', { params }),
  approveDeveloper: (id: number) => request.put<any, void>(`/api/admin/developers/${id}/approve`),
  rejectDeveloper: (id: number) => request.put<any, void>(`/api/admin/developers/${id}/reject`),

  services: (params: { auditStatus?: string; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/services', { params }),
  approveService: (id: number) => request.put<any, void>(`/api/admin/services/${id}/approve`),
  rejectService: (id: number) => request.put<any, void>(`/api/admin/services/${id}/reject`),

  demands: (params: { auditStatus?: string; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/demands', { params }),
  approveDemand: (id: number) => request.put<any, void>(`/api/admin/demands/${id}/approve`),
  rejectDemand: (id: number) => request.put<any, void>(`/api/admin/demands/${id}/reject`),

  orders: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/orders', { params }),
  dashboard: () => request.get<any, any>('/api/admin/dashboard'),
  paymentOrders: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/finance/payment-orders', { params }),
  transactions: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/finance/transactions', { params }),
  commissions: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/finance/commissions', { params }),
  withdraws: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/finance/withdraws', { params }),
  reviews: (params: { visible?: boolean; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/admin/reviews', { params }),
  hideReview: (id: number) => request.put<any, void>(`/api/admin/reviews/${id}/hide`),
  showReview: (id: number) => request.put<any, void>(`/api/admin/reviews/${id}/show`)
}
