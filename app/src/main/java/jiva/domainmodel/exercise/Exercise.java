package jiva.domainmodel.exercise;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;

/**
 * Esercizio prescritto in una sessione di allenamento.
 *
 * <p>Fa riferimento a un {@link ExerciseType} del catalogo e ha un
 * {@link Reps} per ciascuna serie. La classe è immutabile.
 */
public class Exercise implements WorkoutActivity {

    private final UUID id;
    private final ExerciseType exerciseType;
    private final List<Reps> reps;
    private final Duration restTime;
    private final String exerciseNotes;

    /**
     * Crea un esercizio nuovo (PT-04, passi 7 e 9).
     *
     * @param exerciseType l'esercizio del catalogo
     * @param reps le ripetizioni di ogni serie, nell'ordine delle serie
     * @param restTime il recupero dopo l'esercizio, anche zero
     * @param exerciseNotes le note di esecuzione, anche vuote
     * @throws DomainRuleException se non c'è nessuna serie o il recupero è
     *     negativo (PT-09, flusso 9a)
     */
    Exercise(ExerciseType exerciseType, List<Reps> reps, Duration restTime, String exerciseNotes) {
        this(UuidV7.generate(), exerciseType, requireNotEmpty(reps), requireNotNegative(restTime), exerciseNotes);
    }

    private Exercise(UUID id, ExerciseType exerciseType, List<Reps> reps, Duration restTime,
            String exerciseNotes) {
        this.id = Objects.requireNonNull(id, "id");
        this.exerciseType = Objects.requireNonNull(exerciseType, "exerciseType");
        this.reps = List.copyOf(Objects.requireNonNull(reps, "reps"));
        this.restTime = Objects.requireNonNull(restTime, "restTime");
        this.exerciseNotes = Objects.requireNonNull(exerciseNotes, "exerciseNotes");
    }

    /**
     * Ricostruisce un esercizio già salvato, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     */
    public static Exercise reconstitute(UUID id, ExerciseType exerciseType, List<Reps> reps, Duration restTime,
            String exerciseNotes) {
        return new Exercise(id, exerciseType, reps, restTime, exerciseNotes);
    }

    private static List<Reps> requireNotEmpty(List<Reps> reps) {
        Objects.requireNonNull(reps, "reps");
        if (reps.isEmpty()) {
            throw new DomainRuleException("L'esercizio deve avere almeno una serie.");
        }
        return reps;
    }

    private static Duration requireNotNegative(Duration restTime) {
        Objects.requireNonNull(restTime, "restTime");
        if (restTime.isNegative()) {
            throw new DomainRuleException("Il tempo di recupero non può essere negativo.");
        }
        return restTime;
    }

    @Override
    public UUID getId() {
        return id;
    }

    /** Restituisce il numero di serie. */
    public int getSets() {
        return reps.size();
    }

    /**
     * @return le ripetizioni di ogni serie, nell'ordine delle serie, in una
     *     lista non modificabile
     */
    public List<Reps> getReps() {
        return reps;
    }

    /** Restituisce la somma dei volumi delle serie. */
    @Override
    public int getVolume() {
        return reps.stream().mapToInt(Reps::getVolume).sum();
    }

    /**
     * Restituisce {@code 3 × 5} se le serie sono tutte uguali. Altrimenti
     * elenca le serie, per esempio {@code 3 serie: 10 · 6–8 · cedimento}.
     */
    @Override
    public String getVolumeText() {
        if (reps.stream().distinct().count() == 1) {
            return getSets() + " × " + reps.get(0).getVolumeText();
        }
        return getSets() + " serie: "
                + reps.stream().map(Reps::getVolumeText).collect(Collectors.joining(" · "));
    }

    /** Restituisce il recupero dopo l'esercizio. */
    @Override
    public Duration getRestTime() {
        return restTime;
    }

    /** Restituisce solo il tipo di questo esercizio. */
    @Override
    public List<ExerciseType> getExerciseType() {
        return List.of(exerciseType);
    }

    @Override
    public String getExecutionNotes() {
        return exerciseNotes;
    }

    /** Restituisce solo questo esercizio: è una foglia. */
    @Override
    public List<Exercise> getExercises() {
        return List.of(this);
    }

    @Override
    public void accept(WorkoutActivityVisitor visitor) {
        visitor.visitExercise(this);
    }

    /** Due esercizi sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof Exercise exercise && id.equals(exercise.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
