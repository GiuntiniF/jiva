package jiva.domainmodel.coaching;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.gym.Gym;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import jiva.domainmodel.user.Athlete;
import jiva.domainmodel.user.PT;
import jiva.domainmodel.valuetype.Address;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AppointmentTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 10, 9, 0);
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2027, 1, 15, 18, 30);
    private static final String REASON = "Vorrei rivedere la tecnica dello squat.";
    private static final String REJECTION_REASON = "Quel giorno non sono in palestra.";

    private final Athlete athlete = new Athlete("Luca", "Bianchi", "luca.bianchi@example.com", "hash");
    private final PT pt = new PT("Anna", "Rossi", "anna.rossi@example.com", "hash");
    private final Gym gym = new Gym("Palestra Centrale", new Address("Via Roma 1", "Firenze", "50123"), "055 1234567");

    private Appointment newAppointment() {
        return new Appointment(athlete, pt, gym, DATE_TIME, REASON, NOW);
    }

    private Appointment confirmedAppointment() {
        return Appointment.reconstitute(UuidV7.generate(), athlete, pt, gym, DATE_TIME, REASON,
                BookingStatus.CONFIRMED, null);
    }

    private Appointment rejectedAppointment() {
        return Appointment.reconstitute(UuidV7.generate(), athlete, pt, gym, DATE_TIME, REASON,
                BookingStatus.REJECTED, REJECTION_REASON);
    }

    // --- Creazione (A-02) ---

    @Test
    void unaNuovaRichiestaÈInAttesa() {
        // A-02, passi 4 e 7, e postcondizione: la richiesta è in attesa di conferma dal PT.
        Appointment appointment = newAppointment();

        assertEquals(7, appointment.getId().version());
        assertSame(athlete, appointment.getAthlete());
        assertSame(pt, appointment.getPT());
        assertEquals(Optional.of(gym), appointment.getGym());
        assertEquals(DATE_TIME, appointment.getDateTime());
        assertEquals(REASON, appointment.getReason());
        assertEquals(BookingStatus.PENDING, appointment.getStatus());
        assertEquals(Optional.empty(), appointment.getRejectionReason());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void laMotivazioneDellaRichiestaNonPuòEssereVuota(String reason) {
        // A-02, passi 4 e 6: la motivazione è un dato necessario e il sistema verifica i dati.
        assertThrows(DomainRuleException.class,
                () -> new Appointment(athlete, pt, gym, DATE_TIME, reason, NOW));
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        // A-02, passo 4 (palestra, data e ora, motivazione) e precondizione (un PT segue l'atleta).
        assertThrows(NullPointerException.class, () -> new Appointment(null, pt, gym, DATE_TIME, REASON, NOW));
        assertThrows(NullPointerException.class, () -> new Appointment(athlete, null, gym, DATE_TIME, REASON, NOW));
        assertThrows(NullPointerException.class, () -> new Appointment(athlete, pt, null, DATE_TIME, REASON, NOW));
        assertThrows(NullPointerException.class, () -> new Appointment(athlete, pt, gym, null, REASON, NOW));
        assertThrows(NullPointerException.class, () -> new Appointment(athlete, pt, gym, DATE_TIME, null, NOW));
        assertThrows(NullPointerException.class, () -> new Appointment(athlete, pt, gym, DATE_TIME, REASON, null));
    }

    @Test
    void laDataDellAppuntamentoDeveEssereNelFuturo() {
        // A-02, passo 6: il sistema verifica i dati. ADR-0010: controllo "data nel futuro".
        assertThrows(DomainRuleException.class,
                () -> new Appointment(athlete, pt, gym, NOW.minusMinutes(1), REASON, NOW));
        assertThrows(DomainRuleException.class,
                () -> new Appointment(athlete, pt, gym, NOW, REASON, NOW));

        Appointment appointment = new Appointment(athlete, pt, gym, NOW.plusMinutes(1), REASON, NOW);

        assertEquals(NOW.plusMinutes(1), appointment.getDateTime());
    }

    // --- Conferma (PT-06, passi 4 e 5) ---

    @Test
    void ilPTConfermaUnaRichiestaInAttesa() {
        // PT-06, passo 5.
        Appointment appointment = newAppointment();

        appointment.confirm();

        assertEquals(BookingStatus.CONFIRMED, appointment.getStatus());
        assertEquals(Optional.empty(), appointment.getRejectionReason());
    }

    @Test
    void unAppuntamentoConfermatoNonSiConfermaDiNuovo() {
        // PT-06, precondizione: la richiesta è in attesa di conferma o rifiuto.
        Appointment appointment = confirmedAppointment();

        assertThrows(DomainRuleException.class, appointment::confirm);
        assertEquals(BookingStatus.CONFIRMED, appointment.getStatus());
    }

    @Test
    void unaRichiestaRifiutataNonSiPuòConfermare() {
        // PT-06, precondizione.
        Appointment appointment = rejectedAppointment();

        assertThrows(DomainRuleException.class, appointment::confirm);
        assertEquals(BookingStatus.REJECTED, appointment.getStatus());
        assertEquals(Optional.of(REJECTION_REASON), appointment.getRejectionReason());
    }

    // --- Rifiuto (PT-06, flusso 4a) ---

    @Test
    void ilPTRifiutaUnaRichiestaInAttesaConUnaMotivazione() {
        // PT-06, flusso 4a.
        Appointment appointment = newAppointment();

        appointment.reject(REJECTION_REASON);

        assertEquals(BookingStatus.REJECTED, appointment.getStatus());
        assertEquals(Optional.of(REJECTION_REASON), appointment.getRejectionReason());
        assertEquals(REASON, appointment.getReason());
    }

    @Test
    void unAppuntamentoConfermatoNonSiPuòRifiutare() {
        // PT-06, precondizione.
        Appointment appointment = confirmedAppointment();

        assertThrows(DomainRuleException.class, () -> appointment.reject(REJECTION_REASON));
        assertEquals(BookingStatus.CONFIRMED, appointment.getStatus());
        assertEquals(Optional.empty(), appointment.getRejectionReason());
    }

    @Test
    void unaRichiestaRifiutataNonSiRifiutaDiNuovo() {
        // PT-06, precondizione. La prima motivazione resta invariata.
        Appointment appointment = rejectedAppointment();

        assertThrows(DomainRuleException.class, () -> appointment.reject("Altra motivazione."));
        assertEquals(BookingStatus.REJECTED, appointment.getStatus());
        assertEquals(Optional.of(REJECTION_REASON), appointment.getRejectionReason());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void laMotivazioneDelRifiutoNonPuòEssereVuota(String rejectionReason) {
        // PT-06, flusso 4a: il form chiede la motivazione. La richiesta resta in attesa.
        Appointment appointment = newAppointment();

        assertThrows(DomainRuleException.class, () -> appointment.reject(rejectionReason));
        assertEquals(BookingStatus.PENDING, appointment.getStatus());
        assertEquals(Optional.empty(), appointment.getRejectionReason());
    }

    @Test
    void laMotivazioneDelRifiutoNonPuòEssereNull() {
        // Nel modello il parametro di reject non è facoltativo.
        Appointment appointment = newAppointment();

        assertThrows(NullPointerException.class, () -> appointment.reject(null));
        assertEquals(BookingStatus.PENDING, appointment.getStatus());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        Appointment appointment = Appointment.reconstitute(id, athlete, pt, gym, DATE_TIME, REASON,
                BookingStatus.REJECTED, REJECTION_REASON);

        assertEquals(id, appointment.getId());
        assertSame(athlete, appointment.getAthlete());
        assertSame(pt, appointment.getPT());
        assertEquals(Optional.of(gym), appointment.getGym());
        assertEquals(DATE_TIME, appointment.getDateTime());
        assertEquals(REASON, appointment.getReason());
        assertEquals(BookingStatus.REJECTED, appointment.getStatus());
        assertEquals(Optional.of(REJECTION_REASON), appointment.getRejectionReason());
    }

    @Test
    void reconstituteNonRiapplicaLeRegoleDiCreazione() {
        // ADR-0010. A-05 e PT-07, passo 2: gli elenchi mostrano anche gli appuntamenti passati.
        LocalDateTime past = LocalDateTime.of(2020, 3, 2, 9, 0);

        Appointment appointment = Appointment.reconstitute(UuidV7.generate(), athlete, pt, gym, past, "",
                BookingStatus.CONFIRMED, null);

        assertEquals(past, appointment.getDateTime());
        assertEquals("", appointment.getReason());
        assertEquals(BookingStatus.CONFIRMED, appointment.getStatus());
    }

    @Test
    void reconstituteAccettaUnAppuntamentoSenzaPalestra() {
        // Nel modello la palestra è facoltativa ([0..1]). A-02, passo 4, la chiede solo alla creazione.
        Appointment appointment = Appointment.reconstitute(UuidV7.generate(), athlete, pt, null, DATE_TIME, REASON,
                BookingStatus.CONFIRMED, null);

        assertEquals(Optional.empty(), appointment.getGym());
    }

    @Test
    void unaRichiestaRilettaInAttesaSiPuòConfermare() {
        // PT-06, passi 2–5: il PT risponde a una richiesta già salvata.
        Appointment appointment = Appointment.reconstitute(UuidV7.generate(), athlete, pt, gym, DATE_TIME, REASON,
                BookingStatus.PENDING, null);

        appointment.confirm();

        assertEquals(BookingStatus.CONFIRMED, appointment.getStatus());
    }

    // --- Uguaglianza ---

    @Test
    void dueAppuntamentiSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        Appointment first = Appointment.reconstitute(id, athlete, pt, gym, DATE_TIME, REASON,
                BookingStatus.PENDING, null);
        Appointment second = Appointment.reconstitute(id, athlete, pt, gym, DATE_TIME, REASON,
                BookingStatus.CONFIRMED, null);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newAppointment(), newAppointment());
    }
}
