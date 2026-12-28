import { PDFDocument, StandardFonts, rgb } from "./vendor/pdf-lib.esm.min.js";

// ---------- Mise en page (unités PDF : 1 point = 1/72 de pouce) ----------

const PAGE = [595.28, 841.89];          // A4
const MARGIN = 40;
const WIDTH = PAGE[0] - 2 * MARGIN;
const ROW = 20;                          // hauteur d'une ligne de tableau

const COLORS = {
  title: rgb(0x3c / 255, 0x89 / 255, 0x6d / 255),     // #3C896D
  accent: rgb(0x4f / 255, 0xb2 / 255, 0x86 / 255),    // #4FB286
  text: rgb(0.13, 0.17, 0.15),
  muted: rgb(0x54 / 255, 0x6d / 255, 0x64 / 255),     // #546D64
  fieldBorder: rgb(0.72, 0.8, 0.76),
  fieldBackground: rgb(0.95, 0.98, 0.96),
};

/**
 * Construit une fiche de personnage au format PDF, avec des champs modifiables.
 * Toute valeur absente (null ou undefined) donne un champ vide : la même fonction
 * produit donc la fiche vierge et la fiche pré-remplie.
 */
export async function buildSheetPdf(model) {
  const sheet = await SheetBuilder.create();

  sheet.header(model.identity?.name || "Fiche de personnage");

  sheet.section("Identité");
  sheet.labeledFields([
    { label: "Nom", name: "nom", value: model.identity?.name, width: 0.5 },
    { label: "Profession", name: "profession", value: model.identity?.profession, width: 0.5 },
  ]);
  sheet.labeledFields([
    { label: "Taille", name: "taille", value: model.identity?.height, width: 0.5 },
    { label: "Renommée", name: "renommee", value: model.identity?.renown, width: 0.5 },
  ]);

  const v = model.vitals ?? {};
  sheet.section("État");
  sheet.labeledFields([
    { label: "PV actuels", name: "pv", value: v.currentLife, width: 0.25 },
    { label: "PV max", name: "pv_max", value: v.lifeMax, width: 0.25 },
    { label: "Fatigue actuelle", name: "fatigue", value: v.currentExhaust, width: 0.25 },
    { label: "Fatigue max", name: "fatigue_max", value: v.exhaustMax, width: 0.25 },
  ]);
  sheet.labeledFields([
    { label: "XP disponible", name: "xp", value: v.xp, width: 1 / 3 },
    { label: "XP totale", name: "xp_totale", value: v.totalXp, width: 1 / 3 },
    { label: "Chance", name: "chance", value: v.luck, width: 1 / 3 },
  ]);

  sheet.table("Caractéristiques", "carac", [
    { header: "Caractéristique", key: "name", width: 0.7, fixed: true },
    { header: "Score", key: "score", width: 0.3 },
  ], model.characteristics, { columns: 2 });

  sheet.table("Traits", "trait", [
    { header: "Trait", key: "name", width: 0.28 },
    { header: "Type", key: "type", width: 0.14 },
    { header: "Description", key: "description", width: 0.58, multiline: true },
  ], model.traits, { rowHeight: 32 });

  sheet.table("Talents", "talent", [
    { header: "Talent", key: "name", width: 0.75 },
    { header: "Niveau", key: "level", width: 0.25 },
  ], model.talents, { columns: 2 });

  sheet.newPage();

  sheet.table("Compétences", "comp", [
    { header: "Compétence", key: "name", width: 0.4, fixed: true },
    { header: "Base", key: "base", width: 0.3, fixed: true },
    { header: "Rang", key: "rank", width: 0.15 },
    { header: "Total", key: "total", width: 0.15 },
  ], model.skills, { columns: 2 });

  sheet.table("Inventaire", "objet", [
    { header: "Objet", key: "name", width: 0.45 },
    { header: "Catégorie", key: "category", width: 0.25 },
    { header: "Quantité", key: "quantity", width: 0.15 },
    { header: "Équipé", key: "equipped", width: 0.15 },
  ], model.inventory);

  sheet.notes("Notes", "notes");

  return sheet.save();
}

// ---------- Outil de dessin ----------

class SheetBuilder {

  static async create() {
    const doc = await PDFDocument.create();
    const builder = new SheetBuilder(doc,
        await doc.embedFont(StandardFonts.Helvetica),
        await doc.embedFont(StandardFonts.HelveticaBold),
        await doc.embedFont(StandardFonts.TimesRomanBold));
    builder.newPage();
    return builder;
  }

  constructor(doc, font, bold, titleFont) {
    this.doc = doc;
    this.form = doc.getForm();
    this.font = font;
    this.bold = bold;
    this.titleFont = titleFont;
    // Les polices standard ne savent écrire que certains caractères (accents compris)
    this.charset = new Set(font.getCharacterSet());
  }

  /** Retire les caractères que la police ne sait pas écrire (émojis, flèches…). */
  safe(value) {
    if (value === null || value === undefined) return "";
    return [...String(value)]
        .filter(ch => ch === "\n" || this.charset.has(ch.codePointAt(0)))
        .join("");
  }

