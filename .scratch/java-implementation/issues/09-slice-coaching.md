# 09 — Fetta verticale: Coaching

Status: needs-triage
Blocked by: 08

Issue di massima. Prima di cominciare si fa un breve giro di domande sui
punti aperti e si dettaglia la checklist. Ordine: schema SQL → DAO (test su DB
reale, ADR-0006) → service → controller.

## Classi del modello

- DAO: `AppointmentDAO`
- Business Logic: `CoachingService`
- Controllers: `CoachingController`

## Punti aperti

- Filtro facoltativo `status` in `findByPT`.
- Regola "richiesta in attesa già presente" di A-02.
