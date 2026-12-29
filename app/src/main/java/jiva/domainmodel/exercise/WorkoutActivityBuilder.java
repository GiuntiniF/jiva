package jiva.domainmodel.exercise;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import jiva.domainmodel.shared.DomainRuleException;

/**
 * Costruisce un {@link WorkoutActivity} un passo alla volta (pattern Builder).
 *
 * <p>Gli altri package creano le attività nuove con questa classe. Prima si
 * chiamano i metodi delle attività interne, poi quello del decoratore. Per un
 * superset si chiama {@link #beginSuperset}, poi si aggiungono le attività,
 * poi si chiama {@link #endSuperset}.
 *
 * <p>Le regole di dominio sono nei costruttori delle attività. Un ordine
 * sbagliato delle chiamate è un errore di programmazione (ADR-0011). Se una
 * chiamata lancia un'eccezione, il builder non cambia.
 */
public class WorkoutActivityBuilder {

    /**
     * Una lista di attività per ogni livello. La prima lista è il livello
     * fuori dai superset e ha al massimo un'attività. Ogni altra lista è un
     * superset aperto. L'ultima lista è il livello corrente.
     */
    private final List<List<WorkoutActivity>> levels = new ArrayList<>();

    /** Crea un builder vuoto. */
    public WorkoutActivityBuilder() {
        levels.add(new ArrayList<>());
    }

    /**
     * Aggiunge un esercizio (PT-04, passo 9).
     *
     * @param exerciseType l'esercizio del catalogo
     * @param reps le ripetizioni di ogni serie, nell'ordine delle serie
     * @param restTime il recupero dopo l'esercizio, anche zero
     * @param exerciseNotes le note di esecuzione, anche vuote
     * @throws DomainRuleException se i dati non rispettano le regole di
     *     {@link Exercise}
     * @throws IllegalStateException se fuori da un superset c'è già un'attività
     */
    public void exercise(ExerciseType exerciseType, List<Reps> reps, Duration restTime, String exerciseNotes) {
        requireRoomForActivity();
        levels.getLast().add(new Exercise(exerciseType, reps, restTime, exerciseNotes));
    }

    /**
     * Applica un drop-set all'ultima attività aggiunta.
     *
     * @param weightMultiplier il moltiplicatore del carico
     * @throws DomainRuleException se il moltiplicatore non rispetta le regole
     *     di {@link DropSetDecorator}
     * @throws IllegalStateException se non c'è un'attività da decorare
     */
    public void dropSet(double weightMultiplier) {
        replaceLastActivity(new DropSetDecorator(lastActivity(), weightMultiplier));
    }

    /**
     * Applica un rest-pause all'ultima attività aggiunta.
     *
     * @param restTimeBetweenReps la pausa tra una miniserie e l'altra
     * @throws DomainRuleException se la pausa non rispetta le regole di
     *     {@link RestPauseDecorator}
     * @throws IllegalStateException se non c'è un'attività da decorare
     */
    public void restPause(Duration restTimeBetweenReps) {
        replaceLastActivity(new RestPauseDecorator(lastActivity(), restTimeBetweenReps));
    }

    /**
     * Apre un superset. Le attività successive vanno in questo superset, fino
     * a {@link #endSuperset}.
     *
     * @throws IllegalStateException se fuori da un superset c'è già un'attività
     */
    public void beginSuperset() {
        requireRoomForActivity();
        levels.add(new ArrayList<>());
    }

    /**
     * Chiude il superset aperto per ultimo. Il superset diventa l'ultima
     * attività aggiunta.
     *
     * @throws DomainRuleException se le attività non rispettano le regole di
     *     {@link Superset}
     * @throws IllegalStateException se non c'è un superset aperto
     */
    public void endSuperset() {
        if (!isSupersetOpen()) {
            throw new IllegalStateException("Non c'è un superset aperto da chiudere.");
        }
        // Il superset si crea prima di togliere il livello: se una regola non è rispettata, il builder non cambia.
        Superset superset = new Superset(levels.getLast());
        levels.removeLast();
        levels.getLast().add(superset);
    }

    /**
     * Restituisce l'attività costruita e svuota il builder. Così la stessa
     * attività non può finire in due sessioni.
     *
     * @throws IllegalStateException se un superset è aperto o se non c'è
     *     nessuna attività
     */
    public WorkoutActivity build() {
        if (isSupersetOpen()) {
            throw new IllegalStateException("Un superset è ancora aperto. Chiama endSuperset prima di build.");
        }
        if (levels.getLast().isEmpty()) {
            throw new IllegalStateException("Non c'è nessuna attività da costruire.");
        }
        return levels.getLast().removeLast();
    }

    private boolean isSupersetOpen() {
        return levels.size() > 1;
    }

    /** Fuori da un superset c'è posto per una sola attività. */
    private void requireRoomForActivity() {
        if (!isSupersetOpen() && !levels.getLast().isEmpty()) {
            throw new IllegalStateException("Fuori da un superset si può costruire una sola attività.");
        }
    }

    private WorkoutActivity lastActivity() {
        if (levels.getLast().isEmpty()) {
            throw new IllegalStateException("Non c'è un'attività da decorare.");
        }
        return levels.getLast().getLast();
    }

    private void replaceLastActivity(WorkoutActivity activity) {
        levels.getLast().removeLast();
        levels.getLast().add(activity);
    }
}
