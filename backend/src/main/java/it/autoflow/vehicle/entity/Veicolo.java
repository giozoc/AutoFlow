package it.autoflow.vehicle.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
@Entity
@Table(name = "veicoli")
public class Veicolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Blocco ottimistico: due transazioni non possono modificare lo stesso veicolo senza accorgersene. */
    @Version
    @Column(nullable = false)
    private Long versione;

    @Column(nullable = false)
    private String marca;

    @Column(nullable = false)
    private String modello;

    private Integer anno;

    @Column(unique = true)
    private String targa;

    @Column(unique = true)
    private String vin;  // telaio

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal prezzoBase;

    private Integer chilometraggio;      // per usato

    private String alimentazione;        // benzina, diesel, elettrico, ...

    private String cambio;               // manuale, automatico

    private String coloreEsterno;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatoVeicolo stato = StatoVeicolo.DISPONIBILE;

    @Column(nullable = false)
    private boolean visibileAlPubblico = true;

    private LocalDateTime dataInserimento;
    private LocalDateTime dataUltimoAggiornamento;

    /** La data di inserimento serve a ricostruire lo stock storico. */
    @PrePersist
    void allaCreazione() {
        LocalDateTime ora = LocalDateTime.now();
        if (dataInserimento == null) {
            dataInserimento = ora;
        }
        dataUltimoAggiornamento = ora;
    }

    @PreUpdate
    void allaModifica() {
        dataUltimoAggiornamento = LocalDateTime.now();
    }
}