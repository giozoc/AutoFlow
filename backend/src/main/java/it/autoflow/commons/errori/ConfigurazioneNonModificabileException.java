package it.autoflow.commons.errori;

public class ConfigurazioneNonModificabileException extends IllegalStateException {

    public ConfigurazioneNonModificabileException() {
        super("La configurazione è collegata a una proposta già inviata e non può essere modificata o eliminata.");
    }
}
