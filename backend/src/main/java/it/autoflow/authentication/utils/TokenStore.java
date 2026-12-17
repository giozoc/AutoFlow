package it.autoflow.authentication.utils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token opachi in memoria, con scadenza. Vengono persi al riavvio dell'applicazione:
 * con più istanze del backend andrebbero spostati su un archivio condiviso.
 */
public class TokenStore {

    private record Voce(Long userId, Instant scadenza) {
    }

    private final Map<String, Voce> token = new ConcurrentHashMap<>();
    private final Duration durata;
    private final Clock clock;

    public TokenStore(Duration durata) {
        this(durata, Clock.systemUTC());
    }

    public TokenStore(Duration durata, Clock clock) {
        this.durata = durata;
        this.clock = clock;
    }

    public String crea(Long userId) {
        Instant adesso = clock.instant();
        token.values().removeIf(v -> !adesso.isBefore(v.scadenza()));
        String valore = UUID.randomUUID().toString();
        token.put(valore, new Voce(userId, adesso.plus(durata)));
        return valore;
    }

    /** Utente associato al token, se esiste e non è scaduto. */
    public Optional<Long> trova(String valore) {
        Voce voce = valore == null ? null : token.get(valore);
        return valida(voce);
    }

    /** Come {@link #trova}, ma il token non è più utilizzabile in seguito. */
    public Optional<Long> consuma(String valore) {
        Voce voce = valore == null ? null : token.remove(valore);
        return valida(voce);
    }

    public void revocaUtente(Long userId) {
        token.values().removeIf(v -> v.userId().equals(userId));
    }

    private Optional<Long> valida(Voce voce) {
        return voce != null && clock.instant().isBefore(voce.scadenza())
                ? Optional.of(voce.userId())
                : Optional.empty();
    }
}
