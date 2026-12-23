package jiva.domainmodel.user;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.valuetype.WeightMeasureUnit;

/**
 * Utente del sistema: contiene i dati anagrafici e le credenziali comuni a
 * {@link PT} e all'atleta.
 *
 * <p>L'email è univoca tra tutti gli utenti, PT e atleti. Un utente non
 * conosce gli altri utenti: l'unicità la controllano il service e il database
 * (ADR-0008).
 */
public abstract class User {

    /** Un solo carattere @, con del testo prima e dopo, senza spazi. */
    private static final Pattern EMAIL_FORMAT = Pattern.compile("[^\\s@]+@[^\\s@]+");

    private final UUID id;
    private final String firstName;
    private final String lastName;
    private final String email;
    private String hashedPassword;
    private WeightMeasureUnit preferredWeightUnit;

    /**
     * Crea un utente nuovo. L'email è salvata in minuscolo. L'unità di misura
     * dei pesi è il chilogrammo.
     *
     * @throws DomainRuleException se il nome o il cognome è vuoto, o se
     *     l'email non è in un formato valido
     */
    protected User(String firstName, String lastName, String email, String hashedPassword) {
        this(UuidV7.generate(),
                requireNotBlank(firstName, "firstName", "Il nome è obbligatorio."),
                requireNotBlank(lastName, "lastName", "Il cognome è obbligatorio."),
                requireValidEmail(email).toLowerCase(Locale.ROOT),
                hashedPassword,
                WeightMeasureUnit.KG);
    }

    /**
     * Ricostruisce un utente già salvato, senza riapplicare le regole di
     * creazione (ADR-0010).
     */
    protected User(UUID id, String firstName, String lastName, String email, String hashedPassword,
            WeightMeasureUnit preferredWeightUnit) {
        this.id = Objects.requireNonNull(id, "id");
        this.firstName = Objects.requireNonNull(firstName, "firstName");
        this.lastName = Objects.requireNonNull(lastName, "lastName");
        this.email = Objects.requireNonNull(email, "email");
        this.hashedPassword = Objects.requireNonNull(hashedPassword, "hashedPassword");
        this.preferredWeightUnit = Objects.requireNonNull(preferredWeightUnit, "preferredWeightUnit");
    }

    private static String requireNotBlank(String value, String parameter, String message) {
        Objects.requireNonNull(value, parameter);
        if (value.isBlank()) {
            throw new DomainRuleException(message);
        }
        return value;
    }

    private static String requireValidEmail(String email) {
        Objects.requireNonNull(email, "email");
        if (!EMAIL_FORMAT.matcher(email).matches()) {
            throw new DomainRuleException("Email non valida.");
        }
        return email;
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    /**
     * @return l'impronta della password, mai la password in chiaro
     */
    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * Sostituisce l'impronta della password (U-02, A-01).
     *
     * @param hashedPassword l'impronta della nuova password
     */
    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = Objects.requireNonNull(hashedPassword, "hashedPassword");
    }

    /**
     * @return l'unità di misura in cui l'utente legge e inserisce i pesi
     */
    public WeightMeasureUnit getPreferredWeightUnit() {
        return preferredWeightUnit;
    }

    /**
     * Cambia l'unità di misura dei pesi (U-03). I pesi salvati non cambiano.
     *
     * @param preferredWeightUnit la nuova unità di misura
     */
    public void setPreferredWeightUnit(WeightMeasureUnit preferredWeightUnit) {
        this.preferredWeightUnit = Objects.requireNonNull(preferredWeightUnit, "preferredWeightUnit");
    }

    /** Due utenti sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof User user && id.equals(user.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
