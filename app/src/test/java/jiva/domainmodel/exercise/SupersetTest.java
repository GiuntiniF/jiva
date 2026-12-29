package jiva.domainmodel.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import org.junit.jupiter.api.Test;

class SupersetTest {

    private static final Duration PASSAGE = Duration.ZERO;
    private static final Duration ROUND_REST = Duration.ofSeconds(90);

    private final ExerciseType rowType = ExerciseType.reconstitute(UuidV7.generate(), "Rematore con bilanciere",
            "Trazione del bilanciere verso il busto.", "Schiena", List.of("Dorsali", "Romboidi"));
    private final ExerciseType pressType = ExerciseType.reconstitute(UuidV7.generate(), "Lento avanti",
            "Spinta del bilanciere sopra la testa.", "Spalle", List.of("Deltoidi", "Tricipiti"));
    private final ExerciseType raiseType = ExerciseType.reconstitute(UuidV7.generate(), "Alzate laterali",
            "Sollevamento laterale dei manubri.", "Spalle", List.of("Deltoidi laterali"));

    // Il superset del mockup di PT-04: 3 giri, il recupero è sull'ultimo esercizio.
    private final Exercise row = exercise(rowType, 3, Reps.fixed(10), PASSAGE, "Schiena neutra.");
    private final Exercise press = exercise(pressType, 3, Reps.fixed(8), ROUND_REST, "Gomiti stretti.");

    private static Exercise exercise(ExerciseType type, int sets, Reps reps, Duration restTime, String notes) {
        return new Exercise(type, Collections.nCopies(sets, reps), restTime, notes);
    }

    private Exercise pressWithSets(int sets) {
        return exercise(pressType, sets, Reps.fixed(8), ROUND_REST, "");
    }

    private Exercise raiseWithSets(int sets) {
        return exercise(raiseType, sets, Reps.fixed(12), ROUND_REST, "");
    }

    private Superset newSuperset() {
        return new Superset(List.of(row, press));
    }

    // --- Creazione (PT-04, variazione 9a) ---

    @Test
    void unNuovoSupersetHaLeAttivitàInserite() {
        // PT-04, variazione 9a. Glossario: l'atleta esegue gli esercizi uno dopo l'altro, quindi l'ordine conta.
        Superset superset = newSuperset();

        assertEquals(7, superset.getId().version());
        assertEquals(List.of(row, press), superset.getActivities());
    }

    @Test
    void unSupersetHaAlmenoDueAttività() {
        // Nel modello activities ha molteplicità [2..*]. Glossario: un gruppo di esercizi.
        assertThrows(DomainRuleException.class, () -> new Superset(List.of()));
        assertThrows(DomainRuleException.class, () -> new Superset(List.of(row)));
    }

    @Test
    void unSupersetPuòAverePiùDiDueAttività() {
        // PT-04, variazione 9a: il sistema chiede "gli altri esercizi" del superset.
        Exercise third = raiseWithSets(3);

        assertEquals(List.of(row, press, third), new Superset(List.of(row, press, third)).getActivities());
    }

    @Test
    void gliEserciziHannoLoStessoNumeroDiSerie() {
        // Glossario e PT-09, Nota 5: gli esercizi di un superset hanno lo stesso numero di serie, cioè di giri.
        assertThrows(DomainRuleException.class, () -> new Superset(List.of(row, pressWithSets(4))));
        assertThrows(DomainRuleException.class, () -> new Superset(List.of(row, press, raiseWithSets(2))));
    }

    @Test
    void conLoStessoNumeroDiSerieLeRipetizioniPossonoEssereDiverse() {
        // SRS, mockup di PT-04: il sistema chiede gli altri esercizi del superset "e le loro ripetizioni".
        Exercise toFailure = exercise(pressType, 3, Reps.toFailure(), ROUND_REST, "");

        assertEquals(List.of(row, toFailure), new Superset(List.of(row, toFailure)).getActivities());
    }

