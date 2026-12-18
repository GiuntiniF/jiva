package jiva.domainmodel.shared;

/**
 * Indica che una regola di dominio è stata violata (ADR-0011).
 *
 * <p>Il messaggio è in italiano e il controller lo mostra all'utente come
 * esito dell'operazione. Gli errori di programmazione usano invece le
 * eccezioni del JDK, per esempio {@code Objects.requireNonNull}.
 */
public class DomainRuleException extends RuntimeException {

    /**
     * Crea l'eccezione con il messaggio da mostrare all'utente.
     *
     * @param message il messaggio in italiano
     */
    public DomainRuleException(String message) {
        super(message);
    }
}
