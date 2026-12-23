package jiva.domainmodel.user;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;

/**
 * Rapporto tra un PT e un atleta che il PT segue.
 *
 * <p>Il rapporto nasce con la registrazione dell'atleta (PT-02) e finisce
 * quando il PT lo termina (PT-16).
 */
public class PTAssignment {

    private final UUID id;
    private final PT pt;
    private final Athlete athlete;
    private final LocalDate startDate;
    private LocalDate endDate;

    /**
     * Crea un rapporto nuovo, senza data di fine (PT-02).
     *
     * @param pt il PT che segue l'atleta
     * @param athlete l'atleta seguito
     * @param startDate la data di inizio
     */
    public PTAssignment(PT pt, Athlete athlete, LocalDate startDate) {
        this(UuidV7.generate(), pt, athlete, startDate, null);
    }

    private PTAssignment(UUID id, PT pt, Athlete athlete, LocalDate startDate, LocalDate endDate) {
        this.id = Objects.requireNonNull(id, "id");
        this.pt = Objects.requireNonNull(pt, "pt");
        this.athlete = Objects.requireNonNull(athlete, "athlete");
        this.startDate = Objects.requireNonNull(startDate, "startDate");
        this.endDate = endDate;
    }

    /**
     * Ricostruisce un rapporto già salvato, senza riapplicare le regole di
     * dominio (ADR-0010). Lo chiamano solo i DAO.
     *
     * @param endDate la data di fine, {@code null} se il rapporto non è terminato
     */
    public static PTAssignment reconstitute(UUID id, PT pt, Athlete athlete, LocalDate startDate,
            LocalDate endDate) {
        return new PTAssignment(id, pt, athlete, startDate, endDate);
    }

    public UUID getId() {
        return id;
    }

    public PT getPT() {
        return pt;
    }

    public Athlete getAthlete() {
        return athlete;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * @return la data di fine, se il rapporto è terminato
     */
    public Optional<LocalDate> getEndDate() {
        return Optional.ofNullable(endDate);
    }

    /**
     * Termina il rapporto (PT-16). Il rapporto non è più attivo dal giorno di
     * fine compreso.
     *
     * @param endDate la data di fine, non precedente alla data di inizio
     * @throws DomainRuleException se la data di fine precede la data di inizio
     */
    public void setEndDate(LocalDate endDate) {
        Objects.requireNonNull(endDate, "endDate");
        if (endDate.isBefore(startDate)) {
            throw new DomainRuleException("La data di fine del rapporto non può precedere la data di inizio.");
        }
        this.endDate = endDate;
    }

    /**
     * Dice se il PT segue l'atleta alla data odierna. Il giorno di inizio è
     * compreso, il giorno di fine è escluso.
     *
     * @param today la data odierna
     * @return {@code true} se il rapporto è attivo
     */
    public boolean isActive(LocalDate today) {
        Objects.requireNonNull(today, "today");
        return !today.isBefore(startDate) && (endDate == null || today.isBefore(endDate));
    }

    /** Due rapporti sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof PTAssignment assignment && id.equals(assignment.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
