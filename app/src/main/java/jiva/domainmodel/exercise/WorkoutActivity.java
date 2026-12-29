package jiva.domainmodel.exercise;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * Attività di una sessione di allenamento, per esempio un esercizio o un
 * superset.
 */
public interface WorkoutActivity {

    UUID getId();

    /** Restituisce il volume totale dell'attività, in ripetizioni. */
    int getVolume();

    /** Restituisce il testo del volume da mostrare all'utente, per esempio {@code 3 × 5}. */
    String getVolumeText();

    /** Restituisce il tempo di recupero dopo l'attività. */
    Duration getRestTime();

    /**
     * @return i tipi degli esercizi dell'attività, almeno uno, in una lista
     *     non modificabile
     */
    List<ExerciseType> getExerciseType();

    /** Restituisce le note di esecuzione. Il testo è vuoto se non ci sono note. */
    String getExecutionNotes();

    /**
     * @return gli esercizi foglia dell'attività, almeno uno, in una lista non
     *     modificabile
     */
    List<Exercise> getExercises();

    /** Chiama il metodo del visitor che corrisponde al tipo di attività. */
    void accept(WorkoutActivityVisitor visitor);
}
