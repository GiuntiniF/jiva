// Screenshot dei mockup di U-02 e PT-09 per la SRS: 960 px di larghezza in scala 2, tema chiaro,
// senza la barra del prototipo (data-prototype-bar). Usa gli HTML a file singolo già generati.
//
// Uso, dalla radice del repo:
//   npm i --prefix /tmp/pw playwright-core
//   PLAYWRIGHT_DIR=/tmp/pw node .scratch/mockup/screenshot-u02-pt09.mjs [u02|pt09]
// Il browser è il Chromium di sistema (CHROMIUM, predefinito /usr/bin/chromium).
import { createRequire } from "node:module";
import { fileURLToPath, pathToFileURL } from "node:url";
import path from "node:path";

const require = createRequire(path.join(process.env.PLAYWRIGHT_DIR ?? process.cwd(), "noop.js"));
const { chromium } = require("playwright-core");

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "../..");
const MOCKUPS = path.join(ROOT, "docs/softwarereqspec/src/diagrams/Mockups");
const only = process.argv[2];

const browser = await chromium.launch({ executablePath: process.env.CHROMIUM ?? "/usr/bin/chromium" });

async function open(uc, html) {
  const page = await browser.newPage({ viewport: { width: 960, height: 400 }, deviceScaleFactor: 2, colorScheme: "light", reducedMotion: "reduce" });
  await page.goto(pathToFileURL(path.join(MOCKUPS, uc, html)).href);
  // Le notifiche restano aperte qualche secondo: si vedono solo negli screenshot che le chiedono.
  const shot = async (name, { toasts = false } = {}) => {
    await page.waitForTimeout(400);
    const hide = "[data-prototype-bar]" + (toasts ? "" : ", .mantine-Notifications-root");
    await page.screenshot({ path: path.join(MOCKUPS, uc, "screens", name + ".png"), fullPage: true, animations: "disabled", style: `${hide}{display:none!important}` });
    console.log(`${uc}/screens/${name}.png`);
  };
  return { page, shot };
}

if (!only || only === "u02") {
  const { page: p, shot } = await open("U-02", "prototype-u02-mantine.html");
  const bar = (name) => p.locator("[data-prototype-bar]").getByRole("button", { name }).click();
  await p.getByRole("button", { name: "Password dimenticata?" }).click();
  await p.locator("#request-email").fill("mario.rossi@mail.it");
  await shot("u02-01-richiesta"); // passi 2 e 3
  await p.getByRole("button", { name: "Invia" }).click();
  await shot("u02-02-invio"); // passo 5, flusso 4a
  await bar("Apri l'email");
  await shot("u02-03-email"); // passo 6
  await p.getByRole("button", { name: "Reimposta la password" }).click();
  await p.locator("#reset-password").fill("Allenamento2026");
  await p.locator("#reset-confirm").fill("Allenamento2026");
  await shot("u02-04-nuova-password"); // passi 7 e 8
  await p.locator("#reset-password").fill("mario");
  await p.locator("#reset-confirm").fill("mario1");
  await p.getByRole("button", { name: "Reimposta Password" }).click();
  await shot("u02-05-password-non-valida"); // flusso 9a
  await p.locator("#reset-password").fill("Allenamento2026");
  await p.locator("#reset-confirm").fill("Allenamento2026");
  await p.getByRole("button", { name: "Reimposta Password" }).click();
  await shot("u02-06-password-reimpostata"); // passo 10
  // Il link è già stato usato: aprirlo di nuovo porta al flusso 6a.
  await bar("Apri l'email");
  await p.getByRole("button", { name: "Reimposta la password" }).click();
  await shot("u02-07-link-non-valido"); // flussi 6a e 9b
}

if (!only || only === "pt09") {
  const { page: p, shot } = await open("PT-09", "prototype-pt09-mantine.html");
  const personalize = (i) => p.getByRole("button", { name: "Personalizza la scheda" }).nth(i).click();
  const exercise = (name) => p.getByRole("row").filter({ hasText: name }).first().click();
  await personalize(2); // Mantenimento, in corso
  await shot("pt09-01-assegnazione"); // passo 3
  await p.getByRole("button", { name: /^Week 3/ }).click();
  await shot("pt09-02-settimana"); // passi 4 e 5
  await exercise("Stacco da terra");
  await shot("pt09-03-form-personalizzato"); // passi 6 e 7, flusso 7a
  await p.getByRole("button", { name: "Annulla" }).click();
  await exercise("Rematore con bilanciere");
  await p.getByLabel("Serie", { exact: true }).fill("4");
  await shot("pt09-04-form-superset"); // passo 8, Nota 5
  await p.getByRole("button", { name: "Salva" }).click();
  await shot("pt09-05-salvataggio", { toasts: true }); // passi 9, 10 e 11, Nota 5
  await exercise("Squat");
  await p.getByLabel("Peso", { exact: true }).fill("");
  await p.getByRole("button", { name: "Salva" }).click();
  await shot("pt09-06-dati-non-validi"); // flusso 9a
  await p.getByRole("button", { name: "Annulla" }).click();
  await p.getByRole("button", { name: "Week 2" }).click();
  await shot("pt09-07-settimana-trascorsa"); // Nota 2
  await p.getByRole("button", { name: "Mario Rossi" }).click();
  await personalize(0); // Forza base, terminata
  await shot("pt09-08-scheda-terminata"); // flusso 4a
}

await browser.close();
