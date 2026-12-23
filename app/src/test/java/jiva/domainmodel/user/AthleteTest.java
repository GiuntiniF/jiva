package jiva.domainmodel.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.valuetype.Weight;
import jiva.domainmodel.valuetype.WeightMeasureUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Le regole comuni a tutti gli utenti sono in {@link UserTest}. */
class AthleteTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);
    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 5, 10);
    private static final String HASH = "hash-della-password";

    private static Athlete newAthlete() {
        return new Athlete("Luca", "Bianchi", "luca.bianchi@example.com", HASH);
    }

    private static Athlete saved(LocalDate birthDate, Double height, Weight weight) {
        return Athlete.reconstitute(UuidV7.generate(), "Luca", "Bianchi", "luca.bianchi@example.com", HASH,
                WeightMeasureUnit.KG, birthDate, height, weight);
    }

    // --- Creazione (PT-02) ---

    @Test
    void unNuovoAtletaNonHaIDatiFisici() {
        Athlete athlete = newAthlete();

        assertEquals(Optional.empty(), athlete.getBirthDate());
        assertEquals(Optional.empty(), athlete.getHeight());
        assertEquals(Optional.empty(), athlete.getWeight());
    }

    @Test
    void unNuovoAtletaRispettaLeRegoleDiUser() {
        assertEquals(WeightMeasureUnit.KG, newAthlete().getPreferredWeightUnit());
        assertThrows(DomainRuleException.class,
                () -> new Athlete("Luca", "Bianchi", "luca.bianchi", HASH));
    }

    // --- Dati anagrafici e fisici (A-01, A-04) ---

    @Test
    void lAtletaInserisceIPropriDati() {
        Athlete athlete = newAthlete();

        athlete.setBirthDate(BIRTH_DATE, TODAY);
        athlete.setHeight(180.0);
        athlete.setWeight(new Weight(75.5));

        assertEquals(Optional.of(BIRTH_DATE), athlete.getBirthDate());
        assertEquals(Optional.of(180.0), athlete.getHeight());
        assertEquals(Optional.of(new Weight(75.5)), athlete.getWeight());
    }

    @Test
    void unaDataDiNascitaFuturaNonÈValida() {
        // A-01, flusso 5a, e A-04, flusso 7a.
        Athlete athlete = newAthlete();

        assertThrows(DomainRuleException.class, () -> athlete.setBirthDate(TODAY.plusDays(1), TODAY));
        assertEquals(Optional.empty(), athlete.getBirthDate());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void unAltezzaNonPositivaONonFinitaNonÈValida(double height) {
        // A-01, flusso 5a, e A-04, flusso 7a.
        Athlete athlete = newAthlete();

        assertThrows(DomainRuleException.class, () -> athlete.setHeight(height));
        assertEquals(Optional.empty(), athlete.getHeight());
    }

    @Test
    void unPesoCorporeoZeroNonÈValido() {
        // Weight accetta lo zero per gli esercizi a corpo libero, il peso dell'atleta no.
        Athlete athlete = newAthlete();

        assertThrows(DomainRuleException.class, () -> athlete.setWeight(new Weight(0.0)));
        assertEquals(Optional.empty(), athlete.getWeight());
    }

    @Test
    void iDatiInseritiNonPossonoEssereNull() {
        Athlete athlete = newAthlete();

        assertThrows(NullPointerException.class, () -> athlete.setBirthDate(null, TODAY));
        assertThrows(NullPointerException.class, () -> athlete.setBirthDate(BIRTH_DATE, null));
        assertThrows(NullPointerException.class, () -> athlete.setWeight(null));
    }

    // --- isProfileComplete ---

    @Test
    void ilProfiloDiUnNuovoAtletaÈIncompleto() {
        assertFalse(newAthlete().isProfileComplete());
    }

    @Test
    void ilProfiloÈCompletoConTuttiIDati() {
        assertTrue(saved(BIRTH_DATE, 180.0, new Weight(75.5)).isProfileComplete());
    }

    @Test
    void ilProfiloÈIncompletoSeMancaUnDato() {
        assertFalse(saved(null, 180.0, new Weight(75.5)).isProfileComplete());
        assertFalse(saved(BIRTH_DATE, null, new Weight(75.5)).isProfileComplete());
        assertFalse(saved(BIRTH_DATE, 180.0, null).isProfileComplete());
    }

    // --- getAge ---

    @ParameterizedTest
    @CsvSource({
        "2000-05-10, 2026-05-09, 25", // il giorno prima del compleanno
        "2000-05-10, 2026-05-10, 26", // il giorno del compleanno
        "2000-02-29, 2026-02-28, 25", // nato il 29 febbraio, anno non bisestile
        "2000-02-29, 2026-03-01, 26",
        "2026-12-23, 2026-12-23, 0"
    })
    void lEtàÈIlNumeroDiAnniCompiuti(LocalDate birthDate, LocalDate today, int age) {
        assertEquals(age, saved(birthDate, 180.0, new Weight(75.5)).getAge(today));
    }

    @Test
    void lEtàRichiedeLaDataDiNascita() {
        // Chi chiama controlla prima il profilo: qui è un errore di programmazione (ADR-0011).
        assertThrows(IllegalStateException.class, () -> newAthlete().getAge(TODAY));
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        Athlete athlete = Athlete.reconstitute(id, "Luca", "Bianchi", "luca.bianchi@example.com", HASH,
                WeightMeasureUnit.LB, BIRTH_DATE, 180.0, new Weight(75.5));

        assertEquals(id, athlete.getId());
        assertEquals("Luca", athlete.getFirstName());
        assertEquals("Bianchi", athlete.getLastName());
        assertEquals("luca.bianchi@example.com", athlete.getEmail());
        assertEquals(HASH, athlete.getHashedPassword());
        assertEquals(WeightMeasureUnit.LB, athlete.getPreferredWeightUnit());
        assertEquals(Optional.of(BIRTH_DATE), athlete.getBirthDate());
        assertEquals(Optional.of(180.0), athlete.getHeight());
        assertEquals(Optional.of(new Weight(75.5)), athlete.getWeight());
    }

    @Test
    void reconstituteNonRiapplicaLeRegole() {
        // ADR-0010.
        Athlete athlete = saved(BIRTH_DATE, 0.0, new Weight(0.0));

        assertEquals(Optional.of(0.0), athlete.getHeight());
        assertEquals(Optional.of(new Weight(0.0)), athlete.getWeight());
    }
}
