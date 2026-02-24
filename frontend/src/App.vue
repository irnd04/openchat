<template>
  <LoginView v-if="!auth.isAuthenticated" />
  <div v-else class="app-layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2><i>OpenChat</i></h2>
        <div class="user-info">
          <span class="nickname-badge">{{ auth.nickname }}</span>
          <button class="btn-logout" @click="handleLogout">로그아웃</button>
        </div>
      </div>

      <div class="create-room">
        <input v-model="roomName" placeholder="새 채팅방 이름" @keydown.enter="createRoom">
        <button @click="createRoom">+</button>
      </div>

      <div class="room-tabs">
        <button :class="{ active: !browsing }" @click="closeBrowse">내 채팅방</button>
        <button :class="{ active: browsing }" @click="openBrowse">방 찾기</button>
      </div>

      <div class="room-list">
        <template v-if="!browsing">
          <div v-for="room in rooms" :key="room.roomId"
               class="room-item" :class="{ active: selectedRoomId === room.roomId }"
               @click="selectRoom(room.roomId)">
            <div class="room-info">
              <div class="room-name">{{ room.roomName }}</div>
              <div class="room-meta">{{ room.createdBy }}</div>
            </div>
            <span v-if="unreadCounts[room.roomId] > 0" class="unread-badge">{{ unreadCounts[room.roomId] }}</span>
            <button class="btn-leave" @click.stop="leaveRoom(room)" title="나가기">←</button>
            <button v-if="room.createdBy === auth.nickname" class="btn-delete" @click.stop="deleteRoom(room)">×</button>
          </div>
        </template>

        <template v-else>
          <div v-for="room in allRooms" :key="room.roomId" class="room-item">
            <div class="room-info">
              <div class="room-name">{{ room.roomName }}</div>
              <div class="room-meta">{{ room.createdBy }}</div>
            </div>
            <button v-if="isJoined(room.roomId)" class="btn-joined" disabled>참여중</button>
            <button v-else class="btn-join" @click.stop="joinRoom(room)">참여</button>
          </div>
        </template>
      </div>
    </aside>

    <main class="main-content">
      <ChatView v-if="selectedRoomId" :key="selectedRoomId" :room-id="selectedRoomId" :room-name="selectedRoomName" />
      <div v-else class="empty-state">
        <p>채팅방을 선택하세요</p>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onUnmounted } from 'vue'
import { useAuthStore } from './stores/auth'
import api from './services/api'
import * as stomp from './services/stomp'
import LoginView from './views/LoginView.vue'
import ChatView from './views/ChatView.vue'

const auth = useAuthStore()
const rooms = ref([])
const roomName = ref('')
const selectedRoomId = ref(null)
const selectedRoomName = ref('')
const browsing = ref(false)
const allRooms = ref([])
const unreadCounts = reactive({})

// 방별 STOMP 구독 관리
const roomSubscriptions = {}
let readDebounceTimer = null

watch(() => auth.isAuthenticated, async (isAuth) => {
  if (isAuth) {
    await loadRooms()
    stomp.setReconnectHandler(subscribeAllRooms)
    await stomp.connect(auth.token)
    subscribeAllRooms()
  }
}, { immediate: true })

onUnmounted(() => {
  unsubscribeAllRooms()
})

async function loadRooms() {
  const { data } = await api.get('/rooms/my')
  rooms.value = data
  // 서버에서 받은 unreadCount로 초기화
  for (const room of data) {
    unreadCounts[room.roomId] = room.unreadCount || 0
  }
}

function subscribeAllRooms() {
  unsubscribeAllRooms()
  for (const room of rooms.value) {
    subscribeRoom(room.roomId)
  }
}

function subscribeRoom(roomId) {
  if (roomSubscriptions[roomId]) return
  const sub = stomp.subscribe(`/topic/room.${roomId}`, data => {
    if (data.type === 'JOIN' || data.type === 'LEAVE' || data.type === 'ROOM_DELETED' || data.type === 'READ') return
    if (selectedRoomId.value === roomId) {
      // 현재 보고있는 방이면 debounce read 처리 (1초)
      clearTimeout(readDebounceTimer)
      readDebounceTimer = setTimeout(() => {
        api.post(`/rooms/${roomId}/read`).catch(() => {})
      }, 1000)
    } else {
      // 아니면 unread 증가
      unreadCounts[roomId] = (unreadCounts[roomId] || 0) + 1
    }
  })
  if (sub) roomSubscriptions[roomId] = sub
}

function unsubscribeRoom(roomId) {
  if (roomSubscriptions[roomId]) {
    roomSubscriptions[roomId].unsubscribe()
    delete roomSubscriptions[roomId]
  }
}

function unsubscribeAllRooms() {
  for (const roomId of Object.keys(roomSubscriptions)) {
    roomSubscriptions[roomId].unsubscribe()
    delete roomSubscriptions[roomId]
  }
}

async function createRoom() {
  const name = roomName.value.trim()
  if (!name) return
  const { data } = await api.post('/rooms', { roomName: name })
  roomName.value = ''
  rooms.value.unshift(data)
  unreadCounts[data.roomId] = 0
  subscribeRoom(data.roomId)
  selectRoom(data.roomId)
}

async function selectRoom(roomId) {
  const room = rooms.value.find(r => r.roomId === roomId)
  selectedRoomId.value = roomId
  selectedRoomName.value = room?.roomName || ''
  browsing.value = false

  // unread 리셋 + 서버에 읽음 표시
  unreadCounts[roomId] = 0
  try {
    await api.post(`/rooms/${roomId}/read`)
  } catch { /* ignore */ }
}

async function openBrowse() {
  const { data } = await api.get('/rooms')
  allRooms.value = data
  browsing.value = true
}

function closeBrowse() {
  browsing.value = false
}

function isJoined(roomId) {
  return rooms.value.some(r => r.roomId === roomId)
}

async function joinRoom(room) {
  const { data } = await api.post(`/rooms/${room.roomId}/join`)
  rooms.value.unshift(data)
  unreadCounts[data.roomId] = 0
  subscribeRoom(data.roomId)
  browsing.value = false
  selectRoom(data.roomId)
}

async function leaveRoom(room) {
  if (!confirm('채팅방을 나가시겠습니까?')) return
  await api.delete(`/rooms/${room.roomId}/leave`)
  unsubscribeRoom(room.roomId)
  delete unreadCounts[room.roomId]
  rooms.value = rooms.value.filter(r => r.roomId !== room.roomId)
  if (selectedRoomId.value === room.roomId) {
    selectedRoomId.value = null
    selectedRoomName.value = ''
  }
}

async function deleteRoom(room) {
  if (!confirm('정말 삭제하시겠습니까?')) return
  await api.delete('/rooms/' + room.roomId)
  unsubscribeRoom(room.roomId)
  delete unreadCounts[room.roomId]
  rooms.value = rooms.value.filter(r => r.roomId !== room.roomId)
  if (selectedRoomId.value === room.roomId) {
    selectedRoomId.value = null
    selectedRoomName.value = ''
  }
}

function handleLogout() {
  unsubscribeAllRooms()
  stomp.disconnect()
  auth.logout()
}
</script>
