# Divergenze tra codice e modello

Status: ready-for-human

Tipi e firme che il codice usa e il modello `model/domain_model.gaphor` non
contiene. L'utente li aggiunge in Gaphor e poi spunta la voce. Una voce entra
nel codice solo dopo l'approvazione dell'utente.

## Da aggiungere in Gaphor

- [x] `Domain Model::Shared::DomainRuleException` (ADR-0011). Classe
  unchecked (`extends RuntimeException`), con il messaggio in italiano
  da mostrare all'utente. La lanciano i metodi di dominio quando una
  regola viene violata, per esempio `Appointment.confirm()` su un
  appuntamento non `pending`.
- [x] `BusinessLogic::Shared::NotFoundException`. La lanciano i service
  quando l'entità con l'id dato non esiste.
- [x] `BusinessLogic::Shared::ForbiddenException`. La lanciano i service
  quando il controllo di proprietà fallisce (SRS, Business Logic,
  "Controllo di proprietà").
- [x] `Domain Model::User::Athlete.getAge(today: LocalDate): int`. Manca il
  parametro `today`: il Domain Model non legge l'orologio di sistema.
  Approvata il 2026-12-23.
- [x] `Domain Model::User::PasswordResetToken`: `isActive(now: LocalDateTime)`
  e `markUsed(now: LocalDateTime)`. Manca il parametro `now`, per lo
  stesso motivo. Approvata il 2026-12-23.
- [x] `Domain Model::User::PasswordResetToken.usedAt` diventa
  `LocalDateTime [0..1]`: un token nuovo non è ancora usato. Approvata il
  2026-12-23.
- [x] Nota su `PasswordResetToken`: cita `isValid()`, ma il metodo si chiama
  `isActive()`. Approvata il 2026-12-23.
- [ ] `Domain Model::Coaching::Appointment`: il costruttore riceve anche
  `now: LocalDateTime`, cioè `Appointment(athlete, pt, gym, dateTime,
  reason, now)`. La data di un appuntamento nuovo deve essere nel futuro e
  il Domain Model non legge l'orologio di sistema. Approvata il 2026-12-25.
- [ ] `Domain Model::Coaching::BookingStatus`: i valori diventano `PENDING`,
  `CONFIRMED` e `REJECTED`, come `KG` e `LB`. Approvata il 2026-12-25.
- [ ] `Domain Model::Exercise::FixedReps`, `RangeReps` e `FailureReps`: i tre
  costruttori hanno visibilità package (`~`). Oggi hanno `-~`, `+ ~` e
  `+ ~`. Fuori dal package si usano `Reps.fixed`, `Reps.range` e
  `Reps.toFailure`. Approvata il 2026-12-25.
- [ ] `Domain Model::Exercise::RangeReps`: i parametri del costruttore
  diventano `minReps` e `maxReps`, come gli attributi. Approvata il
  2026-12-25.
- [ ] Nota su `Domain Model::Exercise::Superset`: oggi parla solo del numero
  di serie. Va aggiunto che gli `Exercise` di un `Superset` hanno
  `ExerciseType` diversi. Approvata il 2026-12-29.
- [ ] Nota su `Domain Model::Exercise::DropSetDecorator`: "La discesa avviene
  dopo l'ultima serie ed è al cedimento. Non aggiunge volume." Approvata il
  2026-12-29.
- [ ] `Domain Model::Exercise::DropSetDecorator`: togliere `getVolume()`. Basta
  il metodo ereditato da `WorkoutActivityDecorator`, come in
  `RestPauseDecorator`. Approvata il 2026-12-29.

## Implicite: non vanno in Gaphor

Sono documentate nella SRS ([srs-checklist.md](srs-checklist.md)).

- L'`id: UUID` di ogni entità e la classe `UuidV7` (ADR-0009, ADR-0010).
- `reconstitute(...)` di ogni entità (ADR-0010).
