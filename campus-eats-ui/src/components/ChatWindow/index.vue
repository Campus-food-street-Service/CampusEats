<template>
  <div class="chat-window">
    <div class="chat-header">
      <span>订单聊天</span>
      <el-tag v-if="connected" type="success" size="small">已连接</el-tag>
      <el-tag v-else type="danger" size="small">已断开</el-tag>
    </div>

    <div class="chat-messages" ref="msgContainer">
      <div v-if="messages.length === 0 && !loading" class="chat-empty">暂无消息，发送第一条消息吧</div>
      <div v-for="msg in messages" :key="msg.id || msg.messageId" class="chat-bubble-wrap" :class="isSelf(msg) ? 'self' : 'other'">
        <div class="chat-bubble-meta">
          <span class="chat-bubble-name">{{ msg.senderName || '用户' }}</span>
          <span class="chat-bubble-time">{{ formatTime(msg.createTime) }}</span>
        </div>
        <div class="chat-bubble">{{ msg.content }}</div>
      </div>
      <div v-if="loading" class="chat-loading">加载中...</div>
    </div>

    <div class="chat-input-area">
      <el-input
        v-model="inputText"
        type="textarea"
        :rows="2"
        placeholder="输入消息..."
        :disabled="!connected"
        @keydown.enter.exact.prevent="sendMessage"
      />
      <el-button type="primary" :disabled="!canSend" @click="sendMessage" :loading="sending">
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup name="ChatWindow">
import { ref, watch, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'

const props = defineProps({
  orderId: { type: [Number, String], required: true },
  senderType: { type: String, default: 'MERCHANT' },
  apiBase: { type: String, default: '' }
})

const connected = ref(false)
const loading = ref(false)
const sending = ref(false)
const messages = ref([])
const inputText = ref('')
const msgContainer = ref(null)
let ws = null

const canSend = computed(() => connected.value && inputText.value.trim() && !sending.value)

function isSelf(msg) {
  const currentSenderId = parseInt(localStorage.getItem('chat_sender_id') || '0')
  return msg.senderId === currentSenderId
}

function formatTime(time) {
  if (!time) return ''
  if (Array.isArray(time)) {
    const [y, m, d, h, min, s] = time
    return `${pad(h)}:${pad(min)}`
  }
  const str = String(time)
  if (str.length >= 16) {
    return str.substring(11, 16)
  }
  return str
}

function pad(n) {
  return String(n).padStart(2, '0')
}

function scrollToBottom() {
  nextTick(() => {
    if (msgContainer.value) {
      msgContainer.value.scrollTop = msgContainer.value.scrollHeight
    }
  })
}

async function loadHistory() {
  if (!props.apiBase) return
  loading.value = true
  try {
    const url = `${props.apiBase}/chat/${props.orderId}/messages`
    const token = getToken()
    const headers = {}
    if (token) {
      headers['Authorization'] = 'Bearer ' + token
    }
    const res = await fetch(url, { headers })
    const data = await res.json()
    if (data.rows && Array.isArray(data.rows)) {
      messages.value = data.rows
    } else if (data.data && Array.isArray(data.data)) {
      messages.value = data.data
    } else if (data.code === 200 && Array.isArray(data.data)) {
      messages.value = data.data
    } else if (data.code === 0 && Array.isArray(data.data)) {
      messages.value = data.data
    } else if (Array.isArray(data)) {
      messages.value = data
    }
  } catch (e) {
    console.error('加载聊天记录失败:', e)
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function connectWebSocket() {
  if (!props.orderId) return
  const token = getToken()
  if (!token) {
    console.warn('ChatWindow: 未获取到token，无法连接WebSocket')
    return
  }

  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.host
  const url = `${protocol}//${host}/ws/chat/${props.orderId}?token=${encodeURIComponent(token)}&senderType=${props.senderType}`

  try {
    ws = new WebSocket(url)
    ws.onopen = () => {
      connected.value = true
    }

    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        if (data.type === 'chat') {
          messages.value.push({
            id: data.messageId,
            messageId: data.messageId,
            orderId: data.orderId,
            senderId: data.senderId,
            senderType: data.senderType,
            senderName: data.senderName,
            content: data.content,
            createTime: data.createTime
          })
          scrollToBottom()
        }
      } catch (e) {
        console.error('解析消息失败:', e)
      }
    }

    ws.onclose = () => {
      connected.value = false
    }

    ws.onerror = () => {
      connected.value = false
    }
  } catch (e) {
    console.error('WebSocket连接失败:', e)
    connected.value = false
  }
}

function sendMessage() {
  if (!canSend.value) return
  const content = inputText.value.trim()
  if (!content) return

  sending.value = true
  if (ws && ws.readyState === WebSocket.OPEN) {
    ws.send(JSON.stringify({ content }))
    inputText.value = ''
    sending.value = false
    scrollToBottom()
  } else {
    sendViaRest(content)
  }
}

async function sendViaRest(content) {
  if (!props.apiBase) {
    sending.value = false
    ElMessage.error('连接已断开，无法发送')
    return
  }
  try {
    const token = getToken()
    const url = `${props.apiBase}/chat/${props.orderId}/send`
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = 'Bearer ' + token
    }
    const res = await fetch(url, {
      method: 'POST',
      headers,
      body: JSON.stringify({ content })
    })
    const data = await res.json()
    if (data.code === 200 || data.code === 0) {
      inputText.value = ''
    } else {
      ElMessage.error(data.msg || '发送失败')
    }
  } catch (e) {
    ElMessage.error('发送失败，请重试')
  } finally {
    sending.value = false
    scrollToBottom()
  }
}

onMounted(() => {
  loadHistory()
  connectWebSocket()
})

onUnmounted(() => {
  if (ws) {
    ws.close()
    ws = null
  }
  connected.value = false
})
</script>

<style scoped>
.chat-window {
  display: flex;
  flex-direction: column;
  height: 400px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
  background: #fafafa;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  font-weight: 500;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chat-empty {
  text-align: center;
  color: #999;
  font-size: 13px;
  margin-top: 60px;
}

.chat-loading {
  text-align: center;
  color: #999;
  font-size: 12px;
}

.chat-bubble-wrap {
  max-width: 80%;
  display: flex;
  flex-direction: column;
}

.chat-bubble-wrap.self {
  align-self: flex-end;
  align-items: flex-end;
}

.chat-bubble-wrap.other {
  align-self: flex-start;
  align-items: flex-start;
}

.chat-bubble-meta {
  font-size: 11px;
  color: #999;
  margin-bottom: 2px;
  display: flex;
  gap: 6px;
}

.chat-bubble {
  padding: 8px 13px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  white-space: pre-wrap;
}

.chat-bubble-wrap.self .chat-bubble {
  background: #409eff;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.chat-bubble-wrap.other .chat-bubble {
  background: #fff;
  color: #333;
  border: 1px solid #ebeef5;
  border-bottom-left-radius: 4px;
}

.chat-input-area {
  display: flex;
  gap: 8px;
  padding: 10px 16px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  align-items: flex-end;
}

.chat-input-area .el-textarea {
  flex: 1;
}
</style>
