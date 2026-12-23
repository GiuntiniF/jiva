// Screenshot dei mockup per la SRS: 960 px di larghezza in scala 2, tema chiaro,
// senza la barra del prototipo (data-prototype-bar). Usa gli HTML a file singolo già generati.
//
// Uso, dalla radice del repo:
//   npm i --prefix /tmp/pw playwright-core
//   PLAYWRIGHT_DIR=/tmp/pw node tools/screenshot-mockup.mjs [u01|u02|u03|pt05|pt08|pt09]
// PT-04 non è coperto; di PT-05 è coperto solo pt05-07 (i pesi in lb). Per le modali di PT-04 (pt04-05, pt04-06) serve una viewport alta 900,
// perché la modale sta a 5dvh dall'alto, e il padding del body da ripristinare a 16 px: lo scroll lock lo azzera.
// Il prototipo PT-05 è più avanti degli screenshot: ha il menu "…" accanto ad "Assegna nuova Scheda".
// Il browser è il Chromium di sistema (CHROMIUM, predefinito /usr/bin/chromium).
import { createRequire } from "node:module";
import { fileURLToPath, pathToFileURL } from "node:url";
import path from "node:path";

const require = createRequire(path.join(process.env.PLAYWRIGHT_DIR ?? process.cwd(), "noop.js"));
const { chromium } = require("playwright-core");

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const MOCKUPS = path.join(ROOT, "mockup");
const only = process.argv[2];

const browser = await chromium.launch({ executablePath: process.env.CHROMIUM ?? "/usr/bin/chromium" });

// pad: margine sotto il contenuto, in px CSS. I prototipi lasciano 96 px per la barra in basso
// (padding-bottom del contenitore principale); gli screenshot di U-01, PT-04, PT-05 e PT-08 sono
// ritagliati a 32 px sotto il contenuto, arrotondando per eccesso. Quelli di U-02 e PT-09 tengono i 96 px.
async function open(uc, html, { pad = 96 } = {}) {
  const page = await browser.newPage({ viewport: { width: 960, height: 400 }, deviceScaleFactor: 2, colorScheme: "light", reducedMotion: "reduce" });
  await page.goto(pathToFileURL(path.join(MOCKUPS, uc, html)).href);
  const clip = () => page.evaluate((pad) => {
    const main = document.querySelector('[style*="padding-bottom: calc(6rem"]');
    return { x: 0, y: 0, width: innerWidth, height: Math.ceil(main.getBoundingClientRect().bottom + scrollY - 96 + pad) };
  }, pad);
  // Le notifiche restano aperte qualche secondo: si vedono solo negli screenshot che le chiedono.
  const shot = async (name, { toasts = false } = {}) => {
    await page.waitForTimeout(400);
    const hide = "[data-prototype-bar]" + (toasts ? "" : ", .mantine-Notifications-root");
    await page.screenshot({ path: path.join(MOCKUPS, uc, "screens", name + ".png"), fullPage: true, animations: "disabled", style: `${hide}{display:none!important}`, ...(pad === 96 ? {} : { clip: await clip() }) });
    console.log(`${uc}/screens/${name}.png`);
  };
  return { page, shot };
}

if (!only || only === "u01") {
  const { page: p, shot } = await open("U-01", "prototype-u01-mantine.html", { pad: 32 });
  // Il menu della barra compila il form senza dare il focus ai campi.
  const fill = async (name) => {
    await p.locator("[data-prototype-bar]").getByRole("button", { name: "Compila il form…" }).click();
    await p.getByRole("menuitem", { name, exact: true }).click();
  };
  await fill("Atleta");
  await shot("u01-01-login"); // passi 1, 2, 3 e 4
  await fill("Password errata (5a)");
  await p.getByRole("button", { name: "Accedi", exact: true }).click();
  await shot("u01-02-credenziali-non-valide"); // flusso 5a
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

// Il comando della barra "Pesi in kg" / "Pesi in lb" cambia l'unità di misura dell'utente (U-03).
const toPounds = (p) => p.locator("[data-prototype-bar]").getByRole("button", { name: "Pesi in kg" }).click();

if (!only || only === "u03") {
  const { page: p, shot } = await open("U-03", "prototype-u03-mantine.html", { pad: 32 });
  await shot("u03-01-account"); // account del PT, unità predefinita
  await p.getByText("Libbre (lb)").click();
  await p.mouse.move(0, 0);
  await shot("u03-02-scelta-lb"); // scelta non ancora salvata
  await p.getByRole("button", { name: "Salva" }).click();
  await p.mouse.move(0, 0);
  await shot("u03-03-salvataggio", { toasts: true });
}

if (!only || only === "pt05") {
  const { page: p, shot } = await open("PT-05", "prototype-pt05-mantine.html", { pad: 32 });
  await toPounds(p);
  await p.getByRole("button", { name: "Assegna nuova Scheda" }).click();
  await p.getByRole("button", { name: /^Forza avanzata/ }).click();
  await p.getByLabel("Data di inizio").fill("07/12/2026");
  await p.keyboard.press("Tab");
  await p.keyboard.press("Escape");
  await p.getByRole("button", { name: "Continua" }).click();
  const loads = p.getByLabel("Carico in lb");
  for (const [i, v] of ["225", "175", "135", "95", "285", "25"].entries()) await loads.nth(i).fill(v);
  await p.getByText("Week 2", { exact: true }).click();
  await loads.nth(0).fill("227,5");
  await p.keyboard.press("Tab");
  await p.evaluate(() => document.activeElement.blur());
  await p.mouse.move(0, 0);
  await shot("pt05-07-form-carichi-lb"); // passi 7 e 8, con il PT che usa le libbre
}

if (!only || only === "pt08") {
  const { page: p, shot } = await open("PT-08", "prototype-pt08-mantine.html", { pad: 32 });
  const bar = (name) => p.locator("[data-prototype-bar]").getByRole("button", { name }).click();
  await shot("pt08-01-elenco-atleti"); // passi 1 e 2
  await bar("Nessun atleta");
  await shot("pt08-02-nessun-atleta"); // flusso 2a
  await bar("Con atleti");
  await p.getByRole("row").filter({ hasText: "mario.rossi@mail.it" }).click();
  await shot("pt08-03-dettaglio-schede"); // passo 4
  // Il mouse si sposta dal tab, altrimenti il tab resta evidenziato dall'hover.
  const tab = async (name) => { await p.getByRole("tab", { name }).click(); await p.mouse.move(0, 0); };
  await tab("Appuntamenti");
  await shot("pt08-04-dettaglio-appuntamenti"); // passo 4
  await tab("Profilo");
  await shot("pt08-05-dettaglio-profilo"); // passo 4
  await toPounds(p);
  await shot("pt08-06-dettaglio-profilo-lb"); // passo 4, con il PT che usa le libbre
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
  await p.getByRole("button", { name: "Mario Rossi" }).click();
  await personalize(2);
  await toPounds(p);
  await p.getByRole("button", { name: /^Week 3/ }).click();
  await shot("pt09-09-settimana-lb"); // passi 4 e 5, con il PT che usa le libbre
  await exercise("Stacco da terra");
  await shot("pt09-10-form-personalizzato-lb"); // passi 6 e 7, con il PT che usa le libbre
}

await browser.close();
