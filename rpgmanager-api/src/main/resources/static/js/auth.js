const TOKEN_KEY = "rpg_token";
const EXPIRES_KEY = "rpg_expires";

export function saveSession(token, expiresAt) {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(EXPIRES_KEY, expiresAt);
}

export function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

export function isLoggedIn() {
    const expires = localStorage.getItem(EXPIRES_KEY);
    return getToken() !== null && expires !== null && new Date(expires) > new Date();
}

export function logout(expired = false) {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(EXPIRES_KEY);
    window.location.href = expired ? "index.html?expired" : "index.html";
}

export function requireLogin() {
    if (!isLoggedIn()) logout(getToken() !== null);
}