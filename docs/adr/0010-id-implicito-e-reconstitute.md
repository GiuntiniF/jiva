# Id implicito e `reconstitute` per ricostruire le entità

Il Domain Model non mostra l'attributo `id`, eppure i service e i DAO
lavorano con gli id (`ptId`, `planId`, …). Ogni entità ha quindi un `id: UUID`
implicito, come gli accessor delle relazioni. I tipi di valore non hanno l'id.
Un'entità si costruisce in due modi:

- il **costruttore** del modello crea un'entità nuova: genera l'id
  (ADR-0009), applica le regole di creazione e imposta lo stato iniziale;
- il metodo statico **`reconstitute(id, …)`** ricostruisce un'entità già
  salvata, con l'id e lo stato letti dal DB, e non riapplica le regole di
  creazione. Lo chiamano solo i DAO.

Le regole di creazione non devono valere per un dato già salvato: un
appuntamento di ieri non supera più il controllo "data nel futuro". Il nome
esplicito rende visibile in revisione un service che usa `reconstitute` al
posto del costruttore.

## Considered Options

- **Un solo costruttore con l'id come parametro**: chi crea un'entità nuova
  deve generare l'id da solo, e le regole di creazione valgono anche per la
  ricostruzione dal DB.
- **Secondo costruttore pubblico**: due costruttori con firme simili si
  confondono facilmente.
- **Costruttore vuoto più setter**: esistono oggetti incompleti e stati
  modificabili senza regole.
