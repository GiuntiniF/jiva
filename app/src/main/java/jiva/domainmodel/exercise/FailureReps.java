package jiva.domainmodel.exercise;

/**
 * Esecuzione al cedimento: l'atleta continua finché non riesce a eseguire
 * un'altra ripetizione. Si crea con {@link Reps#toFailure}.
 */
public final class FailureReps implements Reps {

    FailureReps() {
    }

    /** Restituisce zero: la scheda non prescrive un numero di ripetizioni. */
    @Override
    public int getVolume() {
        return 0;
    }

    @Override
    public String getVolumeText() {
        return "cedimento";
    }

    @Override
    public boolean isToFailure() {
        return true;
    }

    /** Il cedimento non ha valori: due {@code FailureReps} sono sempre uguali. */
    @Override
    public boolean equals(Object other) {
        return other instanceof FailureReps;
    }

    @Override
    public int hashCode() {
        return FailureReps.class.hashCode();
    }
}
