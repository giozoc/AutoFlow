package it.autoflow.proposal.entity;

public enum StatoProposta {
    BOZZA,
    INVIATA,
    ACCETTATA,
    RIFIUTATA,
    SCADUTA,
    ANNULLATA,
    COMPLETATA;

    /** Transizioni ammesse nel ciclo di vita della trattativa. Restare nello stesso stato è consentito. */
    public boolean puoPassareA(StatoProposta nuovo) {
        if (this == nuovo) {
            return true;
        }
        return switch (this) {
            case BOZZA -> nuovo == INVIATA || nuovo == ANNULLATA;
            case INVIATA -> nuovo == ACCETTATA || nuovo == RIFIUTATA || nuovo == SCADUTA || nuovo == ANNULLATA;
            case ACCETTATA -> nuovo == COMPLETATA || nuovo == RIFIUTATA || nuovo == SCADUTA || nuovo == ANNULLATA;
            case RIFIUTATA, SCADUTA, ANNULLATA, COMPLETATA -> false;
        };
    }

    /** true se la proposta tiene riservato il veicolo. */
    public boolean riservaVeicolo() {
        return this == INVIATA || this == ACCETTATA;
    }
}
