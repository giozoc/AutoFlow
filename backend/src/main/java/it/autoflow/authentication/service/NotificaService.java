package it.autoflow.authentication.service;

/** Invio delle comunicazioni relative all'account e alle proposte. */
public interface NotificaService {

    void inviaResetPassword(String email, String token);

    void inviaStatoProposta(String email, Long propostaId, String stato);
}
