# Unità di misura dei pesi a livello di account: piano

Status: in-progress

Richiesta del 2026-12-19: ogni utente (PT o atleta) sceglie nel proprio account
l'unità di misura dei pesi, KG o LB. Il sistema mostra tutti i pesi in
quell'unità e converte i valori. Decisioni prese il 2026-12-20.

Le modifiche al `.gaphor` le applichi tu in Gaphor. Le modifiche alla SRS vanno
scritte in Italiano Tecnico Semplificato.

## Decisioni

| Punto                | Decisione                                                                                                                                                                         |
| -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Livello della scelta | Per account: `User.preferredWeightUnit: WeightMeasureUnit`, predefinito `KG`. PT e atleta possono scegliere unità diverse.                                                        |
| Memorizzazione       | Ogni peso è salvato **sempre in kg**. `Weight` non ha più l'attributo `weightMeasureUnit`. Non serve sapere in che unità è stato inserito un peso.                                    |
| Nessun arrotondamento | Il sistema non arrotonda il valore in kg al salvataggio. Così una conversione avanti e indietro restituisce il valore inserito: 45 lb → 20.41165665 kg → 45.0 lb.                |
| Conversione          | Il fattore verso i kg sta in `WeightMeasureUnit`: `KG = 1`, `LB = 0.45359237` (valore esatto). `Weight.of(value, unit)` crea un peso da un valore in un'unità; `Weight.valueIn(unit)` lo legge. |
| Dove si converte     | Al confine con la UI. I service lavorano solo in kg. Il controller converte nell'unità dell'utente prima di mostrare la pagina e converte in kg i valori inseriti nei form.            |
| Visualizzazione      | Una cifra decimale, arrotondamento al valore più vicino (metà per eccesso). Il Domain Model non arrotonda.                                                                        |
| Peso corporeo        | `Athlete.weight: float [0..1]` diventa `Weight [0..1]`. La preferenza vale anche per il peso corporeo (A-01, A-04, PT-08).                                                      |
| Somme e confronti    | Tutti i pesi sono in kg: `getTotalLoad()` somma direttamente e `equals` di `Weight` confronta il carico reale. Nessun vincolo sulle unità.                                          |
| Precompilazione PT-05 | I carichi della settimana precedente sono in kg: il controller li converte come ogni altro peso mostrato. Nessuna regola in più.                                                 |
| Caso d'uso           | Nuovo caso d'uso comune U-03 "Impostazione Unità di Misura", attore Utente (PT o Atleta).                                                                                         |

## Stato al 2026-12-23

- **Fatti e su `origin/main`** (commit `f75c515`): C4 (SRS, sottopackage
  ValueType) ed E1 (`Weight` e `WeightMeasureUnit` in Java, 21 test).
- **Gaphor, in corso** (modifiche locali, non ancora nel repository): in
  `Weight` `getLoadValue` è tolto e `multiply` è rinominato in `scaledBy`. Il
  resto di A2 (togliere `weightMeasureUnit`, `kilograms`, `of`, `valueIn`) e
  A1, A3, A4 sono ancora da fare.
- **Disallineamento temporaneo:** la SRS e il codice descrivono già `Weight` in
  chilogrammi, mentre il `.gaphor` e la figura `ValueType.pdf` no. Si chiude con
  A1, A2 e A5.
- **Prossimo passo:** il passo A in Gaphor, poi E2 (issue 02, User) e B1.

## Piano

L'ordine conta: prima il Domain Model, poi la Business Logic e i controller,
infine la SRS, i mockup e il codice.

### A. Domain Model

- [x] **A1. `WeightMeasureUnit`**: aggiungi l'attributo
      `kilogramsPerUnit: float {readOnly}`. Nota sull'enumerazione:
      `KG = 1, LB = 0.45359237`.
- [x] **A2. `Weight`**:
  - togli l'attributo `weightMeasureUnit` (e l'associazione o la dipendenza
    verso `WeightMeasureUnit`, se c'è);
  - rinomina `value` in `kilograms: float` (privato, getter implicito);
  - aggiungi `«static» of(in value: float, in unit: WeightMeasureUnit): Weight`;
  - aggiungi `valueIn(in unit: WeightMeasureUnit): float`;
  - tieni `scaledBy(in multiplier: float): Weight`;
- [x] **A3. `User`**: aggiungi `preferredWeightUnit: WeightMeasureUnit`
      (predefinito `KG`). Nasce una dipendenza da `User` verso ValueType.
- [x] **A4. `Athlete`**: `weight: float [0..1]` diventa `weight: Weight [0..1]`.
- [x] **A5.** Esporta di nuovo i diagrammi ValueType e User.

### B. Business Logic e controller

- [x] **B1. `UserService`**: aggiungi
      `setPreferredWeightUnit(in userId: UUID, in unit: WeightMeasureUnit)`.
      I metodi di A-01 e A-04 ricevono il peso corporeo come `Weight`.
- [x] **B2. Controller di U-03**: un nuovo controller, o quello del profilo.
- [x] **B3. Controller con pesi** (PT-05, PT-09, A-03, A-01, A-04, PT-08):
      mostrano `weight.valueIn(user.preferredWeightUnit)` con una cifra decimale
      e creano i pesi inseriti con `Weight.of(valore, user.preferredWeightUnit)`.
      La UI di PT-05 calcola il carico della discesa con `weightMultiplier` sul
      valore già convertito: il risultato è lo stesso.
      Si salvano solo i pesi modificati (vedi la decisione dopo la parte C).
      Verificato nel modello il 2026-12-23: `weight` è `[0..1]` nelle sei
      operazioni di PT-09 e A-04, D5 ha `opt [weight presente]` e la nota di
      `customize`.
