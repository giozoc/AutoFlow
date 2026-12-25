package it.autoflow.commons.errori;

public class StatoVeicoloNonModificabileException extends IllegalStateException {

    public StatoVeicoloNonModificabileException() {
        super("Lo stato del veicolo è gestito dalla proposta: a mano si può passare solo da DISPONIBILE a NON_VISIBILE e viceversa.");
    }
}
