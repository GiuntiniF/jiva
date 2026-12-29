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
import jiva.domainmodel.valuetype.Weight;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Drop-set. I test coprono anche i metodi ereditati da {@link WorkoutActivityDecorator}. */
class DropSetDecoratorTest {

    private static final double DELTA = 1e-9;
    private static final double MULTIPLIER = 0.7;
    private static final Duration REST_TIME = Duration.ofSeconds(150);

    private final ExerciseType benchType = ExerciseType.reconstitute(UuidV7.generate(), "Panca piana",
            "Spinta del bilanciere da sdraiati.", "Petto", List.of("Pettorali", "Tricipiti"));
    private final ExerciseType rowType = ExerciseType.reconstitute(UuidV7.generate(), "Rematore con bilanciere",
            "Trazione del bilanciere verso il busto.", "Schiena", List.of("Dorsali"));

    // L'esercizio del mockup di PT-04: panca piana 4 × 6, drop-set × 0,7.
    private final Exercise bench = new Exercise(benchType, Collections.nCopies(4, Reps.fixed(6)), REST_TIME,
            "Fermo al petto.");
    private final Exercise row = new Exercise(rowType, Collections.nCopies(4, Reps.fixed(8)), Duration.ZERO, "");

    private DropSetDecorator newDropSet() {
        return new DropSetDecorator(bench, MULTIPLIER);
    }

    // --- Creazione (PT-04, variazione 9a) ---

