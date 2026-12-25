package jiva.domainmodel.gym;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.user.Athlete;
import jiva.domainmodel.valuetype.Address;
import org.junit.jupiter.api.Test;

/** Nessun caso d'uso termina un'iscrizione: la data di fine arriva solo da {@code reconstitute}. */
class MembershipTest {

    private static final LocalDate START = LocalDate.of(2026, 9, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 23);

    private final Athlete athlete = new Athlete("Luca", "Bianchi", "luca.bianchi@example.com", "hash");
    private final Gym gym = new Gym("Palestra Centrale", new Address("Via Roma 1", "Firenze", "50123"), "055 1234567");

    private Membership newMembership() {
        return new Membership(athlete, gym, START);
    }

    // --- Creazione (PT-02) ---

    @Test
    void unaNuovaIscrizioneNonHaLaDataDiFine() {
        Membership membership = newMembership();

        assertEquals(7, membership.getId().version());
        assertSame(athlete, membership.getAthlete());
        assertSame(gym, membership.getGym());
        assertEquals(START, membership.getStartDate());
        assertEquals(Optional.empty(), membership.getEndDate());
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        assertThrows(NullPointerException.class, () -> new Membership(null, gym, START));
        assertThrows(NullPointerException.class, () -> new Membership(athlete, null, START));
        assertThrows(NullPointerException.class, () -> new Membership(athlete, gym, null));
    }

    // --- isActive ---

    @Test
    void lIscrizioneSenzaDataDiFineÈAttivaDalGiornoDiInizio() {
        Membership membership = newMembership();

        assertFalse(membership.isActive(START.minusDays(1)));
        assertTrue(membership.isActive(START));
        assertTrue(membership.isActive(START.plusYears(5)));
    }

    @Test
    void lIscrizioneNonÈPiùAttivaDalGiornoDiFine() {
        Membership membership = Membership.reconstitute(UuidV7.generate(), athlete, gym, START, END);

        assertTrue(membership.isActive(END.minusDays(1)));
        assertFalse(membership.isActive(END));
        assertFalse(membership.isActive(END.plusDays(1)));
    }

    @Test
    void isActiveRichiedeLaDataOdierna() {
        Membership membership = newMembership();

        assertThrows(NullPointerException.class, () -> membership.isActive(null));
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        Membership membership = Membership.reconstitute(id, athlete, gym, START, END);

        assertEquals(id, membership.getId());
        assertSame(athlete, membership.getAthlete());
        assertSame(gym, membership.getGym());
        assertEquals(START, membership.getStartDate());
        assertEquals(Optional.of(END), membership.getEndDate());
    }

    @Test
    void reconstituteAccettaUnIscrizioneSenzaDataDiFine() {
        Membership membership = Membership.reconstitute(UuidV7.generate(), athlete, gym, START, null);

        assertEquals(Optional.empty(), membership.getEndDate());
        assertTrue(membership.isActive(END));
    }

    // --- Uguaglianza ---

    @Test
    void dueIscrizioniSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        Membership first = Membership.reconstitute(id, athlete, gym, START, null);
        Membership second = Membership.reconstitute(id, athlete, gym, START, END);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newMembership(), newMembership());
    }
}
