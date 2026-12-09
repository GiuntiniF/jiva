# PT-09: superset nei diagrammi (serie propagate, recupero su tutti)

Status: done (2026-12-09)

Modifiche da fare in Gaphor per le decisioni del 2026-12-01 sul prototipo di
M-10 (PT-09). Seguono le **convenzioni comuni** di
`.scratch/sequence-diagrams/spec.md`. Per la sequenza PT-09 questa spec
aggiorna D5 di `.scratch/sequence-diagrams-pt09-pt16/spec.md`.

Le firme si incollano una per riga nella scheda Operazioni di Gaphor. Il parser
di Gaphor 3.3.2 le accetta, con tipi, molteplicità e visibilità.

## Decisioni

- **(a) Numero di serie: propagato.** Se il PT cambia il numero di serie di un
  esercizio di un superset, cambia per tutti gli esercizi del superset.
- **(b) Recupero: su tutti.** Il PT può cambiare il recupero di ogni esercizio
  del superset. Non servono modifiche al modello: `AssignedExercise` ha già
  `customRestTime` e la nota su `Superset` dice già che cosa è il recupero di
  ogni esercizio.
- **Settimane trascorse:** la UI le mostra in sola lettura (Nota 2 di PT-09).

### Regole della propagazione (confermate il 2026-12-09)

- **Chi è coinvolto:** gli esercizi della stessa attività della sessione, nella
  stessa settimana.
- **Cosa si propaga:** solo il numero di serie. Peso, ripetizioni e recupero
  restano di ogni esercizio.
- **Serie tolte:** cadono le ultime.
- **Serie aggiunte:** valgono le ripetizioni base nella stessa posizione. Se non
  ci sono, si ripete l'ultima serie.
- **"Ripristina" (7a):** propaga il numero di serie base. Gli altri valori dei
  compagni restano.

La propagazione sta in `Week`, che possiede gli `AssignedExercise`: così il
service non scorre le parti.

## 1. Domain Model, diagramma `TrainingPlan`

- [x] ~~**`Week`**: aggiungi le operazioni~~

  ```
  + customize(assignedExercise: AssignedExercise, weight: Weight, reps: Reps[1..*], restTime: Duration)
  + resetCustomization(assignedExercise: AssignedExercise)
  - propagateSets(assignedExercise: AssignedExercise)
  ```

- [x] ~~**`AssignedExercise`**: aggiungi l'operazione~~

  ```
  + changeSets(sets: int)
  ```

- [x] ~~**`TrainingSession`**: aggiungi l'operazione~~

  ```
  + getExercisesPerformedWith(exercise: Exercise): Exercise[0..*]
  ```

- [x] **Nota su `Week`**: "customize e resetCustomization agiscono su un
  AssignedExercise della Week, poi chiamano propagateSets. propagateSets porta
  gli altri esercizi dello stesso superset allo stesso numero di serie."
- [x] **Nota su `AssignedExercise`**: "changeSets non fa nulla se il numero di
  serie effettivo è già sets. Altrimenti toglie le ultime serie o ne aggiunge:
  una serie aggiunta ha le ripetizioni base nella stessa posizione oppure, se
  non ci sono, quelle dell'ultima serie. Salva un override solo se il risultato
  è diverso dal base. Le Reps salvate sono copie."
- [x] **Nota su `TrainingSession`**: "getExercisesPerformedWith restituisce gli
  altri Exercise foglia dell'attività che contiene exercise. È vuoto se
  l'esercizio non è in un superset."

## 2. Domain Model, diagramma `Exercise`

- [x] **Nota su `Superset`**: "Gli Exercise di un Superset hanno lo stesso
  numero di serie, cioè il numero di giri."

Oggi il modello non impone questo vincolo. Senza, "Ripristina" darebbe ai
compagni un numero di serie sbagliato.

## 3. Controllers, diagramma `TrainingPlan`

- [x] ~~**`PlanAssignmentController.customizeAssignedExercise`**: aggiungi la
  molteplicità di `reps` (oggi è `reps: Reps`; nel service è già
  `Reps[1..*]`)~~

  ```
  + customizeAssignedExercise(assignedExerciseId: UUID, weight: Weight, reps: Reps[1..*], restTime: Duration)
  ```

