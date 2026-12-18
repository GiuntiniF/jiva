package jiva.domainmodel.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class UuidV7Test {

    /** Il timestamp in millisecondi sta nei 48 bit più alti (RFC 9562, sezione 5.7). */
    private static long timestampOf(UUID id) {
        return id.getMostSignificantBits() >>> 16;
    }

    @Test
    void generaUnId() {
        assertNotNull(UuidV7.generate());
    }

    @Test
    void laVersioneÈ7() {
        assertEquals(7, UuidV7.generate().version());
    }

    @Test
    void laVarianteÈQuellaDiRfc9562() {
        // UUID.variant() restituisce 2 per la variante IETF (bit 10xx).
        assertEquals(2, UuidV7.generate().variant());
    }

    @Test
    void ilTimestampÈQuelloDellaGenerazione() {
        long before = System.currentTimeMillis();
        UUID id = UuidV7.generate();
        long after = System.currentTimeMillis();

        long timestamp = timestampOf(id);
        assertTrue(timestamp >= before && timestamp <= after,
                "timestamp " + timestamp + " fuori da [" + before + ", " + after + "]");
    }

    @Test
    void gliIdCresconoNelTempo() throws InterruptedException {
        UUID first = UuidV7.generate();
        Thread.sleep(2);
        UUID second = UuidV7.generate();

        // Confronto sulla forma testuale: l'ordine dei caratteri esadecimali è
        // l'ordine senza segno dei bit, lo stesso di PostgreSQL sul tipo UUID.
        // UUID.compareTo confronta invece long con segno.
        assertTrue(first.toString().compareTo(second.toString()) < 0,
                first + " non precede " + second);
    }

    @Test
    void gliIdSonoTuttiDiversi() {
        int count = 100_000;
        Set<UUID> ids = new HashSet<>();
        for (int i = 0; i < count; i++) {
            ids.add(UuidV7.generate());
        }
        assertEquals(count, ids.size());
    }
}
