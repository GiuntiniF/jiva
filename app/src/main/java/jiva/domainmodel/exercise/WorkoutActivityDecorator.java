package jiva.domainmodel.exercise;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import jiva.domainmodel.shared.UuidV7;

/**
 * Variante di esecuzione di un'attività, per esempio un drop-set.
 *
 * <p>È la base del pattern Decorator. Restituisce i dati dell'attività
 * decorata, ma ha un id proprio. Ogni sottoclasse ridefinisce solo ciò che
 * cambia.
 */
public abstract class WorkoutActivityDecorator implements WorkoutActivity {

    private final UUID id;
    private final WorkoutActivity activity;

    /** Crea un decoratore nuovo, con un id nuovo. */
    WorkoutActivityDecorator(WorkoutActivity activity) {
        this(UuidV7.generate(), activity);
    }

    /** Ricostruisce un decoratore già salvato. Serve al reconstitute delle sottoclassi. */
    WorkoutActivityDecorator(UUID id, WorkoutActivity activity) {
        this.id = Objects.requireNonNull(id, "id");
        this.activity = Objects.requireNonNull(activity, "activity");
    }

    /** Restituisce l'id del decoratore, non quello dell'attività decorata. */
    @Override
    public UUID getId() {
        return id;
    }

    /** Restituisce l'attività decorata. */
    public WorkoutActivity getActivity() {
        return activity;
    }

    @Override
    public int getVolume() {
        return activity.getVolume();
    }

    @Override
    public String getVolumeText() {
        return activity.getVolumeText();
    }

    @Override
    public Duration getRestTime() {
        return activity.getRestTime();
    }

    @Override
    public List<ExerciseType> getExerciseType() {
        return activity.getExerciseType();
    }

    @Override
    public String getExecutionNotes() {
        return activity.getExecutionNotes();
    }

    @Override
    public List<Exercise> getExercises() {
        return activity.getExercises();
    }

    /** Due decoratori sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof WorkoutActivityDecorator decorator && id.equals(decorator.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
