# Schema del database in SQL scritto a mano, senza strumenti di migrazione

Lo schema sta in `schema.sql` (tabelle e vincoli) e i dati dimostrativi in `seed.sql`. Entrambi vengono eseguiti all'avvio del container PostgreSQL (Docker Compose) e prima dei test. Non usiamo Flyway o Liquibase: il progetto non ha un database di produzione da far evolvere, quindi le migrazioni versionate sarebbero solo complessità in più. Se lo schema cambia, si modifica `schema.sql` e si ricrea il database.
