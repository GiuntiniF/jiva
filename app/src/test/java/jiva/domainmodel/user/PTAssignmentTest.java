package jiva.domainmodel.user;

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
import org.junit.jupiter.api.Test;

class PTAssignmentTest {

    private static final LocalDate START = LocalDate.of(2026, 9, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 23);

    private final PT pt = new PT("Anna", "Rossi", "anna.rossi@example.com", "hash");
    private final Athlete athlete = new Athlete("Luca", "Bianchi", "luca.bianchi@example.com", "hash");

    private PTAssignment newAssignment() {
        return new PTAssignment(pt, athlete, START);
    }

    // --- Creazione (PT-02) ---

    @Test
    void unNuovoRapportoNonHaLaDataDiFine() {
        PTAssignment assignment = newAssignment();

        assertEquals(7, assignment.getId().version());
        assertSame(pt, assignment.getPT());
        assertSame(athlete, assignment.getAthlete());
        assertEquals(START, assignment.getStartDate());
        assertEquals(Optional.empty(), assignment.getEndDate());
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        assertThrows(NullPointerException.class, () -> new PTAssignment(null, athlete, START));
        assertThrows(NullPointerException.class, () -> new PTAssignment(pt, null, START));
        assertThrows(NullPointerException.class, () -> new PTAssignment(pt, athlete, null));
    }

    // --- isActive ---

    @Test
    void ilRapportoSenzaDataDiFineÈAttivoDalGiornoDiInizio() {
        PTAssignment assignment = newAssignment();

        assertFalse(assignment.isActive(START.minusDays(1)));
        assertTrue(assignment.isActive(START));
        assertTrue(assignment.isActive(START.plusYears(5)));
    }

    @Test
    void ilRapportoNonÈPiùAttivoDalGiornoDiFine() {
        // PT-16: la data di fine è la data odierna e l'atleta sparisce subito dall'elenco del PT.
        PTAssignment assignment = newAssignment();

        assignment.setEndDate(END);

        assertTrue(assignment.isActive(END.minusDays(1)));
        assertFalse(assignment.isActive(END));
        assertFalse(assignment.isActive(END.plusDays(1)));
    }

    @Test
    void isActiveRichiedeLaDataOdierna() {
        PTAssignment assignment = newAssignment();

        assertThrows(NullPointerException.class, () -> assignment.isActive(null));
    }

    // --- Cessazione (PT-16) ---

    @Test
    void ilPTPuòTerminareIlRapportoNelGiornoDiInizio() {
        PTAssignment assignment = newAssignment();

        assignment.setEndDate(START);

        assertEquals(Optional.of(START), assignment.getEndDate());
        assertFalse(assignment.isActive(START));
    }

    @Test
    void laDataDiFineNonPuòPrecedereLInizio() {
        PTAssignment assignment = newAssignment();

        assertThrows(DomainRuleException.class, () -> assignment.setEndDate(START.minusDays(1)));
        assertEquals(Optional.empty(), assignment.getEndDate());
    }

    @Test
    void laDataDiFineNonPuòEssereNull() {
        // La cessazione non è reversibile (PT-16, passo 3).
        PTAssignment assignment = newAssignment();
        assignment.setEndDate(END);

        assertThrows(NullPointerException.class, () -> assignment.setEndDate(null));
        assertEquals(Optional.of(END), assignment.getEndDate());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        PTAssignment assignment = PTAssignment.reconstitute(id, pt, athlete, START, END);

        assertEquals(id, assignment.getId());
        assertSame(pt, assignment.getPT());
        assertSame(athlete, assignment.getAthlete());
        assertEquals(START, assignment.getStartDate());
        assertEquals(Optional.of(END), assignment.getEndDate());
    }

    @Test
    void reconstituteAccettaUnRapportoSenzaDataDiFine() {
        PTAssignment assignment = PTAssignment.reconstitute(UuidV7.generate(), pt, athlete, START, null);

        assertEquals(Optional.empty(), assignment.getEndDate());
        assertTrue(assignment.isActive(END));
    }

    // --- Uguaglianza ---

    @Test
    void dueRapportiSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        PTAssignment first = PTAssignment.reconstitute(id, pt, athlete, START, null);
        PTAssignment second = PTAssignment.reconstitute(id, pt, athlete, START, END);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newAssignment(), newAssignment());
    }
}
