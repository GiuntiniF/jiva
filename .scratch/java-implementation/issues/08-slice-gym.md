# 08 — Fetta verticale: Gym

Status: needs-triage
Blocked by: 07

Issue di massima. Prima di cominciare si fa un breve giro di domande sui
punti aperti e si dettaglia la checklist. Ordine: schema SQL → DAO (test su DB
reale, ADR-0006) → service → controller.

## Classi del modello

- DAO: `GymDAO`, `StaffAssignmentDAO`, `MembershipDAO`
- Business Logic: `GymService`
- Controllers: `GymController`

## Punti aperti

- Mapping di `Address` (colonne incorporate).
- Controllo dei `gymIds` di PT-02 tra le palestre attive del PT.
- Associazioni con data di inizio futura (PT-13). Il flusso 8a blocca solo
  un'associazione già attiva: il PT può quindi associarsi due volte alla
  stessa palestra con date future. Decidere se `GymService.associatePT`
  blocca ogni associazione non terminata.
