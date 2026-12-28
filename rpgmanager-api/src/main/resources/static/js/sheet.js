import { api } from "./api.js";
import { buildSheetPdf } from "./sheet-pdf.js";

const ITEM_TYPES = { WEAPON: "Arme", ARMOR: "Armure", ACCESSORY: "Accessoire",
                     CONSUMABLE: "Consommable", AMMUNITION: "Munition", MISC: "Divers" };

// Nombre minimum de lignes, pour laisser de la place à l'écriture à la main
const MIN_TRAITS = 5;
const MIN_TALENTS = 8;
const MIN_ITEMS = 14;

/** Complète une liste avec des lignes vides jusqu'à atteindre le minimum. */
function pad(rows, min) {
  return [...rows, ...Array(Math.max(0, min - rows.length)).fill({})];
}

/** « Force, Agilité » : les caractéristiques de base d'une compétence du catalogue. */
function baseOf(skill) {
  return skill.baseCharacteristics.map(c => c.name).join(", ");
}

/** Transforme un nom en nom de fichier sans accents ni espaces : « Hérod le Sage » → « herod-le-sage ». */
function fileName(text) {
  return text.normalize("NFD").replace(/[̀-ͯ]/g, "")
      .toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/^-|-$/g, "") || "personnage";
}

/** Propose le PDF au téléchargement. */
function download(bytes, name) {
  const url = URL.createObjectURL(new Blob([bytes], { type: "application/pdf" }));
  const link = document.createElement("a");
  link.href = url;
  link.download = name;
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

/** La fiche vierge : les noms du catalogue sont imprimés, toutes les valeurs sont à remplir. */
export async function downloadBlankSheet() {
  const [characteristics, skills] = await Promise.all([
    api.get("/api/characteristics"),
    api.get("/api/skills"),
  ]);

  const bytes = await buildSheetPdf({
    characteristics: characteristics.map(c => ({ name: c.name })),
    skills: skills.map(s => ({ name: s.name, base: baseOf(s) })),
    traits: pad([], MIN_TRAITS),
    talents: pad([], MIN_TALENTS),
    inventory: pad([], MIN_ITEMS),
  });
  download(bytes, "fiche-vierge.pdf");
}

/** La même fiche, pré-remplie avec les données d'un personnage. */
export async function downloadCharacterSheet(characterId) {
  const [c, skills] = await Promise.all([
    api.get(`/api/characters/${characterId}`),
    api.get("/api/skills"),
  ]);
  const bases = new Map(skills.map(s => [s.skillID, baseOf(s)]));

  const bytes = await buildSheetPdf({
    identity: { name: c.name, profession: c.profession, height: c.height, renown: c.renownName },
    vitals: {
      currentLife: c.currentLife, lifeMax: c.lifeMax,
      currentExhaust: c.currentExhaust, exhaustMax: c.exhaustMax,
      xp: c.xp, totalXp: c.totalXp,
      luck: c.luck === 1 ? "Disponible" : "Utilisée",
    },
    characteristics: c.characteristics.map(ch => ({ name: ch.name, score: ch.score })),
    skills: c.skills.map(s => ({
      name: s.name, base: bases.get(s.skillID) ?? "", rank: s.investedPoints, total: s.total,
    })),
    traits: pad(c.traits.map(t => ({
      name: t.name,
      type: t.traitType === "QUALITY" ? "Qualité" : "Défaut",
      description: t.description,
    })), MIN_TRAITS),
    talents: pad(c.talents.map(t => ({ name: t.name, level: t.level })), MIN_TALENTS),
    inventory: pad(c.inventory.map(i => ({
      name: i.name,
      category: ITEM_TYPES[i.itemType] ?? i.itemType,
      quantity: i.quantity,
      equipped: i.equippedQuantity || "",
    })), MIN_ITEMS),
  });
  download(bytes, `fiche-${fileName(c.name)}.pdf`);
}