# PostgreSQL come DBMS, anche nei test

Lo statement chiede un database senza indicarne uno. Scegliamo PostgreSQL sia per l'esecuzione sia per i test, con un database di test separato. Il Domain Model ha molte date e molti vincoli, e PostgreSQL ha tipi `DATE`/`TIMESTAMP` veri e vincoli applicati.

## Considered Options

- **SQLite**: non va installato niente, ma ha tipi deboli, le date sono testo e le foreign key vanno attivate a mano.
- **H2 in-memory solo nei test**: è comodo, ma il dialetto diverge da quello di esecuzione, quindi i test non garantiscono che le query funzionino sul DB reale.
