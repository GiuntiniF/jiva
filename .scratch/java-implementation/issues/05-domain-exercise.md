# 05 — Domain Model: Exercise

Status: ready-for-agent
Blocked by: 04

Package `jiva.domainmodel.exercise`. Nelle classi della gerarchia di
`WorkoutActivity` il codice della fase 2 lo scrive un subagente nuovo
(spec, "Classi con logica delicata").

## Checklist

- [ ] `ExerciseType`
- [ ] `Reps`, `FixedReps`, `RangeReps`, `FailureReps`
- [ ] `WorkoutActivity` e `WorkoutActivityVisitor` (interfacce, nel passo
      di `Exercise`) ed `Exercise` — **subagente**
- [ ] `Superset`: gli esercizi hanno lo stesso numero di serie — **subagente**
- [ ] `WorkoutActivityDecorator` e `DropSetDecorator` — **subagente**
- [ ] `RestPauseDecorator` — **subagente**
- [ ] `WorkoutActivityBuilder` — **subagente**
