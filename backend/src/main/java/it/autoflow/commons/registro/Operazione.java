package it.autoflow.commons.registro;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Riga del registro delle operazioni: chi ha modificato che cosa, quando e con quale esito. */
@Entity
@Table(name = "operazioni")
@Getter
@NoArgsConstructor
public class Operazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dataOra;

    @Column(nullable = false)
    private String utente;

    @Column(nullable = false, length = 10)
    private String metodo;

    @Column(nullable = false)
    private String percorso;

    /** Codice di stato HTTP della risposta. */
    @Column(nullable = false)
    private int esito;

    public Operazione(LocalDateTime dataOra, String utente, String metodo, String percorso, int esito) {
        this.dataOra = dataOra;
        this.utente = utente;
        this.metodo = metodo;
        this.percorso = percorso;
        this.esito = esito;
    }
}
