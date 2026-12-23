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

## Email univoca (deciso il 2026-12-23)

L'email è univoca tra tutti gli utenti, PT e atleti, senza distinguere
maiuscole e minuscole. `User` salva l'email in minuscolo.

- [ ] `schema.sql`: un solo vincolo `UNIQUE` sull'email in `users` (ADR-0008).
- [ ] La ricerca per email converte in minuscolo l'email inserita: login
      (U-01), recupero della password (U-02) e registrazione (PT-01, PT-02).
- [ ] `UserService` cerca l'email prima di creare l'account e rifiuta con
      "Email già registrata". Un test per ognuno dei quattro casi:
  - [ ] PT con l'email di un altro PT (PT-01 5a);
  - [ ] PT con l'email di un atleta (PT-01 5a);
  - [ ] atleta con l'email di un altro atleta (PT-02 5a);
  - [ ] atleta con l'email di un PT (PT-02 5a).
- [ ] Due registrazioni contemporanee: la violazione del vincolo `UNIQUE`
      produce lo stesso messaggio "Email già registrata".

## Punti aperti

- Docker Compose, configurazione della connessione, `ConnectionManager` e `inTransaction` (ADR-0005), `schema.sql` e `seed.sql` (ADR-0004), `TRUNCATE` nei test.
- Dipendenze: driver PostgreSQL, jBCrypt.
- `Clock` nella Business Logic e il suo test double.
- `PasswordResetToken`: hash SHA-256, scadenza, uso singolo; `EmailSender` fittizio (ADR-0003).
- `Session` (ADR-0007) e "rimanda al login" nei controller: eccezione o valore di ritorno.
- `NotFoundException` e `ForbiddenException` (`jiva.businesslogic.shared`).
- Mapping dell'ereditarietà `users`/`pts`/`athletes` (ADR-0008).
- `AthleteDetail` dipende da Gym, Coaching e TrainingPlan: completarlo nell'ultima fetta che lo riguarda.
