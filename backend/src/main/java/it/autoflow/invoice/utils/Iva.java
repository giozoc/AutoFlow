package it.autoflow.invoice.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Scorporo dell'IVA: i prezzi di listino di AutoFlow si intendono IVA inclusa. */
public record Iva(double imponibile, double imposta) {

    public static final int ALIQUOTA = 22;

    private static final BigDecimal DIVISORE = new BigDecimal("1.22");

    public static Iva scorpora(double totale) {
        BigDecimal tot = BigDecimal.valueOf(totale).setScale(2, RoundingMode.HALF_UP);
        BigDecimal imponibile = tot.divide(DIVISORE, 2, RoundingMode.HALF_UP);
        // L'imposta è calcolata per differenza, così imponibile + IVA coincide sempre con il totale
        return new Iva(imponibile.doubleValue(), tot.subtract(imponibile).doubleValue());
    }
}
