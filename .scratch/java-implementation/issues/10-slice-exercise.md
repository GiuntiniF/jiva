# 10 — Fetta verticale: Exercise

Status: needs-triage
Blocked by: 09

Issue di massima. Prima di cominciare si fa un breve giro di domande sui
punti aperti e si dettaglia la checklist. Ordine: schema SQL → DAO (test su DB
reale, ADR-0006) → service → controller.

## Classi del modello

- DAO: `ExerciseTypeDAO`
- Business Logic: `ExerciseService`, `ActivitySpec`, `ActivityKind`, `ActivitySpecVisitor`
- Controllers: nessuno (non c'è `ExerciseController`)

## Punti aperti

- Catalogo degli esercizi in `seed.sql`, in sola lettura.
- `createActivity` / `toSpec`: conversione tra `ActivitySpec` e `WorkoutActivity`.
