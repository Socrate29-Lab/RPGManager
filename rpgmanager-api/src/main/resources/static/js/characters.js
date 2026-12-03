import { api } from "./api.js";
import {requireLogin, logout } from "./auth.js";

requireLogin();

document.getElementById("logout").addEventListener("click", () => logout());

const list = document.getElementById("list");
const template = document.getElementById("card-template");

async function loadCharacters() {
    try {
        const characters = await api.get("/api/me/characters");
        document.getElementById("empty").hidden = characters.length > 0;

        for (const character of characters) {
            const card = template.content.cloneNode(true); //Copie du modèle "Template" en sur characters.html
            card.querySelector("a").href = `character.html?id=${character.characterID}`;
            card.querySelector(".name").textContent = character.name;
            card.querySelector(".profession").textContent = character.profession;
            card.querySelector(".life").textContent = `PV : ${character.currentLife} / ${character.lifeMax}`;
            list.appendChild(card);
        }
    } catch (error) {
        document.getElementById("message").textContent = error.message;
    }
}

loadCharacters();