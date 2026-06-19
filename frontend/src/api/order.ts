import request from '@/utils/request'
import type { PageResult } from '@/types/common'

export const orderApi = {
  listClient: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/client/orders', { params }),
  listDeveloper: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/dev/orders', { params }),
  detail: (id: number) => request.get<any, any>(`/api/orders/${id}`),
  mockPay: (id: number) => request.put<any, any>(`/api/orders/${id}/mock-pay`),
  createPaymentOrder: (orderId: number) =>
    request.post<any, any>('/api/payments/orders', { orderId, channel: 'MOCK', idempotencyKey: `order-${orderId}` }),
  milestones: (orderId: number) => request.get<any, any[]>(`/api/orders/${orderId}/milestones`),
  replaceMilestones: (orderId: number, list: any[]) =>
    request.put<any, any[]>(`/api/client/orders/${orderId}/milestones`, list),
  submitMilestone: (id: number, deliveryNote: string) =>
    request.put<any, any>(`/api/dev/milestones/${id}/submit`, { deliveryNote }),
  acceptMilestone: (id: number) => request.put<any, any>(`/api/client/milestones/${id}/accept`),
  rejectMilestone: (id: number, rejectReason: string) =>
    request.put<any, any>(`/api/client/milestones/${id}/reject`, { rejectReason }),
  submitDelivery: (id: number, deliveryNote: string) =>
    request.put<any, any>(`/api/orders/${id}/submit-delivery`, { deliveryNote }),
  acceptDelivery: (id: number) => request.put<any, any>(`/api/orders/${id}/accept-delivery`),
  reviews: (orderId: number) => request.get<any, any[]>(`/api/orders/${orderId}/reviews`),
  createReview: (orderId: number, body: { rating: number; content?: string }) =>
    request.post<any, any>(`/api/orders/${orderId}/reviews`, body),
  cancel: (id: number) => request.put<any, any>(`/api/orders/${id}/cancel`)
}
