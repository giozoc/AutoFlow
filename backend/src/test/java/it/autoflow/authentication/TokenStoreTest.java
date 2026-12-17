package it.autoflow.authentication;

import it.autoflow.authentication.utils.TokenStore;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class TokenStoreTest {

    private static class OrologioManuale extends Clock {
        Instant adesso = Instant.parse("2026-01-01T10:00:00Z");
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return adesso; }
    }

    private final OrologioManuale orologio = new OrologioManuale();
    private final TokenStore store = new TokenStore(Duration.ofMinutes(30), orologio);

    @Test
    void tokenScaduto_nonPiuValido() {
        String token = store.crea(1L);
        orologio.adesso = orologio.adesso.plus(Duration.ofMinutes(29));
        assertTrue(store.trova(token).isPresent());
        orologio.adesso = orologio.adesso.plus(Duration.ofMinutes(1));
        assertTrue(store.trova(token).isEmpty());
    }

    @Test
    void tokenConsumato_nonRiutilizzabile() {
        String token = store.crea(1L);
        assertTrue(store.consuma(token).isPresent());
        assertTrue(store.consuma(token).isEmpty());
    }

    @Test
    void revocaUtente_eliminaSoloISuoiToken() {
        String a = store.crea(1L);
        String b = store.crea(2L);
        store.revocaUtente(1L);
        assertTrue(store.trova(a).isEmpty());
        assertTrue(store.trova(b).isPresent());
    }
}
