'use strict';

(function () {
    if (!Auth.requireAuth()) return;

    const nickname = Auth.getNickname();
    document.getElementById('current-nickname').textContent = nickname;

    document.getElementById('logout-btn').addEventListener('click', () => {
        Auth.clear();
        window.location.href = '/login';
    });

    document.getElementById('create-room-btn').addEventListener('click', createRoom);
    document.getElementById('room-name-input').addEventListener('keydown', e => {
        if (e.key === 'Enter') createRoom();
    });

    loadRooms();

    async function loadRooms() {
        const res = await Auth.apiFetch('/api/rooms');
        if (!res) return;
        const rooms = await res.json();
        const list = document.getElementById('room-list');
        list.innerHTML = '';

        rooms.forEach(room => {
            const div = document.createElement('div');
            div.className = 'room-item';

            const info = document.createElement('div');
            info.className = 'room-info';
            info.innerHTML = `
                <div class="room-name">${escapeHtml(room.roomName)}</div>
                <div class="room-meta">${escapeHtml(room.createdBy)}님이 생성</div>
            `;
            info.addEventListener('click', () => {
                window.location.href = '/chat/' + room.roomId;
            });
            div.appendChild(info);

            if (room.createdBy === nickname) {
                const delBtn = document.createElement('button');
                delBtn.className = 'btn-delete';
                delBtn.textContent = '삭제';
                delBtn.addEventListener('click', async e => {
                    e.stopPropagation();
                    if (!confirm('정말 삭제하시겠습니까?')) return;
                    const delRes = await Auth.apiFetch('/api/rooms/' + room.roomId, { method: 'DELETE' });
                    if (delRes && delRes.ok) {
                        div.remove();
                    }
                });
                div.appendChild(delBtn);
            }

            list.appendChild(div);
        });
    }

    async function createRoom() {
        const input = document.getElementById('room-name-input');
        const name = input.value.trim();
        if (!name) return;

        const res = await Auth.apiFetch('/api/rooms', {
            method: 'POST',
            body: JSON.stringify({ roomName: name })
        });
        if (!res) return;
        const room = await res.json();
        input.value = '';
        window.location.href = '/chat/' + room.roomId;
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
})();
