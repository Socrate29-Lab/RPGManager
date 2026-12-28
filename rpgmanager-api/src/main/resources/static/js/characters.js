import { api } from "./api.js";
import {requireLogin, logout } from "./auth.js";
import { downloadBlankSheet } from "./sheet.js";
import { notify } from "./notify.js";
import { DOWNLOAD_ICON, LOGOUT_ICON } from "./icons.js";

requireLogin();

document.getElementById("blank-sheet").insertAdjacentHTML("afterbegin", DOWNLOAD_ICON);
document.getElementById("logout").addEventListener("click", () => logout());
document.getElementById("logout").insertAdjacentHTML("afterbegin", LOGOUT_ICON);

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
            list.insertBefore(card, document.getElementById("new-character"));
        }
    } catch (error) {
        document.getElementById("message").textContent = error.message;
    }
}

document.getElementById("blank-sheet").addEventListener("click", async () => {
  try {
    await downloadBlankSheet();
  } catch (error) {
    notify(error.message);
  }
});

loadCharacters();