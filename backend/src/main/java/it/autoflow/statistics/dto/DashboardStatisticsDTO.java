package it.autoflow.statistics.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DashboardStatisticsDTO {

    // --- Entità base ---
    private Long totaleClienti;
    private Long totaleVeicoli;
    private Long totaleProposte;
    private Long totaleFatture;

    // --- Proposte per stato ---
    private Long proposteBozza;
    private Long proposteInviate;
    private Long proposteAccettate;
    private Long proposteRifiutate;
    private Long proposteScadute;
    private Long proposteAnnullate;
    private Long proposteCompletate;

    // --- Fatture / fatturato ---
    private BigDecimal fatturatoTotale;
    private BigDecimal fatturatoAnnoCorrente;
    private BigDecimal fatturatoMeseCorrente;
    private Long fattureNonPagate;
}