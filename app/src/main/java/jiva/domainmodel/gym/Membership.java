package jiva.domainmodel.gym;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.user.Athlete;

/**
 * Iscrizione di un atleta a una palestra.
 *
 * <p>L'iscrizione nasce con la registrazione dell'atleta (PT-02). Nessun caso
 * d'uso la termina: la fine dell'associazione PT-Palestra (PT-15) e la fine
 * del rapporto PT-Atleta (PT-16) non la modificano.
 */
public class Membership {

    private final UUID id;
    private final Athlete athlete;
    private final Gym gym;
    private final LocalDate startDate;
    private final LocalDate endDate;

    /**
     * Crea un'iscrizione nuova, senza data di fine (PT-02).
     *
     * @param athlete l'atleta iscritto
     * @param gym la palestra
     * @param startDate la data di inizio
     */
    public Membership(Athlete athlete, Gym gym, LocalDate startDate) {
        this(UuidV7.generate(), athlete, gym, startDate, null);
    }

    private Membership(UUID id, Athlete athlete, Gym gym, LocalDate startDate, LocalDate endDate) {
        this.id = Objects.requireNonNull(id, "id");
        this.athlete = Objects.requireNonNull(athlete, "athlete");
        this.gym = Objects.requireNonNull(gym, "gym");
        this.startDate = Objects.requireNonNull(startDate, "startDate");
        this.endDate = endDate;
    }

    /**
     * Ricostruisce un'iscrizione già salvata, senza riapplicare le regole di
     * dominio (ADR-0010). Lo chiamano solo i DAO.
     *
     * @param endDate la data di fine, {@code null} se l'iscrizione non è terminata
     */
    public static Membership reconstitute(UUID id, Athlete athlete, Gym gym, LocalDate startDate,
            LocalDate endDate) {
        return new Membership(id, athlete, gym, startDate, endDate);
    }

    public UUID getId() {
        return id;
    }

    public Athlete getAthlete() {
        return athlete;
    }

    public Gym getGym() {
        return gym;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * @return la data di fine, se l'iscrizione è terminata
     */
    public Optional<LocalDate> getEndDate() {
        return Optional.ofNullable(endDate);
    }

    /**
     * Dice se l'atleta è iscritto alla palestra alla data odierna. Il giorno
     * di inizio è compreso, il giorno di fine è escluso.
     *
     * @param today la data odierna
     * @return {@code true} se l'iscrizione è attiva
     */
    public boolean isActive(LocalDate today) {
        Objects.requireNonNull(today, "today");
        return !today.isBefore(startDate) && (endDate == null || today.isBefore(endDate));
    }

    /** Due iscrizioni sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof Membership membership && id.equals(membership.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
