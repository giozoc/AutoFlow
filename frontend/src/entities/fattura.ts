// src/entities/fattura.ts

export interface FatturaDTO {
    id: number;
    propostaId: number;
    clienteId: number;
    dataEmissione: string;    // es. "2025-11-30"
    importoTotale: number;    // IVA inclusa
    imponibile: number;
    iva: number;
    numeroFattura: string;

    note?: string | null;
}