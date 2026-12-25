package jiva.domainmodel.exercise;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Esercizio del catalogo, per esempio la panca piana.
 *
 * <p>Il catalogo è predefinito e in sola lettura (PT-04, Nota 4). Per questo
 * la classe non ha un costruttore pubblico e non ha setter: un esercizio del
 * catalogo si ottiene solo con {@link #reconstitute}.
 */
public class ExerciseType {

    private final UUID id;
    private final String name;
    private final String description;
    private final String targetMuscleGroup;
    private final List<String> musclesInvolved;

    private ExerciseType(UUID id, String name, String description, String targetMuscleGroup,
            List<String> musclesInvolved) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.targetMuscleGroup = Objects.requireNonNull(targetMuscleGroup, "targetMuscleGroup");
        this.musclesInvolved = List.copyOf(Objects.requireNonNull(musclesInvolved, "musclesInvolved"));
    }

    /**
     * Ricostruisce un esercizio del catalogo già salvato (ADR-0010). Lo
     * chiamano solo i DAO.
     *
     * @param musclesInvolved i muscoli coinvolti, anche nessuno
     */
    public static ExerciseType reconstitute(UUID id, String name, String description, String targetMuscleGroup,
            List<String> musclesInvolved) {
        return new ExerciseType(id, name, description, targetMuscleGroup, musclesInvolved);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getTargetMuscleGroup() {
        return targetMuscleGroup;
    }

    /**
     * @return i muscoli coinvolti, in una lista non modificabile
     */
    public List<String> getMusclesInvolved() {
        return musclesInvolved;
    }

    /** Due esercizi del catalogo sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof ExerciseType exerciseType && id.equals(exerciseType.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
