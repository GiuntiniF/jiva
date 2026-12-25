package jiva.domainmodel.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import jiva.domainmodel.shared.UuidV7;
import org.junit.jupiter.api.Test;

class ExerciseTypeTest {

    private static final UUID ID = UuidV7.generate();
    private static final String NAME = "Panca piana";
    private static final String DESCRIPTION = "Spinta del bilanciere da sdraiati su una panca orizzontale.";
    private static final String TARGET_MUSCLE_GROUP = "Petto";
    private static final List<String> MUSCLES_INVOLVED = List.of("Pettorali", "Tricipiti", "Deltoidi anteriori");

    private static ExerciseType benchPress() {
        return ExerciseType.reconstitute(ID, NAME, DESCRIPTION, TARGET_MUSCLE_GROUP, MUSCLES_INVOLVED);
    }

    // --- reconstitute: l'unico modo di ottenere un ExerciseType ---
    // PT-04, Nota 4: il catalogo è predefinito e il PT non può aggiungere esercizi.
    // Il modello non ha un costruttore: gli esercizi del catalogo si leggono solo dal DB.

    @Test
    void unEsercizioDelCatalogoHaIDatiSalvati() {
        // PT-04, passo 6: il sistema mostra il catalogo. Glossario: nome e gruppo muscolare.
        ExerciseType type = benchPress();

        assertEquals(ID, type.getId());
        assertEquals(NAME, type.getName());
        assertEquals(DESCRIPTION, type.getDescription());
        assertEquals(TARGET_MUSCLE_GROUP, type.getTargetMuscleGroup());
        assertEquals(MUSCLES_INVOLVED, type.getMusclesInvolved());
    }

    @Test
    void iMuscoliCoinvoltiPossonoMancare() {
        // Nel modello musclesInvolved ha molteplicità [0..*].
        ExerciseType type = ExerciseType.reconstitute(ID, NAME, DESCRIPTION, TARGET_MUSCLE_GROUP, List.of());

        assertEquals(List.of(), type.getMusclesInvolved());
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        // Nel modello gli attributi non sono facoltativi. L'elenco dei muscoli può essere vuoto, non null.
        assertThrows(NullPointerException.class,
                () -> ExerciseType.reconstitute(null, NAME, DESCRIPTION, TARGET_MUSCLE_GROUP, MUSCLES_INVOLVED));
        assertThrows(NullPointerException.class,
                () -> ExerciseType.reconstitute(ID, null, DESCRIPTION, TARGET_MUSCLE_GROUP, MUSCLES_INVOLVED));
        assertThrows(NullPointerException.class,
                () -> ExerciseType.reconstitute(ID, NAME, null, TARGET_MUSCLE_GROUP, MUSCLES_INVOLVED));
        assertThrows(NullPointerException.class,
                () -> ExerciseType.reconstitute(ID, NAME, DESCRIPTION, null, MUSCLES_INVOLVED));
        assertThrows(NullPointerException.class,
                () -> ExerciseType.reconstitute(ID, NAME, DESCRIPTION, TARGET_MUSCLE_GROUP, null));
    }

    // --- Sola lettura (PT-04, Nota 4) ---

    @Test
    void iMuscoliCoinvoltiNonSiModificanoDalGetter() {
        // PT-04, Nota 4: il PT non può modificare il catalogo. Spec, regola 5: vista non modificabile.
        ExerciseType type = benchPress();

        assertThrows(UnsupportedOperationException.class, () -> type.getMusclesInvolved().add("Dorsali"));
        assertEquals(MUSCLES_INVOLVED, type.getMusclesInvolved());
    }

    @Test
    void iMuscoliCoinvoltiNonCambianoConLaListaRicevuta() {
        // PT-04, Nota 4: chi ha passato la lista non può cambiare l'esercizio in seguito.
        List<String> muscles = new ArrayList<>(MUSCLES_INVOLVED);
        ExerciseType type = ExerciseType.reconstitute(ID, NAME, DESCRIPTION, TARGET_MUSCLE_GROUP, muscles);

        muscles.add("Dorsali");

        assertEquals(MUSCLES_INVOLVED, type.getMusclesInvolved());
    }

    // --- Uguaglianza ---

    @Test
    void dueEserciziDelCatalogoSonoUgualiSeHannoLoStessoId() {
        ExerciseType first = benchPress();
        ExerciseType second = ExerciseType.reconstitute(ID, "Squat", "Accosciata con bilanciere.", "Gambe", List.of());
        ExerciseType other = ExerciseType.reconstitute(UuidV7.generate(), NAME, DESCRIPTION, TARGET_MUSCLE_GROUP,
                MUSCLES_INVOLVED);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, other);
    }
}
