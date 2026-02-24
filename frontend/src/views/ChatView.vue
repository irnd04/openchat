<template>
  <div class="chat-container">
    <div class="chat-header">
      <h3>{{ roomName }}</h3>
      <span class="participant-badge">{{ participants.length }}명</span>
    </div>

    <div class="chat-body">
      <div ref="messagesEl" class="messages" @scroll="onScroll">
        <div v-for="(msg, i) in messages" :key="i"
             :class="msg.system ? 'system-message' : 'message-row ' + (msg.sender === auth.nickname ? 'mine' : 'others')">
          <template v-if="msg.system">{{ msg.text }}</template>
          <template v-else>
            <div class="msg-meta" v-if="msg.sender === auth.nickname">
              <span v-if="msg.unreadCount > 0" class="read-count">{{ msg.unreadCount }}</span>
              <span class="time">{{ formatTime(msg.createdAt) }}</span>
            </div>
            <div class="message-bubble" :class="msg.sender === auth.nickname ? 'mine' : 'others'">
              <div class="sender">{{ msg.sender }}</div>
              <div>{{ msg.content }}</div>
            </div>
            <div class="msg-meta" v-if="msg.sender !== auth.nickname">
              <span v-if="msg.unreadCount > 0" class="read-count">{{ msg.unreadCount }}</span>
              <span class="time">{{ formatTime(msg.createdAt) }}</span>
            </div>
          </template>
        </div>
      </div>

      <div class="participants-panel">
        <h4>참여자</h4>
        <ul>
          <li v-for="p in participants" :key="p.nickname">{{ p.nickname }}</li>
        </ul>
      </div>
    </div>

    <div class="chat-input">
      <input v-model="messageInput" placeholder="메시지를 입력하세요" @keydown.enter="sendMessage">
      <button id="send-btn" @click="sendMessage">전송</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'
import * as stomp from '../services/stomp'

const props = defineProps({
  roomId: { type: String, required: true },
  roomName: { type: String, default: '' }
})

const auth = useAuthStore()

const messages = ref([])
const participants = ref([])
const messageInput = ref('')
const messagesEl = ref(null)
const nextCursor = ref(null)
const loadingMore = ref(false)

let msgSub = null
let partSub = null

onMounted(async () => {
  // 메시지 히스토리 로드
  const { data: page } = await api.get(`/rooms/${props.roomId}/messages?limit=50`)
  nextCursor.value = page.nextCursor
  messages.value = page.messages.reverse()

  await nextTick()
  scrollToBottom()

  // 참여자 목록 로드
  const { data: parts } = await api.get(`/rooms/${props.roomId}/participants`)
  participants.value = parts

  // STOMP 구독 (App.vue에서 이미 연결됨)
  msgSub = stomp.subscribe(`/topic/room.${props.roomId}`, data => {
    if (data.type === 'JOIN') {
      messages.value.push({ system: true, text: `${data.nickname}님이 입장했습니다.` })
    } else if (data.type === 'LEAVE') {
      messages.value.push({ system: true, text: `${data.nickname}님이 퇴장했습니다.` })
    } else if (data.type === 'ROOM_DELETED') {
      alert('채팅방이 삭제되었습니다.')
      return
    } else if (data.type === 'READ') {
      // 읽음 이벤트: 본인의 READ는 이미 서버 계산에 반영되므로 무시
      if (String(data.userId) === String(auth.userId)) return
      const readSeq = data.seq
      for (const msg of messages.value) {
        if (!msg.system && msg.seq && msg.seq <= readSeq && msg.unreadCount > 0) {
          msg.unreadCount--
        }
      }
      return
    } else {
      messages.value.push(data)
    }
    nextTick(() => scrollToBottom())
  })

  partSub = stomp.subscribe(`/topic/room.${props.roomId}.participants`, data => {
    participants.value = data
  })
})

onUnmounted(() => {
  if (msgSub) msgSub.unsubscribe()
  if (partSub) partSub.unsubscribe()
})

function sendMessage() {
  const content = messageInput.value.trim()
  if (!content) return
  stomp.send(`/app/chat.sendMessage/${props.roomId}`, { content })
  messageInput.value = ''
}

async function onScroll() {
  const el = messagesEl.value
  if (!el || el.scrollTop > 0 || !nextCursor.value || loadingMore.value) return

  loadingMore.value = true
  const prevHeight = el.scrollHeight

  try {
    const { data: page } = await api.get(
      `/rooms/${props.roomId}/messages?limit=50&before=${encodeURIComponent(nextCursor.value)}`)
    nextCursor.value = page.nextCursor
    const older = page.messages.reverse()
    messages.value = [...older, ...messages.value]
    await nextTick()
    el.scrollTop = el.scrollHeight - prevHeight
  } finally {
    loadingMore.value = false
  }
}

function scrollToBottom() {
  const el = messagesEl.value
  if (el) el.scrollTop = el.scrollHeight
}

function formatTime(ts) {
  if (!ts) return ''
  return new Date(ts).toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit' })
}
</script>
