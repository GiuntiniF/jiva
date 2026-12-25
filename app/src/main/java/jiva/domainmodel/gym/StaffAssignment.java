package jiva.domainmodel.gym;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.user.PT;

/**
 * Associazione tra un PT e una palestra in cui il PT lavora.
 *
 * <p>L'associazione nasce quando il PT si associa alla palestra (PT-13) e
 * finisce quando il PT la termina (PT-15).
 */
public class StaffAssignment {

    private final UUID id;
    private final PT pt;
    private final Gym gym;
    private final LocalDate startDate;
    private LocalDate endDate;

    /**
     * Crea un'associazione nuova, senza data di fine (PT-13). Il service
     * controlla che la data di inizio non sia nel passato.
     *
     * @param pt il PT che lavora nella palestra
     * @param gym la palestra
     * @param startDate la data di inizio, anche futura
     */
    public StaffAssignment(PT pt, Gym gym, LocalDate startDate) {
        this(UuidV7.generate(), pt, gym, startDate, null);
    }

    private StaffAssignment(UUID id, PT pt, Gym gym, LocalDate startDate, LocalDate endDate) {
        this.id = Objects.requireNonNull(id, "id");
        this.pt = Objects.requireNonNull(pt, "pt");
        this.gym = Objects.requireNonNull(gym, "gym");
        this.startDate = Objects.requireNonNull(startDate, "startDate");
        this.endDate = endDate;
    }

    /**
     * Ricostruisce un'associazione già salvata, senza riapplicare le regole di
     * dominio (ADR-0010). Lo chiamano solo i DAO.
     *
     * @param endDate la data di fine, {@code null} se l'associazione non è terminata
     */
    public static StaffAssignment reconstitute(UUID id, PT pt, Gym gym, LocalDate startDate,
            LocalDate endDate) {
        return new StaffAssignment(id, pt, gym, startDate, endDate);
    }

    public UUID getId() {
        return id;
    }

    public PT getPT() {
        return pt;
    }

    public Gym getGym() {
        return gym;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * @return la data di fine, se l'associazione è terminata
     */
    public Optional<LocalDate> getEndDate() {
        return Optional.ofNullable(endDate);
    }

    /**
     * Termina l'associazione (PT-15). L'associazione non è più attiva dal
     * giorno di fine compreso.
     *
     * @param endDate la data di fine, non precedente alla data di inizio
     * @throws DomainRuleException se la data di fine precede la data di inizio
     */
    public void setEndDate(LocalDate endDate) {
        Objects.requireNonNull(endDate, "endDate");
        if (endDate.isBefore(startDate)) {
            throw new DomainRuleException("La data di fine dell'associazione non può precedere la data di inizio.");
        }
        this.endDate = endDate;
    }

    /**
     * Dice se il PT lavora nella palestra alla data odierna. Il giorno di
     * inizio è compreso, il giorno di fine è escluso.
     *
     * @param today la data odierna
     * @return {@code true} se l'associazione è attiva
     */
    public boolean isActive(LocalDate today) {
        Objects.requireNonNull(today, "today");
        return !today.isBefore(startDate) && (endDate == null || today.isBefore(endDate));
    }

    /** Due associazioni sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof StaffAssignment assignment && id.equals(assignment.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
