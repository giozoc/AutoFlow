package it.autoflow.security;

import it.autoflow.user.entity.AddettoVendite;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.entity.User;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

/** Imposta l'utente corrente nei test dei controller eseguiti senza filtri di sicurezza. */
public final class AutenticazioneDiTest {

    private AutenticazioneDiTest() {
    }

    public static void comeAddetto() {
        User user = new AddettoVendite();
        user.setId(-1L);
        user.setRuolo(Ruolo.ADDETTO_VENDITE);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }

    public static void esci() {
        SecurityContextHolder.clearContext();
    }
}
