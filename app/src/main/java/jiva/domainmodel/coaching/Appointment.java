package jiva.domainmodel.coaching;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.gym.Gym;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.user.Athlete;
import jiva.domainmodel.user.PT;

/**
 * Appuntamento tra un PT e un atleta.
 *
 * <p>L'appuntamento nasce come richiesta in attesa dell'atleta (A-02). Il PT
 * la conferma o la rifiuta una volta sola (PT-06).
 */
public class Appointment {

    private final UUID id;
    private final Athlete athlete;
    private final PT pt;
    private final Gym gym;
    private final LocalDateTime dateTime;
    private final String reason;
    private BookingStatus status;
    private String rejectionReason;

    /**
     * Crea una richiesta di appuntamento nuova, in attesa di risposta (A-02).
     * Il service controlla che l'atleta non abbia già una richiesta in attesa.
     *
     * @param athlete l'atleta che chiede l'appuntamento
     * @param pt il PT che segue l'atleta
     * @param gym la palestra, obbligatoria per una richiesta nuova
     * @param dateTime la data e l'ora dell'appuntamento, successive a {@code now}
     * @param reason la motivazione della richiesta
     * @param now la data e l'ora correnti
     * @throws DomainRuleException se la data non è nel futuro o la motivazione
     *     è vuota
     */
    public Appointment(Athlete athlete, PT pt, Gym gym, LocalDateTime dateTime, String reason,
            LocalDateTime now) {
        this(UuidV7.generate(), athlete, pt,
                Objects.requireNonNull(gym, "gym"),
                requireFuture(dateTime, now),
                requireNotBlank(reason, "reason", "La motivazione della richiesta è obbligatoria."),
                BookingStatus.PENDING, null);
    }

    private Appointment(UUID id, Athlete athlete, PT pt, Gym gym, LocalDateTime dateTime, String reason,
            BookingStatus status, String rejectionReason) {
        this.id = Objects.requireNonNull(id, "id");
        this.athlete = Objects.requireNonNull(athlete, "athlete");
        this.pt = Objects.requireNonNull(pt, "pt");
        this.gym = gym;
        this.dateTime = Objects.requireNonNull(dateTime, "dateTime");
        this.reason = Objects.requireNonNull(reason, "reason");
        this.status = Objects.requireNonNull(status, "status");
        this.rejectionReason = rejectionReason;
    }

    /**
     * Ricostruisce un appuntamento già salvato, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     *
     * @param gym la palestra, {@code null} se l'appuntamento non ne ha una
     * @param rejectionReason la motivazione del rifiuto, {@code null} se
     *     l'appuntamento non è rifiutato
     */
    public static Appointment reconstitute(UUID id, Athlete athlete, PT pt, Gym gym, LocalDateTime dateTime,
            String reason, BookingStatus status, String rejectionReason) {
        return new Appointment(id, athlete, pt, gym, dateTime, reason, status, rejectionReason);
    }

    private static LocalDateTime requireFuture(LocalDateTime dateTime, LocalDateTime now) {
        Objects.requireNonNull(dateTime, "dateTime");
        Objects.requireNonNull(now, "now");
        if (!dateTime.isAfter(now)) {
            throw new DomainRuleException("La data e l'ora dell'appuntamento devono essere nel futuro.");
        }
        return dateTime;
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

    public Athlete getAthlete() {
        return athlete;
    }

    public PT getPT() {
        return pt;
    }

    /**
     * @return la palestra dell'appuntamento, se presente
     */
    public Optional<Gym> getGym() {
        return Optional.ofNullable(gym);
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getReason() {
        return reason;
    }

    public BookingStatus getStatus() {
        return status;
    }

    /**
     * @return la motivazione del rifiuto, se il PT ha rifiutato la richiesta
     */
    public Optional<String> getRejectionReason() {
        return Optional.ofNullable(rejectionReason);
    }

    /**
     * Conferma la richiesta (PT-06, passo 5).
     *
     * @throws DomainRuleException se la richiesta non è in attesa
     */
    public void confirm() {
        requirePending();
        this.status = BookingStatus.CONFIRMED;
    }

    /**
     * Rifiuta la richiesta (PT-06, flusso 4a).
     *
     * @param rejectionReason la motivazione del rifiuto
     * @throws DomainRuleException se la richiesta non è in attesa o la
     *     motivazione è vuota
     */
    public void reject(String rejectionReason) {
        requirePending();
        this.rejectionReason = requireNotBlank(rejectionReason, "rejectionReason",
                "La motivazione del rifiuto è obbligatoria.");
        this.status = BookingStatus.REJECTED;
    }

    private void requirePending() {
        if (status != BookingStatus.PENDING) {
            throw new DomainRuleException("La richiesta di appuntamento non è più in attesa di risposta.");
        }
    }

    /** Due appuntamenti sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof Appointment appointment && id.equals(appointment.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
