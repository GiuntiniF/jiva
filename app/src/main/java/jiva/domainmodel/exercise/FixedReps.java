package jiva.domainmodel.exercise;

import jiva.domainmodel.shared.DomainRuleException;

/** Numero fisso di ripetizioni. Si crea con {@link Reps#fixed}. */
public final class FixedReps implements Reps {

    private final int repsNumber;

    /**
     * @throws DomainRuleException se il numero non è positivo (PT-09, flusso 9a)
     */
    FixedReps(int repsNumber) {
        if (repsNumber < 1) {
            throw new DomainRuleException("Il numero di ripetizioni deve essere maggiore di zero.");
        }
        this.repsNumber = repsNumber;
    }

    public int getRepsNumber() {
        return repsNumber;
    }

    @Override
    public int getVolume() {
        return repsNumber;
    }

    @Override
    public String getVolumeText() {
        return String.valueOf(repsNumber);
    }

    @Override
    public boolean isToFailure() {
        return false;
    }

    /** Due numeri fissi sono uguali se hanno lo stesso numero di ripetizioni. */
    @Override
    public boolean equals(Object other) {
        return other instanceof FixedReps reps && repsNumber == reps.repsNumber;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(repsNumber);
    }
}
