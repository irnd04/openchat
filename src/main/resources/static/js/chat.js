'use strict';

(function () {
    if (!Auth.requireAuth()) return;

    const nickname = Auth.getNickname();
    const pathParts = window.location.pathname.split('/');
    const roomId = pathParts[pathParts.length - 1];
    let stompClient = null;
    let subscriptions = {};
    let nextCursor = null;
    let loadingMore = false;

    init();

    async function init() {
        // 메시지 히스토리 로드
        const msgRes = await Auth.apiFetch('/api/rooms/' + roomId + '/messages?limit=50');
        if (!msgRes) return;

        // 입장
        await Auth.apiFetch('/api/rooms/' + roomId + '/join', { method: 'POST' });

        const page = await msgRes.json();
        nextCursor = page.nextCursor;
        page.messages.reverse().forEach(m => appendMessage(m));

        // 참여자 로드
        await loadParticipants();

        // WebSocket 연결
        connectWebSocket();

        // 이벤트 바인딩
        document.getElementById('send-btn').addEventListener('click', sendMessage);
        document.getElementById('message-input').addEventListener('keydown', e => {
            if (e.key === 'Enter') sendMessage();
        });
        document.getElementById('back-btn').addEventListener('click', leaveRoom);

        // 스크롤 이벤트 - 위로 스크롤 시 이전 메시지 로드
        document.getElementById('messages').addEventListener('scroll', onScroll);

        document.getElementById('message-input').focus();
    }

    async function onScroll(e) {
        const container = e.target;
        if (container.scrollTop > 0 || !nextCursor || loadingMore) return;

        loadingMore = true;
        const prevHeight = container.scrollHeight;

        const res = await Auth.apiFetch(
            '/api/rooms/' + roomId + '/messages?limit=50&before=' + encodeURIComponent(nextCursor));
        if (!res) { loadingMore = false; return; }

        const page = await res.json();
        nextCursor = page.nextCursor;

        // 이전 메시지를 상단에 prepend (역순으로 넣어야 시간순)
        const messages = page.messages.reverse();
        const fragment = document.createDocumentFragment();
        messages.forEach(m => {
            const div = createMessageElement(m);
            fragment.appendChild(div);
        });
        container.insertBefore(fragment, container.firstChild);

        // 스크롤 위치 유지
        container.scrollTop = container.scrollHeight - prevHeight;
        loadingMore = false;
    }

    function connectWebSocket() {
        const socket = new SockJS('/ws');
        stompClient = Stomp.over(socket);
        stompClient.debug = null;

        stompClient.connect(
            { 'Authorization': 'Bearer ' + Auth.getToken() },
            () => {
                // 메시지 구독
                subscriptions.messages = stompClient.subscribe('/topic/room.' + roomId, msg => {
                    const data = JSON.parse(msg.body);
                    if (data.type === 'JOIN') {
                        appendSystemMessage(escapeHtml(data.nickname) + '님이 입장했습니다.');
                    } else if (data.type === 'LEAVE') {
                        appendSystemMessage(escapeHtml(data.nickname) + '님이 퇴장했습니다.');
                    } else if (data.type === 'ROOM_DELETED') {
                        alert('채팅방이 삭제되었습니다.');
                        window.location.href = '/lobby';
                    } else {
                        appendMessage(data);
                    }
                });

                // 참여자 구독
                subscriptions.participants = stompClient.subscribe('/topic/room.' + roomId + '.participants', msg => {
                    updateParticipantList(JSON.parse(msg.body));
                });

                // STOMP 입장 알림
                stompClient.send('/app/chat.join/' + roomId, {}, '{}');
            },
            err => {
                console.error('WebSocket error:', err);
                setTimeout(connectWebSocket, 3000);
            }
        );
    }

    function sendMessage() {
        const input = document.getElementById('message-input');
        const content = input.value.trim();
        if (!content || !stompClient) return;

        stompClient.send('/app/chat.sendMessage/' + roomId, {},
            JSON.stringify({ content: content }));
        input.value = '';
    }

    function leaveRoom() {
        if (stompClient) {
            stompClient.send('/app/chat.leave/' + roomId, {}, '{}');
            if (subscriptions.messages) subscriptions.messages.unsubscribe();
            if (subscriptions.participants) subscriptions.participants.unsubscribe();
            stompClient.disconnect();
        }
        window.location.href = '/lobby';
    }

    async function loadParticipants() {
        const res = await Auth.apiFetch('/api/rooms/' + roomId + '/participants');
        if (!res) return;
        updateParticipantList(await res.json());
    }

    function createMessageElement(msg) {
        const div = document.createElement('div');
        const isMine = msg.sender === nickname;
        div.className = 'message-bubble ' + (isMine ? 'mine' : 'others');

        const time = msg.createdAt ? new Date(msg.createdAt).toLocaleTimeString('ko-KR', {
            hour: '2-digit', minute: '2-digit'
        }) : '';

        div.innerHTML =
            '<div class="sender">' + escapeHtml(msg.sender) + '</div>' +
            '<div>' + escapeHtml(msg.content) + '</div>' +
            '<div class="time">' + time + '</div>';
        return div;
    }

    function appendMessage(msg) {
        const container = document.getElementById('messages');
        container.appendChild(createMessageElement(msg));
        container.scrollTop = container.scrollHeight;
    }

    function appendSystemMessage(text) {
        const container = document.getElementById('messages');
        const div = document.createElement('div');
        div.className = 'system-message';
        div.textContent = text;
        container.appendChild(div);
        container.scrollTop = container.scrollHeight;
    }

    function updateParticipantList(participants) {
        const list = document.getElementById('participant-list');
        list.innerHTML = '';
        participants.forEach(p => {
            const li = document.createElement('li');
            li.textContent = p.nickname;
            list.appendChild(li);
        });
        document.getElementById('participant-count').textContent = participants.length + '명';
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
})();
