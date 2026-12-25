package jiva.domainmodel.gym;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.valuetype.Address;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GymTest {

    private static final String NAME = "Palestra Centrale";
    private static final Address ADDRESS = new Address("Via Roma 1", "Firenze", "50123");
    private static final String PHONE = "055 1234567";

    private static Gym newGym() {
        return new Gym(NAME, ADDRESS, PHONE);
    }

    // --- Creazione (PT-12) ---

    @Test
    void unaNuovaPalestraHaIDatiInseriti() {
        Gym gym = newGym();

        assertEquals(7, gym.getId().version());
        assertEquals(NAME, gym.getName());
        assertEquals(ADDRESS, gym.getAddress());
        assertEquals(PHONE, gym.getPhone());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void ilNomeVuotoNonÈValido(String name) {
        // PT-12, flusso 6a.
        assertThrows(DomainRuleException.class, () -> new Gym(name, ADDRESS, PHONE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void unIndirizzoIncompletoNonÈValido(String empty) {
        // PT-12, flusso 6a.
        assertThrows(DomainRuleException.class,
                () -> new Gym(NAME, new Address(empty, "Firenze", "50123"), PHONE));
        assertThrows(DomainRuleException.class,
                () -> new Gym(NAME, new Address("Via Roma 1", empty, "50123"), PHONE));
        assertThrows(DomainRuleException.class,
                () -> new Gym(NAME, new Address("Via Roma 1", "Firenze", empty), PHONE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void ilTelefonoVuotoNonÈValido(String phone) {
        // PT-12, flusso 6a.
        assertThrows(DomainRuleException.class, () -> new Gym(NAME, ADDRESS, phone));
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        assertThrows(NullPointerException.class, () -> new Gym(null, ADDRESS, PHONE));
        assertThrows(NullPointerException.class, () -> new Gym(NAME, null, PHONE));
        assertThrows(NullPointerException.class, () -> new Gym(NAME, ADDRESS, null));
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        Gym gym = Gym.reconstitute(id, NAME, ADDRESS, PHONE);

        assertEquals(id, gym.getId());
        assertEquals(NAME, gym.getName());
        assertEquals(ADDRESS, gym.getAddress());
        assertEquals(PHONE, gym.getPhone());
    }

    @Test
    void reconstituteNonRiapplicaLeRegoleDiCreazione() {
        // ADR-0010: un dato già salvato si legge anche se oggi non supera i controlli.
        Address incomplete = new Address("", "Firenze", "50123");

        Gym gym = Gym.reconstitute(UuidV7.generate(), "", incomplete, "");

        assertEquals("", gym.getName());
        assertEquals(incomplete, gym.getAddress());
        assertEquals("", gym.getPhone());
    }

    // --- Uguaglianza ---

    @Test
    void duePalestreSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        Gym first = Gym.reconstitute(id, NAME, ADDRESS, PHONE);
        Gym second = Gym.reconstitute(id, "Palestra Nuova", new Address("Via Milano 2", "Prato", "59100"), "0574 000000");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newGym(), newGym());
    }
}