    @Test
    void loStessoEsercizioNonSiInserisceDueVolte() {
        // Dal prototipo di PT-04, "È già l'esercizio principale", estesa a tutti gli esercizi del superset.
        // Lo stesso esercizio è lo stesso ExerciseType, anche con ripetizioni, recupero o note diversi.
        Exercise otherRow = exercise(rowType, 3, Reps.toFailure(), ROUND_REST, "");

        assertThrows(DomainRuleException.class, () -> new Superset(List.of(row, row)));
        assertThrows(DomainRuleException.class, () -> new Superset(List.of(row, otherRow)));
        assertThrows(DomainRuleException.class, () -> new Superset(List.of(row, press, otherRow)));
    }

    @Test
    void loStessoEsercizioNonSiInserisceNeancheConUnSupersetDentroUnAltro() {
        // Dedotta: come per il numero di serie, la regola vale per tutti gli esercizi foglia.
        Exercise otherRow = exercise(rowType, 3, Reps.fixed(10), ROUND_REST, "");

        assertThrows(DomainRuleException.class, () -> new Superset(List.of(newSuperset(), otherRow)));
    }

    @Test
    void leAttivitàSonoObbligatorie() {
        assertThrows(NullPointerException.class, () -> new Superset(null));
        assertThrows(NullPointerException.class, () -> new Superset(Arrays.asList(row, press, null)));
    }

    // --- Attività non modificabili dall'esterno ---

    @Test
    void leAttivitàNonSiModificanoDalGetter() {
        // Spec, regola 5. Il numero minimo di attività e di serie resta valido dopo la creazione.
        Superset superset = newSuperset();

        assertThrows(UnsupportedOperationException.class, () -> superset.getActivities().remove(0));
        assertEquals(List.of(row, press), superset.getActivities());
    }

    @Test
    void leAttivitàNonCambianoConLaListaRicevuta() {
        List<WorkoutActivity> activities = new ArrayList<>(List.of(row, press));
        Superset superset = new Superset(activities);

        activities.remove(0);

        assertEquals(List.of(row, press), superset.getActivities());
    }

    // --- Recupero ---

    @Test
    void ilRecuperoÈQuelloDellUltimaAttività() {
        // Glossario e nota del modello: il recupero dell'ultimo esercizio è il recupero tra un giro e l'altro.
        assertEquals(ROUND_REST, newSuperset().getRestTime());
        assertEquals(PASSAGE, new Superset(List.of(press, row)).getRestTime());
    }

    // --- Volume e note ---

    @Test
    void ilVolumeÈLaSommaDelleAttività() {
        // Dedotta: 3 serie da 10 più 3 serie da 8.
        assertEquals(54, newSuperset().getVolume());
    }

    @Test
    void ilTestoDelVolumeUnisceITestiDelleAttività() {
        // Dedotta: il mockup di PT-04 mostra una riga per esercizio e non un testo unico.
        assertEquals("3 × 10 + 3 × 8", newSuperset().getVolumeText());
    }

    @Test
    void leNoteHannoIlNomeDellEsercizioUnaPerRiga() {
        // Dedotta: nel form di PT-04 le note sono del singolo esercizio. Il nome è quello dell'ExerciseType.
        assertEquals("Rematore con bilanciere: Schiena neutra.\nLento avanti: Gomiti stretti.",
                newSuperset().getExecutionNotes());
    }

    @Test
    void gliEserciziSenzaNoteNonCompaiono() {
        // Dedotta: vedi il test precedente.
        Exercise withoutNotes = pressWithSets(3);

        assertEquals("Rematore con bilanciere: Schiena neutra.",
                new Superset(List.of(row, withoutNotes)).getExecutionNotes());
        assertEquals("Rematore con bilanciere: Schiena neutra.",
                new Superset(List.of(withoutNotes, row)).getExecutionNotes());
        assertEquals("", new Superset(List.of(withoutNotes, raiseWithSets(3))).getExecutionNotes());
    }

