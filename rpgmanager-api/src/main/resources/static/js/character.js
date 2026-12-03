import { api } from "./api.js";
import { requireLogin, logout } from "./auth.js";

requireLogin();
document.getElementById("logout").addEventListener("click", () => logout());

const id = new URLSearchParams(window.location.search).get("id");
const path = `/api/characters/${id}`;
const message = document.getElementById("message");

let current = null;        // la fiche affichée
let catalogItems = [];     // le catalogue d'objets, chargé une fois

// ---------- Utilitaires ----------

/** Crée un élément avec un texte, sans jamais interpréter de HTML. */
function el(tag, text = "") {
  const element = document.createElement(tag);
  element.textContent = text;
  return element;
}

function row(...cells) {
  const tr = document.createElement("tr");
  for (const cell of cells) {
    const td = document.createElement("td");
    if (cell instanceof Node) td.appendChild(cell); else td.textContent = cell;
    tr.appendChild(td);
  }
  return tr;
}

function button(label, onClick, disabled = false) {
  const b = el("button", label);
  b.disabled = disabled;
  b.addEventListener("click", onClick);
  return b;
}

/** Exécute un appel qui renvoie la fiche, puis la réaffiche. */
async function act(promise) {
  message.textContent = "";
  try {
    render(await promise);
  } catch (error) {
    message.textContent = error.message;
  }
}

function askAmount(label) {
  const value = Number.parseInt(prompt(label), 10);
  return Number.isInteger(value) && value > 0 ? value : null;
}

// ---------- Affichage ----------

function render(c) {
  current = c;
  const active = c.status === "ACTIVE";
  document.title = `RPGManager — ${c.name}`;

  document.getElementById("name").textContent = c.name;
  document.getElementById("identity").textContent = `${c.profession} · ${c.height} · ${c.renownName}`;

  document.getElementById("life-label").textContent = `PV : ${c.currentLife} / ${c.lifeMax}`;
  Object.assign(document.getElementById("life-bar"), { value: c.currentLife, max: c.lifeMax || 1 });
  document.getElementById("exhaust-label").textContent = `Fatigue : ${c.currentExhaust} / ${c.exhaustMax}`;
  Object.assign(document.getElementById("exhaust-bar"), { value: c.currentExhaust, max: c.exhaustMax || 1 });

  document.getElementById("stats").textContent =
      `XP disponible : ${c.xp} (total ${c.totalXp}) · Chance : ${c.luck === 1 ? "disponible" : "utilisée"}`;
  document.getElementById("use-luck").disabled = c.luck === 0;

  const banner = document.getElementById("creation-banner");
  banner.hidden = active;
  document.getElementById("creation-link").href = `create.html?id=${c.characterID}`;

  // Caractéristiques
  const characteristics = document.getElementById("characteristics");
  characteristics.replaceChildren(row("Caractéristique", "Score", ""));
  for (const ch of c.characteristics) {
    characteristics.appendChild(row(ch.name, ch.score,
        button("+1", () => upgrade("characteristics", ch.characID, ch.name, ch.score + 1),
               !active || ch.score >= 5)));
  }

  // Traits
  const traits = document.getElementById("traits");
  traits.replaceChildren(...c.traits.map(t =>
      el("li", `${t.name} (${t.traitType === "QUALITY" ? "qualité" : "défaut"})${t.modulation ? " — " + t.modulation : ""}`)));

  // Compétences
  const skills = document.getElementById("skills");
  skills.replaceChildren(row("Compétence", "Rang", "Total", ""));
  for (const s of c.skills) {
    skills.appendChild(row(s.name, s.investedPoints, s.total,
        button("+1", () => upgrade("skills", s.skillID, s.name, s.investedPoints + 1),
               !active || s.investedPoints >= 5)));
  }

  // Talents
  const talents = document.getElementById("talents");
  talents.replaceChildren(row("Talent", "Niveau", ""));
  for (const t of c.talents) {
    talents.appendChild(row(t.name, t.level,
        button("+1", () => upgrade("talents", t.talentID, t.name, t.level + 1),
               !active || t.level >= 5)));
  }
  document.getElementById("learn-talent").hidden = !active;
  refreshTalentSelect();

  // Inventaire
  const inventory = document.getElementById("inventory");
  inventory.replaceChildren(row("Objet", "Catégorie", "Quantité", "Équipé", "Utilisations"));
  for (const i of c.inventory) {
    inventory.appendChild(row(i.name, i.itemType, i.quantity, i.equippedQuantity,
        i.usesPerUnit ? `${i.remainingUses} / ${i.usesPerUnit}` : ""));
  }
}

