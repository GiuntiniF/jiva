package jiva.domainmodel.exercise;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;

/**
 * Gruppo di esercizi che l'atleta esegue uno dopo l'altro.
 *
 * <p>Un passaggio su tutti gli esercizi del gruppo è un giro. È il nodo del
 * pattern Composite: può contenere anche altri superset. La classe è
 * immutabile.
 */
public class Superset implements WorkoutActivity {

    private final UUID id;
    private final List<WorkoutActivity> activities;

    /**
     * Crea un superset nuovo (PT-04, variazione 9a).
     *
     * @param activities le attività del superset, nell'ordine di esecuzione
     * @throws DomainRuleException se le attività sono meno di due, se gli
     *     esercizi non hanno lo stesso numero di serie (PT-09, Nota 5) o se
     *     un esercizio del catalogo compare più di una volta
     */
    Superset(List<WorkoutActivity> activities) {
        this(UuidV7.generate(), requireValid(activities));
    }

    private Superset(UUID id, List<WorkoutActivity> activities) {
        this.id = Objects.requireNonNull(id, "id");
        this.activities = List.copyOf(Objects.requireNonNull(activities, "activities"));
    }

    /**
     * Ricostruisce un superset già salvato, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     */
    public static Superset reconstitute(UUID id, List<WorkoutActivity> activities) {
        return new Superset(id, activities);
    }

    /** Controlla le regole di creazione su tutti gli esercizi foglia. */
    private static List<WorkoutActivity> requireValid(List<WorkoutActivity> activities) {
        List<WorkoutActivity> copy = List.copyOf(Objects.requireNonNull(activities, "activities"));
        if (copy.size() < 2) {
            throw new DomainRuleException("Il superset deve avere almeno due attività.");
        }
        List<Exercise> exercises = exercisesOf(copy);
        if (exercises.stream().map(Exercise::getSets).distinct().count() > 1) {
            throw new DomainRuleException("Gli esercizi del superset devono avere lo stesso numero di serie.");
        }
        List<ExerciseType> types = exerciseTypesOf(exercises);
        if (types.stream().distinct().count() < types.size()) {
            throw new DomainRuleException("Il superset non può contenere due volte lo stesso esercizio.");
        }
        return copy;
    }

    private static List<Exercise> exercisesOf(List<WorkoutActivity> activities) {
        return activities.stream().flatMap(activity -> activity.getExercises().stream()).toList();
    }

    private static List<ExerciseType> exerciseTypesOf(List<Exercise> exercises) {
        return exercises.stream().flatMap(exercise -> exercise.getExerciseType().stream()).toList();
    }

    @Override
    public UUID getId() {
        return id;
    }

    /**
     * @return le attività del superset, nell'ordine di esecuzione, in una
     *     lista non modificabile
     */
    public List<WorkoutActivity> getActivities() {
        return activities;
    }

    /** Restituisce la somma dei volumi delle attività. */
    @Override
    public int getVolume() {
        return activities.stream().mapToInt(WorkoutActivity::getVolume).sum();
    }

    /** Unisce i testi delle attività, per esempio {@code 3 × 10 + 3 × 8}. */
    @Override
    public String getVolumeText() {
        return activities.stream().map(WorkoutActivity::getVolumeText).collect(Collectors.joining(" + "));
    }

    /**
     * Restituisce il recupero dell'ultima attività. È il recupero tra un giro
     * e l'altro.
     */
    @Override
    public Duration getRestTime() {
        return activities.getLast().getRestTime();
    }

    /** Restituisce un tipo per ogni esercizio, nell'ordine di {@link #getExercises}. */
    @Override
    public List<ExerciseType> getExerciseType() {
        return exerciseTypesOf(getExercises());
    }

    /**
     * Restituisce una riga per ogni esercizio con una nota. La riga ha il nome
     * dell'esercizio e la nota, per esempio {@code Lento avanti: Gomiti stretti.}
     */
    @Override
    public String getExecutionNotes() {
        return getExercises().stream()
                .filter(exercise -> !exercise.getExecutionNotes().isBlank())
                .map(exercise -> exercise.getExerciseType().getFirst().getName() + ": "
                        + exercise.getExecutionNotes())
                .collect(Collectors.joining("\n"));
    }

    /** Restituisce gli esercizi foglia di tutte le attività, nell'ordine. */
    @Override
    public List<Exercise> getExercises() {
        return exercisesOf(activities);
    }

    /** Chiama solo {@code visitSuperset}. È il visitor che visita le attività contenute. */
    @Override
    public void accept(WorkoutActivityVisitor visitor) {
        visitor.visitSuperset(this);
    }

    /** Due superset sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof Superset superset && id.equals(superset.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
