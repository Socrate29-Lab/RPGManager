import { getToken, logout } from "./auth.js";

async function request(path, { method = "GET", body } = {}) {
    const headers = { "Content-Type": "application/json" };
    const token = getToken();
    if (token) headers ["Authorization"] = `Bearer ${token}`;

    const response = await fetch(path, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    });

    if (response.status === 401 && token) {
        logout(true);
        throw new Error("Session expirée");
    }

    if(!response.ok) {
        let message = `Erreur ${response.status}`;
        try {
            const problem = await response.json();
            if (problem.detail) message = problem.detail;
        } catch { /* corps vide ou non JSON */ }
        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    return response.status === 204 ? null : response.json();
}

export const api = {
    get: (path) => request(path),
    post: (path, body) => request(path, {method: "POST", body }),
    put: (path, body) => request(path, {method: "PUT", body }),
    delete: (path) => request(path, {method: "DELETE"})
};