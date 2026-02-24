<template>
  <div class="chat-container">
    <div class="chat-header">
      <button id="back-btn" @click="leave">&larr; 나가기</button>
      <h3>{{ roomName }}</h3>
      <span class="participant-badge">{{ participants.length }}명</span>
    </div>

    <div class="chat-body">
      <div ref="messagesEl" class="messages" @scroll="onScroll">
        <div v-for="(msg, i) in messages" :key="i"
             :class="msg.system ? 'system-message' : 'message-bubble ' + (msg.sender === auth.nickname ? 'mine' : 'others')">
          <template v-if="msg.system">{{ msg.text }}</template>
          <template v-else>
            <div class="sender">{{ msg.sender }}</div>
            <div>{{ msg.content }}</div>
            <div class="time">{{ formatTime(msg.createdAt) }}</div>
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
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'
import * as stomp from '../services/stomp'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const roomId = route.params.roomId
const roomName = ref('')
const messages = ref([])
const participants = ref([])
const messageInput = ref('')
const messagesEl = ref(null)
const nextCursor = ref(null)
const loadingMore = ref(false)

let msgSub = null
let partSub = null

onMounted(async () => {
  // 방 이름 조회
  try {
    const { data: rooms } = await api.get('/rooms')
    const room = rooms.find(r => String(r.roomId) === String(roomId))
    if (room) roomName.value = room.roomName
  } catch {}

  // 메시지 히스토리 로드
  const { data: page } = await api.get(`/rooms/${roomId}/messages?limit=50`)
  nextCursor.value = page.nextCursor
  messages.value = page.messages.reverse()

  await nextTick()
  scrollToBottom()

  // STOMP 연결 + 구독
  await stomp.connect(auth.token)

  msgSub = stomp.subscribe(`/topic/room.${roomId}`, data => {
    if (data.type === 'JOIN') {
      messages.value.push({ system: true, text: `${data.nickname}님이 입장했습니다.` })
    } else if (data.type === 'LEAVE') {
      messages.value.push({ system: true, text: `${data.nickname}님이 퇴장했습니다.` })
    } else if (data.type === 'ROOM_DELETED') {
      alert('채팅방이 삭제되었습니다.')
      router.push('/lobby')
      return
    } else {
      messages.value.push(data)
    }
    nextTick(() => scrollToBottom())
  })

  partSub = stomp.subscribe(`/topic/room.${roomId}.participants`, data => {
    participants.value = data
  })

  // 입장 알림
  stomp.send(`/app/chat.join/${roomId}`)
})

onUnmounted(() => {
  if (msgSub) msgSub.unsubscribe()
  if (partSub) partSub.unsubscribe()
  // disconnect하지 않음 — SPA에서 연결 유지
  // 서버의 SessionDisconnectEvent는 실제 WebSocket 끊길 때만 발생
  // 방을 나갈 때는 chat.leave를 보내서 참여자 정리
  stomp.send(`/app/chat.leave/${roomId}`)
})

function sendMessage() {
  const content = messageInput.value.trim()
  if (!content) return
  stomp.send(`/app/chat.sendMessage/${roomId}`, { content })
  messageInput.value = ''
}

function leave() {
  router.push('/lobby')
}

async function onScroll() {
  const el = messagesEl.value
  if (!el || el.scrollTop > 0 || !nextCursor.value || loadingMore.value) return

  loadingMore.value = true
  const prevHeight = el.scrollHeight

  try {
    const { data: page } = await api.get(
      `/rooms/${roomId}/messages?limit=50&before=${encodeURIComponent(nextCursor.value)}`)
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
