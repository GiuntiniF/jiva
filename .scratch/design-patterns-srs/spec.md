# Design pattern nella SRS: censimento e descrizione

Status: ready-for-agent

Richiesta del 2026-12-23. Lo spunto è `Weight.of`, che è uno static factory
method (vedi `.scratch/weight-unit-preference/spec.md`). La SRS cita già
alcuni pattern, ma non c'è un elenco completo. Per ora va solo **trovato**
l'elenco. La descrizione nella SRS si fa più avanti.

Le modifiche alla SRS vanno scritte in Italiano Tecnico Semplificato. Il
`.gaphor` lo modifica l'utente in Gaphor.

## Da fare

- [ ] **1. Censimento.** Trova tutti i design pattern usati nel progetto:
  - `model/domain_model.gaphor`: stereotipi (`«Composite»`, `«Leaf»`,
    `«Decorator»`, …), nomi di classe (`*Builder`, `*Visitor`, `*DAO`,
    `*View`) e operazioni statiche (`of`, `reconstitute`);
  - `docs/srs/part/main.tex`: Domain Model, Business Logic, DAO,
    controller e diagrammi di sequenza;
  - le spec in `.scratch/` e le ADR in `docs/adr/` (per esempio
    ADR-0010 per `reconstitute`);
  - il codice in `app/src/main/java/`.
- [ ] **2. Tabella dei risultati** in questo file: per ogni pattern, le
      classi che lo realizzano, il problema che risolve nel progetto, dove lo
      cita già la SRS (riga o sezione) e dove manca.
- [ ] **3. Decisione dell'utente**: i pattern da descrivere nella SRS e dove
      (una sezione dedicata o una frase nel sottopackage di ogni pattern).
- [ ] **4. SRS**: descrivi i pattern scelti al punto 3.

## Punto di partenza (da verificare al punto 1)

| Pattern        | Dove                                                     | Nella SRS oggi                      |
| -------------- | -------------------------------------------------------- | ----------------------------------- |
| Composite      | `WorkoutActivity`, `Superset`, `Exercise`                | sì, sottopackage Exercise (~riga 923) |
| Decorator      | `DropSetDecorator`, `RestPauseDecorator`                 | sì, sottopackage Exercise (~riga 927) |
| Builder        | `WorkoutActivityBuilder`                                 | sì (~righe 935, 1141)               |
| Visitor        | `WorkoutActivityVisitor`, `AssignedActivityVisitor`      | sì (~righe 938, 1144, 1172, 1664)   |
| Static factory | `Weight.of`, `reconstitute` delle entità (ADR-0010)      | no                                  |
| DAO            | package DAO (`UserDAO`, `TrainingPlanDAO`, …)            | da verificare: forse descritto, ma non come pattern |
| DTO / View     | `AssignedSessionView`, `AssignedActivityView`            | da verificare                       |
| Value Object   | `Address`, `Weight`                                      | come "tipo di valore", non come pattern |
| MVC / Service layer | controller, service, DAO                            | da verificare                       |