## 4. Sequenza `PT-09 Personalizzazione`

Cambia solo il ramo `[else]` dell'`alt`, più due note.

- [x] Allunga verso il basso la lifeline `week:Week` e aggiungi una barra di
  attivazione.
- [x] Sposta la punta di `customize(weight, reps, restTime)` da
  `assignedExercise` a `week`. Il testo diventa
  `customize(assignedExercise, weight, reps, restTime)`.
- [x] Dalla barra di `week` disegna un messaggio nuovo verso la barra di
  `assignedExercise`: `customize(weight, reps, restTime)`. I messaggi
  `getReps()` e `getRestTime()` restano lì.
- [x] Sotto, sulla barra di `week`, aggiungi il Reflexive message
  `propagateSets(assignedExercise)`.
- [x] Dentro la sua attivazione aggiungi la cornice
  `ref PT-09 Propagazione Serie`.
- [x] Sposta in basso `update(assignment)`, la sua nota e il bordo dell'`alt`.
  `update` salva già a cascata anche i compagni.
- [x] **Nota di `isEditable`**: la seconda frase ("La UI mostra solo le
  settimane modificabili, …") diventa "La UI mostra le settimane trascorse in
  sola lettura, ma il service ripete il controllo."
- [x] **Nota del ripristino (7a)**: "Ripristino (7a): stesso schema con
  resetAssignedExercise(assignedExerciseId, ptId). Il service chiama
  week.resetCustomization(assignedExercise) al posto di customize."

Risultato del ramo `[else]`:

1. `:PlanAssignmentService` → `week`:
   `customize(assignedExercise, weight, reps, restTime)`
   1. `week` → `assignedExercise`: `customize(weight, reps, restTime)`
      1. `assignedExercise` → `exercise`: `getReps()`
      2. ritorno: `baseReps`
      3. `assignedExercise` → `exercise`: `getRestTime()`
      4. ritorno: `baseRestTime`
   2. `week` → `week` (Reflexive message): `propagateSets(assignedExercise)`
      - **`ref PT-09 Propagazione Serie`**, dentro l'attivazione di
        `propagateSets`
2. `:PlanAssignmentService` → `:PlanAssignmentDAO`: `update(assignment)`

## 5. Sequenza nuova `PT-09 Propagazione Serie`

- [x] Crea il diagramma nello stesso sottopackage di `PT-09 Personalizzazione`.

È il dettaglio di `Week.propagateSets(assignedExercise)`, richiamato con `ref`
dal diagramma precedente. Disegna prima tutte le lifeline, poi le cornici.

**Lifeline:** `week:Week`, `assignedExercise:AssignedExercise`,
`session:TrainingSession`, `other:AssignedExercise`.

1. `week` → `assignedExercise`: `getSets()`
2. ritorno: `sets`
3. `week` → `session`:
   `getExercisesPerformedWith(assignedExercise.getExercise())`
4. ritorno: `exercises`
5. **`loop [per ogni exercise in exercises]`**
   1. `week` → `week` (Reflexive message): `findAssignedExercise(exercise)`
   2. ritorno: `other`
   3. `week` → `other`: `changeSets(sets)`

**Note sul diagramma:**

- "session è assignedExercise.getTrainingSession()."
- "Se l'esercizio non è in un superset, exercises è vuoto e il loop non si
  esegue."
- "other esiste sempre: il costruttore di Week crea un AssignedExercise per ogni
  Exercise del blocco."

## 6. Diagrammi da riesportare

- [x] `class/TrainingPlan.pdf`
- [x] `class/Exercise.pdf`
- [x] `class/_Domain_Model.pdf` (mostra le operazioni di `TrainingSession` e
  `AssignedExercise`)
- [x] `Controllers/TrainingPlan.pdf`
- [x] `Sequence_Diagrams/PT_09_Personalizzazione.pdf`
- [x] `Sequence_Diagrams/PT_09_Propagazione_Serie.pdf` (nuovo)

I diagrammi di Business Logic, DAO e PT-05 non cambiano.

## Da confermare

- [x] ~~Le regole della propagazione, in particolare le serie aggiunte e
  "Ripristina".~~ Confermate il 2026-12-09, senza modifiche.
- [x] ~~**Recupero base nel superset.** PT-04 fa inserire solo il recupero del
  superset, quindi il valore base del passaggio tra gli esercizi è 0 s e si
  cambia solo in PT-09. Se il passaggio va inserito anche nella scheda, cambiano
  PT-04 e il suo mockup, ma non il modello.~~ Deciso il 2026-12-09: solo in
  PT-09, base 0 s. PT-04 e il suo mockup non cambiano.

## Da riprendere

Deciso il 2026-12-09: **no, resta com'è**. `TrainingSession.getExercisesPerformedWith`
e i diagrammi delle sezioni 1–6 non cambiano. Il testo sotto resta come
traccia dell'alternativa scartata.

- [x] ~~**Regola della propagazione dentro `Superset` (polimorfismo).** Decidere
  se spostare in `Superset` la regola "gli esercizi di un superset hanno lo
  stesso numero di serie".~~

**Problema.** Oggi la regola esce da `Superset`: `TrainingSession` assume che
"stessa attività" significhi "stesso numero di serie". Service e controller non
la vedono, perché chiamano solo `week.customize`.

**Limite.** In `Superset` può stare la regola, non l'applicazione: gli override
sono in `AssignedExercise` e il package `TrainingPlan` dipende da `Exercise`.
Il contrario sarebbe un ciclo.

**Proposta.** Nuova operazione nell'interfaccia `WorkoutActivity`, con le sue
realizzazioni:

```
+ getExercisesSharingSets(exercise: Exercise): Exercise[0..*]
```

| Classe                     | Risposta                                                                     |
| -------------------------- | ---------------------------------------------------------------------------- |
| `Exercise`                 | vuoto                                                                        |
| `WorkoutActivityDecorator` | delega all'attività decorata                                                 |
| `Superset`                 | se contiene `exercise`, gli altri `Exercise` foglia; altrimenti vuoto        |

**Se si accetta, cambiano:**

- `TrainingSession`: `getExercisesPerformedWith` diventa
  `getExercisesSharingSets` (stessi parametri e ritorno). Delega alle attività e
  unisce i risultati.
- `WorkoutActivity`, `Exercise`, `WorkoutActivityDecorator`, `Superset`:
  operazione nuova (diagrammi `Exercise` e `_Domain Model`).
- Note su `Week` e `TrainingSession` (sezione 1): si riscrivono senza la parola
  "superset".
- Sequenza `PT-09 Propagazione Serie` (sezione 5): cambia il nome del messaggio
  3 verso `session`.
- `applica_operazioni.py`: oggi non rinomina operazioni e non tratta le
  interfacce.

**Non cambiano:** `Week.propagateSets`, `AssignedExercise.changeSets`, service,
controller, sequenza `PT-09 Personalizzazione` (sezione 4).

**Pro:** la regola sta con il vincolo. Un'altra attività con le serie in comune
ridefinisce solo il metodo. **Contro:** un'operazione in più in quattro
classificatori.

**Da chiarire prima:** il comportamento con un `Superset` dentro un altro
`Superset`, se è ammesso.

**Alternative scartate:**

- Visitor dedicato: una classe nuova con metodi quasi tutti vuoti.
- Propagazione nella UI: il server deve comunque controllare la regola e
  cambiano PT-09 e il mockup.
- Serie bloccate nel superset: annulla la decisione (a).

## Dopo i diagrammi

Fuori da Gaphor, da fare quando il modello è aggiornato:

- [x] Controllo del `.gaphor` rispetto a questa spec.
- [x] PT-09 (`PT-09-personalizzazioneScheda.tex`): Nota 5 sui superset e flusso
  7a.
- [x] `main.tex`: testo della sequenza PT-09, figura nuova e descrizione di
  `TrainingPlan`.
- [x] Prototipo `Mockups/PT-09/`: oggi nel superset blocca il numero di serie e
  il recupero degli esercizi non ultimi.
