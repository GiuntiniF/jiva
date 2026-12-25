package jiva.domainmodel.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jiva.domainmodel.shared.DomainRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Ripetizioni di una serie: {@link FixedReps}, {@link RangeReps} e
 * {@link FailureReps}, create con i metodi statici di {@link Reps}.
 */
class RepsTest {

    // --- Numero fisso (PT-04, passo 9; glossario, "Ripetizioni") ---

    @Test
    void unNumeroFissoHaLeRipetizioniInserite() {
        // Il testo è quello del mockup di PT-04 (figura del dettaglio di una sessione).
        Reps reps = Reps.fixed(10);

        assertEquals(new FixedReps(10), reps);
        assertEquals(10, new FixedReps(10).getRepsNumber());
        assertEquals(10, reps.getVolume());
        assertEquals("10", reps.getVolumeText());
        assertFalse(reps.isToFailure());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void unNumeroFissoDeveEsserePositivo(int repsNumber) {
        // PT-09, flusso 9a: le ripetizioni non positive non sono valide.
        assertThrows(DomainRuleException.class, () -> Reps.fixed(repsNumber));
    }

    @Test
    void unaSolaRipetizioneÈValida() {
        // PT-09, flusso 9a: 1 è il primo valore positivo.
        assertEquals(1, Reps.fixed(1).getVolume());
    }

    // --- Intervallo (PT-04, passo 9; glossario, "Ripetizioni") ---

    @Test
    void unIntervalloHaIlMinimoEIlMassimoInseriti() {
        // Il testo è quello dei mockup di PT-04 e PT-09, con il trattino medio.
        Reps reps = Reps.range(8, 12);

        assertEquals(new RangeReps(8, 12), reps);
        assertEquals(8, new RangeReps(8, 12).getMinReps());
        assertEquals(12, new RangeReps(8, 12).getMaxReps());
        assertEquals("8–12", reps.getVolumeText());
        assertFalse(reps.isToFailure());
    }

    @Test
    void ilVolumeDiUnIntervalloÈIlMinimo() {
        // Dedotta: la SRS non definisce il volume di un intervallo.
        // Il volume conta solo le ripetizioni che la scheda prescrive di sicuro.
        assertEquals(8, Reps.range(8, 12).getVolume());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void ilMinimoDiUnIntervalloDeveEsserePositivo(int minReps) {
        // PT-09, flusso 9a: le ripetizioni non positive non sono valide.
        assertThrows(DomainRuleException.class, () -> Reps.range(minReps, 12));
    }

    @ParameterizedTest
    @ValueSource(ints = {8, 7})
    void ilMassimoDiUnIntervalloDeveSuperareIlMinimo(int maxReps) {
        // Dedotta dal form dei mockup di PT-04 e PT-09: "Il massimo deve essere maggiore del minimo".
        assertThrows(DomainRuleException.class, () -> Reps.range(8, maxReps));
    }

    // --- Cedimento (PT-04, passo 9; glossario, "Ripetizioni") ---

    @Test
    void ilCedimentoNonHaUnNumeroDiRipetizioni() {
        // Glossario: l'atleta continua finché non riesce a eseguire un'altra ripetizione.
        // Il testo è quello dei mockup di PT-04 e PT-09.
        Reps reps = Reps.toFailure();

        assertEquals(new FailureReps(), reps);
        assertEquals("cedimento", reps.getVolumeText());
        assertTrue(reps.isToFailure());
    }

    @Test
    void ilVolumeDelCedimentoÈZero() {
        // Dedotta: la SRS non definisce il volume del cedimento.
        // La scheda non prescrive un numero di ripetizioni, quindi il volume non ne conta nessuna.
        assertEquals(0, Reps.toFailure().getVolume());
    }

    // --- Uguaglianza ---

    @Test
    void dueRepsSonoUgualiSeHannoGliStessiValori() {
        // PT-09, Nota 1: il sistema salva una personalizzazione solo per i valori diversi dal valore base.
        // Il confronto è quindi sui valori: un Reps è un tipo di valore, senza id.
        assertEquals(Reps.fixed(10), Reps.fixed(10));
        assertEquals(Reps.fixed(10).hashCode(), Reps.fixed(10).hashCode());
        assertEquals(Reps.range(8, 12), Reps.range(8, 12));
        assertEquals(Reps.toFailure(), Reps.toFailure());

        assertNotEquals(Reps.fixed(10), Reps.fixed(8));
        assertNotEquals(Reps.range(8, 12), Reps.range(8, 10));
        assertNotEquals(Reps.range(8, 12), Reps.range(6, 12));
        assertNotEquals(Reps.fixed(8), Reps.range(8, 12));
        assertNotEquals(Reps.fixed(8), Reps.toFailure());
    }
}
