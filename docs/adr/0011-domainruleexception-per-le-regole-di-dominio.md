# `DomainRuleException` per le regole di dominio violate

Quando una regola di dominio viene violata (appuntamento non `pending`,
assegnazioni sovrapposte, …), il Domain Model lancia
`jiva.domainmodel.shared.DomainRuleException`, un'eccezione unchecked scritta
a mano. Il messaggio è in italiano ed è quello che il controller mostra
all'utente come esito. Le eccezioni del JDK (`NullPointerException` da
`Objects.requireNonNull`, `IllegalArgumentException`) indicano solo errori di
programmazione e non arrivano all'utente. Così il controller distingue un
errore dell'utente da un bug con un solo `catch`.

## Considered Options

- **`IllegalArgumentException`/`IllegalStateException` del JDK**: non servono
  tipi nuovi, ma una regola violata e un bug diventano indistinguibili.
- **Un'eccezione per ogni regola**: le eccezioni diventano decine, mentre il
  controller deve solo mostrare il messaggio.
