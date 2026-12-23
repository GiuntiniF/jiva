# Implementazione Java

Status: ready-for-agent

Piano per l'implementazione Java del sistema. Le decisioni vengono dalla
sessione di grilling del 2026-12-18 (Q1–Q24). Lo stack è già deciso dagli
ADR 0001–0009. Gli ADR 0010 e 0011 registrano le decisioni nuove sulle
entità e sulle eccezioni.

## Fonte di verità

1. Il codice implementa il modello `model/domain_model.gaphor` e la SRS
   (`docs/srs/part/main.tex`). Le spec precedenti in `.scratch/` e
   `docs/business-logic-user-gym-coaching.md` sono superate. Per esempio, non
   esistono più PT-17, `duplicatePlan` e `AppointmentService`.
2. Il codice resta 1:1 con il modello: stessi nomi, package e firme. Se il
   modello non basta (una firma da correggere, un metodo mancante, un
   parametro `today` assente), l'agente annota la divergenza in
   [`divergenze.md`](divergenze.md) e la applica nel codice solo dopo
   l'approvazione. Il `.gaphor` lo modifica solo l'utente.
3. Quello che va descritto nella SRS dopo l'implementazione è elencato in
   [`srs-checklist.md`](srs-checklist.md). La checklist si aggiorna man mano.

## Progetto

- Progetto Maven in `app/`, nello stesso repo del modello.
- Compilazione con `<maven.compiler.release>21</maven.compiler.release>` sul
  JDK installato (27). Il flag `release` impedisce l'uso di API successive
  alla 21 (ADR-0001).
- Maven Wrapper (`mvnw`) versionato nel repo.
- Le dipendenze entrano quando servono: all'inizio solo JUnit 5. Il driver
  PostgreSQL, jBCrypt, Docker Compose, `schema.sql` e `seed.sql` arrivano con
  la prima fetta verticale.
- **Comandi**: i comandi di installazione e configurazione (`pacman`,
  generazione del wrapper, `docker compose up`, …) li esegue l'utente.
  L'agente esegue solo la build e i test (`./mvnw test`).

## Package

Prima per strato, poi per area, come nella SRS. La radice è `jiva`.

```
jiva.domainmodel.{shared,valuetype,user,gym,coaching,exercise,trainingplan}
jiva.dao.{shared,user,gym,coaching,exercise,trainingplan}
jiva.businesslogic.{shared,user,gym,coaching,exercise,trainingplan}
jiva.controllers.{user,gym,coaching,trainingplan}
```

## Lingua

- Gli identificatori sono quelli del modello, in inglese.
- Javadoc, commenti e messaggi delle eccezioni sono in italiano, in Italiano
  Tecnico Semplificato.

## Regole del Domain Model

1. **Id implicito** (ADR-0010). Ogni entità ha `id: UUID`, anche se il
   modello non lo mostra. I tipi di valore non hanno l'id. La classe
   `jiva.domainmodel.shared.UuidV7` genera l'id (ADR-0009).
2. **Due modi di costruire un'entità** (ADR-0010).
   - Il costruttore del modello crea un'entità **nuova**: genera l'id,
     applica le regole di creazione e imposta lo stato iniziale.
   - Il metodo statico `reconstitute(id, …tutti i campi)` ricostruisce
     un'entità **già salvata**. Usa l'id e lo stato letti dal DB e non
     riapplica le regole di creazione. Solo i DAO lo chiamano.
3. **Accessor**. Ci sono i getter di tutti gli attributi. Gli accessor delle
   relazioni sono impliciti, come nel modello. Un attributo ha il setter
   solo se un caso d'uso lo cambia senza un metodo di dominio dedicato (per
   esempio `birthDate`, `height` e `weight` in A-04, `endDate` dei rapporti
   in PT-15 e PT-16). Non hanno il setter l'`id` e gli stati governati da
   regole (`Appointment.status`, `PlanAssignment.status`): questi cambiano
   solo con `confirm()`, `reject()`, `moveTo()` e simili.
4. **Uguaglianza**. Due entità sono uguali se hanno lo stesso `id`. I tipi di
   valore (`Address`, `Weight`) sono `record`: sono uguali se hanno gli
   stessi campi.
5. **Collezioni**. I getter delle collezioni restituiscono viste non
   modificabili.
6. **Attributi facoltativi**. Il getter di un attributo `[0..1]` restituisce
   `Optional<T>`, mai `null`.