  newPage() {
    this.page = this.doc.addPage(PAGE);
    this.y = PAGE[1] - MARGIN;
    const number = this.doc.getPageCount();
    this.page.drawText(`RPGManager · page ${number}`, {
      x: MARGIN, y: MARGIN / 2, size: 8, font: this.font, color: COLORS.muted,
    });
  }

  /** Change de page si la hauteur demandée ne tient plus. */
  ensure(height) {
    if (this.y - height < MARGIN) this.newPage();
  }

  header(title) {
    this.page.drawText("RPGManager", {
      x: MARGIN, y: this.y - 10, size: 9, font: this.bold, color: COLORS.accent,
    });
    this.page.drawText(this.safe(title), {
      x: MARGIN, y: this.y - 36, size: 24, font: this.titleFont, color: COLORS.title,
    });
    this.y -= 46;
    this.page.drawLine({
      start: { x: MARGIN, y: this.y }, end: { x: MARGIN + WIDTH, y: this.y },
      thickness: 1.5, color: COLORS.title,
    });
    this.y -= 10;
  }

  section(title) {
    this.ensure(50);
    this.y -= 16;
    this.page.drawText(this.safe(title).toUpperCase(), {
      x: MARGIN, y: this.y, size: 11, font: this.bold, color: COLORS.title,
    });
    this.y -= 4;
    this.page.drawLine({
      start: { x: MARGIN, y: this.y }, end: { x: MARGIN + WIDTH, y: this.y },
      thickness: 0.5, color: COLORS.accent,
    });
    this.y -= 8;
  }

  /** Une ligne de champs avec leur libellé au-dessus. */
  labeledFields(items) {
    this.ensure(34);
    const gap = 8;
    let x = MARGIN;
    for (const item of items) {
      const w = item.width * WIDTH - gap;
      this.page.drawText(this.safe(item.label), {
        x, y: this.y - 8, size: 7, font: this.font, color: COLORS.muted,
      });
      this.field(item.name, item.value, x, this.y - 30, w, 18);
      x += item.width * WIDTH;
    }
    this.y -= 34;
  }

  /**
   * Un tableau : les colonnes "fixed" sont du texte imprimé (noms du catalogue),
   * les autres sont des champs modifiables. Avec columns: 2, les lignes sont
   * réparties sur deux blocs côte à côte.
   */
  table(title, prefix, columns, rows, { columns: blocks = 1, rowHeight = ROW } = {}) {
    this.section(title);
    const gap = 16;
    const blockWidth = (WIDTH - gap * (blocks - 1)) / blocks;
    const perBlock = Math.ceil(rows.length / blocks);

    const drawHeaders = () => {
      for (let b = 0; b < blocks; b++) {
        let x = MARGIN + b * (blockWidth + gap);
        for (const col of columns) {
          this.page.drawText(this.safe(col.header), {
            x: x + 2, y: this.y - 8, size: 7, font: this.bold, color: COLORS.muted,
          });
          x += col.width * blockWidth;
        }
      }
      this.y -= 12;
    };

    drawHeaders();
    for (let line = 0; line < perBlock; line++) {
      if (this.y - rowHeight < MARGIN) {
        this.newPage();
        this.section(`${title} (suite)`);
        drawHeaders();
      }
      for (let b = 0; b < blocks; b++) {
        const index = line + b * perBlock;
        if (index >= rows.length) continue;
        const row = rows[index] ?? {};
        let x = MARGIN + b * (blockWidth + gap);
        for (const col of columns) {
          const w = col.width * blockWidth;
          if (col.fixed) {
            this.page.drawText(this.fit(row[col.key], w - 4, 9), {
              x: x + 2, y: this.y - rowHeight / 2 - 3, size: 9, font: this.font, color: COLORS.text,
            });
          } else {
            this.field(`${prefix}_${index + 1}_${col.key}`, row[col.key],
                x, this.y - rowHeight + 2, w - 4, rowHeight - 4, { multiline: col.multiline });
          }
          x += w;
        }
      }
      this.y -= rowHeight;
    }
  }

  /** Une grande zone de notes, qui occupe la place restante (sur une nouvelle page s'il en reste trop peu). */
  notes(title, name) {
    this.ensure(140);
    this.section(title);
    const height = this.y - MARGIN - 10;
    this.field(name, "", MARGIN, this.y - height, WIDTH, height, { multiline: true });
    this.y -= height;
  }

  /** Un champ de formulaire modifiable, éventuellement pré-rempli. */
  field(name, value, x, y, width, height, { multiline = false } = {}) {
    const field = this.form.createTextField(name);
    if (multiline) field.enableMultiline();
    const text = this.safe(value);
    if (text !== "") field.setText(text);
    field.addToPage(this.page, {
      x, y, width, height,
      font: this.font,
      textColor: COLORS.text,
      backgroundColor: COLORS.fieldBackground,
      borderColor: COLORS.fieldBorder,
      borderWidth: 0.5,
    });
    field.setFontSize(multiline ? 8 : 10);
  }

  /** Coupe un texte trop long pour sa colonne. */
  fit(value, width, size) {
    let text = this.safe(value);
    while (text.length > 0 && this.font.widthOfTextAtSize(text, size) > width) {
      text = text.slice(0, -1);
    }
    return text;
  }

  async save() {
    this.form.updateFieldAppearances(this.font);
    return this.doc.save();
  }
}