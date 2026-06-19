import request from '@/utils/request'
import type { PageResult } from '@/types/common'

export const demandApi = {
  listPublic: (params: { keyword?: string; category?: string; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/demands', { params }),
  detail: (id: number) => request.get<any, any>(`/api/demands/${id}`),
  listMine: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/client/demands', { params }),
  create: (body: any) => request.post<any, any>('/api/client/demands', body),
  update: (id: number, body: any) => request.put<any, any>(`/api/client/demands/${id}`, body),
  remove: (id: number) => request.delete<any, void>(`/api/client/demands/${id}`),
  publish: (id: number) => request.put<any, any>(`/api/client/demands/${id}/publish`),
  close: (id: number) => request.put<any, any>(`/api/client/demands/${id}/close`)
}
