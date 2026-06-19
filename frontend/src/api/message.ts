import request from '@/utils/request'
import { Client } from '@stomp/stompjs'
import { useAuthStore } from '@/stores/auth'

export const messageApi = {
  conversations: () => request.get<any, any[]>('/api/conversations'),
  openConversation: (body: { clientUserId: number; developerUserId: number; demandId?: number; servicePackageId?: number }) =>
    request.post<any, any>('/api/conversations', body),
  messages: (id: number) => request.get<any, any[]>(`/api/conversations/${id}/messages`),
  send: (id: number, body: { content: string; messageType?: string; cardRefId?: number }) =>
    request.post<any, any>(`/api/conversations/${id}/messages`, body),
  markRead: (id: number) => request.put<any, void>(`/api/conversations/${id}/read`)
}

export const createMessageWsClient = (handlers: {
  onMessage?: (msg: any) => void
  onConversation?: (conversation: any) => void
}) => {
  const auth = useAuthStore()
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const client = new Client({
    brokerURL: `${protocol}//${window.location.host}/ws`,
    connectHeaders: { Authorization: `Bearer ${auth.token}` },
    reconnectDelay: 3000,
    onConnect: () => {
      if (auth.user?.id) {
        client.subscribe(`/topic/users/${auth.user.id}/conversations`, frame => {
          handlers.onConversation?.(JSON.parse(frame.body))
        })
      }
    }
  })
  client.activate()
  return client
}
