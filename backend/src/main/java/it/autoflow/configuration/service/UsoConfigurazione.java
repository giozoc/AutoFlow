package it.autoflow.configuration.service;

/** Realizzata dal modulo delle proposte: così la configurazione non dipende da esso. */
public interface UsoConfigurazione {

    /** Vero se la configurazione è collegata a una proposta che non è più in BOZZA. */
    boolean inPropostaInviata(Long configurazioneId);
}
