package it.autoflow.authentication.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Invio reale tramite il server SMTP indicato in spring.mail (solo profilo "prod"). */
@Service
@Profile("prod")
@RequiredArgsConstructor
public class SmtpNotificaService implements NotificaService {

    private final JavaMailSender mail;

    @Value("${autoflow.frontend-url}")
    private String frontendUrl;

    @Value("${autoflow.mail-mittente}")
    private String mittente;

    @Override
    public void inviaResetPassword(String email, String token) {
        invia(email, "Recupero password", "Per scegliere una nuova password apri questo collegamento, valido 30 minuti:\n"
                + frontendUrl + "/password/reset?token=" + token);
    }

    @Override
    public void inviaStatoProposta(String email, Long propostaId, String stato) {
        invia(email, "Aggiornamento della proposta n. " + propostaId, "Nuovo stato: " + stato + "\n"
                + frontendUrl + "/cliente/proposte/" + propostaId);
    }

    private void invia(String destinatario, String oggetto, String testo) {
        SimpleMailMessage m = new SimpleMailMessage();
        m.setFrom(mittente);
        m.setTo(destinatario);
        m.setSubject(oggetto);
        m.setText(testo);
        mail.send(m);
    }
}
