package jiva.domainmodel.exercise;

/**
 * Operazione sulle attività di una sessione di allenamento. Ha un metodo per
 * ogni tipo di {@link WorkoutActivity}.
 */
public interface WorkoutActivityVisitor {

    void visitExercise(Exercise exercise);

    void visitSuperset(Superset superset);

    void visitDropSet(DropSetDecorator dropSet);

    void visitRestPause(RestPauseDecorator restPause);
}
