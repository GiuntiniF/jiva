package jiva.domainmodel.exercise;

import jiva.domainmodel.shared.DomainRuleException;

/**
 * Ripetizioni di una serie: un numero fisso, un intervallo o l'esecuzione al
 * cedimento (PT-04, passo 9).
 *
 * <p>Un {@code Reps} è un tipo di valore: non ha un id, non cambia dopo la
 * creazione ed è uguale a un altro {@code Reps} se ha gli stessi valori. I
 * metodi statici sono l'unico modo di crearlo da un altro package.
 */
public interface Reps {

    /**
     * Restituisce le ripetizioni che la scheda prescrive di sicuro: il numero
     * fisso, il minimo dell'intervallo o zero per il cedimento.
     */
    int getVolume();

    /**
     * Restituisce il testo da mostrare all'utente, per esempio {@code 10},
     * {@code 8–12} o {@code cedimento}.
     */
    String getVolumeText();

    /**
     * Indica se l'atleta esegue la serie fino al cedimento.
     */
    boolean isToFailure();

    /**
     * Crea un numero fisso di ripetizioni.
     *
     * @throws DomainRuleException se il numero non è positivo
     */
    static Reps fixed(int repsNumber) {
        return new FixedReps(repsNumber);
    }

    /**
     * Crea un intervallo di ripetizioni.
     *
     * @throws DomainRuleException se il minimo non è positivo o il massimo non
     *     supera il minimo
     */
    static Reps range(int minReps, int maxReps) {
        return new RangeReps(minReps, maxReps);
    }

    /** Crea l'esecuzione al cedimento. */
    static Reps toFailure() {
        return new FailureReps();
    }
}
