// Riga della tabella "suggerimenti" scritta da autoflow-analytics
export interface SuggerimentoDTO {
    posizione: number
    modello: string
    /** Domanda mensile corretta per la disponibilità */
    domanda: number
    stock: number
    /** Mesi di domanda coperti dallo stock */
    copertura: number
    eta_media: number
    punteggio: number
    suggerimento: string
    /** Mese a cui si riferisce il suggerimento, nel formato AAAA-MM */
    mese: string
}
