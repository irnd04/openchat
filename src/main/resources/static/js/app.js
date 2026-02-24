'use strict';

const app = {
    nickname: null,
    currentRoomId: null,
    currentRoomName: null,
    stompClient: null,
    subscriptions: {},

    init() {
        document.getElementById('nickname-btn').addEventListener('click', () => this.setNickname());
        document.getElementById('nickname-input').addEventListener('keydown', e => {
            if (e.key === 'Enter') this.setNickname();
        });
        document.getElementById('create-room-btn').addEventListener('click', () => this.createRoom());
        document.getElementById('room-name-input').addEventListener('keydown', e => {
            if (e.key === 'Enter') this.createRoom();
        });
        document.getElementById('send-btn').addEventListener('click', () => this.sendMessage());
        document.getElementById('message-input').addEventListener('keydown', e => {
            if (e.key === 'Enter') this.sendMessage();
        });
        document.getElementById('back-btn').addEventListener('click', () => this.leaveRoom());
    },

    showPage(pageId) {
        document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
        document.getElementById(pageId).classList.add('active');
    },

    setNickname() {
        const input = document.getElementById('nickname-input');
        const name = input.value.trim();
        if (!name) return;
        this.nickname = name;
        document.getElementById('current-nickname').textContent = name;
        this.showPage('lobby-page');
        this.loadRooms();
        this.connectWebSocket();
    },

    connectWebSocket() {
        const socket = new SockJS('/ws');
        this.stompClient = Stomp.over(socket);
        this.stompClient.debug = null; // 디버그 로그 끄기
        this.stompClient.connect({}, () => {
            console.log('WebSocket connected');
        }, err => {
            console.error('WebSocket error:', err);
            setTimeout(() => this.connectWebSocket(), 3000);
        });
    },

    async loadRooms() {
        try {
            const res = await fetch('/api/rooms');
            const rooms = await res.json();
            const list = document.getElementById('room-list');
            list.innerHTML = '';
            rooms.forEach(room => {
                const div = document.createElement('div');
                div.className = 'room-item';
                div.innerHTML = `
                    <div>
                        <div class="room-name">${this.escapeHtml(room.roomName)}</div>
                        <div class="room-meta">${this.escapeHtml(room.createdBy)}님이 생성</div>
                    </div>
                `;
                div.addEventListener('click', () => this.joinRoom(room.roomId, room.roomName));
                list.appendChild(div);
            });
        } catch (e) {
            console.error('Failed to load rooms:', e);
        }
    },

    async createRoom() {
        const input = document.getElementById('room-name-input');
        const name = input.value.trim();
        if (!name) return;

        try {
            const res = await fetch('/api/rooms', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ roomName: name, nickname: this.nickname })
            });
            const room = await res.json();
            input.value = '';
            this.joinRoom(room.roomId, room.roomName);
        } catch (e) {
            console.error('Failed to create room:', e);
        }
    },

    async joinRoom(roomId, roomName) {
        this.currentRoomId = roomId;
        this.currentRoomName = roomName;
        document.getElementById('chat-room-name').textContent = roomName;
        document.getElementById('messages').innerHTML = '';

        this.showPage('chat-page');

        // REST로 입장 처리
        await fetch(`/api/rooms/${roomId}/join`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nickname: this.nickname })
        });

        // 기존 메시지 로드
        await this.loadMessages(roomId);

        // 참여자 목록 로드
        await this.loadParticipants(roomId);

        // STOMP 구독
        this.subscribeToRoom(roomId);

        // STOMP로 입장 알림
        this.stompClient.send(`/app/chat.join/${roomId}`, {},
            JSON.stringify({ nickname: this.nickname }));

        document.getElementById('message-input').focus();
    },

    subscribeToRoom(roomId) {
        // 메시지 구독
        this.subscriptions.messages = this.stompClient.subscribe(`/topic/room.${roomId}`, msg => {
            const data = JSON.parse(msg.body);
            if (data.type === 'JOIN') {
                this.appendSystemMessage(`${this.escapeHtml(data.nickname)}님이 입장했습니다.`);
            } else if (data.type === 'LEAVE') {
                this.appendSystemMessage(`${this.escapeHtml(data.nickname)}님이 퇴장했습니다.`);
            } else {
                this.appendMessage(data);
            }
        });

        // 참여자 목록 구독
        this.subscriptions.participants = this.stompClient.subscribe(`/topic/room.${roomId}.participants`, msg => {
            const participants = JSON.parse(msg.body);
            this.updateParticipantList(participants);
        });
    },

    unsubscribeFromRoom() {
        if (this.subscriptions.messages) {
            this.subscriptions.messages.unsubscribe();
            this.subscriptions.messages = null;
        }
        if (this.subscriptions.participants) {
            this.subscriptions.participants.unsubscribe();
            this.subscriptions.participants = null;
        }
    },

    async leaveRoom() {
        if (!this.currentRoomId) return;

        const roomId = this.currentRoomId;

        // STOMP로 퇴장 알림
        this.stompClient.send(`/app/chat.leave/${roomId}`, {},
            JSON.stringify({ nickname: this.nickname }));

        this.unsubscribeFromRoom();
        this.currentRoomId = null;
        this.currentRoomName = null;

        this.showPage('lobby-page');
        this.loadRooms();
    },

    async loadMessages(roomId) {
        try {
            const res = await fetch(`/api/rooms/${roomId}/messages?limit=50`);
            const messages = await res.json();
            // 역순으로 표시 (최신이 아래)
            messages.reverse().forEach(m => this.appendMessage(m));
        } catch (e) {
            console.error('Failed to load messages:', e);
        }
    },

    async loadParticipants(roomId) {
        try {
            const res = await fetch(`/api/rooms/${roomId}/participants`);
            const participants = await res.json();
            this.updateParticipantList(participants);
        } catch (e) {
            console.error('Failed to load participants:', e);
        }
    },

    sendMessage() {
        const input = document.getElementById('message-input');
        const content = input.value.trim();
        if (!content || !this.currentRoomId) return;

        this.stompClient.send(`/app/chat.sendMessage/${this.currentRoomId}`, {},
            JSON.stringify({ sender: this.nickname, content: content }));
        input.value = '';
    },

    appendMessage(msg) {
        const container = document.getElementById('messages');
        const div = document.createElement('div');
        const isMine = msg.sender === this.nickname;
        div.className = `message-bubble ${isMine ? 'mine' : 'others'}`;

        const time = msg.createdAt ? new Date(msg.createdAt).toLocaleTimeString('ko-KR', {
            hour: '2-digit', minute: '2-digit'
        }) : '';

        div.innerHTML = `
            <div class="sender">${this.escapeHtml(msg.sender)}</div>
            <div>${this.escapeHtml(msg.content)}</div>
            <div class="time">${time}</div>
        `;
        container.appendChild(div);
        container.scrollTop = container.scrollHeight;
    },

    appendSystemMessage(text) {
        const container = document.getElementById('messages');
        const div = document.createElement('div');
        div.className = 'system-message';
        div.textContent = text;
        container.appendChild(div);
        container.scrollTop = container.scrollHeight;
    },

    updateParticipantList(participants) {
        const list = document.getElementById('participant-list');
        list.innerHTML = '';
        participants.forEach(p => {
            const li = document.createElement('li');
            li.textContent = p.nickname;
            list.appendChild(li);
        });
        document.getElementById('participant-count').textContent = `${participants.length}명`;
    },

    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
};

document.addEventListener('DOMContentLoaded', () => app.init());
