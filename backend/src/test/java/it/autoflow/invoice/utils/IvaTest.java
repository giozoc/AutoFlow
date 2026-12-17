package it.autoflow.invoice.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IvaTest {

    @Test
    void scorporo_aliquota22() {
        Iva iva = Iva.scorpora(24_400.00);
        assertEquals(20_000.00, iva.imponibile());
        assertEquals(4_400.00, iva.imposta());
    }

    @Test
    void imponibilePiuImposta_coincideConIlTotale() {
        for (double totale : new double[]{0.01, 99.99, 17_533.37, 24_999.99}) {
            Iva iva = Iva.scorpora(totale);
            assertEquals(totale, iva.imponibile() + iva.imposta(), 1e-9);
        }
    }
}
