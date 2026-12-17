# Le transazioni le gestiscono i service, con la connessione legata al thread

Alcuni casi d'uso scrivono molte righe insieme: per esempio PT-05 salva l'assegnazione, i blocchi, le sessioni e gli esercizi assegnati. Queste scritture devono andare a buon fine tutte o nessuna. Ogni DAO gestisce un solo tipo di oggetto, e l'operazione completa la conosce solo il service. Per questo il service delimita la transazione con un helper `inTransaction(...)`. L'helper apre una `Connection`, la mette in un `ThreadLocal`, fa il commit o il rollback e la chiude. I DAO prendono la connessione corrente dal `ConnectionManager`, invece di aprirne una propria. La connessione si apre con `DriverManager`, senza pool: senza UI e con un solo utente alla volta il pool non serve.

## Considered Options

- **Autocommit in ogni DAO**: più semplice, ma un errore a metà di PT-05 lascia nel database un'assegnazione incompleta.
- **Connessione passata come parametro a ogni metodo dei DAO**: è esplicita, ma sporca tutte le firme dei DAO e dei service descritte nella SRS.
