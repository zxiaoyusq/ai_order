<template>
  <div class="message-center">
    <el-card body-style="padding:0;" style="width:280px;display:flex;flex-direction:column;">
      <div class="message-center__header">会话列表</div>
      <div style="flex:1;overflow:auto;">
        <div
          v-for="c in conversations"
          :key="c.id"
          @click="select(c)"
          :class="['conversation-item', { 'is-active': selected?.id === c.id }]"
        >
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <span style="font-weight:600;">{{ c.otherNickname || c.otherUsername }}</span>
            <el-badge v-if="c.unread > 0" :value="c.unread" />
          </div>
          <div class="muted" style="font-size:12px;margin-top:2px;">{{ c.lastMessage || '暂无消息' }}</div>
        </div>
        <el-empty v-if="conversations.length === 0" description="暂无会话" />
      </div>
    </el-card>
    <el-card body-style="padding:0;" style="flex:1;display:flex;flex-direction:column;">
      <template v-if="selected">
        <div class="message-center__header">
          与 {{ selected.otherNickname || selected.otherUsername }} 的对话
        </div>
        <div ref="msgScroll" class="message-list">
          <div v-for="m in messages" :key="m.id" :style="bubbleStyle(m)">
            <div :style="bubbleInnerStyle(m)">{{ m.content }}</div>
            <div class="muted" style="font-size:12px;margin-top:4px;">{{ formatDate(m.createdAt) }}</div>
          </div>
          <el-empty v-if="messages.length === 0" description="暂无消息" />
        </div>
        <div class="message-input">
          <el-input v-model="input" placeholder="说点什么..." @keyup.enter="send" />
          <el-button type="primary" :loading="sending" @click="send">发送</el-button>
        </div>
      </template>
      <el-empty v-else description="选择左侧的会话开始聊天" style="margin:auto;" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, watch, type CSSProperties } from 'vue'
import { useRoute } from 'vue-router'
import { createMessageWsClient, messageApi } from '@/api/message'
import { useAuthStore } from '@/stores/auth'
import { formatDate } from '@/utils/format'

const auth = useAuthStore()
const route = useRoute()
const conversations = ref<any[]>([])
const messages = ref<any[]>([])
const selected = ref<any>(null)
const input = ref('')
const sending = ref(false)
const msgScroll = ref<HTMLElement | null>(null)
let timer: any = null
let wsClient: any = null
let conversationSub: any = null

const meId = computed(() => auth.user?.id)

const loadConversations = async () => {
  conversations.value = await messageApi.conversations()
  const initialId = Number(route.query.id || 0)
  if (initialId && !selected.value) {
    const found = conversations.value.find((c: any) => c.id === initialId)
    if (found) await select(found)
  }
}

const select = async (c: any) => {
  selected.value = c
  await loadMessages()
  await messageApi.markRead(c.id)
  await loadConversations()
  subscribeConversation(c.id)
}

const loadMessages = async () => {
  if (!selected.value) return
  messages.value = await messageApi.messages(selected.value.id)
  await nextTick()
  if (msgScroll.value) msgScroll.value.scrollTop = msgScroll.value.scrollHeight
}

const send = async () => {
  if (!input.value.trim() || !selected.value) return
  sending.value = true
  try {
    const content = input.value
    input.value = ''
    if (wsClient?.connected) {
      wsClient.publish({
        destination: '/app/chat.send',
        body: JSON.stringify({ conversationId: selected.value.id, content, messageType: 'TEXT' })
      })
    } else {
      await messageApi.send(selected.value.id, { content, messageType: 'TEXT' })
      await loadMessages()
      await loadConversations()
    }
  } finally { sending.value = false }
}

const subscribeConversation = (id: number) => {
  if (!wsClient?.connected) return
  if (conversationSub) conversationSub.unsubscribe()
  conversationSub = wsClient.subscribe(`/topic/conversations/${id}`, (frame: any) => {
    const msg = JSON.parse(frame.body)
    if (selected.value?.id === msg.conversationId && !messages.value.some((m: any) => m.id === msg.id)) {
      messages.value.push(msg)
      nextTick(() => {
        if (msgScroll.value) msgScroll.value.scrollTop = msgScroll.value.scrollHeight
      })
      messageApi.markRead(id)
    }
  })
}

const bubbleStyle = (m: any): CSSProperties => ({
  display: 'flex',
  justifyContent: m.senderUserId === meId.value ? 'flex-end' : 'flex-start',
  flexDirection: 'column',
  alignItems: m.senderUserId === meId.value ? 'flex-end' : 'flex-start',
  marginBottom: '12px'
})
const bubbleInnerStyle = (m: any): CSSProperties => ({
  maxWidth: '70%',
  padding: '8px 12px',
  borderRadius: '8px',
  background: m.senderUserId === meId.value ? 'linear-gradient(135deg, #38d8c4, #7dd3fc)' : 'rgba(15, 23, 36, 0.96)',
  color: m.senderUserId === meId.value ? '#041016' : '#e7f3f6',
  border: m.senderUserId === meId.value ? 'none' : '1px solid rgba(124, 255, 230, 0.16)',
  whiteSpace: 'pre-wrap',
  wordBreak: 'break-word'
})

watch(() => route.query.id, async (val) => {
  if (!val) return
  const id = Number(val)
  const f = conversations.value.find((c: any) => c.id === id)
  if (f) await select(f)
})

onMounted(() => {
  loadConversations()
  wsClient = createMessageWsClient({
    onConversation: () => loadConversations()
  })
  const oldConnect = wsClient.onConnect
  wsClient.onConnect = (frame: any) => {
    oldConnect?.(frame)
    if (selected.value?.id) subscribeConversation(selected.value.id)
  }
  timer = setInterval(() => {
    loadConversations()
    if (selected.value) loadMessages()
  }, 5000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (conversationSub) conversationSub.unsubscribe()
  if (wsClient) wsClient.deactivate()
})
</script>
