package jiva.domainmodel.exercise;

import java.util.ArrayList;
import java.util.List;

/** Visitor di prova: registra il metodo chiamato e l'attività ricevuta, senza visitare i figli. */
class RecordingVisitor implements WorkoutActivityVisitor {

    final List<String> calls = new ArrayList<>();
    final List<Object> visited = new ArrayList<>();

    @Override
    public void visitExercise(Exercise exercise) {
        record("visitExercise", exercise);
    }

    @Override
    public void visitSuperset(Superset superset) {
        record("visitSuperset", superset);
    }

    @Override
    public void visitDropSet(DropSetDecorator dropSet) {
        record("visitDropSet", dropSet);
    }

    @Override
    public void visitRestPause(RestPauseDecorator restPause) {
        record("visitRestPause", restPause);
    }

    private void record(String method, Object activity) {
        calls.add(method);
        visited.add(activity);
    }
}
