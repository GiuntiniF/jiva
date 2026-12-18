package jiva.domainmodel.shared;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Genera gli id delle entità come UUID versione 7 (ADR-0009, RFC 9562).
 *
 * <p>I 48 bit più alti contengono l'istante della generazione in
 * millisecondi, quindi gli id generati in millisecondi diversi crescono nel
 * tempo. Gli altri bit, tranne la versione e la variante, sono casuali. Due
 * id generati nello stesso millisecondo non hanno un ordine garantito.
 */
public final class UuidV7 {

    private static final SecureRandom RANDOM = new SecureRandom();

    private UuidV7() {
    }

    /**
     * Genera un nuovo id.
     *
     * @return un UUID versione 7, variante 10xx (RFC 9562, sezione 4.1)
     */
    public static UUID generate() {
        long timestamp = System.currentTimeMillis();
        long randA = RANDOM.nextLong();
        long randB = RANDOM.nextLong();

        // unix_ts_ms (48 bit) | ver = 7 (4 bit) | rand_a (12 bit)
        long msb = (timestamp << 16) | 0x7000L | (randA & 0x0FFFL);
        // var = 10 (2 bit) | rand_b (62 bit)
        long lsb = (randB & 0x3FFF_FFFF_FFFF_FFFFL) | 0x8000_0000_0000_0000L;
        return new UUID(msb, lsb);
    }
}
