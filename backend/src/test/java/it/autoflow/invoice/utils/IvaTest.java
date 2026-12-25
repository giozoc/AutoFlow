package it.autoflow.invoice.utils;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IvaTest {

    @Test
    void scorporo_aliquota22() {
        Iva iva = Iva.scorpora(new BigDecimal("24400.00"));
        assertEquals(new BigDecimal("20000.00"), iva.imponibile());
        assertEquals(new BigDecimal("4400.00"), iva.imposta());
    }

    @Test
    void imponibilePiuImposta_coincideConIlTotale() {
        for (String totale : new String[]{"0.01", "99.99", "17533.37", "24999.99", "29850.00"}) {
            Iva iva = Iva.scorpora(new BigDecimal(totale));
            assertEquals(new BigDecimal(totale), iva.imponibile().add(iva.imposta()));
        }
    }
}
