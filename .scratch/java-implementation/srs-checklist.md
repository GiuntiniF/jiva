# Aggiunte alla SRS dopo l'implementazione

Status: ready-for-human

Elenco di quello che la SRS deve descrivere quando il codice è pronto. Si
aggiorna man mano. Il testo va scritto in Italiano Tecnico Semplificato.

## Domain Model

- [ ] I diagrammi non mostrano l'attributo `id: UUID`. Ogni entità lo ha, e
      i tipi di valore non lo hanno. L'id è un UUID v7 generato in Java alla
      creazione dell'oggetto (ADR-0009, ADR-0010).
- [ ] Due modi di costruire un'entità: il costruttore crea un'entità nuova,
      `reconstitute` ricostruisce un'entità salvata e lo usano solo i DAO
      (ADR-0010).
- [x] `DomainRuleException`: un metodo di dominio la lancia quando una regola
      viene violata. Il messaggio è quello che l'utente vede (ADR-0011).
- [ ] La data odierna è un parametro dei metodi di dominio. Il Domain Model
      non legge l'orologio di sistema.
- [ ] Corrispondenza tra i tipi del modello e i tipi Java (`float` →
      `double`, …), se la SRS descrive l'implementazione.
- [ ] `User` salva l'email in minuscolo. L'unicità dell'email non distingue
      maiuscole e minuscole.
- [ ] Il volume di un `Reps` (`getVolume`) conta solo le ripetizioni che la
      scheda prescrive di sicuro: il numero fisso, il minimo dell'intervallo,
      zero per il cedimento.
- [ ] Un superset non contiene due volte lo stesso esercizio del catalogo,
      anche con ripetizioni, recupero o note diversi. La regola va anche in
      PT-04 (variazione 9a) e nel glossario.
- [ ] Glossario, Drop-set: l'atleta riduce il carico alla fine dell'ultima
      serie e continua senza pausa fino al cedimento.
- [ ] PT-04, variazione 9a: il sistema non chiede le ripetizioni della
      discesa, perché la discesa è sempre al cedimento.
- [ ] Domain Model, Exercise: la discesa di un drop-set non cambia il volume.
- [ ] Glossario, Rest-pause: l'atleta arriva al cedimento, fa una breve pausa
      e continua con lo stesso carico, di nuovo fino al cedimento. Oggi il
      glossario dice che l'atleta divide una serie in miniserie. Le miniserie
      non cambiano il volume. Decisione del 2026-12-29.
- [ ] PT-09, Nota 4: la variante di esecuzione e i suoi dati non sono
      personalizzabili.
- [ ] Facoltativa: nelle figure di PT-04, PT-05 e PT-09 scrivere
      "1 × cedimento" al posto di "1 × max", come nel glossario.
- [ ] Da decidere con `AssignedActivityVisitor`: `getVolumeText()` di un
      decoratore o di un `Superset` usa le ripetizioni della scheda, non quelle
      personalizzate in PT-09. `AssignedActivityView.volumeText` deve mostrare
      i valori effettivi.

## Business Logic

- [x] `NotFoundException` e `ForbiddenException`, e il controllo di proprietà
      che le lancia.

## Metodo di lavoro

- [ ] Processo di sviluppo: una classe alla volta, test scritti per primi e
      approvati, test congelati, codice delle classi delicate scritto da un
      subagente che riceve solo i test e il modello. Collegarlo alla sezione
      "Utilizzo dell'IA nel progetto".

## Da completare durante le fette verticali

- [ ] (vuoto: si aggiunge man mano)
