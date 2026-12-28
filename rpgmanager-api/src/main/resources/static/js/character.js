import { api } from "./api.js";
import { requireLogin, logout } from "./auth.js";
import { notify } from "./notify.js";
import { downloadCharacterSheet } from "./sheet.js";
import { D10_ICON, EDIT_ICON, DOWNLOAD_ICON, LOGOUT_ICON } from "./icons.js";

requireLogin();
document.getElementById("logout").addEventListener("click", () => logout());
document.getElementById("logout").insertAdjacentHTML("afterbegin", LOGOUT_ICON);

const id = new URLSearchParams(window.location.search).get("id");
const path = `/api/characters/${id}`;

const EQUIPMENT_TYPES = new Set(["WEAPON", "ARMOR", "ACCESSORY"]);
const ITEM_TYPES = { WEAPON: "Arme", ARMOR: "Armure", ACCESSORY: "Accessoire",
                     CONSUMABLE: "Consommable", AMMUNITION: "Munition", MISC: "Divers" };
const UPGRADE_KINDS = { CHARACTERISTIC: "Caractéristique", SKILL: "Compétence", TALENT: "Talent" };
const UPGRADE_ROUTES = { CHARACTERISTIC: "characteristics", SKILL: "skills", TALENT: "talents" };

document.getElementById("download-sheet").insertAdjacentHTML("afterbegin", DOWNLOAD_ICON);
document.getElementById("edit-identity").innerHTML = EDIT_ICON;
let current = null;         // la fiche affichée
let catalogItems = [];      // le catalogue d'objets, chargé une fois

// ---------- Utilitaires ----------

