package it.autoflow.security;

import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.entity.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Controlli sull'utente autenticato che dipendono dal dato richiesto e non solo dall'URL. */
@Component
public class UtenteCorrente {

    public User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("Utente non autenticato");
        }
        return user;
    }

    public boolean isCliente() {
        return get().getRuolo() == Ruolo.CLIENTE;
    }

    public boolean isAmministratore() {
        return get().getRuolo() == Ruolo.AMMINISTRATORE;
    }

    /** Un cliente può accedere solo ai propri dati; il personale a quelli di tutti i clienti. */
    public void verificaAccessoCliente(Long clienteId) {
        User user = get();
        if (user.getRuolo() == Ruolo.CLIENTE && !user.getId().equals(clienteId)) {
            throw new AccessDeniedException("Accesso non consentito");
        }
    }
}
