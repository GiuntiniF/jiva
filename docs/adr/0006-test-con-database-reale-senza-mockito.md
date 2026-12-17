# Test con JUnit 5 su un PostgreSQL di test, senza Mockito

I test del Domain Model sono unitari e non usano il database. I test dei DAO e della Business Logic girano su un database PostgreSQL di test, svuotato con `TRUNCATE` prima di ogni test, così verificano anche le query SQL vere. Non usiamo Mockito: le sole dipendenze esterne (`EmailSender` e un `Clock` per la "data odierna") hanno test double scritti a mano, e i DAO non vengono simulati, perché simularli nasconderebbe proprio gli errori di mapping e di SQL che i test devono trovare.
