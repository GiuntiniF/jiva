# 06 — Domain Model: TrainingPlan

Status: ready-for-agent
Blocked by: 05

Package `jiva.domainmodel.trainingplan`.

## Checklist

- [ ] `TrainingSession`: `getTotalVolume`, `getExercisesPerformedWith`
- [ ] `MonthlyBlock`
- [ ] `TrainingPlan`
- [ ] `AssignedExercise`: valori effettivi, `customize`,
      `resetCustomization`, `changeSets`
- [ ] `Week`: `isCurrent`, `isEditable`, `customize`, `propagateSets`, … —
      **subagente**
- [ ] `AssignmentStatus`, `PeriodState` (enum) e `PlanAssignment`:
      `overlaps`, `moveTo`, `confirm`, `getMissingWeights`, … — **subagente**
