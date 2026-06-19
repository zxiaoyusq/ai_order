import request from '@/utils/request'
import type { PageResult } from '@/types/common'

export const quoteApi = {
  submit: (body: any) => request.post<any, any>('/api/dev/quotes', body),
  listForDeveloper: (params: { page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/dev/quotes', { params }),
  listForClient: (params: { demandId?: number; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/client/quotes', { params }),
  accept: (id: number) => request.put<any, any>(`/api/client/quotes/${id}/accept`),
  reject: (id: number) => request.put<any, any>(`/api/client/quotes/${id}/reject`),
  withdraw: (id: number) => request.put<any, any>(`/api/dev/quotes/${id}/withdraw`)
}
