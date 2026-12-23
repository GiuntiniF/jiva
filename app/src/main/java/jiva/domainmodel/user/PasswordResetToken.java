package jiva.domainmodel.user;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.shared.UuidV7;

/**
 * Token del link di reimpostazione della password (U-02).
 *
 * <p>Il token vale un'ora dalla richiesta e si usa una volta sola. La classe
 * contiene solo l'impronta del token, mai il token in chiaro.
 */
public class PasswordResetToken {

    private static final Duration VALIDITY = Duration.ofHours(1);

    private final UUID id;
    private final User user;
    private final String tokenHash;
    private final LocalDateTime expiresAt;
    private LocalDateTime usedAt;

    /**
     * Crea un token nuovo, che scade un'ora dopo la richiesta.
     *
     * @param user l'utente che ha chiesto il recupero della password
     * @param tokenHash l'impronta del token
     * @param requestedAt l'ora della richiesta
     */
    public PasswordResetToken(User user, String tokenHash, LocalDateTime requestedAt) {
        this(UuidV7.generate(), user, tokenHash,
                Objects.requireNonNull(requestedAt, "requestedAt").plus(VALIDITY), null);
    }

    private PasswordResetToken(UUID id, User user, String tokenHash, LocalDateTime expiresAt,
            LocalDateTime usedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.user = Objects.requireNonNull(user, "user");
        this.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt");
        this.usedAt = usedAt;
    }

    /**
     * Ricostruisce un token già salvato, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     *
     * @param usedAt l'ora di uso, {@code null} se il token non è usato
     */
    public static PasswordResetToken reconstitute(UUID id, User user, String tokenHash,
            LocalDateTime expiresAt, LocalDateTime usedAt) {
        return new PasswordResetToken(id, user, tokenHash, expiresAt, usedAt);
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /**
     * @return l'ora di uso, se il token è usato
     */
    public Optional<LocalDateTime> getUsedAt() {
        return Optional.ofNullable(usedAt);
    }

    /**
     * Dice se il token si può ancora usare: non è usato e non è scaduto.
     * L'istante della scadenza è compreso.
     *
     * @param now l'ora corrente
     * @return {@code true} se il token è attivo
     */
    public boolean isActive(LocalDateTime now) {
        Objects.requireNonNull(now, "now");
        return !isUsed() && !now.isAfter(expiresAt);
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    /**
     * Segna il token come usato (U-02, passo 9).
     *
     * @param now l'ora corrente
     * @throws DomainRuleException se il token è già usato o è scaduto
     */
    public void markUsed(LocalDateTime now) {
        if (!isActive(now)) {
            throw new DomainRuleException("Link non valido o scaduto.");
        }
        this.usedAt = now;
    }

    /** Due token sono uguali se hanno lo stesso id. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof PasswordResetToken token && id.equals(token.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
