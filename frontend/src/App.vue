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
import { ref, onMounted } from 'vue'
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

onMounted(async () => {
  if (auth.isAuthenticated) {
    await loadRooms()
  }
})

async function loadRooms() {
  const { data } = await api.get('/rooms/my')
  rooms.value = data
}

async function createRoom() {
  const name = roomName.value.trim()
  if (!name) return
  const { data } = await api.post('/rooms', { roomName: name })
  roomName.value = ''
  rooms.value.unshift(data)
  selectRoom(data.roomId)
}

function selectRoom(roomId) {
  const room = rooms.value.find(r => r.roomId === roomId)
  selectedRoomId.value = roomId
  selectedRoomName.value = room?.roomName || ''
  browsing.value = false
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
  browsing.value = false
  selectRoom(data.roomId)
}

async function leaveRoom(room) {
  if (!confirm('채팅방을 나가시겠습니까?')) return
  await api.delete(`/rooms/${room.roomId}/leave`)
  rooms.value = rooms.value.filter(r => r.roomId !== room.roomId)
  if (selectedRoomId.value === room.roomId) {
    selectedRoomId.value = null
    selectedRoomName.value = ''
  }
}

async function deleteRoom(room) {
  if (!confirm('정말 삭제하시겠습니까?')) return
  await api.delete('/rooms/' + room.roomId)
  rooms.value = rooms.value.filter(r => r.roomId !== room.roomId)
  if (selectedRoomId.value === room.roomId) {
    selectedRoomId.value = null
    selectedRoomName.value = ''
  }
}

function handleLogout() {
  stomp.disconnect()
  auth.logout()
}
</script>
