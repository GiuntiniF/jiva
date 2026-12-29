package jiva.domainmodel.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.List;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import org.junit.jupiter.api.Test;

/**
 * Costruzione di un'attività (PT-04, passo 9 e variazione 9a).
 *
 * <p>SRS, Business Logic, Exercise: il service costruisce il WorkoutActivity
 * dall'albero di ActivitySpec con il pattern Builder. Il service chiama prima i
 * metodi dei figli e poi quello del decoratore. Le regole di ogni attività sono
 * nei test della sua classe.
 */
class WorkoutActivityBuilderTest {

    private static final List<Reps> THREE_SETS = List.of(Reps.fixed(10), Reps.fixed(10), Reps.fixed(10));
    private static final List<Reps> FOUR_SETS =
            List.of(Reps.fixed(6), Reps.fixed(6), Reps.fixed(6), Reps.fixed(6));
    private static final Duration REST_TIME = Duration.ofSeconds(90);
    private static final Duration PAUSE = Duration.ofSeconds(15);
    private static final String NOTES = "Schiena neutra.";

    private final ExerciseType row = type("Rematore con bilanciere", "Schiena");
    private final ExerciseType press = type("Lento avanti", "Spalle");
    private final ExerciseType raise = type("Alzate laterali", "Spalle");

    private final WorkoutActivityBuilder builder = new WorkoutActivityBuilder();

    private static ExerciseType type(String name, String targetMuscleGroup) {
        return ExerciseType.reconstitute(UuidV7.generate(), name, "Descrizione.", targetMuscleGroup, List.of());
    }

    private void addExercise(ExerciseType type) {
        builder.exercise(type, THREE_SETS, REST_TIME, "");
    }

    // --- Attività semplici ---

    @Test
    void costruisceUnEsercizio() {
        // PT-04, passo 9.
        builder.exercise(row, THREE_SETS, REST_TIME, NOTES);

        Exercise exercise = assertInstanceOf(Exercise.class, builder.build());

        assertEquals(List.of(row), exercise.getExerciseType());
        assertEquals(THREE_SETS, exercise.getReps());
        assertEquals(REST_TIME, exercise.getRestTime());
        assertEquals(NOTES, exercise.getExecutionNotes());
    }

    @Test
    void costruisceUnDropSet() {
        // PT-04, variazione 9a. dropSet decora l'ultima attività aggiunta.
        addExercise(row);
        builder.dropSet(0.7);

        DropSetDecorator dropSet = assertInstanceOf(DropSetDecorator.class, builder.build());

        assertEquals(0.7, dropSet.getWeightMultiplier());
        assertInstanceOf(Exercise.class, dropSet.getActivity());
        assertEquals(List.of(row), dropSet.getExerciseType());
    }

    @Test
    void costruisceUnRestPause() {
        // PT-04, variazione 9a. restPause decora l'ultima attività aggiunta.
        addExercise(row);
        builder.restPause(PAUSE);

        RestPauseDecorator restPause = assertInstanceOf(RestPauseDecorator.class, builder.build());

        assertEquals(PAUSE, restPause.getRestTimeBetweenReps());
        assertInstanceOf(Exercise.class, restPause.getActivity());
        assertEquals(List.of(row), restPause.getExerciseType());
    }

    @Test
    void costruisceUnSuperset() {
        // PT-04, variazione 9a. L'ordine degli esercizi è quello delle chiamate.
        builder.beginSuperset();
        addExercise(row);
        addExercise(press);
        addExercise(raise);
        builder.endSuperset();

        Superset superset = assertInstanceOf(Superset.class, builder.build());

        assertEquals(3, superset.getActivities().size());
        assertEquals(List.of(row, press, raise), superset.getExerciseType());
    }

    // --- Attività composte ---

    @Test
    void piùDropSetSiAnnidanoNellOrdineDelleChiamate() {
        // PT-05, Nota 2: per più discese il PT applica più volte il drop-set. L'ultima chiamata è la più esterna.
        addExercise(row);
        builder.dropSet(0.7);
        builder.dropSet(0.8);

        DropSetDecorator secondDrop = assertInstanceOf(DropSetDecorator.class, builder.build());
        DropSetDecorator firstDrop = assertInstanceOf(DropSetDecorator.class, secondDrop.getActivity());

        assertEquals(0.8, secondDrop.getWeightMultiplier());
        assertEquals(0.7, firstDrop.getWeightMultiplier());
        assertInstanceOf(Exercise.class, firstDrop.getActivity());
    }

    @Test
    void dentroUnSupersetUnDecoratoreAgisceSoloSullUltimaAttività() {
        // Dedotta: le altre attività del superset non cambiano.
        builder.beginSuperset();
        addExercise(row);
        addExercise(press);
        builder.dropSet(0.7);
        builder.endSuperset();

        Superset superset = assertInstanceOf(Superset.class, builder.build());

        assertInstanceOf(Exercise.class, superset.getActivities().get(0));
        DropSetDecorator dropSet = assertInstanceOf(DropSetDecorator.class, superset.getActivities().get(1));
        assertEquals(List.of(press), dropSet.getExerciseType());
    }

