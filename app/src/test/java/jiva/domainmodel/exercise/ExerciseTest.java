package jiva.domainmodel.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import org.junit.jupiter.api.Test;

class ExerciseTest {

    private static final Duration REST_TIME = Duration.ofSeconds(180);
    private static final String NOTES = "Discesa controllata in 3 secondi.";
    private static final List<Reps> REPS = List.of(Reps.fixed(5), Reps.fixed(5), Reps.fixed(5));

    private final ExerciseType squat = ExerciseType.reconstitute(UuidV7.generate(), "Squat",
            "Accosciata con il bilanciere sulle spalle.", "Gambe", List.of("Quadricipiti", "Glutei"));

    private Exercise newExercise() {
        return new Exercise(squat, REPS, REST_TIME, NOTES);
    }

    private Exercise exerciseWith(Reps... reps) {
        return new Exercise(squat, List.of(reps), REST_TIME, NOTES);
    }

    /** Visitor che registra le chiamate ricevute. */
    private static class RecordingVisitor implements WorkoutActivityVisitor {

        private final List<String> calls = new ArrayList<>();
        private Exercise visitedExercise;

        @Override
        public void visitExercise(Exercise exercise) {
            calls.add("visitExercise");
            visitedExercise = exercise;
        }

        @Override
        public void visitSuperset(Superset superset) {
            calls.add("visitSuperset");
        }

        @Override
        public void visitDropSet(DropSetDecorator dropSet) {
            calls.add("visitDropSet");
        }

        @Override
        public void visitRestPause(RestPauseDecorator restPause) {
            calls.add("visitRestPause");
        }
    }

    // --- Creazione (PT-04, passi 7 e 9) ---

    @Test
    void unNuovoEsercizioHaIDatiInseriti() {
        // PT-04, passi 7 e 9: esercizio del catalogo, serie/ripetizioni, recupero e note.
        Exercise exercise = newExercise();

        assertEquals(7, exercise.getId().version());
        assertEquals(List.of(squat), exercise.getExerciseType());
        assertEquals(REPS, exercise.getReps());
        assertEquals(REST_TIME, exercise.getRestTime());
        assertEquals(NOTES, exercise.getExecutionNotes());
    }

    @Test
    void ogniSerieHaLeSueRipetizioni() {
        // SRS, Exercise: un Reps per ciascuna serie. SRS, mockup di PT-04: le
        // ripetizioni possono essere diverse per ogni serie. L'ordine è quello delle serie.
        Exercise exercise = exerciseWith(Reps.fixed(10), Reps.range(6, 8), Reps.toFailure());

        assertEquals(List.of(Reps.fixed(10), Reps.range(6, 8), Reps.toFailure()), exercise.getReps());
        assertEquals(3, exercise.getSets());
    }

    @Test
    void unEsercizioHaAlmenoUnaSerie() {
        // Nel modello reps ha molteplicità [1..*]. PT-09, flusso 9a: le serie mancanti non sono valide.
        assertThrows(DomainRuleException.class, () -> new Exercise(squat, List.of(), REST_TIME, NOTES));

        assertEquals(1, exerciseWith(Reps.fixed(5)).getSets());
    }

    @Test
    void ilRecuperoNonPuòEssereNegativo() {
        // PT-09, flusso 9a: il tempo di recupero negativo non è valido.
        assertThrows(DomainRuleException.class,
                () -> new Exercise(squat, REPS, Duration.ofSeconds(-1), NOTES));
    }

    @Test
    void ilRecuperoPuòEssereZero() {
        // PT-09, Nota 5: in un superset il valore base del passaggio all'esercizio successivo è 0 secondi.
        Exercise exercise = new Exercise(squat, REPS, Duration.ZERO, NOTES);

        assertEquals(Duration.ZERO, exercise.getRestTime());
    }

    @Test
    void leNotePossonoEssereVuote() {
        // Dedotta dal mockup di PT-04: un esercizio senza note mostra "—". Senza note il testo è vuoto.
        Exercise exercise = new Exercise(squat, REPS, REST_TIME, "");

        assertEquals("", exercise.getExecutionNotes());
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        // Nel modello gli attributi e i parametri non sono facoltativi. Le note possono essere vuote, non null.
        assertThrows(NullPointerException.class, () -> new Exercise(null, REPS, REST_TIME, NOTES));
        assertThrows(NullPointerException.class, () -> new Exercise(squat, null, REST_TIME, NOTES));
        assertThrows(NullPointerException.class,
                () -> new Exercise(squat, Arrays.asList(Reps.fixed(5), null), REST_TIME, NOTES));
        assertThrows(NullPointerException.class, () -> new Exercise(squat, REPS, null, NOTES));
        assertThrows(NullPointerException.class, () -> new Exercise(squat, REPS, REST_TIME, null));
    }

    // --- Serie non modificabili dall'esterno ---

