'use strict';

const Auth = {
    getToken() {
        return localStorage.getItem('token');
    },

    getNickname() {
        return localStorage.getItem('nickname');
    },

    save(token, nickname) {
        localStorage.setItem('token', token);
        localStorage.setItem('nickname', nickname);
    },

    clear() {
        localStorage.removeItem('token');
        localStorage.removeItem('nickname');
    },

    headers() {
        return {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + this.getToken()
        };
    },

    requireAuth() {
        if (!this.getToken()) {
            window.location.href = '/login';
            return false;
        }
        return true;
    },

    async apiFetch(url, options = {}) {
        options.headers = this.headers();
        const res = await fetch(url, options);
        if (res.status === 401) {
            this.clear();
            window.location.href = '/login';
            return null;
        }
        return res;
    }
};
