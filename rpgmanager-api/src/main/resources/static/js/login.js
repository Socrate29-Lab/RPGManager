import { api } from "./api.js";
import { saveSession, isLoggedIn } from "./auth.js";

if (isLoggedIn()) window.location.href = "characters.html";

const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const message = document.getElementById("message");
const toggle = document.getElementById("toggle");

if (new URLSearchParams(window.location.search).has("expired")) {
    message.textContent = "Votre session a expiré, veuillez vous reconnecter.";
}

toggle.addEventListener("click", () => {
    const showRegister = registerForm.hidden;
    registerForm.hidden = !showRegister;
    loginForm.hidden = showRegister;
    toggle.textContent = showRegister ? "Déjà un compte ? Se connecter" : "Pas encore de compte ? S'inscrire";
    message.textContent = "";
});

async function login (login, password) {
    const response = await api.post("/auth/login", {login, password });
    saveSession(response.token, response.expiresAt);
    window.location.href = "characters.html";
}

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = new FormData(loginForm);
    try {
        await login(data.get("login"), data.get("password"));
    }catch (error) {
        message.textContent = error.message;
    }
});

registerForm.addEventListener("submit", async(event) => {
    event.preventDefault();
    const data = new FormData(registerForm);
    try {
        await api.post("/api/players", {login: data.get("login"), password: data.get("password") });
        await login(data.get("login"), data.get("password")); //Pour connecter direct après l'inscription
    } catch (error) {
        message.textContent = error.message;
    }
});