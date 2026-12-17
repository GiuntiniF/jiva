# Ereditarietà `User` → `PT`/`Athlete`: tabella comune più una tabella per sottoclasse

La tabella `users` contiene i dati comuni della classe astratta `User`: credenziali e dati anagrafici. Le tabelle `pts` e `athletes` contengono solo i campi specifici, e la loro chiave primaria è anche una foreign key verso `users`. Il login cerca l'utente in `users` e ricava il ruolo dalla sottotabella in cui compare l'id. Così lo schema rispecchia il Domain Model e l'unicità dell'email sta in un solo vincolo.

## Considered Options

- **Una sola tabella con una colonna `role`**: i campi dell'altra sottoclasse restano a NULL e i vincoli `NOT NULL` dipendono dal ruolo.
- **Due tabelle separate senza tabella comune**: l'email unica e il login devono controllare due tabelle.
