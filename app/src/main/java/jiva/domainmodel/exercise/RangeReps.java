package jiva.domainmodel.exercise;

import java.util.Objects;
import jiva.domainmodel.shared.DomainRuleException;

/** Intervallo di ripetizioni, per esempio 8–12. Si crea con {@link Reps#range}. */
public final class RangeReps implements Reps {

    private final int minReps;
    private final int maxReps;

    /**
     * @throws DomainRuleException se il minimo non è positivo (PT-09, flusso
     *     9a) o il massimo non supera il minimo
     */
    RangeReps(int minReps, int maxReps) {
        if (minReps < 1) {
            throw new DomainRuleException("Il numero minimo di ripetizioni deve essere maggiore di zero.");
        }
        if (maxReps <= minReps) {
            throw new DomainRuleException("Il numero massimo di ripetizioni deve essere maggiore del minimo.");
        }
        this.minReps = minReps;
        this.maxReps = maxReps;
    }

    public int getMinReps() {
        return minReps;
    }

    public int getMaxReps() {
        return maxReps;
    }

    /** Restituisce il minimo: sono le ripetizioni che la scheda prescrive di sicuro. */
    @Override
    public int getVolume() {
        return minReps;
    }

    @Override
    public String getVolumeText() {
        return minReps + "–" + maxReps;
    }

    @Override
    public boolean isToFailure() {
        return false;
    }

    /** Due intervalli sono uguali se hanno lo stesso minimo e lo stesso massimo. */
    @Override
    public boolean equals(Object other) {
        return other instanceof RangeReps reps && minReps == reps.minReps && maxReps == reps.maxReps;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minReps, maxReps);
    }
}