// ---------- Progression en XP ----------

function upgrade(kind, refId, name, targetRank) {
  if (confirm(`Faire progresser « ${name} » au rang ${targetRank} ? L'XP sera dépensée.`)) {
    act(api.post(`${path}/${kind}/${refId}/upgrade`));
  }
}

let allTalents = [];

function refreshTalentSelect() {
  const known = new Set(current.talents.map(t => t.talentID));
  const select = document.getElementById("talent-select");
  select.replaceChildren(...allTalents
      .filter(t => !known.has(t.talentID))
      .map(t => {
        const option = el("option", t.name);
        option.value = t.talentID;
        return option;
      }));
}

document.getElementById("learn-talent-button").addEventListener("click", () => {
  const select = document.getElementById("talent-select");
  if (!select.value) return;
  const name = select.options[select.selectedIndex].textContent;
  upgrade("talents", select.value, name, 1);
});

// ---------- Actions en jeu ----------

for (const b of document.querySelectorAll("[data-amount]")) {
  b.addEventListener("click", () => {
    const amount = askAmount(b.dataset.label);
    if (amount !== null) act(api.post(`${path}/${b.dataset.amount}`, { amount }));
  });
}

for (const b of document.querySelectorAll("[data-put]")) {
  b.addEventListener("click", () => act(api.put(`${path}/${b.dataset.put}`)));
}

document.getElementById("use-luck").addEventListener("click", () => {
  if (confirm("Utiliser le point de chance ?")) act(api.post(`${path}/luck/use`));
});

// ---------- Identité ----------

const dialog = document.getElementById("identity-dialog");
const form = document.getElementById("identity-form");

document.getElementById("edit-identity").addEventListener("click", async () => {
  try {
    const renowns = await api.get("/api/renowns");
    const select = document.getElementById("renown-select");
    select.replaceChildren(...renowns.map(r => {
      const option = el("option", r.name);
      option.value = r.renownID;
      return option;
    }));
    form.elements.name.value = current.name;
    form.elements.height.value = current.height;
    form.elements.profession.value = current.profession;
    select.value = current.renownID;
    dialog.showModal();
  } catch (error) {
    message.textContent = error.message;
  }
});

dialog.addEventListener("close", async () => {
  if (dialog.returnValue !== "ok") return;
  const data = new FormData(form);
  try {
    let updated = await api.put(`${path}/identity`, {
      name: data.get("name"), height: data.get("height"), profession: data.get("profession"),
    });
    const renownID = Number(data.get("renownID"));
    if (renownID !== current.renownID) {
      updated = await api.put(`${path}/renown`, { renownID });
    }
    render(updated);
  } catch (error) {
    message.textContent = error.message;
  }
});

// ---------- Ajout d'objets ----------

const search = document.getElementById("item-search");
const results = document.getElementById("item-results");

search.addEventListener("input", () => {
  const q = search.value.toLowerCase().trim();
  results.replaceChildren();
  if (q.length < 2) return;                        // on attend au moins 2 lettres

  for (const item of catalogItems.filter(i => i.name.toLowerCase().includes(q)).slice(0, 10)) {
    const li = el("li", `${item.name} (${item.itemType}) `);
    li.appendChild(button("Ajouter", () => {
      const quantity = askAmount(`Quantité de « ${item.name} » à ajouter`);
      if (quantity !== null) {
        act(api.post(`${path}/inventory`, { itemID: item.itemID, quantity }));
        search.value = "";
        results.replaceChildren();
      }
    }));
    results.appendChild(li);
  }
});

// ---------- Chargement initial ----------

async function init() {
  try {
    [catalogItems, allTalents] = await Promise.all([api.get("/api/items"), api.get("/api/talents")]);
    render(await api.get(path));
  } catch (error) {
    message.textContent = error.message;
  }
}

init();