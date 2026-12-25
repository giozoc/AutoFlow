package it.autoflow.authentication.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Implementazione per lo sviluppo: scrive il link nel log invece di inviare un'e-mail.
 * È esclusa dal profilo "prod", nel quale è sostituita da {@link SmtpNotificaService}.
 */
@Service
@Profile("!prod")
public class LogNotificaService implements NotificaService {

    private static final Logger log = LoggerFactory.getLogger(LogNotificaService.class);

    @Value("${autoflow.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public void inviaResetPassword(String email, String token) {
        log.info("[SVILUPPO] Reset password per {}: {}/password/reset?token={}", email, frontendUrl, token);
    }

    @Override
    public void inviaStatoProposta(String email, Long propostaId, String stato) {
        log.info("[SVILUPPO] Proposta {} per {}: nuovo stato {}", propostaId, email, stato);
    }
}
