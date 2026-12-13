# Rimozione di PT-16 (Duplicazione Scheda)

Status: resolved

PT-16 era un'estensione rimandata. La togliamo da Gaphor, dalla SRS e dai
prototipi. PT-17 (Cessazione Rapporto con un Atleta) diventa PT-16.

## Decisioni (grilling del 2026-12-13)

| #  | Domanda                                           | Decisione                                                                                                   |
| -- | ------------------------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| D1 | Cosa fa il PT con una scheda assegnata (PT-04 1a)? | La scheda resta in sola lettura, senza pulsante. Per una struttura diversa il PT crea una nuova scheda (PT-03) e la assegna (PT-05). |
| D2 | Numerazione                                        | PT-17 → PT-16, senza buchi.                                                                                 |
| D3 | `.scratch/`                                         | Le specifiche chiuse restano come storico. Si aggiorna solo `mockup/elenco-mockup.md`, che è una checklist ancora in uso. |
| D4 | Mockup PT-04                                        | Si aggiornano il prototipo, l'HTML compilato e lo screenshot `pt04-07-sola-lettura.png`.                    |

Nota su D2 + D3: nelle specifiche storiche "PT-16" indica ancora la
duplicazione. In cima a `sequence-diagrams-pt09-pt16/spec.md` va una riga
che lo dice (unica modifica alle specifiche chiuse).

## 1. Gaphor — lo fa l'utente

`docs/softwarereqspec/src/diagrams/class/domain_model.gaphor` ha già
modifiche non committate (±63 righe), e nella stessa cartella c'è un
`domain_model.gaphor.rotto.bak` non tracciato. Conviene sistemare queste due
cose prima di iniziare.

1. `BusinessLogic` › `TrainingPlanService`: cancella **dal modello**
   l'operazione `duplicatePlan(planId, ptId, name)`.
2. `Controllers` › `TrainingPlanController`: cancella dal modello
   `duplicatePlan(planId, name)`.
3. Nota sulla struttura modificabile della scheda: «… e deletePlan sono
   permesse solo se … `editPlan e duplicatePlan sono sempre permesse.`» →
   «`editPlan è sempre permessa.`»
4. Nota sul nome unico: «(PT-03 5a, PT-10 7a, PT-16 6a)» → «(PT-03 5a,
   PT-10 7a)».
5. Use case diagram: rinomina «PT-17: Cessazione Rapporto con un Atleta» in
   «PT-16: Cessazione Rapporto con un Atleta».
6. Esporta: `uv run docs/softwarereqspec/src/diagrams/export_diagrams.py`
   (rigenera BusinessLogic, Controllers e `Use_Case_Diagram.pdf`).

Nessun sequence diagram e nessuna classe del Domain Model rappresentano
PT-16: lì non c'è niente da togliere.

## 2. SRS — lo fa Claude (Italiano Tecnico Semplificato)

Template (`diagrams/useCaseTemplates/`):

- Cancella `pt/src/PT-16-duplicazioneScheda.tex`.
- `git mv pt/src/PT-17-cessazioneRapportoAtleta.tex
  pt/src/PT-16-cessazioneRapportoAtleta.tex`; `\ucid{PT-16}`.
- `PT-04` flusso 1a: messaggio «La scheda è assegnata ad almeno un atleta:
  non è possibile modificarla.» Togli il pulsante «Duplica Scheda» e il
  rimando a PT-16. Il flusso termina. Se serve una struttura diversa, il PT
  crea una nuova scheda (caso d'uso PT-03).
- `PT-09` Nota 4: «… il PT deve creare una nuova scheda (caso d'uso PT-03)
  e assegnarla all'atleta (caso d'uso PT-05).»
- `PT-08` riga 54 e `A-02` riga 45: PT-17 → PT-16.

`part/main.tex`:

- Righe 112–117: togli il paragrafo su PT-16 come estensione.
- Righe 176–180: togli la sottosezione PT-16. La sottosezione PT-17 diventa
  «PT-16: Cessazione Rapporto con un Atleta» e punta al file rinominato.
- Riga ~444 (mockup PT-04, sola lettura): il testo descrive il nuovo
  messaggio, senza il pulsante «Duplica Scheda».
- Riga ~1231: «i form precompilati di PT-10, PT-16 e A-04» → «di PT-10 e
  A-04».
- Riga ~1244: «`addPlan` e `duplicatePlan` restituiscono» → «`addPlan`
  restituisce».
- Righe ~1365–1366: «crea, modifica e cancella le schede (PT-03, PT-10,
  PT-11)».
- Righe ~984 e ~1302: PT-17 → PT-16.

## 3. Prototipi — lo fa Claude

- `Mockups/PT-04/prototype-pt04-mantine/src/shared.tsx`: nuovo messaggio,
  niente pulsante. Ricompila `prototype-pt04-mantine.html` e rigenera
  `screens/pt04-07-sola-lettura.png` con le stesse dimensioni di quello di
  ora.
- PT-17 → PT-16 in `PT-05/.../AthleteDetail.tsx`, `PT-08/.../store.ts` e
  `PT-09/.../store.ts`. Ricompila i tre HTML.
- `.scratch/mockup/elenco-mockup.md`: togli PT-16 dalla riga delle schede.
  PT-17 → PT-16 (M-04 e le altre).

## 4. Verifica

- `grep -rE 'PT-17|duplicatePlan|Duplica|duplicazione'` sui file tracciati,
  esclusi `.scratch/` (storico) e `.claude/worktrees/`: nessun risultato.
- Compila la SRS con `latexmk`: nessun riferimento rotto e l'indice va da
  PT-15 a PT-16 (Cessazione).
- Controlla a occhio `Use_Case_Diagram.pdf` e lo screenshot di PT-04.

## Ordine

1 (Gaphor, utente) e 2–3 (Claude) sono indipendenti. La verifica (4) e il
commit vengono dopo l'export dei PDF.
