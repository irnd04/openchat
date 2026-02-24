'use strict';

const Auth = {
    getToken() {
        return localStorage.getItem('token');
    },

    getRefreshToken() {
        return localStorage.getItem('refreshToken');
    },

    getNickname() {
        return localStorage.getItem('nickname');
    },

    save(token, refreshToken, nickname) {
        localStorage.setItem('token', token);
        localStorage.setItem('refreshToken', refreshToken);
        localStorage.setItem('nickname', nickname);
    },

    clear() {
        localStorage.removeItem('token');
        localStorage.removeItem('refreshToken');
        localStorage.removeItem('nickname');
    },

    headers() {
        return {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + this.getToken()
        };
    },

    requireAuth() {
        if (!this.getToken() && !this.getRefreshToken()) {
            window.location.href = '/login';
            return false;
        }
        return true;
    },

    async tryRefresh() {
        const refreshToken = this.getRefreshToken();
        if (!refreshToken) return false;

        try {
            const res = await fetch('/api/auth/refresh', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ refreshToken })
            });
            if (!res.ok) return false;

            const data = await res.json();
            this.save(data.token, data.refreshToken, data.nickname);
            return true;
        } catch (e) {
            return false;
        }
    },

    async apiFetch(url, options = {}) {
        options.headers = this.headers();
        let res = await fetch(url, options);

        if (res.status === 401) {
            // access token 만료 → refresh 시도
            const refreshed = await this.tryRefresh();
            if (refreshed) {
                options.headers = this.headers();
                res = await fetch(url, options);
                if (res.status === 401) {
                    this.clear();
                    window.location.href = '/login';
                    return null;
                }
                return res;
            }
            this.clear();
            window.location.href = '/login';
            return null;
        }
        return res;
    }
};