    @Test
    void unNuovoDropSetHaLAttivitàEIlMoltiplicatore() {
        // PT-04, variazione 9a: per il drop-set il sistema chiede il moltiplicatore del carico.
        DropSetDecorator dropSet = newDropSet();

        assertEquals(7, dropSet.getId().version());
        assertNotEquals(bench.getId(), dropSet.getId());
        assertSame(bench, dropSet.getActivity());
        assertEquals(MULTIPLIER, dropSet.getWeightMultiplier(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {1.0, 1.2, Double.POSITIVE_INFINITY})
    void ilMoltiplicatoreDeveRidurreIlCarico(double multiplier) {
        // Glossario: in un drop-set l'atleta riduce il carico. Quindi il moltiplicatore è minore di 1.
        assertThrows(DomainRuleException.class, () -> new DropSetDecorator(bench, multiplier));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -0.7, Double.NaN})
    void ilMoltiplicatoreDeveEsserePositivo(double multiplier) {
        // Dedotta dal prototipo di PT-04: "Tra 0 e 1, per esempio 0,7". Con 0 la discesa non ha carico.
        assertThrows(DomainRuleException.class, () -> new DropSetDecorator(bench, multiplier));
    }

    @Test
    void lAttivitàÈObbligatoria() {
        // Nel modello la relazione con WorkoutActivity ha molteplicità 1.
        assertThrows(NullPointerException.class, () -> new DropSetDecorator(null, MULTIPLIER));
    }

    // --- Carico della discesa (PT-05, Nota 2) ---

    @Test
    void ilCaricoDellaDiscesaÈIlCaricoPerIlMoltiplicatore() {
        // PT-05, Nota 2: il sistema calcola il carico della discesa con il moltiplicatore.
        assertEquals(56.0, newDropSet().getDropWeight(new Weight(80.0)).kilograms(), DELTA);
    }

    @Test
    void piùDisceseSiOttengonoConDropSetAnnidati() {
        // PT-05, Nota 2, e nota del modello: ogni DropSetDecorator applica getDropWeight al peso della
        // discesa precedente. Qui 100 kg, poi 70 kg, poi 56 kg.
        DropSetDecorator firstDrop = new DropSetDecorator(bench, 0.7);
        DropSetDecorator secondDrop = new DropSetDecorator(firstDrop, 0.8);

        Weight firstWeight = firstDrop.getDropWeight(new Weight(100.0));
        Weight secondWeight = secondDrop.getDropWeight(firstWeight);

        assertSame(firstDrop, secondDrop.getActivity());
        assertEquals(70.0, firstWeight.kilograms(), DELTA);
        assertEquals(56.0, secondWeight.kilograms(), DELTA);
    }

    @Test
    void ilCaricoDaRidurreÈObbligatorio() {
        // SRS, PT-05 "Form dei carichi": il visitor chiama getDropWeight solo se il carico è presente.
        assertThrows(NullPointerException.class, () -> newDropSet().getDropWeight(null));
    }

    // --- Volume ---

    @Test
    void laDiscesaNonCambiaIlVolume() {
        // Decisione del 2026-12-29: una discesa dopo l'ultima serie, al cedimento. Come FailureReps, vale 0.
        assertEquals(24, newDropSet().getVolume());
        assertEquals(24, new DropSetDecorator(newDropSet(), 0.8).getVolume());
    }

    @Test
    void ilTestoDelVolumeIndicaIlDropSet() {
        // Decisione del 2026-12-29: una discesa dopo l'ultima serie, al cedimento.
        // Mockup di PT-04, riga "Drop-set × 0,7": il separatore decimale è la virgola.
        assertEquals("4 × 6 (drop-set × 0,7 al cedimento)", newDropSet().getVolumeText());
        assertEquals("4 × 6 (drop-set × 0,65 al cedimento)", new DropSetDecorator(bench, 0.65).getVolumeText());
    }

    @Test
    void ilTestoDelVolumeElencaOgniDiscesa() {
        // Decisione del 2026-12-29: ogni drop-set ha una discesa dopo l'ultima serie, al cedimento.
        // L'ordine è quello delle discese.
        DropSetDecorator twoDrops = new DropSetDecorator(new DropSetDecorator(bench, 0.7), 0.8);

        assertEquals("4 × 6 (drop-set × 0,7 al cedimento) (drop-set × 0,8 al cedimento)", twoDrops.getVolumeText());
    }

    // --- Dati dell'attività decorata ---

    @Test
    void gliAltriDatiSonoQuelliDellAttività() {
        // SRS, Exercise: il Decorator applica una variante di esecuzione. L'esercizio non cambia.
        DropSetDecorator dropSet = newDropSet();

        assertEquals(REST_TIME, dropSet.getRestTime());
        assertEquals("Fermo al petto.", dropSet.getExecutionNotes());
        assertEquals(List.of(benchType), dropSet.getExerciseType());
        assertEquals(List.of(bench), dropSet.getExercises());
    }

    @Test
    void unSupersetPuòContenereUnDropSet() {
        // Dedotta dal modello: le attività di un superset sono WorkoutActivity, quindi anche decoratori.
        DropSetDecorator dropSet = newDropSet();
        Superset superset = new Superset(List.of(row, dropSet));

        assertEquals(List.of(row, bench), superset.getExercises());
        assertEquals(56, superset.getVolume());
        assertEquals("4 × 8 + 4 × 6 (drop-set × 0,7 al cedimento)", superset.getVolumeText());
        assertEquals(REST_TIME, superset.getRestTime());
        assertEquals("Panca piana: Fermo al petto.", superset.getExecutionNotes());
    }

    @Test
    void unDropSetInUnSupersetRispettaIlNumeroDiSerie() {
        // Glossario e PT-09, Nota 5: gli esercizi di un superset hanno lo stesso numero di serie.
        Exercise threeSets = new Exercise(rowType, Collections.nCopies(3, Reps.fixed(8)), Duration.ZERO, "");

        assertThrows(DomainRuleException.class, () -> new Superset(List.of(threeSets, newDropSet())));
    }

    // --- Visitor ---

    @Test
    void ilVisitorVisitaIlDropSetMaNonLaSuaAttività() {
        // SRS, PT-05 "Form dei carichi": il DropSetDecorator chiama visitDropSet. È il visitor che chiama
        // accept sull'attività contenuta.
        DropSetDecorator dropSet = newDropSet();
        RecordingVisitor visitor = new RecordingVisitor();

        dropSet.accept(visitor);

        assertEquals(List.of("visitDropSet"), visitor.calls);
        assertSame(dropSet, visitor.visited.get(0));
    }

    @Test
    void unDropSetSiUsaComeWorkoutActivityDecorator() {
        // Modello: DropSetDecorator estende WorkoutActivityDecorator, che realizza WorkoutActivity.
        DropSetDecorator dropSet = newDropSet();
        WorkoutActivityDecorator decorator = dropSet;
        WorkoutActivity activity = decorator;

        assertSame(bench, decorator.getActivity());
        assertEquals(dropSet.getId(), activity.getId());
        assertEquals("4 × 6 (drop-set × 0,7 al cedimento)", activity.getVolumeText());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        DropSetDecorator dropSet = DropSetDecorator.reconstitute(id, bench, MULTIPLIER);

        assertEquals(id, dropSet.getId());
        assertSame(bench, dropSet.getActivity());
        assertEquals(MULTIPLIER, dropSet.getWeightMultiplier(), DELTA);
    }

    @Test
    void reconstituteNonRiapplicaLeRegoleDiCreazione() {
        // ADR-0010: un dato già salvato si legge anche se oggi non supera i controlli.
        DropSetDecorator dropSet = DropSetDecorator.reconstitute(UuidV7.generate(), bench, 1.2);

        assertEquals(1.2, dropSet.getWeightMultiplier(), DELTA);
    }

    // --- Uguaglianza ---

    @Test
    void dueDropSetSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        DropSetDecorator first = DropSetDecorator.reconstitute(id, bench, MULTIPLIER);
        DropSetDecorator second = DropSetDecorator.reconstitute(id, row, 0.8);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newDropSet(), newDropSet());
    }
}
