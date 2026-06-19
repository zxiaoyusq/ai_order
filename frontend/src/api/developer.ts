import request from '@/utils/request'
import type { PageResult } from '@/types/common'

export const developerApi = {
  list: (params: { keyword?: string; category?: string; page?: number; pageSize?: number }) =>
    request.get<any, PageResult<any>>('/api/developers', { params }),
  detail: (userId: number) => request.get<any, any>(`/api/developers/${userId}`),
  myProfile: () => request.get<any, any>('/api/developer/profile'),
  saveProfile: (body: any) => request.put<any, any>('/api/developer/profile', body),
  createProfile: (body: any) => request.post<any, any>('/api/developer/profile', body)
}
