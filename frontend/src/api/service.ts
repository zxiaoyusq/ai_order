import request from '@/utils/request'
import type { PageResult } from '@/types/common'

export const serviceApi = {
  listPublic: (params: { keyword?: string; category?: string; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/services', { params }),
  detail: (id: number) => request.get<any, any>(`/api/services/${id}`),
  listMine: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/developer/services', { params }),
  create: (body: any) => request.post<any, any>('/api/developer/services', body),
  update: (id: number, body: any) => request.put<any, any>(`/api/developer/services/${id}`, body),
  remove: (id: number) => request.delete<any, void>(`/api/developer/services/${id}`),
  publish: (id: number) => request.put<any, any>(`/api/developer/services/${id}/publish`),
  offline: (id: number) => request.put<any, any>(`/api/developer/services/${id}/offline`)
}
