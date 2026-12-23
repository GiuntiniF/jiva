# 11 — Fetta verticale: TrainingPlan

Status: needs-triage
Blocked by: 10

Issue di massima. Prima di cominciare si fa un breve giro di domande sui
punti aperti e si dettaglia la checklist. Ordine: schema SQL → DAO (test su DB
reale, ADR-0006) → service → controller.

## Classi del modello

- DAO: `TrainingPlanDAO`, `PlanAssignmentDAO`
- Business Logic: `TrainingPlanService`, `PlanAssignmentService`, `AssignedSessionView`, `AssignedActivityView`, `AssignedActivityVisitor`, `WeightEntry`
- Controllers: `TrainingPlanController`, `PlanAssignmentController`, `PlanConfiguration`

## Punti aperti

- Persistenza dell'albero `WorkoutActivity` (tabelle per nodo oppure `ActivitySpec` serializzato).
- Caricamento dell'aggregato `PlanAssignment` → `Week` → `AssignedExercise`, e salvataggio in una sola transazione (PT-05, ADR-0005).
- `findOverlapping`, `existsByPlan`, `findByAssignedExercise`.
