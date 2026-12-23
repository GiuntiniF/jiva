# 07 — Fetta verticale: User

Status: needs-triage
Blocked by: 06

Issue di massima. Prima di cominciare si fa un breve giro di domande sui
punti aperti e si dettaglia la checklist. Ordine: schema SQL → DAO (test su DB
reale, ADR-0006) → service → controller.

## Classi del modello

- DAO: `DAO<T>` (Shared), `UserDAO`, `PTAssignmentDAO`, `PasswordResetTokenDAO`
- Business Logic: `UserService`
- Controllers: `UserController`, `AthleteDetail`

## Punti aperti

- Docker Compose, configurazione della connessione, `ConnectionManager` e `inTransaction` (ADR-0005), `schema.sql` e `seed.sql` (ADR-0004), `TRUNCATE` nei test.
- Dipendenze: driver PostgreSQL, jBCrypt.
- `Clock` nella Business Logic e il suo test double.
- `PasswordResetToken`: hash SHA-256, scadenza, uso singolo; `EmailSender` fittizio (ADR-0003).
- `Session` (ADR-0007) e "rimanda al login" nei controller: eccezione o valore di ritorno.
- `NotFoundException` e `ForbiddenException` (`jiva.businesslogic.shared`).
- Mapping dell'ereditarietà `users`/`pts`/`athletes` (ADR-0008).
- `AthleteDetail` dipende da Gym, Coaching e TrainingPlan: completarlo nell'ultima fetta che lo riguarda.