7. **Data odierna**. Il Domain Model non chiama mai `LocalDate.now()`. Riceve
   la data odierna come parametro (`isCurrent(today)`, `isActive(today)`). Il
   `Clock` esiste solo nella Business Logic. Se un metodo del modello ha
   bisogno di `today` e non ha il parametro, l'agente lo annota in
   `divergenze.md`.
8. **Eccezioni** (ADR-0011). Una regola di dominio violata lancia
   `jiva.domainmodel.shared.DomainRuleException extends RuntimeException`,
   con il messaggio in italiano da mostrare all'utente. Le eccezioni del JDK
   servono solo per gli errori di programmazione, per esempio
   `Objects.requireNonNull` sui parametri.
9. **Tipi**. `string` → `String`, `int` → `int`, `bool` → `boolean`,
   `float` → `double`, `Duration`/`LocalDate`/`LocalDateTime` → `java.time`.
   Nel DB `double` diventa `NUMERIC` con scala fissa.

## Ciclo di lavoro: una classe alla volta

Il Domain Model si scrive **una classe alla volta**, con la revisione
dell'utente su ogni classe. Gli enum e le interfacce senza logica fanno
parte del passo della prima classe che li usa. Le classi senza logica (gli
enum, i `record` di `ValueType`) non hanno test.

Per ogni classe con comportamento:

1. **Fase 1: test.** L'agente scrive solo i test, li esegue e mostra che
   falliscono. L'utente li revisiona. L'agente li corregge finché l'utente non
   li approva.
2. **Test congelati.** Dopo l'approvazione i test non cambiano più. Se durante
   l'implementazione un test risulta sbagliato (per esempio perché il
   modello è ambiguo), l'agente si ferma e propone la modifica come passo
   separato, da approvare esplicitamente. La modifica non sta mai nello
   stesso passo del codice.
3. **Fase 2: codice.** L'agente scrive il codice ed esegue i test. Prima di
   chiedere la revisione controlla che il diff sui file di test sia vuoto
   (`git diff --stat -- 'app/src/test'`).
4. **Revisione del codice.** L'utente revisiona il codice. L'agente lo corregge
   finché l'utente non lo approva.
5. **Commit.** Dopo l'"ok" esplicito dell'utente, l'agente fa un commit per la
   classe (test e codice), poi spunta la classe nella checklist della
   issue.

**Classi con logica delicata**: `Week`, `PlanAssignment` e la gerarchia di
`WorkoutActivity` (`WorkoutActivity`, `Exercise`, `Superset`,
`WorkoutActivityDecorator`, `DropSetDecorator`, `RestPauseDecorator`,
`WorkoutActivityBuilder`). Per queste classi il codice della fase 2 lo
scrive un **subagente nuovo, non un fork**. Il subagente riceve solo i test
approvati, le firme del modello e le regole della SRS, e non può modificare i
test. Per le altre classi bastano le regole 1–5.

## Ordine

1. [`00-scaffolding`](issues/00-scaffolding.md): progetto Maven,
   `UuidV7`, `DomainRuleException`.
2. Domain Model, nell'ordine delle dipendenze:
   [`01`](issues/01-domain-valuetype.md) ValueType →
   [`02`](issues/02-domain-user.md) User →
   [`03`](issues/03-domain-gym.md) Gym →
   [`04`](issues/04-domain-coaching.md) Coaching →
   [`05`](issues/05-domain-exercise.md) Exercise →
   [`06`](issues/06-domain-trainingplan.md) TrainingPlan.
3. Fette verticali (schema SQL, DAO, service, controller), sempre nello
   stesso ordine: [`07`](issues/07-slice-user.md) User →
   [`08`](issues/08-slice-gym.md) Gym →
   [`09`](issues/09-slice-coaching.md) Coaching →
   [`10`](issues/10-slice-exercise.md) Exercise →
   [`11`](issues/11-slice-trainingplan.md) TrainingPlan.
   Ogni fetta comincia con un breve giro di domande sui suoi punti aperti.
4. [`12-main-demo`](issues/12-main-demo.md): `Main` dimostrativo sul
   `seed.sql`.

## Perimetro

Il piano copre tutti i 24 casi d'uso: U-01..02, PT-01..16 e A-01..06. Si
realizzano a passi, uno strato e un'area alla volta. Restano fuori le voci del
`TODO.md`: le notifiche, il massimale (1RM) e le progressioni. Non c'è UI
(ADR-0003).