    @Test
    void ilNomeNonSiRipeteConUnSupersetDentroUnAltro() {
        // Dedotta: il testo si costruisce dagli esercizi foglia (getExercises), non dalle attività dirette.
        Exercise third = exercise(raiseType, 3, Reps.fixed(12), ROUND_REST, "Gomiti morbidi.");
        Superset nested = new Superset(List.of(newSuperset(), third));

        assertEquals("Rematore con bilanciere: Schiena neutra.\nLento avanti: Gomiti stretti.\n"
                + "Alzate laterali: Gomiti morbidi.", nested.getExecutionNotes());
    }

    @Test
    void laNotaDelSingoloEsercizioRestaSenzaNome() {
        // Dedotta: il nome lo aggiunge solo il Superset.
        newSuperset().getExecutionNotes();

        assertEquals("Schiena neutra.", row.getExecutionNotes());
    }

    // --- WorkoutActivity: nodo del Composite ---

    @Test
    void getExercisesRestituisceGliEserciziNellOrdine() {
        // SRS, PT-05 "Creazione delle Week": il risultato comprende gli esercizi dei Superset.
        assertEquals(List.of(row, press), newSuperset().getExercises());
    }

    @Test
    void getExerciseTypeHaUnTipoPerOgniEsercizio() {
        // Modello: ExerciseType [1..*]. L'ordine è quello di getExercises.
        assertEquals(List.of(rowType, pressType), newSuperset().getExerciseType());
        assertEquals(List.of(rowType, pressType, raiseType),
                new Superset(List.of(row, press, raiseWithSets(3))).getExerciseType());
    }

    @Test
    void leListeCalcolateNonSiModificano() {
        // Spec, regola 5.
        Superset superset = newSuperset();

        assertThrows(UnsupportedOperationException.class, () -> superset.getExercises().remove(0));
        assertThrows(UnsupportedOperationException.class, () -> superset.getExerciseType().remove(0));
    }

    @Test
    void unSupersetPuòContenereUnAltroSuperset() {
        // Dedotta dal modello: le attività sono WorkoutActivity, non Exercise. getExercises scende fino alle
        // foglie e la regola sul numero di serie vale per tutte le foglie.
        Exercise third = raiseWithSets(3);
        Superset nested = new Superset(List.of(newSuperset(), third));

        assertEquals(List.of(row, press, third), nested.getExercises());
        assertThrows(DomainRuleException.class, () -> new Superset(List.of(newSuperset(), raiseWithSets(4))));
    }

    @Test
    void ilVisitorVisitaIlSupersetMaNonLeSueAttività() {
        // SRS, PT-05 "Form dei carichi": l'attività chiama il suo metodo visit. È il visitor che chiama
        // accept sulle attività contenute.
        Superset superset = newSuperset();
        RecordingVisitor visitor = new RecordingVisitor();

        superset.accept(visitor);

        assertEquals(List.of("visitSuperset"), visitor.calls);
        assertSame(superset, visitor.visited.get(0));
    }

    @Test
    void unSupersetSiUsaComeWorkoutActivity() {
        // PT-04, flussi 5a e 5c, cercano l'attività con il suo id.
        Superset superset = newSuperset();
        WorkoutActivity activity = superset;

        assertEquals(superset.getId(), activity.getId());
        assertEquals(54, activity.getVolume());
        assertEquals(ROUND_REST, activity.getRestTime());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        Superset superset = Superset.reconstitute(id, List.of(row, press));

        assertEquals(id, superset.getId());
        assertEquals(List.of(row, press), superset.getActivities());
    }

    @Test
    void reconstituteNonRiapplicaLeRegoleDiCreazione() {
        // ADR-0010: un dato già salvato si legge anche se oggi non supera i controlli.
        Exercise fourSets = pressWithSets(4);

        Superset superset = Superset.reconstitute(UuidV7.generate(), List.of(row, fourSets));

        assertEquals(List.of(row, fourSets), superset.getActivities());
        assertEquals(List.of(row, row), Superset.reconstitute(UuidV7.generate(), List.of(row, row)).getActivities());
    }

    // --- Uguaglianza ---

    @Test
    void dueSupersetSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        Superset first = Superset.reconstitute(id, List.of(row, press));
        Superset second = Superset.reconstitute(id, List.of(press, row));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newSuperset(), newSuperset());
    }
}
