<template>
  <div>
    <header class="app-header">
      <h2><i>OpenChat</i></h2>
      <div class="header-right">
        <span class="nickname-badge">{{ auth.nickname }}</span>
        <button class="btn-logout" @click="auth.logout()">로그아웃</button>
      </div>
    </header>

    <div class="lobby-container">
      <div class="create-room">
        <input v-model="roomName" placeholder="새 채팅방 이름" @keydown.enter="createRoom">
        <button @click="createRoom">만들기</button>
      </div>

      <div class="room-list">
        <div v-for="room in rooms" :key="room.roomId" class="room-item">
          <div class="room-info" @click="enterRoom(room.roomId)">
            <div class="room-name">{{ room.roomName }}</div>
            <div class="room-meta">{{ room.createdBy }}님이 생성</div>
          </div>
          <button v-if="room.createdBy === auth.nickname" class="btn-delete" @click.stop="deleteRoom(room)">삭제</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'

const router = useRouter()
const auth = useAuthStore()

const roomName = ref('')
const rooms = ref([])

onMounted(async () => {
  const { data } = await api.get('/rooms')
  rooms.value = data
})

async function createRoom() {
  const name = roomName.value.trim()
  if (!name) return
  const { data } = await api.post('/rooms', { roomName: name })
  roomName.value = ''
  router.push('/chat/' + data.roomId)
}

function enterRoom(roomId) {
  router.push('/chat/' + roomId)
}

async function deleteRoom(room) {
  if (!confirm('정말 삭제하시겠습니까?')) return
  await api.delete('/rooms/' + room.roomId)
  rooms.value = rooms.value.filter(r => r.roomId !== room.roomId)
}
</script>