    @Test
    void leSerieNonSiModificanoDalGetter() {
        // Spec, regola 5. PT-04, flusso 1a: una scheda assegnata non cambia.
        Exercise exercise = newExercise();

        assertThrows(UnsupportedOperationException.class, () -> exercise.getReps().add(Reps.fixed(5)));
        assertEquals(REPS, exercise.getReps());
    }

    @Test
    void leSerieNonCambianoConLaListaRicevuta() {
        List<Reps> reps = new ArrayList<>(REPS);
        Exercise exercise = new Exercise(squat, reps, REST_TIME, NOTES);

        reps.add(Reps.fixed(5));

        assertEquals(REPS, exercise.getReps());
    }

    // --- Volume ---

    @Test
    void ilVolumeÈLaSommaDelleRipetizioniDelleSerie() {
        // Dedotta: la SRS non definisce il volume. Il volume di ogni serie è quello del suo Reps.
        assertEquals(15, newExercise().getVolume());
        assertEquals(16, exerciseWith(Reps.fixed(10), Reps.range(6, 8), Reps.toFailure()).getVolume());
    }

    @Test
    void ilTestoConSerieUgualiMostraSerieERipetizioni() {
        // Mockup di PT-04, colonna "Serie × rip.": "5 × 5".
        assertEquals("3 × 5", newExercise().getVolumeText());
        assertEquals("1 × 5", exerciseWith(Reps.fixed(5)).getVolumeText());
        assertEquals("2 × 8–12", exerciseWith(Reps.range(8, 12), Reps.range(8, 12)).getVolumeText());
        assertEquals("2 × cedimento", exerciseWith(Reps.toFailure(), Reps.toFailure()).getVolumeText());
    }

    @Test
    void ilTestoConSerieDiverseElencaLeRipetizioniDiOgniSerie() {
        // Prototipi di PT-04 e PT-09: "3 serie: 10 · 6–8 · cedimento".
        Exercise exercise = exerciseWith(Reps.fixed(10), Reps.range(6, 8), Reps.toFailure());

        assertEquals("3 serie: 10 · 6–8 · cedimento", exercise.getVolumeText());
    }

    // --- WorkoutActivity: foglia del Composite ---

    @Test
    void unEsercizioÈLaSuaUnicaFoglia() {
        // SRS, PT-05 "Creazione delle Week": getExercises restituisce gli Exercise foglia dell'attività.
        Exercise exercise = newExercise();

        List<Exercise> exercises = exercise.getExercises();

        assertEquals(1, exercises.size());
        assertSame(exercise, exercises.get(0));
    }

    @Test
    void ilVisitorVisitaLEsercizio() {
        // SRS, PT-05 "Form dei carichi": l'Exercise chiama il metodo visitExercise del visitor.
        Exercise exercise = newExercise();
        RecordingVisitor visitor = new RecordingVisitor();

        exercise.accept(visitor);

        assertEquals(List.of("visitExercise"), visitor.calls);
        assertSame(exercise, visitor.visitedExercise);
    }

    @Test
    void unEsercizioSiUsaComeWorkoutActivity() {
        // L'id fa parte dell'interfaccia: PT-04, flussi 5a e 5c, cercano l'attività con il suo id.
        Exercise exercise = newExercise();
        WorkoutActivity activity = exercise;

        assertEquals(exercise.getId(), activity.getId());
        assertEquals(15, activity.getVolume());
        assertEquals("3 × 5", activity.getVolumeText());
        assertEquals(REST_TIME, activity.getRestTime());
        assertEquals(List.of(squat), activity.getExerciseType());
        assertEquals(NOTES, activity.getExecutionNotes());
        assertEquals(List.of(exercise), activity.getExercises());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        Exercise exercise = Exercise.reconstitute(id, squat, REPS, REST_TIME, NOTES);

        assertEquals(id, exercise.getId());
        assertEquals(List.of(squat), exercise.getExerciseType());
        assertEquals(REPS, exercise.getReps());
        assertEquals(REST_TIME, exercise.getRestTime());
        assertEquals(NOTES, exercise.getExecutionNotes());
    }

    @Test
    void reconstituteNonRiapplicaLeRegoleDiCreazione() {
        // ADR-0010: un dato già salvato si legge anche se oggi non supera i controlli.
        Duration negative = Duration.ofSeconds(-1);

        Exercise exercise = Exercise.reconstitute(UuidV7.generate(), squat, REPS, negative, NOTES);

        assertEquals(negative, exercise.getRestTime());
    }

    // --- Uguaglianza ---

    @Test
    void dueEserciziSonoUgualiSeHannoLoStessoId() {
        // Due esercizi con gli stessi dati restano distinti: la stessa scheda può ripetere un esercizio.
        UUID id = UuidV7.generate();
        Exercise first = Exercise.reconstitute(id, squat, REPS, REST_TIME, NOTES);
        Exercise second = Exercise.reconstitute(id, squat, List.of(Reps.toFailure()), Duration.ZERO, "");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newExercise(), newExercise());
    }
}
