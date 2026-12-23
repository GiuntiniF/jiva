package jiva.domainmodel.valuetype;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jiva.domainmodel.shared.DomainRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WeightTest {

    private static final double DELTA = 1e-9;

    // --- Creazione ---

    @Test
    void unPesoNegativoNonÈValido() {
        assertThrows(DomainRuleException.class, () -> new Weight(-0.5));
    }

    @Test
    void unPesoZeroÈValido() {
        // Esercizi a corpo libero: il carico può essere 0.
        assertEquals(0.0, new Weight(0.0).kilograms(), DELTA);
    }

    @Test
    void unPesoNonNumericoNonÈValido() {
        assertThrows(DomainRuleException.class, () -> new Weight(Double.NaN));
    }

    @Test
    void unPesoInfinitoNonÈValido() {
        assertThrows(DomainRuleException.class, () -> new Weight(Double.POSITIVE_INFINITY));
    }

    // --- of ---

    @Test
    void ofInChilogrammiNonConverte() {
        assertEquals(20.0, Weight.of(20.0, WeightMeasureUnit.KG).kilograms(), DELTA);
    }

    @Test
    void ofInLibbreConverteInChilogrammi() {
        // 45 × 0,45359237 = 20,41165665
        assertEquals(20.41165665, Weight.of(45.0, WeightMeasureUnit.LB).kilograms(), DELTA);
    }

    @Test
    void ofNonArrotondaIlValoreInChilogrammi() {
        assertEquals(4.5359237, Weight.of(10.0, WeightMeasureUnit.LB).kilograms(), DELTA);
    }

    @Test
    void ofConUnValoreNegativoNonÈValido() {
        assertThrows(DomainRuleException.class, () -> Weight.of(-1.0, WeightMeasureUnit.LB));
    }

    @Test
    void ofRichiedeLUnitàDiMisura() {
        assertThrows(NullPointerException.class, () -> Weight.of(10.0, null));
    }

    // --- valueIn ---

    @Test
    void valueInChilogrammiRestituisceIlValoreSalvato() {
        assertEquals(20.0, new Weight(20.0).valueIn(WeightMeasureUnit.KG), DELTA);
    }

    @Test
    void valueInLibbreConverteIlValore() {
        assertEquals(45.0, new Weight(20.41165665).valueIn(WeightMeasureUnit.LB), DELTA);
    }

    @Test
    void valueInRichiedeLUnitàDiMisura() {
        Weight weight = new Weight(20.0);

        assertThrows(NullPointerException.class, () -> weight.valueIn(null));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 22.5, 45.0, 135.0, 315.3})
    void unValoreInLibbreTornaUgualeDopoLaConversione(double pounds) {
        // Il peso è salvato in kg: la conversione avanti e indietro non perde il valore inserito.
        assertEquals(pounds, Weight.of(pounds, WeightMeasureUnit.LB).valueIn(WeightMeasureUnit.LB), DELTA);
    }

    // --- scaledBy ---

    @Test
    void scaledByMoltiplicaIlValore() {
        Weight drop = new Weight(100.0).scaledBy(0.8);

        assertEquals(80.0, drop.kilograms(), DELTA);
    }

    @Test
    void scaledByNonModificaIlPesoOriginale() {
        Weight original = new Weight(100.0);

        original.scaledBy(0.8);

        assertEquals(100.0, original.kilograms(), DELTA);
    }

    @Test
    void scaledByNonArrotondaIlRisultato() {
        // 22.5 × 0.7 = 15.75: il Domain Model non arrotonda ai dischi disponibili.
        Weight drop = new Weight(22.5).scaledBy(0.7);

        assertEquals(15.75, drop.kilograms(), DELTA);
    }

    @Test
    void scaledByConUnFattoreNegativoNonÈValido() {
        Weight weight = new Weight(100.0);

        assertThrows(DomainRuleException.class, () -> weight.scaledBy(-0.8));
    }
}