- [x] **B4.** Aggiorna `.scratch/controllers/spec.md` con il controller di U-03
      e la conversione nei controller di B3.
- [x] **B5. Ritocco in Gaphor**: `UserController.updatePersonalData` ha di nuovo
      `weight: float[0..1]`. Corretto anche `reps: Reps[1..*]` in
      `PlanAssignmentController.customizeAssignedExercise`.

### C. SRS

- [x] **C1.** Nuovo template `docs/srs/casi-d-uso/comuni/src/U-03-unitaMisura.tex`
      e la voce in `main.tex` dopo U-02. Aggiorna il diagramma dei casi d'uso e
      la frase "I casi d'uso U-01 (Login) e U-02 (Recupero Password) sono comuni
      ai due attori".
- [x] **C2.** Requisito funzionale: il sistema mostra ogni peso nell'unità
      dell'utente e interpreta nella stessa unità i pesi inseriti.
- [x] **C3.** Annullato il 2026-12-23: nessun requisito non funzionale sui pesi
      nella SRS. Il fattore e la regola di visualizzazione restano nelle
      Decisioni di questa spec.
- [x] **C4.** Sottopackage ValueType (`main.tex`, circa riga 975): `Weight`
      rappresenta un peso in chilogrammi, senza unità di misura. Togli
      "e la relativa unità di misura" e "con la stessa unità di misura" dalla
      frase su `scaledBy`. Descrivi `of`, `valueIn` e `WeightMeasureUnit`.
- [x] **C5.** Business Logic, sottopackage User: `UserService` gestisce anche
      l'unità di misura preferita dell'utente.
- [x] **C6.** Nei template di PT-05, PT-09, A-03, A-01, A-04 e PT-08: i pesi sono
      "nell'unità di misura dell'utente (U-03)".

Note sulla parte C (2026-12-23):

- La SRS non aveva una sezione dei requisiti. C2 è nella nuova sottosezione
  "Requisito sull'unità di misura dei pesi", prima dei mockup (RF-PES-01).
- Fonte del fattore, letta: Federal Register, F.R. Doc. 59-5442, 1959, p. 5348
  (https://geodesy.noaa.gov/PUBS_LIB/FedRegister/FRdoc59-5442.pdf).
- In A-01 il peso è sempre in kg: l'atleta può usare U-03 solo con il profilo
  completo.
- Il testo di Controllers, sottopackage User, cita anche U-03.

**Deciso il 2026-12-23: si salvano solo i pesi modificati.** Un form precompilato
contiene il valore arrotondato: 20 kg diventa 44,1 lb, cioè 20,0034 kg. Se il
form rimanda anche i pesi non modificati, il sistema li cambia (e PT-09 registra
una personalizzazione che il PT non ha fatto). Regola:

- Il form invia solo i pesi inseriti o modificati. Un peso assente resta com'è.
- **PT-05:** un carico non modificato non ha un `WeightInput` nella lista. Un
  `WeightInput` senza `value` cancella il carico. Un carico precompilato dalla
  settimana precedente e non ancora salvato conta come inserito. Il modello
  va già bene.
- **PT-09 e A-04:** `weight` assente significa "non modificato". In PT-09
  l'`AssignedExercise` tiene il carico che ha, anche se è già personalizzato: non
  torna al valore base. Il campo svuotato (PT-09 9a) lo segnala il form, che non
  invia la richiesta.
- A-01 non cambia: il peso è un dato nuovo, sempre obbligatorio.

### D. Mockup

- [x] **D1.** Pagina o sezione dell'account con il selettore KG / LB (stile PT-05
      variante A, una sola versione). Prototipo `mockup/U-03/prototype-u03-mantine/`,
      screenshot `u03-01…03`.
- [x] **D2.** Unità accanto ai campi peso nei mockup esistenti (`kg` o `lb`
      secondo l'utente). PT-05, PT-08 e PT-09 (PT-04 non mostra pesi): il comando
      "Pesi in kg / lb" della barra del prototipo cambia l'unità. Screenshot in
      libbre: `pt05-07`, `pt08-06`, `pt09-09`, `pt09-10`. Il carico della discesa
      non è più arrotondato a 0,5 kg: `pt09-02` e `pt09-05` mostrano 57,8 kg.

### E. Codice Java

- [x] **E1.** Issue 01 (ValueType): test e implementazione approvati il
      2026-12-23, commit `f75c515`.
  - `WeightMeasureUnit` con `kilogramsPerUnit()`: `KG = 1.0`, `LB = 0.45359237`.
  - `record Weight(double kilograms)`: la creazione rifiuta un valore negativo,
    NaN o infinito (`DomainRuleException`). `of` e `valueIn` richiedono l'unità
    (`NullPointerException`). `scaledBy` rifiuta un fattore negativo o non
    finito.
  - `WeightTest`, 21 test: creazione, `of` da LB in kg, `valueIn` in LB, andata
    e ritorno senza perdita (0.1, 22.5, 45, 135, 315.3 lb), nessun
    arrotondamento, `scaledBy` non modifica l'originale. Il caso "fattore
    infinito" di `scaledBy` non ha un test.
- [x] **E2.** Issue 02 (User): `preferredWeightUnit` con predefinito `KG`;
      `Athlete.weight` come `Weight`.
