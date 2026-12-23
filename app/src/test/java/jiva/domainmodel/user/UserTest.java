package jiva.domainmodel.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.valuetype.WeightMeasureUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** {@code User} è astratta: i test usano {@code PT}, che non aggiunge né attributi né regole. */
class UserTest {

    private static final String HASH = "hash-della-password";

    private static PT newPT() {
        return new PT("Anna", "Rossi", "anna.rossi@example.com", HASH);
    }

    // --- Creazione ---

    @Test
    void unNuovoUtenteHaIDatiInseriti() {
        User user = newPT();

        assertEquals("Anna", user.getFirstName());
        assertEquals("Rossi", user.getLastName());
        assertEquals("anna.rossi@example.com", user.getEmail());
        assertEquals(HASH, user.getHashedPassword());
    }

    @Test
    void unNuovoUtenteHaUnIdVersione7() {
        assertEquals(7, newPT().getId().version());
    }

    @Test
    void unNuovoUtenteUsaIChilogrammi() {
        // U-03, Nota 1.
        assertEquals(WeightMeasureUnit.KG, newPT().getPreferredWeightUnit());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void ilNomeVuotoNonÈValido(String firstName) {
        // PT-01, flusso 5b.
        assertThrows(DomainRuleException.class,
                () -> new PT(firstName, "Rossi", "anna.rossi@example.com", HASH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void ilCognomeVuotoNonÈValido(String lastName) {
        // PT-01, flusso 5b.
        assertThrows(DomainRuleException.class,
                () -> new PT("Anna", lastName, "anna.rossi@example.com", HASH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "anna.rossi", "@example.com", "anna@", "anna@@example.com", "anna rossi@example.com"})
    void unEmailInFormatoNonValidoNonÈAccettata(String email) {
        // PT-01, flusso 5b, e PT-02, flusso 5b.
        assertThrows(DomainRuleException.class, () -> new PT("Anna", "Rossi", email, HASH));
    }

    @Test
    void lEmailÈSalvataInMinuscolo() {
        // L'email è univoca senza distinguere le maiuscole dalle minuscole.
        User user = new PT("Anna", "Rossi", "Anna.Rossi@Example.COM", HASH);

        assertEquals("anna.rossi@example.com", user.getEmail());
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        String email = "anna.rossi@example.com";

        assertThrows(NullPointerException.class, () -> new PT(null, "Rossi", email, HASH));
        assertThrows(NullPointerException.class, () -> new PT("Anna", null, email, HASH));
        assertThrows(NullPointerException.class, () -> new PT("Anna", "Rossi", null, HASH));
        assertThrows(NullPointerException.class, () -> new PT("Anna", "Rossi", email, null));
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        User user = PT.reconstitute(id, "Anna", "Rossi", "anna.rossi@example.com", HASH, WeightMeasureUnit.LB);

        assertEquals(id, user.getId());
        assertEquals("Anna", user.getFirstName());
        assertEquals("Rossi", user.getLastName());
        assertEquals("anna.rossi@example.com", user.getEmail());
        assertEquals(HASH, user.getHashedPassword());
        assertEquals(WeightMeasureUnit.LB, user.getPreferredWeightUnit());
    }

    @Test
    void reconstituteNonRiapplicaLeRegoleDiCreazione() {
        // ADR-0010: un dato già salvato si legge anche se oggi non supera i controlli.
        User user = PT.reconstitute(UuidV7.generate(), "", "Rossi", "anna.rossi", HASH, WeightMeasureUnit.KG);

        assertEquals("", user.getFirstName());
        assertEquals("anna.rossi", user.getEmail());
    }

    // --- Unità di misura preferita (U-03) ---

    @Test
    void lUtentePuòCambiareLUnitàDiMisura() {
        User user = newPT();

        user.setPreferredWeightUnit(WeightMeasureUnit.LB);

        assertEquals(WeightMeasureUnit.LB, user.getPreferredWeightUnit());
    }

    @Test
    void lUnitàDiMisuraÈObbligatoria() {
        User user = newPT();

        assertThrows(NullPointerException.class, () -> user.setPreferredWeightUnit(null));
        assertEquals(WeightMeasureUnit.KG, user.getPreferredWeightUnit());
    }

    // --- Password (U-02, A-01) ---

    @Test
    void lUtentePuòSostituireLImprontaDellaPassword() {
        User user = newPT();

        user.setHashedPassword("nuovo-hash");

        assertEquals("nuovo-hash", user.getHashedPassword());
    }

    @Test
    void lImprontaDellaPasswordÈObbligatoria() {
        User user = newPT();

        assertThrows(NullPointerException.class, () -> user.setHashedPassword(null));
        assertEquals(HASH, user.getHashedPassword());
    }

    // --- Uguaglianza ---

    @Test
    void dueUtentiConLoStessoIdSonoUguali() {
        UUID id = UuidV7.generate();
        User first = PT.reconstitute(id, "Anna", "Rossi", "anna.rossi@example.com", HASH, WeightMeasureUnit.KG);
        User second = PT.reconstitute(id, "Anna", "Bianchi", "anna.bianchi@example.com", "altro", WeightMeasureUnit.LB);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void dueUtentiConGliStessiDatiMaIdDiversoSonoDiversi() {
        assertNotEquals(newPT(), newPT());
    }
}
