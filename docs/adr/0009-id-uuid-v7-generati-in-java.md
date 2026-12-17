# Id UUID v7 generati in Java

Gli id delle entità sono UUID v7, come richiede il tipo `UUID` del Domain Model. Li genera una piccola classe scritta a mano, circa 15 righe senza dipendenze, che usa `SecureRandom` per la parte casuale. L'oggetto di dominio ha l'id da quando viene creato, quindi non esistono oggetti con l'id a `null` e i DAO non usano `getGeneratedKeys()`. Nel DB le colonne sono `id UUID PRIMARY KEY`, senza `DEFAULT`: il vincolo `PRIMARY KEY` fa da rete di sicurezza contro eventuali duplicati. La v7 inizia con un timestamp, quindi gli id crescono nel tempo e l'indice resta compatto. Resta PostgreSQL 17, perché la generazione non avviene nel DB.

## Considered Options

- **`BIGINT GENERATED ALWAYS AS IDENTITY`**: l'id esiste solo dopo l'`INSERT`, quindi l'oggetto nasce incompleto e non corrisponde al tipo `UUID` del modello.
- **`uuidv7()` lato DB**: richiede PostgreSQL 18 e ha lo stesso problema dell'id assegnato solo dopo l'`INSERT`.
