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
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.user.PT;
import jiva.domainmodel.valuetype.Address;
import org.junit.jupiter.api.Test;

class StaffAssignmentTest {

    private static final LocalDate START = LocalDate.of(2026, 9, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 23);

    private final PT pt = new PT("Anna", "Rossi", "anna.rossi@example.com", "hash");
    private final Gym gym = new Gym("Palestra Centrale", new Address("Via Roma 1", "Firenze", "50123"), "055 1234567");

    private StaffAssignment newAssignment() {
        return new StaffAssignment(pt, gym, START);
    }

    // --- Creazione (PT-13) ---

    @Test
    void unaNuovaAssociazioneNonHaLaDataDiFine() {
        StaffAssignment assignment = newAssignment();

        assertEquals(7, assignment.getId().version());
        assertSame(pt, assignment.getPT());
        assertSame(gym, assignment.getGym());
        assertEquals(START, assignment.getStartDate());
        assertEquals(Optional.empty(), assignment.getEndDate());
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        assertThrows(NullPointerException.class, () -> new StaffAssignment(null, gym, START));
        assertThrows(NullPointerException.class, () -> new StaffAssignment(pt, null, START));
        assertThrows(NullPointerException.class, () -> new StaffAssignment(pt, gym, null));
    }

    // --- isActive ---

    @Test
    void lAssociazioneSenzaDataDiFineÈAttivaDalGiornoDiInizio() {
        // PT-13: il PT può indicare una data di inizio futura.
        StaffAssignment assignment = newAssignment();

        assertFalse(assignment.isActive(START.minusDays(1)));
        assertTrue(assignment.isActive(START));
        assertTrue(assignment.isActive(START.plusYears(5)));
    }

    @Test
    void lAssociazioneNonÈPiùAttivaDalGiornoDiFine() {
        // PT-15: la data di fine è la data odierna e l'associazione risulta subito terminata.
        StaffAssignment assignment = newAssignment();

        assignment.setEndDate(END);

        assertTrue(assignment.isActive(END.minusDays(1)));
        assertFalse(assignment.isActive(END));
        assertFalse(assignment.isActive(END.plusDays(1)));
    }

    @Test
    void isActiveRichiedeLaDataOdierna() {
        StaffAssignment assignment = newAssignment();

        assertThrows(NullPointerException.class, () -> assignment.isActive(null));
    }

    // --- Cessazione (PT-15) ---

    @Test
    void ilPTPuòTerminareLAssociazioneNelGiornoDiInizio() {
        StaffAssignment assignment = newAssignment();

        assignment.setEndDate(START);

        assertEquals(Optional.of(START), assignment.getEndDate());
        assertFalse(assignment.isActive(START));
    }

    @Test
    void laDataDiFineNonPuòPrecedereLInizio() {
        StaffAssignment assignment = newAssignment();

        assertThrows(DomainRuleException.class, () -> assignment.setEndDate(START.minusDays(1)));
        assertEquals(Optional.empty(), assignment.getEndDate());
    }

    @Test
    void laDataDiFineNonPuòEssereNull() {
        // La cessazione non è reversibile (PT-15, passo 4).
        StaffAssignment assignment = newAssignment();
        assignment.setEndDate(END);

        assertThrows(NullPointerException.class, () -> assignment.setEndDate(null));
        assertEquals(Optional.of(END), assignment.getEndDate());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        StaffAssignment assignment = StaffAssignment.reconstitute(id, pt, gym, START, END);

        assertEquals(id, assignment.getId());
        assertSame(pt, assignment.getPT());
        assertSame(gym, assignment.getGym());
        assertEquals(START, assignment.getStartDate());
        assertEquals(Optional.of(END), assignment.getEndDate());
    }

    @Test
    void reconstituteAccettaUnAssociazioneSenzaDataDiFine() {
        StaffAssignment assignment = StaffAssignment.reconstitute(UuidV7.generate(), pt, gym, START, null);

        assertEquals(Optional.empty(), assignment.getEndDate());
        assertTrue(assignment.isActive(END));
    }

    // --- Uguaglianza ---

    @Test
    void dueAssociazioniSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        StaffAssignment first = StaffAssignment.reconstitute(id, pt, gym, START, null);
        StaffAssignment second = StaffAssignment.reconstitute(id, pt, gym, START, END);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newAssignment(), newAssignment());
    }
}
