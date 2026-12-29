package jiva.domainmodel.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RestPauseDecoratorTest {

    private static final Duration PAUSE = Duration.ofSeconds(15);
    private static final Duration REST_TIME = Duration.ofSeconds(120);

    private final ExerciseType latType = ExerciseType.reconstitute(UuidV7.generate(), "Lat machine",
            "Trazione della barra verso il petto.", "Schiena", List.of("Dorsali"));
    private final Exercise lat = new Exercise(latType, Collections.nCopies(3, Reps.fixed(8)), REST_TIME,
            "Scapole basse.");

    private RestPauseDecorator newRestPause() {
        return new RestPauseDecorator(lat, PAUSE);
    }

    // --- Creazione (PT-04, variazione 9a) ---

    @Test
    void unNuovoRestPauseHaLAttivitàELaPausa() {
        // PT-04, variazione 9a: per il rest-pause il sistema chiede la pausa tra una miniserie e l'altra.
        RestPauseDecorator restPause = newRestPause();

        assertEquals(7, restPause.getId().version());
        assertNotEquals(lat.getId(), restPause.getId());
        assertSame(lat, restPause.getActivity());
        assertEquals(PAUSE, restPause.getRestTimeBetweenReps());
    }

    @ParameterizedTest
    @ValueSource(longs = {999, 0, -1000})
    void laPausaDuraAlmenoUnSecondo(long milliseconds) {
        // Glossario: tra una miniserie e l'altra l'atleta fa una breve pausa. Il minimo di un secondo è
        // dedotto dal prototipo di PT-04.
        assertThrows(DomainRuleException.class,
                () -> new RestPauseDecorator(lat, Duration.ofMillis(milliseconds)));
    }

    @Test
    void unaPausaDiUnSecondoÈValida() {
        // Dedotta: vedi il test precedente.
        Duration oneSecond = Duration.ofSeconds(1);

        assertEquals(oneSecond, new RestPauseDecorator(lat, oneSecond).getRestTimeBetweenReps());
    }

    @Test
    void lAttivitàELaPausaSonoObbligatorie() {
        // Nel modello l'attività ha molteplicità 1 e la pausa non è facoltativa.
        assertThrows(NullPointerException.class, () -> new RestPauseDecorator(null, PAUSE));
        assertThrows(NullPointerException.class, () -> new RestPauseDecorator(lat, null));
    }

    // --- Volume ---

    @Test
    void ilRestPauseNonCambiaIlVolume() {
        // Decisione del 2026-12-29: le miniserie sono al cedimento. Come FailureReps, valgono 0.
        // Nel modello RestPauseDecorator non ridefinisce getVolume.
        assertEquals(24, newRestPause().getVolume());
    }

    @Test
    void ilTestoDelVolumeIndicaLaPausa() {
        // Dedotta dal prototipo di PT-04: "Rest-pause, 15 s tra le miniserie". Le parentesi sono come nel drop-set.
        assertEquals("3 × 8 (rest-pause, 15 s tra le miniserie)", newRestPause().getVolumeText());
        assertEquals("3 × 8 (rest-pause, 90 s tra le miniserie)",
                new RestPauseDecorator(lat, Duration.ofSeconds(90)).getVolumeText());
    }

    // --- Dati dell'attività decorata ---

    @Test
    void gliAltriDatiSonoQuelliDellAttività() {
        // Il recupero tra le serie resta quello dell'esercizio: è diverso dalla pausa tra le miniserie.
        RestPauseDecorator restPause = newRestPause();

        assertEquals(REST_TIME, restPause.getRestTime());
        assertEquals("Scapole basse.", restPause.getExecutionNotes());
        assertEquals(List.of(latType), restPause.getExerciseType());
        assertEquals(List.of(lat), restPause.getExercises());
    }

    @Test
    void unRestPauseSiCombinaConUnDropSet() {
        // Dedotta dal modello: un decoratore decora un WorkoutActivity, quindi anche un altro decoratore.
        DropSetDecorator dropSet = new DropSetDecorator(newRestPause(), 0.7);

        assertEquals("3 × 8 (rest-pause, 15 s tra le miniserie) (drop-set × 0,7 al cedimento)",
                dropSet.getVolumeText());
        assertEquals(24, dropSet.getVolume());
        assertEquals(List.of(lat), dropSet.getExercises());
    }

    // --- Visitor ---

    @Test
    void ilVisitorVisitaIlRestPauseMaNonLaSuaAttività() {
        // SRS, PT-05 "Form dei carichi": gli altri tipi di attività seguono lo stesso schema del drop-set.
        RestPauseDecorator restPause = newRestPause();
        RecordingVisitor visitor = new RecordingVisitor();

        restPause.accept(visitor);

        assertEquals(List.of("visitRestPause"), visitor.calls);
        assertSame(restPause, visitor.visited.get(0));
    }

    @Test
    void unRestPauseSiUsaComeWorkoutActivityDecorator() {
        // Modello: RestPauseDecorator estende WorkoutActivityDecorator, che realizza WorkoutActivity.
        RestPauseDecorator restPause = newRestPause();
        WorkoutActivityDecorator decorator = restPause;
        WorkoutActivity activity = decorator;

        assertSame(lat, decorator.getActivity());
        assertEquals(restPause.getId(), activity.getId());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        RestPauseDecorator restPause = RestPauseDecorator.reconstitute(id, lat, PAUSE);

        assertEquals(id, restPause.getId());
        assertSame(lat, restPause.getActivity());
        assertEquals(PAUSE, restPause.getRestTimeBetweenReps());
    }

    @Test
    void reconstituteNonRiapplicaLeRegoleDiCreazione() {
        // ADR-0010: un dato già salvato si legge anche se oggi non supera i controlli.
        RestPauseDecorator restPause = RestPauseDecorator.reconstitute(UuidV7.generate(), lat, Duration.ZERO);

        assertEquals(Duration.ZERO, restPause.getRestTimeBetweenReps());
    }

    // --- Uguaglianza ---

    @Test
    void dueRestPauseSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        RestPauseDecorator first = RestPauseDecorator.reconstitute(id, lat, PAUSE);
        RestPauseDecorator second = RestPauseDecorator.reconstitute(id, lat, Duration.ofSeconds(20));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newRestPause(), newRestPause());
    }
}
