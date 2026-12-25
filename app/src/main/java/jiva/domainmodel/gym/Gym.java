package jiva.domainmodel.gym;

import java.util.Objects;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.valuetype.Address;

/**
 * Palestra in cui i PT lavorano e gli atleti si allenano.
 *
 * <p>Un PT registra la palestra (PT-12). Il sistema non verifica che la
 * palestra esista davvero.
 */
public class Gym {

    private final UUID id;
    private final String name;
    private final Address address;
    private final String phone;

    /**
     * Crea una palestra nuova (PT-12).
     *
     * @param name il nome
     * @param address l'indirizzo, con tutti i campi compilati
     * @param phone il numero di telefono, in formato libero
     * @throws DomainRuleException se il nome, il telefono o un campo
     *     dell'indirizzo è vuoto
     */
    public Gym(String name, Address address, String phone) {
        this(UuidV7.generate(),
                requireNotBlank(name, "name", "Il nome della palestra è obbligatorio."),
                requireComplete(address),
                requireNotBlank(phone, "phone", "Il telefono della palestra è obbligatorio."));
    }

    private Gym(UUID id, String name, Address address, String phone) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.address = Objects.requireNonNull(address, "address");
        this.phone = Objects.requireNonNull(phone, "phone");
    }

    /**
     * Ricostruisce una palestra già salvata, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     */
    public static Gym reconstitute(UUID id, String name, Address address, String phone) {
        return new Gym(id, name, address, phone);
    }

    private static Address requireComplete(Address address) {
        Objects.requireNonNull(address, "address");
        requireNotBlank(address.street(), "address.street", "La via della palestra è obbligatoria.");
        requireNotBlank(address.city(), "address.city", "La città della palestra è obbligatoria.");
        requireNotBlank(address.postalCode(), "address.postalCode", "Il CAP della palestra è obbligatorio.");
        return address;
    }

    private static String requireNotBlank(String value, String parameter, String message) {
        Objects.requireNonNull(value, parameter);
        if (value.isBlank()) {
            throw new DomainRuleException(message);
        }
        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    /** Due palestre sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof Gym gym && id.equals(gym.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