    @Test
    void dopoEndSupersetUnDecoratoreAgisceSuTuttoIlSuperset() {
        // Dedotta: dopo endSuperset l'ultima attività aggiunta è il superset.
        builder.beginSuperset();
        addExercise(row);
        addExercise(press);
        builder.endSuperset();
        builder.restPause(PAUSE);

        RestPauseDecorator restPause = assertInstanceOf(RestPauseDecorator.class, builder.build());

        assertInstanceOf(Superset.class, restPause.getActivity());
        assertEquals(List.of(row, press), restPause.getExerciseType());
    }

    @Test
    void unSupersetPuòContenereUnAltroSuperset() {
        // Dedotta dal modello: endSuperset chiude il superset aperto per ultimo.
        builder.beginSuperset();
        addExercise(row);
        builder.beginSuperset();
        addExercise(press);
        addExercise(raise);
        builder.endSuperset();
        builder.endSuperset();

        Superset outer = assertInstanceOf(Superset.class, builder.build());
        Superset inner = assertInstanceOf(Superset.class, outer.getActivities().get(1));

        assertEquals(2, outer.getActivities().size());
        assertEquals(List.of(press, raise), inner.getExerciseType());
        assertEquals(List.of(row, press, raise), outer.getExerciseType());
    }

    // --- Regole di dominio: il builder non le nasconde ---

    @Test
    void leRegoleDelleAttivitàValgonoAncheConIlBuilder() {
        // PT-09, flusso 9a: almeno una serie. Glossario: moltiplicatore minore di 1. PT-04, 9a: pausa valida.
        assertThrows(DomainRuleException.class, () -> builder.exercise(row, List.of(), REST_TIME, ""));

        addExercise(row);

        assertThrows(DomainRuleException.class, () -> builder.dropSet(1.2));
        assertThrows(DomainRuleException.class, () -> builder.restPause(Duration.ZERO));
    }

    @Test
    void leRegoleDelSupersetSiControllanoAllaChiusura() {
        // Modello [2..*] e PT-09, Nota 5: almeno due attività, con lo stesso numero di serie.
        WorkoutActivityBuilder oneExercise = new WorkoutActivityBuilder();
        oneExercise.beginSuperset();
        oneExercise.exercise(row, THREE_SETS, REST_TIME, "");
        assertThrows(DomainRuleException.class, oneExercise::endSuperset);

        WorkoutActivityBuilder differentSets = new WorkoutActivityBuilder();
        differentSets.beginSuperset();
        differentSets.exercise(row, THREE_SETS, REST_TIME, "");
        differentSets.exercise(press, FOUR_SETS, REST_TIME, "");
        assertThrows(DomainRuleException.class, differentSets::endSuperset);
    }

    // --- Ordine delle chiamate: un ordine sbagliato è un errore di programmazione (ADR-0011) ---

    @Test
    void senzaAttivitàNonSiCostruisceNulla() {
        // Dedotta: build restituisce sempre un WorkoutActivity.
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void unDecoratoreHaBisognoDiUnAttività() {
        // Dedotta: nel modello un decoratore ha sempre un'attività.
        assertThrows(IllegalStateException.class, () -> builder.dropSet(0.7));
        assertThrows(IllegalStateException.class, () -> builder.restPause(PAUSE));

        builder.beginSuperset();

        assertThrows(IllegalStateException.class, () -> builder.dropSet(0.7));
        assertThrows(IllegalStateException.class, () -> builder.restPause(PAUSE));
    }

    @Test
    void endSupersetHaBisognoDiUnSupersetAperto() {
        // Dedotta.
        addExercise(row);

        assertThrows(IllegalStateException.class, builder::endSuperset);
    }

    @Test
    void unSupersetApertoVaChiusoPrimaDiBuild() {
        // Dedotta.
        builder.beginSuperset();
        addExercise(row);
        addExercise(press);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void fuoriDaUnSupersetSiCostruisceUnaSolaAttività() {
        // Dedotta: build restituisce un solo WorkoutActivity. Una seconda attività andrebbe persa.
        addExercise(row);

        assertThrows(IllegalStateException.class, () -> addExercise(press));
        assertThrows(IllegalStateException.class, builder::beginSuperset);
    }

    // --- Riuso ---

    @Test
    void dopoBuildIlBuilderÈVuoto() {
        // Dedotta: la stessa attività, con lo stesso id, non può finire in due sessioni.
        addExercise(row);
        WorkoutActivity first = builder.build();

        assertThrows(IllegalStateException.class, builder::build);

        addExercise(row);
        WorkoutActivity second = builder.build();

        assertNotEquals(first, second);
    }
}
