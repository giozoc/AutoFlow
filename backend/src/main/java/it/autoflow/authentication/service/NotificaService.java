package it.autoflow.authentication.service;

/** Invio delle comunicazioni relative all'account. */
public interface NotificaService {

    void inviaResetPassword(String email, String token);
}
