package jiva.domainmodel.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;
import org.junit.jupiter.api.Test;

class PasswordResetTokenTest {

    private static final LocalDateTime REQUESTED_AT = LocalDateTime.of(2026, 12, 23, 10, 0);
    private static final LocalDateTime EXPIRES_AT = LocalDateTime.of(2026, 12, 23, 11, 0);
    private static final LocalDateTime USED_AT = LocalDateTime.of(2026, 12, 23, 10, 20);
    private static final String TOKEN_HASH = "hash-del-token";

    private final User user = new PT("Anna", "Rossi", "anna.rossi@example.com", "hash");

    private PasswordResetToken newToken() {
        return new PasswordResetToken(user, TOKEN_HASH, REQUESTED_AT);
    }

    // --- Creazione (U-02, passo 4) ---

    @Test
    void unNuovoTokenNonÈUsato() {
        PasswordResetToken token = newToken();

        assertEquals(7, token.getId().version());
        assertSame(user, token.getUser());
        assertEquals(TOKEN_HASH, token.getTokenHash());
        assertFalse(token.isUsed());
        assertEquals(Optional.empty(), token.getUsedAt());
    }

    @Test
    void ilTokenScadeUnOraDopoLaRichiesta() {
        assertEquals(EXPIRES_AT, newToken().getExpiresAt());
    }

    @Test
    void tuttiIDatiSonoObbligatori() {
        assertThrows(NullPointerException.class, () -> new PasswordResetToken(null, TOKEN_HASH, REQUESTED_AT));
        assertThrows(NullPointerException.class, () -> new PasswordResetToken(user, null, REQUESTED_AT));
        assertThrows(NullPointerException.class, () -> new PasswordResetToken(user, TOKEN_HASH, null));
    }

    // --- isActive ---

    @Test
    void ilTokenÈAttivoFinoAllaScadenzaCompresa() {
        PasswordResetToken token = newToken();

        assertTrue(token.isActive(REQUESTED_AT));
        assertTrue(token.isActive(EXPIRES_AT));
        assertFalse(token.isActive(EXPIRES_AT.plusNanos(1)));
    }

    @Test
    void unTokenUsatoNonÈPiùAttivo() {
        PasswordResetToken token = newToken();

        token.markUsed(USED_AT);

        assertFalse(token.isActive(USED_AT));
        assertFalse(token.isActive(USED_AT.plusMinutes(1)));
    }

    @Test
    void isActiveRichiedeLOraCorrente() {
        PasswordResetToken token = newToken();

        assertThrows(NullPointerException.class, () -> token.isActive(null));
    }

    // --- markUsed (U-02, passo 9) ---

    @Test
    void markUsedRegistraLOraDiUso() {
        PasswordResetToken token = newToken();

        token.markUsed(USED_AT);

        assertTrue(token.isUsed());
        assertEquals(Optional.of(USED_AT), token.getUsedAt());
    }

    @Test
    void unTokenSiUsaUnaVoltaSola() {
        // U-02, flusso 9b.
        PasswordResetToken token = newToken();
        token.markUsed(USED_AT);

        assertThrows(DomainRuleException.class, () -> token.markUsed(USED_AT.plusMinutes(1)));
        assertEquals(Optional.of(USED_AT), token.getUsedAt());
    }

    @Test
    void unTokenScadutoNonSiPuòUsare() {
        // U-02, flusso 9b.
        PasswordResetToken token = newToken();

        assertThrows(DomainRuleException.class, () -> token.markUsed(EXPIRES_AT.plusNanos(1)));
        assertFalse(token.isUsed());
    }

    @Test
    void markUsedRichiedeLOraCorrente() {
        PasswordResetToken token = newToken();

        assertThrows(NullPointerException.class, () -> token.markUsed(null));
        assertFalse(token.isUsed());
    }

    // --- reconstitute ---

    @Test
    void reconstituteUsaIDatiSalvati() {
        UUID id = UuidV7.generate();

        PasswordResetToken token = PasswordResetToken.reconstitute(id, user, TOKEN_HASH, EXPIRES_AT, USED_AT);

        assertEquals(id, token.getId());
        assertSame(user, token.getUser());
        assertEquals(TOKEN_HASH, token.getTokenHash());
        assertEquals(EXPIRES_AT, token.getExpiresAt());
        assertTrue(token.isUsed());
        assertEquals(Optional.of(USED_AT), token.getUsedAt());
    }

    @Test
    void reconstituteAccettaUnTokenNonUsato() {
        PasswordResetToken token =
                PasswordResetToken.reconstitute(UuidV7.generate(), user, TOKEN_HASH, EXPIRES_AT, null);

        assertFalse(token.isUsed());
        assertTrue(token.isActive(EXPIRES_AT));
    }

    // --- Uguaglianza ---

    @Test
    void dueTokenSonoUgualiSeHannoLoStessoId() {
        UUID id = UuidV7.generate();
        PasswordResetToken first = PasswordResetToken.reconstitute(id, user, TOKEN_HASH, EXPIRES_AT, null);
        PasswordResetToken second = PasswordResetToken.reconstitute(id, user, TOKEN_HASH, EXPIRES_AT, USED_AT);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(newToken(), newToken());
    }
}
