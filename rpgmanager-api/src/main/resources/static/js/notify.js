/** Pour afficher des messages temporaires en haut de l'écran type error ou success */7
export function notify(message, type = "error") {
    const host = document.querySelector("dialog[open]") ?? document.body;
    let container = host.querySelector(":score > .toasts");
    if (!container) {
        container = document.createElement("div");
        container.className = "toasts";
        host.appendChild(container);
    }

    const toast = document.createElement("div");
    toast.className = `toast $ {type}`;
    toast.textContent = message; 
    toast.addEventListener("click", () => toast.remove());
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 5000);
}