function el(tag, text = "", className = "") {
  const element = document.createElement(tag);
  element.textContent = text;
  if (className) element.className = className;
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

function option(label, value) {
  const o = el("option", label);
  o.value = value;
  return o;
}

/** Exécute un appel qui renvoie la fiche, puis la réaffiche. Renvoie true en cas de succès. */
async function act(promise) {
  try {
    render(await promise);
    return true;
  } catch (error) {
    notify(error.message);
    return false;
  }
}

function askAmount(label) {
  const value = Number.parseInt(prompt(label), 10);
  return Number.isInteger(value) && value > 0 ? value : null;
}

// ---------- Jets de dés ----------

let lastRoll = null;   // la case du dernier résultat affiché

/** Un bouton qui lance 1d10 + bonus, et affiche le résultat dans resultCell. */
function diceButton(bonus, resultCell) {
  const b = button("", () => {
    const die = Math.floor(Math.random() * 10) + 1;
    if (lastRoll) lastRoll.textContent = "";
    resultCell.textContent = `${die} + ${bonus} = ${die + bonus}`;
    lastRoll = resultCell;
  });
  b.innerHTML = D10_ICON;
  b.title = `Lancer 1d10 + ${bonus}`;
  b.setAttribute("aria-label", `Lancer 1d10 + ${bonus}`);
  b.classList.add("dice");
  return b;
}

function rollCell(bonus) {
  const result = el("span", "", "roll");
  const cell = el("div", "", "roll-cell");
  cell.append(diceButton(bonus, result), result);
  return cell;
}

// ---------- Affichage ----------

function render(c) {
  current = c;
  lastRoll = null;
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
  document.getElementById("restore-luck").disabled = c.luck === 1;
  document.getElementById("spend-xp").disabled = !active;
  document.getElementById("creation-banner").hidden = active;
  document.getElementById("creation-link").href = `create.html?id=${c.characterID}`;

  renderCharacteristics(c);
  renderTraits(c);
  renderSkills(c);
  renderTalents(c);
  renderEquipment(c);
}

function renderCharacteristics(c) {
  const table = document.getElementById("characteristics");
  table.replaceChildren(row("Caractéristique", "Score", "Jet"));
  for (const ch of c.characteristics) {
    const score = ch.score === ch.baseScore ? ch.score : `${ch.score} (base ${ch.baseScore})`;
    table.appendChild(row(ch.name, score, rollCell(ch.score * 2)));
  }
}

function renderTraits(c) {
  const container = document.getElementById("traits");
  if (c.traits.length === 0) {
    container.replaceChildren(el("p", "Aucun trait."));
    return;
  }
  container.replaceChildren(...c.traits.map(t => {
    const quality = t.traitType === "QUALITY";
    const card = el("div", "", `trait-card ${quality ? "quality" : "flaw"}`);
    card.append(
        el("h3", t.name),
        el("span", quality ? "Qualité" : "Défaut", "badge"),
        el("p", t.description ?? ""));
    return card;
  }));
}

function renderSkills(c) {
  const table = document.getElementById("skills");
  table.replaceChildren(row("Compétence","Base", "Rang", "Total", "Jet"));
  for (const s of c.skills) {
    table.appendChild(row(s.name, s.baseValue, s.investedPoints, s.total, rollCell(s.total)));
  }
}

function renderTalents(c) {
  const container = document.getElementById("talents");
  if (c.talents.length === 0) {
    container.replaceChildren(el("p", "Aucun talent."));
    return;
  }
  container.replaceChildren(...c.talents.map(t => {
    const card = el("div", "", "talent-card");
    const head = el("div", "", "talent-head");
    head.append(el("h3", t.name), el("span", `Niveau ${t.level}`, "badge"));

    const buttons = el("div", "", "inline");
    for (let level = 1; level <= t.level; level++) {
      const b = button(`Niv. ${level}`, () => useTalent(t, level));
      b.title = `Utiliser au niveau ${level} (coûte ${level} de fatigue)`;
      buttons.appendChild(b);
    }

    card.append(head, el("p", t.description ?? ""), buttons);
    return card;
  }));
}

function renderEquipment(c) {
  // Objets équipés
  const equipped = c.inventory.filter(i => i.equippedQuantity > 0);
  const equippedTable = document.getElementById("equipped");
  equippedTable.replaceChildren(row("Objet", "Catégorie", "Équipé", ""));
  for (const i of equipped) {
    equippedTable.appendChild(row(i.name, ITEM_TYPES[i.itemType] ?? i.itemType, i.equippedQuantity,
        button("Déséquiper", () => act(api.post(`${path}/inventory/${i.itemID}/unequip`)))));
  }
  equippedTable.hidden = equipped.length === 0;
  document.getElementById("equipped-empty").hidden = equipped.length > 0;

  // Inventaire
  const inventory = document.getElementById("inventory");
  inventory.replaceChildren(row("Objet", "Catégorie", "Quantité", "Utilisations", ""));
  for (const i of c.inventory) {
    const actions = el("div", "", "inline");
    if (EQUIPMENT_TYPES.has(i.itemType)) {
      actions.appendChild(button("Équiper", () => equip(i), i.equippedQuantity >= i.quantity));
    }
    if (i.itemType === "CONSUMABLE") {
      actions.appendChild(button("Utiliser", () => act(api.post(`${path}/inventory/${i.itemID}/use`))));
    }
    inventory.appendChild(row(i.name, ITEM_TYPES[i.itemType] ?? i.itemType, i.quantity,
        i.usesPerUnit ? `${i.remainingUses} / ${i.usesPerUnit}` : "", actions));
  }
}

// ---------- Talents ----------

function useTalent(talent, level) {
  const missing = level - current.currentExhaust;
  if (missing > 0 && !confirm(
      `Il ne reste que ${current.currentExhaust} point(s) de fatigue. Utiliser « ${talent.name} » `
      + `au niveau ${level} coûtera aussi ${missing} PV. Continuer ?`)) {
    return;
  }
  act(api.post(`${path}/talents/${talent.talentID}/use`, { level }));
}

// ---------- Équipement ----------

async function equip(item, replaceItemID = null) {
  try {
    render(await api.post(`${path}/inventory/${item.itemID}/equip`, { replaceItemID }));
  } catch (error) {
    // L'API ne sait pas quel objet remplacer : on demande, puis on réessaie
    if (error.status === 409 && error.message.startsWith("Précisez")) {
      const replace = await askReplacement(item);
      if (replace !== null) equip(item, replace);
    } else {
      notify(error.message);
    }
  }
}

/** Ouvre la fenêtre de choix, et renvoie l'ID choisi (ou null si annulé). */
function askReplacement(item) {
  const dialog = document.getElementById("replace-dialog");
  const select = document.getElementById("replace-select");
  document.getElementById("replace-title").textContent = `Quel objet « ${item.name} » doit-il remplacer ?`;
  select.replaceChildren(...current.inventory
      .filter(i => i.equippedQuantity > 0 && i.itemID !== item.itemID)
      .map(i => option(i.name, i.itemID)));
  dialog.showModal();

  return new Promise(resolve => {
    dialog.addEventListener("close",
        () => resolve(dialog.returnValue === "ok" ? Number(select.value) : null),
        { once: true });
  });
}

// ---------- Dépenser l'expérience ----------

const xpDialog = document.getElementById("xp-dialog");

document.getElementById("spend-xp").addEventListener("click", async () => {
  if (await refreshUpgrades()) xpDialog.showModal();
});

async function refreshUpgrades() {
  try {
    const options = await api.get(`${path}/upgrades`);
    document.getElementById("xp-available").textContent = current.xp;

    const list = document.getElementById("upgrade-list");
    list.replaceChildren(row("Type", "Nom", "Rang", "Coût", ""));
    for (const o of options) {
      list.appendChild(row(UPGRADE_KINDS[o.kind], o.name, `${o.currentRank} → ${o.targetRank}`,
          `${o.cost} XP`, button("Acheter", () => buy(o))));
    }
    list.hidden = options.length === 0;
    document.getElementById("upgrade-empty").hidden = options.length > 0;
    return true;
  } catch (error) {
    notify(error.message);
    return false;
  }
}

async function buy(o) {
  if (!confirm(`Passer « ${o.name} » au rang ${o.targetRank} pour ${o.cost} XP ?`)) return;
  if (await act(api.post(`${path}/${UPGRADE_ROUTES[o.kind]}/${o.refID}/upgrade`))) {
    notify(`${o.name} passe au rang ${o.targetRank}`, "success");
    refreshUpgrades();      // l'XP a baissé : la liste change
  }
}

// ---------- Ajout d'objets ----------

const itemDialog = document.getElementById("item-dialog");
const itemSearch = document.getElementById("item-search");
const itemQuantity = document.getElementById("item-quantity");

document.getElementById("add-item").addEventListener("click", () => {
  itemSearch.value = "";
  itemQuantity.value = 1;
  renderCatalog();
  itemDialog.showModal();
  itemSearch.focus();
});

itemSearch.addEventListener("input", renderCatalog);

function renderCatalog() {
  const q = itemSearch.value.toLowerCase().trim();
  const matches = catalogItems.filter(i => q === ""
      || i.name.toLowerCase().includes(q)
      || (ITEM_TYPES[i.itemType] ?? "").toLowerCase().includes(q));

  document.getElementById("item-list").replaceChildren(...matches.map(item => {
    const li = el("li");
    li.append(el("span", `${item.name} (${ITEM_TYPES[item.itemType] ?? item.itemType})`),
              button("Ajouter", () => addItem(item)));
    return li;
  }));
}

async function addItem(item) {
  const quantity = Number(itemQuantity.value);
  if (!Number.isInteger(quantity) || quantity < 1) {
    notify("La quantité doit être un nombre entier positif");
    return;
  }
  if (await act(api.post(`${path}/inventory`, { itemID: item.itemID, quantity }))) {
    itemDialog.close();
    notify(`${quantity} × ${item.name} ajouté(s) à l'inventaire`, "success");
  }
}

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
  if (confirm("Utiliser la chance de ce personnage ?")) act(api.post(`${path}/luck/use`));
});

