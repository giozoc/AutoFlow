package it.autoflow.authentication.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SmtpNotificaServiceTest {

    @Mock
    private JavaMailSender mail;

    private SmtpNotificaService service;

    @BeforeEach
    void setup() {
        service = new SmtpNotificaService(mail);
        ReflectionTestUtils.setField(service, "frontendUrl", "https://autoflow.example");
        ReflectionTestUtils.setField(service, "mittente", "noreply@autoflow.example");
    }

    @Test
    void resetPassword_inviaIlCollegamentoConIlToken() {
        service.inviaResetPassword("anna@example.com", "abc");
        SimpleMailMessage m = inviato();
        assertArrayEquals(new String[]{"anna@example.com"}, m.getTo());
        assertEquals("noreply@autoflow.example", m.getFrom());
        assertTrue(m.getText().contains("https://autoflow.example/password/reset?token=abc"));
    }

    @Test
    void statoProposta_inviaStatoECollegamento() {
        service.inviaStatoProposta("anna@example.com", 7L, "ACCETTATA");
        SimpleMailMessage m = inviato();
        assertTrue(m.getText().contains("ACCETTATA"));
        assertTrue(m.getText().contains("https://autoflow.example/cliente/proposte/7"));
    }

    private SimpleMailMessage inviato() {
        ArgumentCaptor<SimpleMailMessage> messaggio = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(messaggio.capture());
        return messaggio.getValue();
    }
}
