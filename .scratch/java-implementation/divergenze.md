# Divergenze tra codice e modello

Status: ready-for-human

Tipi e firme che il codice usa e il modello `model/domain_model.gaphor` non
contiene. L'utente li aggiunge in Gaphor e poi spunta la voce. Una voce entra
nel codice solo dopo l'approvazione dell'utente.

## Da aggiungere in Gaphor

- [ ] `Domain Model::Shared::DomainRuleException` (ADR-0011). Classe
      unchecked (`extends RuntimeException`), con il messaggio in italiano
      da mostrare all'utente. La lanciano i metodi di dominio quando una
      regola viene violata, per esempio `Appointment.confirm()` su un
      appuntamento non `pending`.
- [ ] `BusinessLogic::Shared::NotFoundException`. La lanciano i service
      quando l'entità con l'id dato non esiste.
- [ ] `BusinessLogic::Shared::ForbiddenException`. La lanciano i service
      quando il controllo di proprietà fallisce (SRS, Business Logic,
      "Controllo di proprietà").

## Implicite: non vanno in Gaphor

Sono documentate nella SRS ([srs-checklist.md](srs-checklist.md)).

- L'`id: UUID` di ogni entità e la classe `UuidV7` (ADR-0009, ADR-0010).
- `reconstitute(...)` di ogni entità (ADR-0010).