document.getElementById("restore-luck").addEventListener("click", () => {
  act(api.put(`${path}/luck/restore`));
});

// ---------- Identité ----------

const identityDialog = document.getElementById("identity-dialog");
const identityForm = document.getElementById("identity-form");

document.getElementById("edit-identity").addEventListener("click", async () => {
  try {
    const renowns = await api.get("/api/renowns");
    const select = document.getElementById("renown-select");
    select.replaceChildren(...renowns.map(r => option(r.name, r.renownID)));
    identityForm.elements.name.value = current.name;
    identityForm.elements.height.value = current.height;
    identityForm.elements.profession.value = current.profession;
    select.value = current.renownID;
    identityDialog.showModal();
  } catch (error) {
    notify(error.message);
  }
});

identityDialog.addEventListener("close", async () => {
  if (identityDialog.returnValue !== "ok") return;
  const data = new FormData(identityForm);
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
    notify(error.message);
  }
});

// ---------- Fiche PDF ----------

document.getElementById("download-sheet").addEventListener("click", async () => {
  try {
    await downloadCharacterSheet(id);
  } catch (error) {
    notify(error.message);
  }
});

// ---------- Chargement initial ----------

async function init() {
  try {
    catalogItems = await api.get("/api/items");
    render(await api.get(path));
  } catch (error) {
    notify(error.message);
  }
}

init();