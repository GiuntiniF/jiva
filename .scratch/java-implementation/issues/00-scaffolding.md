# 00 — Scaffolding del progetto

Status: done

Vedi [spec](../spec.md). Prepara il progetto Maven in `app/` e le due classi
di `jiva.domainmodel.shared`.

## Comandi per l'utente

L'agente non esegue questi comandi.

1. `sudo pacman -S maven`
2. In `app/`, dopo che l'agente ha scritto il `pom.xml`: `mvn wrapper:wrapper`

## Checklist

- [x] `app/pom.xml`: `release 21`, JUnit 5, plugin Surefire. Nessun'altra
      dipendenza.
- [x] Struttura dei package `jiva.*` (spec, sezione Package).
- [x] `.gitignore` per `app/target/`.
- [x] `UuidV7` (fase test → fase codice): versione 7, variante RFC 9562,
      id crescenti nel tempo, nessuna dipendenza esterna (ADR-0009).
- [x] `DomainRuleException` (ADR-0011): unchecked, con il messaggio
      in italiano. Non ha logica, quindi non ha test.
