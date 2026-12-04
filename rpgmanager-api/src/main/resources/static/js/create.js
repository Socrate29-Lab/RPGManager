import { api } from "./api.js";
import { requireLogin } from "./auth.js";

requireLogin();

const CREATION_COST = [0, 1, 2, 4, 8, 16];        // coût d'un rang (non cumulatif)

const message = document.getElementById("message");
let characterId = new URLSearchParams(window.location.search).get("id");
let current = null;                                 // la fiche en cours de création
let catalog = { traits: [], talents: [] };

// ---------- Utilitaires ----------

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

/** Une liste déroulante de rangs, de 0 à 5, avec leur coût. */
function rankSelect(value, onChange) {
  const select = document.createElement("select");
  for (let rank = 0; rank <= 5; rank++) {
    const option = el("option", rank === 0 ? "—" : `${rank} (${CREATION_COST[rank]} pt)`);
    option.value = rank;
    select.appendChild(option);
  }
  select.value = value;
  select.addEventListener("change", () => onChange(Number(select.value)));
  return select;
}

/** Exécute un appel qui renvoie la fiche, puis réaffiche tout. */
async function act(promise) {
  message.textContent = "";
  try {
    current = await promise;
    renderAll();
  } catch (error) {
    message.textContent = error.message;
    renderAll();                                    // remet l'affichage dans l'état réel
  }
}

const path = () => `/api/characters/${characterId}`;

// ---------- Navigation entre les étapes ----------

function showStep(step) {
  for (const section of document.querySelectorAll("section.step")) {
    section.hidden = Number(section.dataset.step) !== step;
  }
  for (const b of document.querySelectorAll("#stepper button")) {
    b.classList.toggle("current", Number(b.dataset.step) === step);
    b.disabled = characterId === null ? Number(b.dataset.step) !== 1 : Number(b.dataset.step) === 1;
  }
  document.getElementById("budgets").hidden = characterId === null;
  message.textContent = "";
}

for (const b of document.querySelectorAll("#stepper button")) {
  b.addEventListener("click", () => showStep(Number(b.dataset.step)));
}

// ---------- Étape 1 : identité et caractéristiques ----------

async function initStep1() {
  const [renowns, characteristics] = await Promise.all([
    api.get("/api/renowns"),
    api.get("/api/characteristics"),
  ]);

  document.getElementById("renown-select").replaceChildren(...renowns.map(r => {
    const option = el("option", r.name);
    option.value = r.renownID;
    return option;
  }));

  const container = document.getElementById("characteristics");
  for (const c of characteristics) {
    const label = el("label", c.name);
    const input = document.createElement("input");
    Object.assign(input, { type: "number", min: 1, max: 5, value: 3, required: true });
    input.dataset.characId = c.characID;
    input.addEventListener("input", updateTotal);
    label.appendChild(input);
    container.appendChild(label);
  }
  updateTotal();
}

function updateTotal() {
  const inputs = [...document.querySelectorAll("#characteristics input")];
  const total = inputs.reduce((sum, input) => sum + (Number(input.value) || 0), 0);
  document.getElementById("characteristic-total").textContent = total;
  document.getElementById("create-button").disabled = total !== 24;
}

document.getElementById("identity-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = new FormData(event.target);
  const characteristics = [...document.querySelectorAll("#characteristics input")].map(input => ({
    characID: Number(input.dataset.characId),
    score: Number(input.value),
  }));

  try {
    current = await api.post("/api/me/characters", {
      name: data.get("name"),
      height: data.get("height"),
      profession: data.get("profession"),
      renownID: Number(data.get("renownID")),
      luck: 1,
      characteristics,
    });
    characterId = current.characterID;
    history.replaceState(null, "", `create.html?id=${characterId}`);   // l'URL permet de reprendre plus tard
    await loadCatalogs();
    renderAll();
    showStep(2);
  } catch (error) {
    message.textContent = error.message;
  }
});

// ---------- Étapes 2 à 5 ----------

async function loadCatalogs() {
  [catalog.traits, catalog.talents] = await Promise.all([api.get("/api/traits"), api.get("/api/talents")]);
}

function renderAll() {
  document.getElementById("skill-points").textContent = current.skillPointsRemaining;
  document.getElementById("talent-points").textContent = current.talentPointsRemaining;
  renderTraits();
  renderSkills();
  renderTalents();
  renderSummary();
}

function renderTraits() {
  const owned = new Set(current.traits.map(t => t.traitID));
  document.getElementById("flaw-count").textContent = current.traits.filter(t => t.traitType === "FLAW").length;
  document.getElementById("quality-count").textContent = current.traits.filter(t => t.traitType === "QUALITY").length;

  const table = document.getElementById("traits");
  table.replaceChildren(row("Trait", "Type", "Points", "Effet", ""));
  for (const t of catalog.traits) {
    const has = owned.has(t.traitID);
    const flaw = t.traitType === "FLAW";
    const button = el("button", has ? "Retirer" : "Prendre");
    button.addEventListener("click", () => act(has
        ? api.delete(`${path()}/traits/${t.traitID}`)
        : api.post(`${path()}/traits`, { traitID: t.traitID })));
    const tr = row(t.name, flaw ? "Défaut" : "Qualité", `${flaw ? "+" : "−"}${t.cost}`, t.modulation ?? "", button);
    if (has) tr.classList.add("selected");
    table.appendChild(tr);
  }
}

function renderSkills() {
  const table = document.getElementById("skills");
  table.replaceChildren(row("Compétence", "Rang", "Total"));
  for (const s of current.skills) {
    table.appendChild(row(s.name,
        rankSelect(s.investedPoints, rank => act(api.put(`${path()}/skills`, { skillID: s.skillID, rank }))),
        s.total));
  }
}

function renderTalents() {
  const levels = new Map(current.talents.map(t => [t.talentID, t.level]));
  const table = document.getElementById("talents");
  table.replaceChildren(row("Talent", "Niveau"));
  for (const t of catalog.talents) {
    table.appendChild(row(t.name, rankSelect(levels.get(t.talentID) ?? 0, level => act(level === 0
        ? api.delete(`${path()}/talents/${t.talentID}`)
        : api.put(`${path()}/talents`, { talentID: t.talentID, level })))));
  }
}

function renderSummary() {
  const summary = document.getElementById("summary");
  summary.replaceChildren(
      el("li", `Points de compétence restants : ${current.skillPointsRemaining}`),
      el("li", `Points de talent restants : ${current.talentPointsRemaining}`),
      el("li", `Traits : ${current.traits.map(t => t.name).join(", ") || "aucun"}`));
  document.getElementById("finalize-button").disabled =
      current.skillPointsRemaining !== 0 || current.talentPointsRemaining !== 0;
}

document.getElementById("finalize-button").addEventListener("click", async () => {
  if (!confirm("Valider la création ? Le personnage ne pourra plus évoluer qu'avec de l'expérience.")) return;
  try {
    await api.post(`${path()}/finalize`);
    window.location.href = `character.html?id=${characterId}`;
  } catch (error) {
    message.textContent = error.message;
  }
});

// ---------- Démarrage ----------

async function init() {
  try {
    if (characterId === null) {
      await initStep1();
      showStep(1);
    } else {
      // Reprise d'une création en cours
      current = await api.get(path());
      if (current.status === "ACTIVE") {
        window.location.href = `character.html?id=${characterId}`;
        return;
      }
      await loadCatalogs();
      renderAll();
      showStep(2);
    }
  } catch (error) {
    message.textContent = error.message;
  }
}

init();